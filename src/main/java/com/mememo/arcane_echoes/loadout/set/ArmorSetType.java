package com.mememo.arcane_echoes.loadout.set;

import org.jetbrains.annotations.Nullable;

public enum ArmorSetType {
    NONE,
    DRAGON_ROAR,
    TURBO,
    HAMMER;

    public boolean hasActiveSkill() {
        return this == TURBO || this == HAMMER;
    }

    private ArmorSetSkill cachedSkill;
    private ArmorSetEffect cachedEffect;

    @Nullable
    public ArmorSetSkill createSkill() {
        if (!hasActiveSkill()) return null;
        if (cachedSkill == null) {
            cachedSkill = switch (this) {
                case TURBO -> new TurboSetSkill();
                case HAMMER -> new HammerSetSkill();
                default -> null;
            };
        }
        return cachedSkill;
    }

    @Nullable
    public ArmorSetEffect createEffect() {
        if (this != DRAGON_ROAR) return null;
        if (cachedEffect == null) cachedEffect = new DragonRoarSetEffect();
        return cachedEffect;
    }
}