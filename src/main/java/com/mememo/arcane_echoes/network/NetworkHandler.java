package com.mememo.arcane_echoes.network;

import com.mememo.arcane_echoes.ArcaneEchoes;
import com.mememo.arcane_echoes.network.c2s.C2SChargeReleasePacket;
import com.mememo.arcane_echoes.network.c2s.C2SChargeStartPacket;
import com.mememo.arcane_echoes.network.c2s.C2SUseSkillPacket;
import com.mememo.arcane_echoes.network.s2c.S2CEpicFlashPacket;
import com.mememo.arcane_echoes.network.s2c.S2CPlayAnimationPacket;
import com.mememo.arcane_echoes.network.s2c.S2CSpawnBladeSlashPacket;
import com.mememo.arcane_echoes.network.s2c.S2CSyncCapabilityPacket;
import com.mememo.arcane_echoes.network.s2c.S2CSyncLoadoutPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NetworkHandler {

    private static final String VERSION = "1";
    private static int id = 0;

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(ArcaneEchoes.MODID, "main"))
            .networkProtocolVersion(() -> VERSION)
            .clientAcceptedVersions(VERSION::equals)
            .serverAcceptedVersions(VERSION::equals)
            .simpleChannel();

    private NetworkHandler() {}

    public static void register() {
        CHANNEL.messageBuilder(C2SUseSkillPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2SUseSkillPacket::encode).decoder(C2SUseSkillPacket::new)
                .consumerMainThread(C2SUseSkillPacket::handle).add();
        CHANNEL.messageBuilder(C2SChargeStartPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2SChargeStartPacket::encode).decoder(C2SChargeStartPacket::new)
                .consumerMainThread(C2SChargeStartPacket::handle).add();
        CHANNEL.messageBuilder(C2SChargeReleasePacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2SChargeReleasePacket::encode).decoder(C2SChargeReleasePacket::new)
                .consumerMainThread(C2SChargeReleasePacket::handle).add();
        CHANNEL.messageBuilder(S2CSyncCapabilityPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2CSyncCapabilityPacket::encode).decoder(S2CSyncCapabilityPacket::new)
                .consumerMainThread(S2CSyncCapabilityPacket::handle).add();
        CHANNEL.messageBuilder(S2CSyncLoadoutPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2CSyncLoadoutPacket::encode).decoder(S2CSyncLoadoutPacket::new)
                .consumerMainThread(S2CSyncLoadoutPacket::handle).add();
        CHANNEL.messageBuilder(S2CSpawnBladeSlashPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2CSpawnBladeSlashPacket::encode).decoder(S2CSpawnBladeSlashPacket::new)
                .consumerMainThread(S2CSpawnBladeSlashPacket::handle).add();
        CHANNEL.messageBuilder(S2CEpicFlashPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2CEpicFlashPacket::encode).decoder(S2CEpicFlashPacket::new)
                .consumerMainThread(S2CEpicFlashPacket::handle).add();
        CHANNEL.messageBuilder(S2CPlayAnimationPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2CPlayAnimationPacket::encode).decoder(S2CPlayAnimationPacket::new)
                .consumerMainThread(S2CPlayAnimationPacket::handle).add();
    }
}
