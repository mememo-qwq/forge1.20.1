package com.mememo.arcane_echoes.capability;

import com.mememo.arcane_echoes.ArcaneEchoes;
import com.mememo.arcane_echoes.combat.attacker.ArmorShredModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArcaneEchoes.MODID)
public class EnemyStatusSyncHandler {

    private EnemyStatusSyncHandler() {}

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide) return;
        if (!(event.getEntity() instanceof LivingEntity living)) return;

        EnemyStatusCapability cap = ModCapabilities.getEnemy(living);
        if (cap == null) return;

        float shred = cap.getArmorShred();
        if (shred > 0f) {
            ArmorShredModifier.applyArmorShred(living, shred);
        }
    }
}