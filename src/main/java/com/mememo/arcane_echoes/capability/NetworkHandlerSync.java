package com.mememo.arcane_echoes.capability;

import com.mememo.arcane_echoes.network.NetworkHandler;
import com.mememo.arcane_echoes.network.s2c.S2CSyncCapabilityPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;

public final class NetworkHandlerSync {

    private NetworkHandlerSync() {}

    public static void syncTo(ServerPlayer player) {
        PlayerSkillCapability cap = ModCapabilities.get(player);
        if (cap == null) return;

        long now = player.serverLevel().getGameTime();
        Map<ResourceLocation, Integer> remaining = new HashMap<>();
        cap.getAllCooldowns().forEach((id, end) ->
                remaining.put(id, Math.max(0, (int) (end - now))));

        NetworkHandler.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new S2CSyncCapabilityPacket(remaining, cap.getEnergy(),
                        cap.getChargeTicks(), cap.getTurboGear(), cap.getOverloadTicks()));
    }
}