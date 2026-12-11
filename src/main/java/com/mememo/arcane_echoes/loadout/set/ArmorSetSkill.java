package com.mememo.arcane_echoes.loadout.set;

import com.mememo.arcane_echoes.loadout.Loadout;
import com.mememo.arcane_echoes.skill.api.Skill;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

public interface ArmorSetSkill {

    boolean isActive(ServerPlayer player, Loadout loadout);

    @Nullable
    Skill getSkill(int slot);
}