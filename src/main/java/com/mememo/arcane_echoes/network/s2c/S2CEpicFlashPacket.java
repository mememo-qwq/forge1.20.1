package com.mememo.arcane_echoes.network.s2c;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CEpicFlashPacket {

    private final double x, y, z;

    public S2CEpicFlashPacket(double x, double y, double z) {
        this.x = x; this.y = y; this.z = z;
    }

    public S2CEpicFlashPacket(FriendlyByteBuf buf) {
        this.x = buf.readDouble(); this.y = buf.readDouble(); this.z = buf.readDouble();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeDouble(x); buf.writeDouble(y); buf.writeDouble(z);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // TODO M6
        });
        ctx.get().setPacketHandled(true);
    }
}
