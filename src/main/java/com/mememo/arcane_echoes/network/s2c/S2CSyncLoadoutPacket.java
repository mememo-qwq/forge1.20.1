package com.mememo.arcane_echoes.network.s2c;

import com.mememo.arcane_echoes.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CSyncLoadoutPacket {

    private final ResourceLocation[] skillIds;
    private final boolean[] disabled;
    private final int setTypeOrdinal;
    private final int detectedSetTypeOrdinal;
    private final int setPieceCount;
    private final boolean weaponOverridesSet;

    public S2CSyncLoadoutPacket(ResourceLocation[] skillIds, boolean[] disabled,
                                int setTypeOrdinal, int detectedSetTypeOrdinal,
                                int setPieceCount, boolean weaponOverridesSet) {
        this.skillIds = skillIds;
        this.disabled = disabled;
        this.setTypeOrdinal = setTypeOrdinal;
        this.detectedSetTypeOrdinal = detectedSetTypeOrdinal;
        this.setPieceCount = setPieceCount;
        this.weaponOverridesSet = weaponOverridesSet;
    }

    public S2CSyncLoadoutPacket(FriendlyByteBuf buf) {
        this.skillIds = new ResourceLocation[4];
        this.disabled = new boolean[4];
        for (int i = 0; i < 4; i++) {
            this.skillIds[i] = buf.readBoolean() ? buf.readResourceLocation() : null;
        }
        for (int i = 0; i < 4; i++) this.disabled[i] = buf.readBoolean();
        this.setTypeOrdinal = buf.readVarInt();
        this.detectedSetTypeOrdinal = buf.readVarInt();
        this.setPieceCount = buf.readVarInt();
        this.weaponOverridesSet = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        for (int i = 0; i < 4; i++) {
            ResourceLocation id = skillIds[i];
            buf.writeBoolean(id != null);
            if (id != null) buf.writeResourceLocation(id);
        }
        for (int i = 0; i < 4; i++) buf.writeBoolean(disabled[i]);
        buf.writeVarInt(setTypeOrdinal);
        buf.writeVarInt(detectedSetTypeOrdinal);
        buf.writeVarInt(setPieceCount);
        buf.writeBoolean(weaponOverridesSet);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClientPacketHandlers.handleLoadoutSync(
                skillIds, disabled, setTypeOrdinal, detectedSetTypeOrdinal,
                setPieceCount, weaponOverridesSet));
        ctx.get().setPacketHandled(true);
    }
}