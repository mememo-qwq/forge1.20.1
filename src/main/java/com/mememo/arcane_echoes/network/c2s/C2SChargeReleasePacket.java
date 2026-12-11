package com.mememo.arcane_echoes.network.c2s;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SChargeReleasePacket {

    private final ResourceLocation skillId;

    public C2SChargeReleasePacket(ResourceLocation skillId) { this.skillId = skillId; }
    public C2SChargeReleasePacket(FriendlyByteBuf buf) { this.skillId = buf.readResourceLocation(); }
    public void encode(FriendlyByteBuf buf) { buf.writeResourceLocation(skillId); }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // TODO M3
        });
        ctx.get().setPacketHandled(true);
    }
}
