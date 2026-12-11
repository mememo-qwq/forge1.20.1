package com.mememo.arcane_echoes.network.s2c;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class S2CSpawnBladeSlashPacket {

    private final UUID casterId;
    private final ResourceLocation skillId;
    private final double x, y, z;
    private final float dx, dy, dz;
    private final float radius;
    private final float rollDeg;

    public S2CSpawnBladeSlashPacket(UUID casterId, ResourceLocation skillId,
                                    double x, double y, double z,
                                    float dx, float dy, float dz,
                                    float radius, float rollDeg) {
        this.casterId = casterId;
        this.skillId = skillId;
        this.x = x; this.y = y; this.z = z;
        this.dx = dx; this.dy = dy; this.dz = dz;
        this.radius = radius;
        this.rollDeg = rollDeg;
    }

    public S2CSpawnBladeSlashPacket(FriendlyByteBuf buf) {
        this.casterId = buf.readUUID();
        this.skillId = buf.readResourceLocation();
        this.x = buf.readDouble(); this.y = buf.readDouble(); this.z = buf.readDouble();
        this.dx = buf.readFloat(); this.dy = buf.readFloat(); this.dz = buf.readFloat();
        this.radius = buf.readFloat();
        this.rollDeg = buf.readFloat();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(casterId);
        buf.writeResourceLocation(skillId);
        buf.writeDouble(x); buf.writeDouble(y); buf.writeDouble(z);
        buf.writeFloat(dx); buf.writeFloat(dy); buf.writeFloat(dz);
        buf.writeFloat(radius);
        buf.writeFloat(rollDeg);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // TODO M1.3: ClientPacketHandlers.handleBladeSlash(...)
        });
        ctx.get().setPacketHandled(true);
    }
}
