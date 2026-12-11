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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 银月狂战 · 技能3：一次大型横向斩击。
 * 正前方 270 度扇形，半径 16 米，轻微击退。
 * 扇形判定基于三维视线夹角（含 Pitch），不是二维平面角度。
 */
public class SilverMoonBerserkerSkill3 implements Skill {

    private static final ResourceLocation ID =
            new ResourceLocation(ArcaneEchoes.MODID, "silver_moon_berserker/skill_3");

    @Override public ResourceLocation id() { return ID; }
    @Override public int slot() { return 2; }

    @Override
    public SkillSlot getSlotInfo() {
        return new SkillSlot(2, ResourceType.NONE, false,
                "skill.arcane_echoes.silver_moon_berserker.skill3",
                SilverMoonBerserkerAnimations.SKILL3);
    }

    @Override
    public int getCooldownTicks(ServerPlayer player, Loadout loadout) {
        return SilverMoonBerserkerSkillConfig.SKILL3_COOLDOWN_TICKS;
    }

    @Override
    public SkillResult use(SkillContext ctx) {
        ServerPlayer player = ctx.player();
        ServerLevel level = ctx.level();
        if (player == null || level == null) return SkillResult.INVALID_STATE;

        Vec3 eye = player.getEyePosition();
        Vec3 dir = player.getLookAngle().normalize();

        double radius = SilverMoonBerserkerSkillConfig.SKILL3_RADIUS;
        double halfArcCos = Math.cos(
                Math.toRadians(SilverMoonBerserkerSkillConfig.SKILL3_ARC_DEG * 0.5D));

        // 特效：完整 dir + 扇形角度交给 VfxCollector
        ctx.vfx().slash(player, eye, dir, (float) radius, 0.0F, ID);

        AABB box = new AABB(eye.x - radius, eye.y - radius, eye.z - radius,
                eye.x + radius, eye.y + radius, eye.z + radius);
        List<Entity> candidates = level.getEntities(player, box,
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator());

        for (Entity e : candidates) {
            Vec3 center = e.getBoundingBox().getCenter();
            Vec3 toTarget = center.subtract(eye);
            double dist = toTarget.length();
            if (dist > radius + SilverMoonBerserkerSkillConfig.HIT_TOLERANCE) continue;

            // 三维夹角判定（完整视线向量，天然含俯仰）
            Vec3 toTargetDir = dist < 1.0E-4D ? dir : toTarget.normalize();
            if (toTargetDir.dot(dir) < halfArcCos) continue;

            LivingEntity target = (LivingEntity) e;
            SilverMoonBerserkerSkillConfig.applyDamage(player, target,
                    SilverMoonBerserkerSkillConfig.SKILL3_DAMAGE, ID);

            double nx = toTargetDir.x;
            double nz = toTargetDir.z;
            double horiz = Math.sqrt(nx * nx + nz * nz);
            if (horiz > 1.0E-4D) {
                target.knockback(SilverMoonBerserkerSkillConfig.SKILL3_KNOCKBACK,
                        nx / horiz, nz / horiz);
            }
            target.setDeltaMovement(target.getDeltaMovement().add(0.0D,
                    SilverMoonBerserkerSkillConfig.SKILL3_KNOCKBACK_UP, 0.0D));
            target.hurtMarked = true;
        }
        return SkillResult.SUCCESS;
    }
}