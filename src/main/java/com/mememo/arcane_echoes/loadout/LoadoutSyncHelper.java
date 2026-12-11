package com.mememo.arcane_echoes.loadout;

import com.mememo.arcane_echoes.network.NetworkHandler;
import com.mememo.arcane_echoes.network.s2c.S2CSyncLoadoutPacket;
import com.mememo.arcane_echoes.skill.api.Skill;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

final class LoadoutSyncHelper {

    private LoadoutSyncHelper() {}

    static void syncTo(ServerPlayer player, Loadout loadout) {
        ResourceLocation[] ids = new ResourceLocation[4];
        boolean[] disabled = new boolean[4];
        for (int i = 0; i < 4; i++) {
            Skill s = loadout.skill(i);
            ids[i] = s != null ? s.id() : null;
            disabled[i] = loadout.isSlotDisabled(i);
        }
        NetworkHandler.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new S2CSyncLoadoutPacket(ids, disabled,
                        loadout.setType().ordinal(),
                        loadout.detectedSetType().ordinal(),
                        loadout.setPieceCount(),
                        loadout.weaponOverridesSet()));
    }
}
