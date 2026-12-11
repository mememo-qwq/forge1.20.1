package com.mememo.arcane_echoes.loadout;

import com.mememo.arcane_echoes.ArcaneEchoes;
import com.mememo.arcane_echoes.skill.api.ISkillProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArcaneEchoes.MODID)
public class WeaponSwitchPenalty {

    private static final float DAMAGE = 16.0F;
    private static final int BLIND_TICKS = 20 * 20;
    private static final int SLOW_TICKS = 20 * 20;

    @SubscribeEvent
    public static void onMainHandChange(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        if (event.getSlot() != EquipmentSlot.MAINHAND) return;

        ItemStack from = event.getFrom();
        ItemStack to = event.getTo();

        if (!(from.getItem() instanceof ISkillProvider oldProvider)) return;
        if (!(to.getItem() instanceof ISkillProvider newProvider)) return;
        if (!oldProvider.hasAnyActiveSkill()) return;
        if (!newProvider.hasAnyActiveSkill()) return;
        if (!oldProvider.isAnySkillOnCooldown(sp)) return;

        float newHealth = sp.getHealth() - DAMAGE;
        sp.setHealth(Math.max(0f, newHealth));
        sp.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLIND_TICKS, 0));
        sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOW_TICKS, 1));
    }
}