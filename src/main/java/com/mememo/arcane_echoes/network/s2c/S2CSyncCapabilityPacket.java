package com.mememo.arcane_echoes.network.s2c;

import com.mememo.arcane_echoes.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class S2CSyncCapabilityPacket {

    private final Map<ResourceLocation, Integer> cooldownRemaining;
    private final int energy;
    private final int chargeTicks;
    private final int turboGear;
    private final int overloadTicks;

    public S2CSyncCapabilityPacket(Map<ResourceLocation, Integer> cooldownRemaining,
                                   int energy, int chargeTicks, int turboGear, int overloadTicks) {
        this.cooldownRemaining = cooldownRemaining;
        this.energy = energy;
        this.chargeTicks = chargeTicks;
        this.turboGear = turboGear;
        this.overloadTicks = overloadTicks;
    }

    public S2CSyncCapabilityPacket(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        Map<ResourceLocation, Integer> map = new HashMap<>(size);
        for (int i = 0; i < size; i++) {
            map.put(buf.readResourceLocation(), buf.readVarInt());
        }
        this.cooldownRemaining = map;
        this.energy = buf.readVarInt();
        this.chargeTicks = buf.readVarInt();
        this.turboGear = buf.readVarInt();
        this.overloadTicks = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(cooldownRemaining.size());
        cooldownRemaining.forEach((id, rem) -> {
            buf.writeResourceLocation(id);
            buf.writeVarInt(rem);
        });
        buf.writeVarInt(energy);
        buf.writeVarInt(chargeTicks);
        buf.writeVarInt(turboGear);
        buf.writeVarInt(overloadTicks);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClientPacketHandlers.handleCapabilitySync(
                cooldownRemaining, energy, chargeTicks, turboGear, overloadTicks));
        ctx.get().setPacketHandled(true);
    }
}