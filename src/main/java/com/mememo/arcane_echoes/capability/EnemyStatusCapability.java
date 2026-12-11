package com.mememo.arcane_echoes.capability;

import net.minecraft.nbt.CompoundTag;

public interface EnemyStatusCapability {
    float getArmorShred();
    void setArmorShred(float value);
    int getBurnTicks();
    void setBurnTicks(int ticks);
    CompoundTag serializeNBT();
    void deserializeNBT(CompoundTag nbt);
}
