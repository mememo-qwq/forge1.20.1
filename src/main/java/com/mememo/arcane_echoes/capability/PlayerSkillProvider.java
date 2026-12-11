package com.mememo.arcane_echoes.capability;

import com.mememo.arcane_echoes.ArcaneEchoes;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerSkillProvider implements ICapabilitySerializable<CompoundTag> {

    public static final ResourceLocation KEY =
            new ResourceLocation(ArcaneEchoes.MODID, "player_skill");

    private final PlayerSkillCapabilityImpl impl = new PlayerSkillCapabilityImpl();
    private final LazyOptional<PlayerSkillCapability> opt = LazyOptional.of(() -> impl);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return cap == ModCapabilities.PLAYER_SKILL ? opt.cast() : LazyOptional.empty();
    }

    @Override public CompoundTag serializeNBT() { return impl.serializeNBT(); }
    @Override public void deserializeNBT(CompoundTag nbt) { impl.deserializeNBT(nbt); }
}