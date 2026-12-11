package com.mememo.arcane_echoes.capability;

import net.minecraft.nbt.CompoundTag;

public class EnemyStatusCapabilityImpl implements EnemyStatusCapability {

    private float armorShred;
    private int burnTicks;

    @Override public float getArmorShred() { return armorShred; }
    @Override public void setArmorShred(float v) { armorShred = v; }
    @Override public int getBurnTicks() { return burnTicks; }
    @Override public void setBurnTicks(int v) { burnTicks = v; }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("armorShred", armorShred);
        tag.putInt("burnTicks", burnTicks);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        armorShred = tag.getFloat("armorShred");
        burnTicks = tag.getInt("burnTicks");
    }
}
