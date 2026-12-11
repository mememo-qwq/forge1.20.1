package com.mememo.arcane_echoes.skill.impl.silvermoon;

import com.mememo.arcane_echoes.ArcaneEchoes;
import com.mememo.arcane_echoes.animation.weapon.SilverMoonBerserkerAnimations;
import com.mememo.arcane_echoes.loadout.Loadout;
import com.mememo.arcane_echoes.skill.api.ResourceType;
import com.mememo.arcane_echoes.skill.api.Skill;
import com.mememo.arcane_echoes.skill.api.SkillContext;
import com.mememo.arcane_echoes.skill.api.SkillResult;
import com.mememo.arcane_echoes.skill.api.SkillSlot;
import com.mememo.arcane_echoes.skill.config.SilverMoonBerserkerSkillConfig;
import com.mememo.arcane_echoes.skill.runtime.CastQueue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * 银月狂战 · 技能4：十五道小型剑气。
 * 间隔 2 tick 依次发射，飞行 40 格，横向 3 米 / 纵向 1 米。
 */
public class SilverMoonBerserkerSkill4 implements Skill {

    private static final ResourceLocation ID =
            new ResourceLocation(ArcaneEchoes.MODID, "silver_moon_berserker/skill_4");

    @Override public ResourceLocation id() { return ID; }
    @Override public int slot() { return 3; }

    @Override
    public SkillSlot getSlotInfo() {
        return new SkillSlot(3, ResourceType.NONE, false,
                "skill.arcane_echoes.silver_moon_berserker.skill4",
                SilverMoonBerserkerAnimations.SKILL4);
    }

    @Override
    public int getCooldownTicks(ServerPlayer player, Loadout loadout) {
        return SilverMoonBerserkerSkillConfig.SKILL4_COOLDOWN_TICKS;
    }

    @Override
    public SkillResult use(SkillContext ctx) {
        ServerPlayer player = ctx.player();
        ServerLevel level = ctx.level();
        if (player == null || level == null) return SkillResult.INVALID_STATE;

        for (int i = 0; i < SilverMoonBerserkerSkillConfig.SKILL4_COUNT; i++) {
            final int index = i;
            CastQueue.schedule(
                    index * SilverMoonBerserkerSkillConfig.SKILL4_INTERVAL_TICKS,
                    () -> {
                        if (player.isRemoved() || !player.isAlive()) return;

                        Vec3 dir = player.getLookAngle();
                        Vec3 origin = player.getEyePosition();

                        SilverMoonBerserkerSkillConfig.launchBeam(
                                ctx, level, player, origin, dir,
                                SilverMoonBerserkerSkillConfig.SKILL4_HALF_WIDTH,
                                SilverMoonBerserkerSkillConfig.SKILL4_HALF_HEIGHT,
                                SilverMoonBerserkerSkillConfig.SKILL4_RANGE,
                                SilverMoonBerserkerSkillConfig.SKILL4_SPEED,
                                SilverMoonBerserkerSkillConfig.SKILL4_DAMAGE,
                                ID);
                    });
        }
        return SkillResult.SUCCESS;
    }
}