package com.mememo.arcane_echoes;

import com.mememo.arcane_echoes.network.NetworkHandler;
import com.mememo.arcane_echoes.registry.ModCreativeTabs;
import com.mememo.arcane_echoes.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(ArcaneEchoes.MODID)
public class ArcaneEchoes {

    public static final String MODID = "arcane_echoes";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ArcaneEchoes() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(modBus);
        ModCreativeTabs.register(modBus);
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(NetworkHandler::register);
    }
}