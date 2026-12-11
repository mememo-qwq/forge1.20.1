package com.mememo.arcane_echoes.skill.api;

import com.mememo.arcane_echoes.capability.ModCapabilities;
import com.mememo.arcane_echoes.capability.PlayerSkillCapability;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

public interface ISkillProvider {

    @Nullable
    Skill getSkill(int slot);

    default boolean hasAnyActiveSkill() {
        for (int i = 0; i < 4; i++) {
            if (getSkill(i) != null) return true;
        }
        return false;
    }

    default boolean isAnySkillOnCooldown(ServerPlayer player) {
        PlayerSkillCapability cap = ModCapabilities.get(player);
        if (cap == null) return false;
        for (int i = 0; i < 4; i++) {
            Skill s = getSkill(i);
            if (s == null) continue;
            if (cap.getCooldownEnd(s.id()) > player.tickCount) return true;
        }
        return false;
    }
}
