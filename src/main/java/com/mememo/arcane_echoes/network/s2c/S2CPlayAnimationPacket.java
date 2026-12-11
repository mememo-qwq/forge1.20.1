package com.mememo.arcane_echoes.network.s2c;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class S2CPlayAnimationPacket {

    private final UUID casterId;
    private final ResourceLocation animationId;

    public S2CPlayAnimationPacket(UUID casterId, ResourceLocation animationId) {
        this.casterId = casterId;
        this.animationId = animationId;
    }

    public S2CPlayAnimationPacket(FriendlyByteBuf buf) {
        this.casterId = buf.readUUID();
        this.animationId = buf.readResourceLocation();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(casterId);
        buf.writeResourceLocation(animationId);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // TODO M1
        });
        ctx.get().setPacketHandled(true);
    }
}
