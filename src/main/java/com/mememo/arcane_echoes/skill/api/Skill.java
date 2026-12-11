package com.mememo.arcane_echoes.skill.api;

import com.mememo.arcane_echoes.loadout.Loadout;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public interface Skill {

    ResourceLocation id();
    int slot();
    SkillResult use(SkillContext ctx);

    default boolean isChargeable() {
        return false;
    }

    default int getCooldownTicks(ServerPlayer player, Loadout loadout) {
        return 0;
    }

    default SkillSlot getSlotInfo() {
        return new SkillSlot(slot(), ResourceType.NONE, isChargeable(),
                "skill." + id().getPath(), null);
    }
}