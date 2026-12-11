package com.mememo.arcane_echoes.item.weapon.silvermoon;

import com.mememo.arcane_echoes.combat.ability.ArmorShredProvider;
import com.mememo.arcane_echoes.skill.api.ISkillProvider;
import com.mememo.arcane_echoes.skill.api.Skill;
import com.mememo.arcane_echoes.skill.impl.silvermoon.SilverMoonBerserkerSkill1;
import com.mememo.arcane_echoes.skill.impl.silvermoon.SilverMoonBerserkerSkill2;
import com.mememo.arcane_echoes.skill.impl.silvermoon.SilverMoonBerserkerSkill3;
import com.mememo.arcane_echoes.skill.impl.silvermoon.SilverMoonBerserkerSkill4;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 冰寒之光（Ice Light）—— 银月狂战武器本体。
 * <p>
 * 职责边界（严格遵守）：
 * - 只定义物品属性、稀有度、Tooltip、技能挂载、削甲声明；
 * - 技能的注册/扫描走底层 LoadoutManager，通过 ISkillProvider 识别；
 * - 削甲判定走底层 ArmorShredModifier，通过 ArmorShredProvider 识别；
 * - 冷却、资源消耗、切武器惩罚全部由底层接管，本类不写任何相关逻辑；
 * - 不发送任何网络包，不发粒子。
 */
public class IceLightItem extends SwordItem implements ISkillProvider, ArmorShredProvider {

    /** 注册 ID（供 DeferredRegister 引用）：ice_light */
    public static final String REGISTRY_NAME = "ice_light";

    /** 显示名翻译 key："冰寒之光" */
    public static final String NAME_KEY = "item.arcane_echoes.ice_light";

    /** 四个技能（槽位 0~3 与 Skill#slot() 对齐） */
    private final Skill[] skills = new Skill[]{
            new SilverMoonBerserkerSkill1(),
            new SilverMoonBerserkerSkill2(),
            new SilverMoonBerserkerSkill3(),
            new SilverMoonBerserkerSkill4()
    };

    public IceLightItem() {
        super(IceLightTier.INSTANCE, 3, -2.4F,
                new Item.Properties()
                        .rarity(Rarity.RARE)
                        .fireResistant()
                        .stacksTo(1));
    }

    /* ========================= ISkillProvider ========================= */
    @Override
    public Skill getSkill(int slot) {
        return slot >= 0 && slot < skills.length ? skills[slot] : null;
    }

    /* ========================= 原版覆写 ========================= */
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return IceLightTier.INSTANCE.getEnchantmentValue();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.arcane_echoes.ice_light.desc")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.arcane_echoes.ice_light.skills")
                .withStyle(ChatFormatting.DARK_AQUA));
        super.appendHoverText(stack, level, tooltip, flag);
    }

    /* ========================= 材质 Tier ========================= */
    private enum IceLightTier implements Tier {
        INSTANCE;

        @Override public int getUses() { return 2031; }
        @Override public float getSpeed() { return 9.0F; }
        @Override public float getAttackDamageBonus() { return 4.0F; }
        @Override public int getLevel() { return 4; }
        @Override public int getEnchantmentValue() { return 20; }
        @Override public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.NETHERITE_INGOT);
        }
    }
}