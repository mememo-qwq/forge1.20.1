package com.mememo.arcane_echoes.loadout.effect;

import com.mememo.arcane_echoes.ArcaneEchoes;
import com.mememo.arcane_echoes.loadout.Loadout;
import com.mememo.arcane_echoes.loadout.LoadoutManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArcaneEchoes.MODID)
public class ArmorPassiveHandler {

    private ArmorPassiveHandler() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer sp)) return;
        Loadout loadout = LoadoutManager.getIfPresent(sp.getUUID());
        if (loadout == null) return;
        for (ArmorPassiveEffect e : loadout.armorPassives()) {
            e.onPlayerTick(sp);
        }
    }
}