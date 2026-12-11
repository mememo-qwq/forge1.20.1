package com.mememo.arcane_echoes.skill.api;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public interface SkillVfxCollector {

    void slash(ServerPlayer caster, Vec3 origin, Vec3 dir, float radius, float rollDeg, ResourceLocation skillId);

    void sound(ResourceLocation soundId, double x, double y, double z, float volume, float pitch);
}
