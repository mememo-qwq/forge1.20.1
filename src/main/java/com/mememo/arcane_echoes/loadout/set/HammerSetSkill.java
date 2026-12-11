package com.mememo.arcane_echoes.loadout.set;

import com.mememo.arcane_echoes.loadout.Loadout;
import com.mememo.arcane_echoes.skill.api.Skill;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

public class HammerSetSkill implements ArmorSetSkill {

    @Override
    public boolean isActive(ServerPlayer player, Loadout loadout) {
        return false; // TODO M4
    }

    @Nullable
    @Override
    public Skill getSkill(int slot) {
        return null; // TODO M4
    }
}
