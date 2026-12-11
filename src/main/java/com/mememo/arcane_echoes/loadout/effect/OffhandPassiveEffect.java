package com.mememo.arcane_echoes.loadout.effect;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public interface OffhandPassiveEffect {

    default void onEquip(ServerPlayer player) {}
    default void onUnequip(ServerPlayer player) {}
    default void onPlayerTick(ServerPlayer player) {}

    default float modifyOutgoingHurt(ServerPlayer attacker, LivingEntity target,
                                     DamageSource source, float amount) {
        return amount;
    }

    default float modifyIncomingHurt(ServerPlayer defender, DamageSource source, float amount) {
        return amount;
    }
}
