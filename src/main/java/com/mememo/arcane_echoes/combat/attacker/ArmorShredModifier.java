package com.mememo.arcane_echoes.combat.attacker;

import com.mememo.arcane_echoes.capability.EnemyStatusCapability;
import com.mememo.arcane_echoes.capability.ModCapabilities;
import com.mememo.arcane_echoes.combat.DamageModifier;
import com.mememo.arcane_echoes.combat.ability.ArmorShredProvider;
import com.mememo.arcane_echoes.skill.config.SilverMoonBerserkerSkillConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

import java.util.Random;
import java.util.UUID;

public class ArmorShredModifier implements DamageModifier {

    private static final Random RNG = new Random();

    public static final UUID SHRED_MODIFIER_UUID =
            UUID.fromString("8f3a7c1e-2b4d-4e6f-9a8b-7c5d3e1f2a4b");

    @Override
    public float modifyOutgoing(ServerPlayer attacker, LivingEntity target, DamageSource source, float amount) {
        if (!hasShredCapability(attacker)) return amount;

        EnemyStatusCapability cap = ModCapabilities.getEnemy(target);
        if (cap == null) return amount;

        float current = cap.getArmorShred();
        if (current >= SilverMoonBerserkerSkillConfig.ARMOR_SHRED_CAP) return amount;

        if (RNG.nextFloat() < SilverMoonBerserkerSkillConfig.ARMOR_SHRED_CHANCE) {
            float next = Math.min(
                    current + SilverMoonBerserkerSkillConfig.ARMOR_SHRED_PER_TRIGGER,
                    SilverMoonBerserkerSkillConfig.ARMOR_SHRED_CAP);
            cap.setArmorShred(next);
            applyArmorShred(target, next);
        }

        return amount;
    }

    public static void applyArmorShred(LivingEntity target, float shred) {
        AttributeInstance armor = target.getAttribute(Attributes.ARMOR);
        if (armor == null) return;

        armor.removeModifier(SHRED_MODIFIER_UUID);
        if (shred <= 0f) return;

        armor.addTransientModifier(new AttributeModifier(
                SHRED_MODIFIER_UUID,
                "arcane_echoes_armor_shred",
                -shred,
                AttributeModifier.Operation.ADDITION
        ));
    }

    private static boolean hasShredCapability(ServerPlayer attacker) {
        if (attacker.getMainHandItem().getItem() instanceof ArmorShredProvider) return true;
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack armor = attacker.getItemBySlot(slot);
            if (armor.getItem() instanceof ArmorShredProvider) return true;
        }
        return false;
    }
}