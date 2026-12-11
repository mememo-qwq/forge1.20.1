package com.mememo.arcane_echoes.skill.runtime;

import com.mememo.arcane_echoes.ArcaneEchoes;
import com.mememo.arcane_echoes.animation.PlayerAnimationDispatcher;
import com.mememo.arcane_echoes.capability.ModCapabilities;
import com.mememo.arcane_echoes.capability.NetworkHandlerSync;
import com.mememo.arcane_echoes.capability.PlayerSkillCapability;
import com.mememo.arcane_echoes.loadout.Loadout;
import com.mememo.arcane_echoes.loadout.LoadoutManager;
import com.mememo.arcane_echoes.network.NetworkHandler;
import com.mememo.arcane_echoes.network.s2c.S2CSpawnBladeSlashPacket;
import com.mememo.arcane_echoes.skill.api.Skill;
import com.mememo.arcane_echoes.skill.api.SkillContext;
import com.mememo.arcane_echoes.skill.api.SkillResult;
import com.mememo.arcane_echoes.skill.api.SkillVfxCollector;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

public final class SkillDispatcher {

    private static final double RADIUS = 64.0D;

    private SkillDispatcher() {}

    public static SkillResult dispatch(ServerPlayer player, int slot) {
        ArcaneEchoes.LOGGER.info("[Skill] dispatch player={} slot={}", player.getName().getString(), slot);

        if (slot < 0 || slot > 3) {
            ArcaneEchoes.LOGGER.warn("[Skill] INVALID: slot out of range");
            return SkillResult.INVALID_STATE;
        }

        Loadout loadout = LoadoutManager.getIfPresent(player.getUUID());
        if (loadout == null) {
            ArcaneEchoes.LOGGER.warn("[Skill] no cached loadout, building now");
            loadout = LoadoutManager.get(player);
        }
        ArcaneEchoes.LOGGER.info("[Skill] loadout skills=[{},{},{},{}] weaponOverride={} setType={}",
                loadout.skill(0), loadout.skill(1), loadout.skill(2), loadout.skill(3),
                loadout.weaponOverridesSet(), loadout.setType());

        if (loadout.isSlotDisabled(slot)) {
            ArcaneEchoes.LOGGER.warn("[Skill] INVALID: slot disabled");
            return SkillResult.INVALID_STATE;
        }

        Skill skill = loadout.skill(slot);
        if (skill == null) {
            ArcaneEchoes.LOGGER.warn("[Skill] INVALID: skill null");
            return SkillResult.INVALID_STATE;
        }

        int cd = CooldownManager.getRemaining(player, skill);
        ArcaneEchoes.LOGGER.info("[Skill] skill={} cdRemaining={}", skill.id(), cd);
        if (cd > 0) {
            ArcaneEchoes.LOGGER.warn("[Skill] ON_COOLDOWN");
            return SkillResult.ON_COOLDOWN;
        }

        if (!ResourceManager.has(player, skill)) {
            ArcaneEchoes.LOGGER.warn("[Skill] NO_RESOURCE");
            return SkillResult.NO_RESOURCE;
        }

        PlayerSkillCapability cap = ModCapabilities.get(player);
        int chargeTicks = cap != null ? cap.getChargeTicks() : 0;
        SkillVfxCollector vfx = new DirectVfxCollector(player);

        SkillContext ctx = new SkillContext(
                player, player.serverLevel(), player.getMainHandItem(), loadout, skill,
                chargeTicks, player.pick(6.0D, 0.0F, false), vfx);

        SkillResult result = skill.use(ctx);
        ArcaneEchoes.LOGGER.info("[Skill] use returned {}", result);

        if (result == SkillResult.SUCCESS) {
            ResourceManager.consume(player, skill);
            CooldownManager.start(player, skill, loadout);
            if (cap != null) {
                ArcaneEchoes.LOGGER.info("[Skill] cooldown endTick={}", cap.getCooldownEnd(skill.id()));
            }
            NetworkHandlerSync.syncTo(player);
            PlayerAnimationDispatcher.play(player, skill.getSlotInfo().animationId());
        }

        return result;
    }

    private static final class DirectVfxCollector implements SkillVfxCollector {

        private final ServerPlayer caster;

        DirectVfxCollector(ServerPlayer caster) { this.caster = caster; }

        @Override
        public void slash(ServerPlayer caster, Vec3 origin, Vec3 dir, float radius, float rollDeg, ResourceLocation skillId) {
            NetworkHandler.CHANNEL.send(
                    PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                            caster.getX(), caster.getY(), caster.getZ(),
                            RADIUS, caster.level().dimension())),
                    new S2CSpawnBladeSlashPacket(caster.getUUID(), skillId,
                            origin.x, origin.y, origin.z,
                            (float) dir.x, (float) dir.y, (float) dir.z,
                            radius, rollDeg));
        }

        @Override
        public void sound(ResourceLocation soundId, double x, double y, double z, float volume, float pitch) {
            SoundEvent sound = SoundEvent.createVariableRangeEvent(soundId);
            caster.serverLevel().playSound(null, x, y, z, sound, SoundSource.PLAYERS, volume, pitch);
        }
    }
}
