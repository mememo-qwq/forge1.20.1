package com.mememo.arcane_echoes.combat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public interface DamageModifier {
    float modifyOutgoing(ServerPlayer attacker, LivingEntity target, DamageSource source, float amount);
}
