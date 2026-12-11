package com.mememo.arcane_echoes.client.keybind;

import com.mememo.arcane_echoes.ArcaneEchoes;
import com.mememo.arcane_echoes.network.NetworkHandler;
import com.mememo.arcane_echoes.network.c2s.C2SUseSkillPacket;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArcaneEchoes.MODID, value = Dist.CLIENT)
public final class KeyInputHandler {

    private KeyInputHandler() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (Minecraft.getInstance().player == null) return;
        if (Minecraft.getInstance().screen != null) return;

        for (int i = 0; i < 4; i++) {
            while (ModKeyMappings.SKILL_KEYS[i].consumeClick()) {
                NetworkHandler.CHANNEL.sendToServer(new C2SUseSkillPacket(i));
            }
        }
    }
}
