package com.mememo.arcane_echoes.capability;

import com.mememo.arcane_echoes.ArcaneEchoes;
import com.mememo.arcane_echoes.loadout.LoadoutManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArcaneEchoes.MODID)
public class CapabilityEvents {

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(PlayerSkillProvider.KEY, new PlayerSkillProvider());
        } else if (event.getObject() instanceof LivingEntity) {
            event.addCapability(EnemyStatusProvider.KEY, new EnemyStatusProvider());
        }
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        PlayerSkillCapability oldCap = event.getOriginal().getCapability(ModCapabilities.PLAYER_SKILL).orElse(null);
        PlayerSkillCapability newCap = event.getEntity().getCapability(ModCapabilities.PLAYER_SKILL).orElse(null);
        if (oldCap != null && newCap != null) {
            newCap.copyFrom(oldCap);
        }
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            ArcaneEchoes.LOGGER.info("[Login] joined {}", sp.getName().getString());
            sp.server.execute(() -> {
                ArcaneEchoes.LOGGER.info("[Login] delayed refresh for {}", sp.getName().getString());
                if (sp.isAlive() && !sp.hasDisconnected()) {
                    LoadoutManager.refresh(sp);
                }
            });
        }
    }
}