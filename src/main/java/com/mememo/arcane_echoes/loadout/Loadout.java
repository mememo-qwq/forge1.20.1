package com.mememo.arcane_echoes.loadout;

import com.mememo.arcane_echoes.loadout.effect.ArmorPassiveEffect;
import com.mememo.arcane_echoes.loadout.effect.OffhandPassiveEffect;
import com.mememo.arcane_echoes.loadout.set.ArmorSetType;
import com.mememo.arcane_echoes.skill.api.Skill;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class Loadout {

    private final Skill[] skills;
    private final boolean[] disabledSlots;
    private final ArmorSetType setType;
    private final ArmorSetType detectedSetType;
    private final int setPieceCount;
    private final boolean fourPiece;
    private final boolean weaponOverridesSet;
    private final List<ArmorPassiveEffect> armorPassives;
    private final List<OffhandPassiveEffect> offhandPassives;

    public Loadout(Skill[] skills, boolean[] disabledSlots,
                   ArmorSetType setType, ArmorSetType detectedSetType, int setPieceCount,
                   boolean fourPiece, boolean weaponOverridesSet,
                   List<ArmorPassiveEffect> armorPassives,
                   List<OffhandPassiveEffect> offhandPassives) {
        this.skills = skills.clone();
        this.disabledSlots = disabledSlots.clone();
        this.setType = setType;
        this.detectedSetType = detectedSetType;
        this.setPieceCount = setPieceCount;
        this.fourPiece = fourPiece;
        this.weaponOverridesSet = weaponOverridesSet;
        this.armorPassives = List.copyOf(armorPassives);
        this.offhandPassives = List.copyOf(offhandPassives);
    }

    @Nullable
    public Skill skill(int slot) {
        return slot >= 0 && slot < 4 ? skills[slot] : null;
    }

    public boolean isSlotDisabled(int slot) {
        return slot >= 0 && slot < 4 && disabledSlots[slot];
    }

    public ArmorSetType setType() { return setType; }
    public ArmorSetType detectedSetType() { return detectedSetType; }
    public int setPieceCount() { return setPieceCount; }
    public boolean fourPiece() { return fourPiece; }
    public boolean weaponOverridesSet() { return weaponOverridesSet; }
    public List<ArmorPassiveEffect> armorPassives() { return armorPassives; }
    public List<OffhandPassiveEffect> offhandPassives() { return offhandPassives; }
}