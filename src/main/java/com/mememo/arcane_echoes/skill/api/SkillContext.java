package com.mememo.arcane_echoes.skill.api;

import com.mememo.arcane_echoes.loadout.Loadout;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

public record SkillContext(
        ServerPlayer player,
        ServerLevel level,
        ItemStack weapon,
        Loadout loadout,
        Skill skill,
        int chargeTicks,
        HitResult aim,
        SkillVfxCollector vfx
) {
}