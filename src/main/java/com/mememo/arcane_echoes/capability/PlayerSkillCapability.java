package com.mememo.arcane_echoes.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public interface PlayerSkillCapability {

    int getCooldownEnd(ResourceLocation skillId);
    void setCooldownEnd(ResourceLocation skillId, int endTick);
    Map<ResourceLocation, Integer> getAllCooldowns();

    int getEnergy();
    void setEnergy(int energy);

    int getChargeTicks();
    void setChargeTicks(int ticks);

    int getTurboGear();
    void setTurboGear(int gear);

    int getOverloadTicks();
    void setOverloadTicks(int ticks);

    CompoundTag serializeNBT();
    void deserializeNBT(CompoundTag nbt);
    void copyFrom(PlayerSkillCapability other);
}