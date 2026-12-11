package com.mememo.arcane_echoes.skill.runtime;

import com.mememo.arcane_echoes.capability.ModCapabilities;
import com.mememo.arcane_echoes.capability.PlayerSkillCapability;
import com.mememo.arcane_echoes.loadout.Loadout;
import com.mememo.arcane_echoes.skill.api.Skill;
import net.minecraft.server.level.ServerPlayer;

public final class CooldownManager {

    private CooldownManager() {}

    public static int getRemaining(ServerPlayer player, Skill skill) {
        PlayerSkillCapability cap = ModCapabilities.get(player);
        if (cap == null) return 0;
        long now = player.serverLevel().getGameTime();
        return Math.max(0, (int) (cap.getCooldownEnd(skill.id()) - now));
    }

    public static void start(ServerPlayer player, Skill skill, Loadout loadout) {
        PlayerSkillCapability cap = ModCapabilities.get(player);
        if (cap == null) return;
        int ticks = skill.getCooldownTicks(player, loadout);
        if (ticks <= 0) return;
        long now = player.serverLevel().getGameTime();
        cap.setCooldownEnd(skill.id(), (int) (now + ticks));
    }
}