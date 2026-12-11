package com.mememo.arcane_echoes.client;

import com.mememo.arcane_echoes.capability.ModCapabilities;
import com.mememo.arcane_echoes.capability.PlayerSkillCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public final class ClientPacketHandlers {

    private ClientPacketHandlers() {}

    public static void handleCapabilitySync(Map<ResourceLocation, Integer> cooldownRemaining,
                                            int energy, int chargeTicks,
                                            int turboGear, int overloadTicks) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        PlayerSkillCapability cap = player.getCapability(ModCapabilities.PLAYER_SKILL).orElse(null);
        if (cap == null) return;
        cap.getAllCooldowns().clear();
        cooldownRemaining.forEach((id, rem) ->
                cap.setCooldownEnd(id, player.tickCount + rem));
        cap.setEnergy(energy);
        cap.setChargeTicks(chargeTicks);
        cap.setTurboGear(turboGear);
        cap.setOverloadTicks(overloadTicks);
    }

    public static void handleLoadoutSync(ResourceLocation[] skillIds, boolean[] disabled,
                                         int setTypeOrdinal, int detectedSetTypeOrdinal,
                                         int setPieceCount, boolean weaponOverridesSet) {
        // TODO M1: 客户端 Loadout 镜像
    }
}
