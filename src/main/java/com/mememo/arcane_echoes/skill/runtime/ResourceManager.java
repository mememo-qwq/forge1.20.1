package com.mememo.arcane_echoes.skill.runtime;

import com.mememo.arcane_echoes.skill.api.Skill;
import net.minecraft.server.level.ServerPlayer;

public final class ResourceManager {

    private ResourceManager() {}

    public static boolean has(ServerPlayer player, Skill skill) {
        return true; // TODO M2
    }

    public static void consume(ServerPlayer player, Skill skill) {
        // TODO M2
    }
}
