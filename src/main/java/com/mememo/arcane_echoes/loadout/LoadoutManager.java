package com.mememo.arcane_echoes.loadout;

import com.mememo.arcane_echoes.ArcaneEchoes;
import com.mememo.arcane_echoes.capability.NetworkHandlerSync;
import com.mememo.arcane_echoes.loadout.effect.ArmorPassiveEffect;
import com.mememo.arcane_echoes.loadout.effect.ArmorPassiveProvider;
import com.mememo.arcane_echoes.loadout.effect.OffhandPassiveEffect;
import com.mememo.arcane_echoes.loadout.effect.OffhandPassiveProvider;
import com.mememo.arcane_echoes.loadout.set.ArmorSetEffect;
import com.mememo.arcane_echoes.loadout.set.ArmorSetType;
import com.mememo.arcane_echoes.skill.api.IOffhandSkillProvider;
import com.mememo.arcane_echoes.skill.api.ISkillProvider;
import com.mememo.arcane_echoes.skill.api.Skill;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class LoadoutManager {

    private static final Map<UUID, Loadout> CACHE = new ConcurrentHashMap<>();

    private LoadoutManager() {}

    public static Loadout get(ServerPlayer player) {
        Loadout cached = CACHE.get(player.getUUID());
        boolean stale = cached != null && isStale(player, cached);
        ArcaneEchoes.LOGGER.info("[Loadout] get player={} cachedPresent={} stale={}",
                player.getName().getString(), cached != null, stale);
        if (cached != null && !stale) return cached;

        Loadout built = build(player);
        ArcaneEchoes.LOGGER.info("[Loadout] built skills=[{},{},{},{}] weaponOverride={}",
                built.skill(0), built.skill(1), built.skill(2), built.skill(3),
                built.weaponOverridesSet());
        CACHE.put(player.getUUID(), built);
        return built;
    }

    @Nullable
    public static Loadout getIfPresent(UUID uuid) {
        Loadout cached = CACHE.get(uuid);
        ArcaneEchoes.LOGGER.info("[Loadout] getIfPresent present={}", cached != null);
        return cached;
    }

    public static void refresh(ServerPlayer player) {
        ItemStack main = player.getMainHandItem();
        ArcaneEchoes.LOGGER.info("[Loadout] refresh player={} mainItem={}",
                player.getName().getString(), main.getItem().getClass().getSimpleName());

        Loadout old = CACHE.get(player.getUUID());
        Loadout next = build(player);
        ArcaneEchoes.LOGGER.info("[Loadout] refresh built skills=[{},{},{},{}] weaponOverride={}",
                next.skill(0), next.skill(1), next.skill(2), next.skill(3),
                next.weaponOverridesSet());

        CACHE.put(player.getUUID(), next);

        if (old != null) {
            for (ArmorPassiveEffect e : old.armorPassives()) {
                if (!identityContains(next.armorPassives(), e)) e.onUnequip(player);
            }
            for (OffhandPassiveEffect e : old.offhandPassives()) {
                if (!identityContains(next.offhandPassives(), e)) e.onUnequip(player);
            }
            for (ArmorPassiveEffect e : next.armorPassives()) {
                if (!identityContains(old.armorPassives(), e)) e.onEquip(player);
            }
            for (OffhandPassiveEffect e : next.offhandPassives()) {
                if (!identityContains(old.offhandPassives(), e)) e.onEquip(player);
            }
        } else {
            for (ArmorPassiveEffect e : next.armorPassives()) e.onEquip(player);
            for (OffhandPassiveEffect e : next.offhandPassives()) e.onEquip(player);
        }

        NetworkHandlerSync.syncTo(player);
        LoadoutSyncHelper.syncTo(player, next);
    }

    public static void remove(UUID uuid) {
        CACHE.remove(uuid);
    }

    private static <T> boolean identityContains(List<T> list, T target) {
        for (T t : list) if (t == target) return true;
        return false;
    }

    /** 缓存过期：主手有技能但缓存技能全空 */
    private static boolean isStale(ServerPlayer player, Loadout cached) {
        ItemStack main = player.getMainHandItem();
        if (!(main.getItem() instanceof ISkillProvider provider)) return false;
        if (!provider.hasAnyActiveSkill()) return false;
        for (int i = 0; i < 4; i++) {
            if (cached.skill(i) != null) return false;
        }
        return true;
    }

    private static Loadout build(ServerPlayer player) {
        Skill[] skills = new Skill[4];
        boolean[] disabled = new boolean[4];
        boolean weaponOverride = false;
        List<ArmorPassiveEffect> armorPassives = new ArrayList<>();
        List<OffhandPassiveEffect> offhandPassives = new ArrayList<>();

        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof ISkillProvider provider) {
            for (int i = 0; i < 4; i++) {
                skills[i] = provider.getSkill(i);
                if (skills[i] != null) weaponOverride = true;
            }
        }

        ItemStack offhand = player.getOffhandItem();
        if (offhand.getItem() instanceof IOffhandSkillProvider offhandProvider) {
            for (int i = 0; i < 4; i++) {
                skills[i] = offhandProvider.modifySkill(i, skills[i]);
            }
        }

        if (offhand.getItem() instanceof OffhandPassiveProvider passiveProvider) {
            OffhandPassiveEffect effect = passiveProvider.getEffect();
            if (effect != null) offhandPassives.add(effect);
        }

        ArmorSetType detectedSet = detectSet(player);
        int pieceCount = countPieces(player, detectedSet);
        boolean fourPiece = detectedSet.hasActiveSkill() && hasFourPieces(player, detectedSet);

        if (!weaponOverride && fourPiece) {
            var setSkill = detectedSet.createSkill();
            if (setSkill != null) {
                for (int i = 0; i < 4; i++) skills[i] = setSkill.getSkill(i);
            }
        }

        for (ItemStack armor : player.getArmorSlots()) {
            if (armor.getItem() instanceof ArmorPassiveProvider passiveProvider) {
                ArmorPassiveEffect effect = passiveProvider.getEffect();
                if (effect != null) armorPassives.add(effect);
            }
        }

        if (detectedSet == ArmorSetType.DRAGON_ROAR) {
            ArmorSetEffect effect = detectedSet.createEffect();
            if (effect != null) armorPassives.add(effect);
        }

        ArmorSetType effectiveSet = weaponOverride ? ArmorSetType.NONE : detectedSet;

        return new Loadout(skills, disabled, effectiveSet, detectedSet, pieceCount,
                fourPiece, weaponOverride, armorPassives, offhandPassives);
    }

    private static ArmorSetType detectSet(ServerPlayer player) {
        return ArmorSetType.NONE;
    }

    private static int countPieces(ServerPlayer player, ArmorSetType type) {
        return 0;
    }

    private static boolean hasFourPieces(ServerPlayer player, ArmorSetType type) {
        return false;
    }
}