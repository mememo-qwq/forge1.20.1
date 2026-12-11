package com.mememo.arcane_echoes.skill.config;

import com.mememo.arcane_echoes.skill.api.SkillContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 银月狂战（Silver Moon Berserker）武器技能数值配置 —— M1 占位符，M8 精调。
 * <p>
 * 纪律提醒：
 * 1. 所有数值只在此处定义，Skill 实现类里禁止写死；
 * 2. 削甲（30% / -5 / 上限 20）由底层 ArmorShredModifier + DamagePipeline 拦截处理，
 *    技能类绝对不读 ARMOR_SHRED_* 常量，只调用 applyDamage；
 * 3. 本类不发送任何网络包，特效一律经 SkillVfxCollector；
 * 4. 延迟时序统一走 skill.runtime.CastQueue（架构师提供），本类不内置队列。
 */
public final class SilverMoonBerserkerSkillConfig {

    private SilverMoonBerserkerSkillConfig() {}

    /* ========================= 技能1：两次小型斩击 ========================= */
    public static final int    SKILL1_COOLDOWN_TICKS   = 20;    // 1s
    public static final float  SKILL1_DAMAGE           = 8.0F;
    public static final int    SKILL1_HITS             = 2;
    public static final int    SKILL1_INTERVAL_TICKS   = 4;
    public static final double SKILL1_RADIUS           = 6.0D;
    public static final double SKILL1_SLASH_DISTANCE   = 3.0D;
    public static final float  SKILL1_SLASH_ROLL_DEG   = 45.0F;

    /* ========================= 技能2：五道大型纵向剑气 ========================= */
    public static final int    SKILL2_COOLDOWN_TICKS   = 200;   // 10s
    public static final float  SKILL2_DAMAGE           = 12.0F;
    public static final int    SKILL2_COUNT            = 5;
    public static final int    SKILL2_INTERVAL_TICKS   = 10;
    public static final double SKILL2_RANGE            = 20.0D;
    public static final double SKILL2_HALF_WIDTH       = 2.0D;
    public static final double SKILL2_HALF_HEIGHT      = 6.0D;
    public static final double SKILL2_SPEED            = 1.0D;

    /* ========================= 技能3：一次大型横向斩击 ========================= */
    public static final int    SKILL3_COOLDOWN_TICKS   = 200;   // 10s
    public static final float  SKILL3_DAMAGE           = 30.0F;
    public static final double SKILL3_RADIUS           = 16.0D;
    public static final double SKILL3_ARC_DEG          = 270.0D;
    public static final double SKILL3_KNOCKBACK        = 0.35D;
    public static final double SKILL3_KNOCKBACK_UP     = 0.12D;

    /* ========================= 技能4：十五道小型剑气 ========================= */
    public static final int    SKILL4_COOLDOWN_TICKS   = 400;   // 20s
    public static final float  SKILL4_DAMAGE           = 10.0F;
    public static final int    SKILL4_COUNT            = 15;
    public static final int    SKILL4_INTERVAL_TICKS   = 2;
    public static final double SKILL4_RANGE            = 40.0D;
    public static final double SKILL4_HALF_WIDTH       = 1.5D;
    public static final double SKILL4_HALF_HEIGHT      = 0.5D;
    public static final double SKILL4_SPEED            = 1.25D;

    /* ========================= 削甲（底层 ArmorShredModifier 读取，技能类禁用） ========================= */
    public static final float  ARMOR_SHRED_CHANCE      = 0.30F;
    public static final float  ARMOR_SHRED_PER_TRIGGER = 5.0F;
    public static final float  ARMOR_SHRED_CAP         = 20.0F;

    /* ========================= 通用命中容差 ========================= */
    public static final double HIT_TOLERANCE = 0.35D;

    /* ======================================================================
     *  伤害出口：统一走 target.hurt()，削甲/友军判定全部由底层
     *  DamagePipeline / ArmorShredModifier 拦截处理，技能侧绝不重复实现。
     *  skillId 参数保留（M2 通过 DamageSource 扩展做技能伤害追踪）。
     *
     *  hurt() 之后立刻 target.invulnerableTime = 0，
     *  避免多段斩击（技能1 两段 / 技能2 五道 / 技能4 十五道）的后续段被
     *  原版 10 tick 无敌帧吃掉。
     * ====================================================================== */
    public static void applyDamage(ServerPlayer caster, LivingEntity target, float amount,
                                   ResourceLocation skillId) {
        if (target == null || !target.isAlive() || target.isInvulnerable()) return;
        if (target == caster) return;
        // M2 提示：skillId 暂不使用，架构层通过 DamageSource 扩展识别
        target.hurt(caster.damageSources().playerAttack(caster), amount);
        // 清除本次命中产生的无敌帧，保证后续段数能立即生效
        target.invulnerableTime = 0;
    }

    /* ======================================================================
     *  剑气（Beam）推进器：技能2 / 技能4 共用
     *  - 方向来自 player.getLookAngle()（自带 Pitch，天然三维）
     *  - 起点来自 player.getEyePosition()
     *  - 每 tick 以 currentPos = startPos.add(dir.scale(speed * tick)) 递进
     * ====================================================================== */
    public static void launchBeam(SkillContext ctx, ServerLevel level, ServerPlayer caster,
                                  Vec3 startPos, Vec3 dir,
                                  double halfWidth, double halfHeight,
                                  double maxDistance, double speedPerTick,
                                  float damage, ResourceLocation skillId) {
        Vec3 d = dir.normalize();
        Vec3 right = orthoRight(d);
        Vec3 up = right.cross(d).normalize();
        stepBeam(ctx, level, caster, startPos, d, right, up, 0.0D,
                halfWidth, halfHeight, maxDistance, speedPerTick,
                damage, skillId, new HashSet<>());
    }

    private static void stepBeam(SkillContext ctx, ServerLevel level, ServerPlayer caster,
                                 Vec3 segStart, Vec3 dir, Vec3 right, Vec3 up,
                                 double travelled,
                                 double halfWidth, double halfHeight,
                                 double maxDistance, double speedPerTick,
                                 float damage, ResourceLocation skillId,
                                 Set<UUID> alreadyHit) {
        if (caster.isRemoved() || !caster.isAlive()) return;
        if (travelled >= maxDistance) return;

        double step = Math.min(speedPerTick, maxDistance - travelled);
        Vec3 segEnd = segStart.add(dir.scale(step));
        double newTravelled = travelled + step;

        // 特效只通过 SkillVfxCollector 提交（禁止自建网络包）
        ctx.vfx().slash(caster, segStart, dir, (float) halfWidth, 0.0F, skillId);

        // ---- 三维命中判定：实体 AABB vs 剑气 OBB（沿 dir 的定向包围盒）----
        // pad：搜到搜索框内所有候选；判定交给 beamContains，命中后才写 alreadyHit
        double pad = Math.max(halfWidth, halfHeight) + HIT_TOLERANCE + 2.0D;
        AABB searchBox = new AABB(segStart, segEnd).inflate(pad);
        List<Entity> candidates = level.getEntities(caster, searchBox,
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator());

        for (Entity e : candidates) {
            // 关键修复 A：先判定是否「本段真正命中」，命中才占坑
            if (alreadyHit.contains(e.getUUID())) continue;
            AABB box = e.getBoundingBox();
            if (beamContains(segStart, dir, right, up, box, step, halfWidth, halfHeight)) {
                alreadyHit.add(e.getUUID());
                applyDamage(caster, (LivingEntity) e, damage, skillId);
            }
        }

        if (newTravelled < maxDistance) {
            final Vec3 next = segEnd;
            final double nextTravelled = newTravelled;
            // 引用底层 skill.runtime.CastQueue（架构师提供，不新建）
            com.mememo.arcane_echoes.skill.runtime.CastQueue.schedule(1,
                    () -> stepBeam(ctx, level, caster, next, dir, right, up,
                            nextTravelled, halfWidth, halfHeight, maxDistance, speedPerTick,
                            damage, skillId, alreadyHit));
        }
    }

    /**
     * 关键修复 B：实体 AABB 与剑气 OBB 相交判定。
     * <p>
     * 剑气在 [segStart, segEnd] 段内，截面是以 dir 为轴、right 方向半宽 halfWidth、
     * up 方向半高 halfHeight 的矩形。实体用 AABB，把 AABB 在 right / up / dir 三个
     * 方向上的半长（halfExt*）投影进容差，判定实体「身体」是否与剑气相交，
     * 而不是只看中心点。这样视觉上剑气仍细，但能覆盖目标身体。
     */
    private static boolean beamContains(Vec3 segStart, Vec3 dir, Vec3 right, Vec3 up,
                                        AABB box, double segLen,
                                        double halfWidth, double halfHeight) {
        Vec3 center = box.getCenter();
        double ex = (box.maxX - box.minX) * 0.5D;
        double ey = (box.maxY - box.minY) * 0.5D;
        double ez = (box.maxZ - box.minZ) * 0.5D;

        // 实体 AABB 在剑气三个轴上的投影半长
        double halfExtRight = Math.abs(right.x) * ex + Math.abs(right.y) * ey + Math.abs(right.z) * ez;
        double halfExtUp    = Math.abs(up.x)    * ex + Math.abs(up.y)    * ey + Math.abs(up.z)    * ez;
        double halfExtAlong = Math.abs(dir.x)   * ex + Math.abs(dir.y)   * ey + Math.abs(dir.z)   * ez;

        Vec3 rel = center.subtract(segStart);
        double t = rel.dot(dir);

        // 沿轴方向粗筛：实体离本段太远（含自身半长）直接排除
        if (t < -halfExtAlong - HIT_TOLERANCE) return false;
        if (t > segLen + halfExtAlong + HIT_TOLERANCE) return false;

        // 把中心点投影到段内最近点，算垂直偏移
        double tc = Math.max(0.0D, Math.min(segLen, t));
        Vec3 closest = segStart.add(dir.scale(tc));
        Vec3 diff = center.subtract(closest);

        double dRight = Math.abs(diff.dot(right));
        double dUp    = Math.abs(diff.dot(up));

        if (dRight > halfWidth  + halfExtRight + HIT_TOLERANCE) return false;
        if (dUp    > halfHeight + halfExtUp    + HIT_TOLERANCE) return false;
        return true;
    }

    private static Vec3 orthoRight(Vec3 dir) {
        Vec3 reference = Math.abs(dir.y) > 0.999D
                ? new Vec3(0.0D, 0.0D, 1.0D)
                : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = dir.cross(reference);
        return right.lengthSqr() < 1.0E-6D
                ? new Vec3(1.0D, 0.0D, 0.0D)
                : right.normalize();
    }
}