package com.mememo.arcane_echoes.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class PlayerSkillCapabilityImpl implements PlayerSkillCapability {

    private final Map<ResourceLocation, Integer> cooldowns = new HashMap<>();
    private int energy;
    private int chargeTicks;
    private int turboGear;
    private int overloadTicks;

    @Override public int getCooldownEnd(ResourceLocation id) { return cooldowns.getOrDefault(id, 0); }
    @Override public void setCooldownEnd(ResourceLocation id, int end) { cooldowns.put(id, end); }
    @Override public Map<ResourceLocation, Integer> getAllCooldowns() { return cooldowns; }
    @Override public int getEnergy() { return energy; }
    @Override public void setEnergy(int v) { energy = v; }
    @Override public int getChargeTicks() { return chargeTicks; }
    @Override public void setChargeTicks(int v) { chargeTicks = v; }
    @Override public int getTurboGear() { return turboGear; }
    @Override public void setTurboGear(int v) { turboGear = v; }
    @Override public int getOverloadTicks() { return overloadTicks; }
    @Override public void setOverloadTicks(int v) { overloadTicks = v; }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        ListTag cdList = new ListTag();
        cooldowns.forEach((id, end) -> {
            CompoundTag e = new CompoundTag();
            e.putString("id", id.toString());
            e.putInt("end", end);
            cdList.add(e);
        });
        tag.put("cooldowns", cdList);
        tag.putInt("energy", energy);
        tag.putInt("chargeTicks", chargeTicks);
        tag.putInt("turboGear", turboGear);
        tag.putInt("overloadTicks", overloadTicks);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        cooldowns.clear();
        ListTag cdList = tag.getList("cooldowns", Tag.TAG_COMPOUND);
        for (int i = 0; i < cdList.size(); i++) {
            CompoundTag e = cdList.getCompound(i);
            cooldowns.put(new ResourceLocation(e.getString("id")), e.getInt("end"));
        }
        energy = tag.getInt("energy");
        chargeTicks = tag.getInt("chargeTicks");
        turboGear = tag.getInt("turboGear");
        overloadTicks = tag.getInt("overloadTicks");
    }

    @Override
    public void copyFrom(PlayerSkillCapability other) {
        cooldowns.clear();
        cooldowns.putAll(other.getAllCooldowns());
        energy = other.getEnergy();
        chargeTicks = other.getChargeTicks();
        turboGear = other.getTurboGear();
        overloadTicks = other.getOverloadTicks();
    }
}