package com.mememo.arcane_echoes.skill.api;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public record SkillSlot(
        int index,
        ResourceType resourceType,
        boolean chargeable,
        String translationKey,
        @Nullable ResourceLocation animationId
) {
    public SkillSlot {
        if (index < 0 || index > 3) throw new IllegalArgumentException("slot must be 0~3");
    }
}
