//注册冷却,能量
package com.mememo.arcane_echoes.capability;

import com.mememo.arcane_echoes.ArcaneEchoes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

@Mod.EventBusSubscriber(modid = ArcaneEchoes.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModCapabilities {

    public static final Capability<PlayerSkillCapability> PLAYER_SKILL =
            CapabilityManager.get(new CapabilityToken<>() {});
    public static final Capability<EnemyStatusCapability> ENEMY_STATUS =
            CapabilityManager.get(new CapabilityToken<>() {});

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.register(PlayerSkillCapability.class);
        event.register(EnemyStatusCapability.class);
    }

    @Nullable
    public static PlayerSkillCapability get(Player player) {
        return player.getCapability(PLAYER_SKILL).orElse(null);
    }

    @Nullable
    public static EnemyStatusCapability getEnemy(LivingEntity entity) {
        return entity.getCapability(ENEMY_STATUS).orElse(null);
    }
}