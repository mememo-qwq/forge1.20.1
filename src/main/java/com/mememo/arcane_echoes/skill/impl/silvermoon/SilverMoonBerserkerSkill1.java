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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 银月狂战 · 技能1：两次小型斩击。
 * 两段刀光生成在同一位置（视线前方固定距离），斜向 45 度，间隔 4 tick。
 */
public class SilverMoonBerserkerSkill1 implements Skill {

    private static final ResourceLocation ID =
            new ResourceLocation(ArcaneEchoes.MODID, "silver_moon_berserker/skill_1");

    @Override public ResourceLocation id() { return ID; }
    @Override public int slot() { return 0; }

    @Override
    public SkillSlot getSlotInfo() {
        return new SkillSlot(0, ResourceType.NONE, false,
                "skill.arcane_echoes.silver_moon_berserker.skill1",
                SilverMoonBerserkerAnimations.SKILL1);
    }

    @Override
    public int getCooldownTicks(ServerPlayer player, Loadout loadout) {
        return SilverMoonBerserkerSkillConfig.SKILL1_COOLDOWN_TICKS;
    }

    @Override
    public SkillResult use(SkillContext ctx) {
        ServerPlayer player = ctx.player();
        ServerLevel level = ctx.level();
        if (player == null || level == null) return SkillResult.INVALID_STATE;

        // 三维视线 + 眼睛位置：抬头往天上斩、低头往地下斩
        Vec3 dir = player.getLookAngle();
        Vec3 slashPos = player.getEyePosition()
                .add(dir.scale(SilverMoonBerserkerSkillConfig.SKILL1_SLASH_DISTANCE));

        castOnce(ctx, level, player, slashPos, dir);

        for (int i = 1; i < SilverMoonBerserkerSkillConfig.SKILL1_HITS; i++) {
            final int index = i;
            CastQueue.schedule(
                    index * SilverMoonBerserkerSkillConfig.SKILL1_INTERVAL_TICKS,
                    () -> {
                        if (player.isRemoved() || !player.isAlive()) return;
                        castOnce(ctx, level, player, slashPos, dir);
                    });
        }
        return SkillResult.SUCCESS;
    }

    private static void castOnce(SkillContext ctx, ServerLevel level, ServerPlayer player,
                                 Vec3 pos, Vec3 dir) {
        // 完整 dir 向量交给 VfxCollector；roll = 45° 斜向
        ctx.vfx().slash(player, pos, dir,
                (float) SilverMoonBerserkerSkillConfig.SKILL1_RADIUS,
                SilverMoonBerserkerSkillConfig.SKILL1_SLASH_ROLL_DEG,
                ID);

        double r = SilverMoonBerserkerSkillConfig.SKILL1_RADIUS;
        AABB box = new AABB(pos.x - r, pos.y - r, pos.z - r,
                pos.x + r, pos.y + r, pos.z + r);
        List<Entity> hits = level.getEntities(player, box,
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator());

        for (Entity e : hits) {
            // 三维球形判定，不退化为水平距离
            if (e.getBoundingBox().getCenter().distanceToSqr(pos) > r * r) continue;
            SilverMoonBerserkerSkillConfig.applyDamage(player, (LivingEntity) e,
                    SilverMoonBerserkerSkillConfig.SKILL1_DAMAGE, ID);
        }
    }
}
