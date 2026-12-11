//注册物品
package com.mememo.arcane_echoes.registry;

import com.mememo.arcane_echoes.ArcaneEchoes;
import com.mememo.arcane_echoes.item.weapon.silvermoon.IceLightItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ArcaneEchoes.MODID);

    public static final RegistryObject<IceLightItem> ICE_LIGHT =
            ITEMS.register(IceLightItem.REGISTRY_NAME, IceLightItem::new);

    private ModItems() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}

