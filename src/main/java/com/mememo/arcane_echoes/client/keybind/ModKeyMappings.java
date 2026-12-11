package com.mememo.arcane_echoes.client.keybind;

import com.mememo.arcane_echoes.ArcaneEchoes;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ArcaneEchoes.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ModKeyMappings {

    public static final KeyMapping[] SKILL_KEYS = new KeyMapping[4];
    public static final String CATEGORY = "key.categories.arcane_echoes";

    private ModKeyMappings() {}

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        SKILL_KEYS[0] = new KeyMapping("key.arcane_echoes.skill1", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Q, CATEGORY);
        SKILL_KEYS[1] = new KeyMapping("key.arcane_echoes.skill2", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);
        SKILL_KEYS[2] = new KeyMapping("key.arcane_echoes.skill3", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F, CATEGORY);
        SKILL_KEYS[3] = new KeyMapping("key.arcane_echoes.skill4", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, CATEGORY);
        for (KeyMapping k : SKILL_KEYS) event.register(k);
    }
}
