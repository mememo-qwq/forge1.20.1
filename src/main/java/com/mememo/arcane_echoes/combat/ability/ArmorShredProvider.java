package com.mememo.arcane_echoes.combat.ability;

/**
 * 标志接口：实现此接口的物品使装备者的攻击附带削甲能力。
 * - 武器实现 = 这把武器自带削甲
 * - 护甲实现 = 穿戴时给手中任意武器削甲
 * - 主手和护甲同时实现不叠加，只触发一次
 */
public interface ArmorShredProvider {
}
