package com.mememo.arcane_echoes.combat;

import com.mememo.arcane_echoes.ArcaneEchoes;
import com.mememo.arcane_echoes.combat.attacker.ArmorShredModifier;
import com.mememo.arcane_echoes.loadout.Loadout;
import com.mememo.arcane_echoes.loadout.LoadoutManager;
import com.mememo.arcane_echoes.loadout.effect.ArmorPassiveEffect;
import com.mememo.arcane_echoes.loadout.effect.OffhandPassiveEffect;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = ArcaneEchoes.MODID)
public class DamagePipeline {

    private static final List<DamageModifier> ATTACKER_MODIFIERS = List.of(
            new ArmorShredModifier()
    );

    private DamagePipeline() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide) return;

        float amount = event.getAmount();

        if (event.getSource().getEntity() instanceof ServerPlayer attacker) {
            for (DamageModifier m : ATTACKER_MODIFIERS) {
                amount = m.modifyOutgoing(attacker, event.getEntity(), event.getSource(), amount);
            }
            Loadout attackerLoadout = LoadoutManager.getIfPresent(attacker.getUUID());
            if (attackerLoadout != null) {
                for (ArmorPassiveEffect e : attackerLoadout.armorPassives()) {
                    amount = e.modifyOutgoingHurt(attacker, event.getEntity(), event.getSource(), amount);
                }
                for (OffhandPassiveEffect e : attackerLoadout.offhandPassives()) {
                    amount = e.modifyOutgoingHurt(attacker, event.getEntity(), event.getSource(), amount);
                }
            }
        }

        if (event.getEntity() instanceof ServerPlayer defender) {
            Loadout defenderLoadout = LoadoutManager.getIfPresent(defender.getUUID());
            if (defenderLoadout != null) {
                for (ArmorPassiveEffect e : defenderLoadout.armorPassives()) {
                    amount = e.modifyIncomingHurt(defender, event.getSource(), amount);
                }
                for (OffhandPassiveEffect e : defenderLoadout.offhandPassives()) {
                    amount = e.modifyIncomingHurt(defender, event.getSource(), amount);
                }
            }
        }

        event.setAmount(amount);
    }
}
