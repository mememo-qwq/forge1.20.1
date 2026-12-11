package com.mememo.arcane_echoes.animation;

import com.mememo.arcane_echoes.network.NetworkHandler;
import com.mememo.arcane_echoes.network.s2c.S2CPlayAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

public final class PlayerAnimationDispatcher {

    private static final double RADIUS = 64.0D;

    private PlayerAnimationDispatcher() {}

    public static void play(ServerPlayer player, ResourceLocation animationId) {
        if (animationId == null) return;
        NetworkHandler.CHANNEL.send(
                PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                        player.getX(), player.getY(), player.getZ(),
                        RADIUS, player.level().dimension())),
                new S2CPlayAnimationPacket(player.getUUID(), animationId)
        );
    }
}
