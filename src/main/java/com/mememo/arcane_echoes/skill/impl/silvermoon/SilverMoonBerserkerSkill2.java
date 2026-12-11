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
 * 银月狂战 · 技能2：五道大型纵向剑气。
 * 间隔 10 tick 依次发射，飞行 20 格，横向 4 米 / 纵向 12 米。
 */
public class SilverMoonBerserkerSkill2 implements Skill {

    private static final ResourceLocation ID =
            new ResourceLocation(ArcaneEchoes.MODID, "silver_moon_berserker/skill_2");

    @Override public ResourceLocation id() { return ID; }
    @Override public int slot() { return 1; }

    @Override
    public SkillSlot getSlotInfo() {
        return new SkillSlot(1, ResourceType.NONE, false,
                "skill.arcane_echoes.silver_moon_berserker.skill2",
                SilverMoonBerserkerAnimations.SKILL2);
    }

    @Override
    public int getCooldownTicks(ServerPlayer player, Loadout loadout) {
        return SilverMoonBerserkerSkillConfig.SKILL2_COOLDOWN_TICKS;
    }

    @Override
    public SkillResult use(SkillContext ctx) {
        ServerPlayer player = ctx.player();
        ServerLevel level = ctx.level();
        if (player == null || level == null) return SkillResult.INVALID_STATE;

        for (int i = 0; i < SilverMoonBerserkerSkillConfig.SKILL2_COUNT; i++) {
            final int index = i;
            CastQueue.schedule(
                    index * SilverMoonBerserkerSkillConfig.SKILL2_INTERVAL_TICKS,
                    () -> {
                        if (player.isRemoved() || !player.isAlive()) return;

                        // 每道剑气独立取三维视线 + 眼睛位置
                        Vec3 dir = player.getLookAngle();
                        Vec3 origin = player.getEyePosition();

                        SilverMoonBerserkerSkillConfig.launchBeam(
                                ctx, level, player, origin, dir,
                                SilverMoonBerserkerSkillConfig.SKILL2_HALF_WIDTH,
                                SilverMoonBerserkerSkillConfig.SKILL2_HALF_HEIGHT,
                                SilverMoonBerserkerSkillConfig.SKILL2_RANGE,
                                SilverMoonBerserkerSkillConfig.SKILL2_SPEED,
                                SilverMoonBerserkerSkillConfig.SKILL2_DAMAGE,
                                ID);
                    });
        }
        return SkillResult.SUCCESS;
    }
}
