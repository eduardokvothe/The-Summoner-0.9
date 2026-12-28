package com.thesummoner.demon;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.network.ModNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Ataques ordenados pelo conjurador. O alvo é o inimigo atual do demônio. */
public final class DemonCombat {

    private static final Map<UUID, Long> LAST_ORDER = new HashMap<>();

    private DemonCombat() {
    }

    public static List<DemonSpeciesRegistry.DemonAttack> unlockedAttacks(BoundDemon demon) {
        DemonSpeciesRegistry.DemonEntry entry = DemonSpeciesRegistry.getById(demon.getSpecies());
        if (entry == null) {
            return List.of();
        }
        return entry.attacks().stream()
                .filter(attack -> !attack.typeLabel().toLowerCase().contains("passivo"))
                .filter(attack -> demon.getLevel() >= attack.unlockLevel())
                .toList();
    }

    public static boolean trySpendDemonMana(Mob demon, int cost) {
        if (!(demon instanceof com.thesummoner.entity.SummonableDemon summon) || summon.getOwnerUUID() == null) {
            return true;
        }
        ServerPlayer owner = summon.getServerOwner();
        if (owner == null || owner.hasInfiniteMaterials()) {
            return true;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(owner.getUUID());
        if (!profile.consumeMana(cost)) {
            return false;
        }
        SummonerDataManager.saveProfile(owner.getUUID());
        ModNetworking.syncProfile(owner, profile);
        return true;
    }

    public static void order(ServerPlayer player, String bondId, int attackIndex) {
        if (!(player.level() instanceof ServerLevel level) || player.isSpectator()) {
            return;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        BoundDemon demon = profile.findDemonByBondId(bondId);
        if (demon == null || demon.isInfused() || demon.getActiveEntityUuid() == null) {
            player.sendOverlayMessage(Component.translatable("msg.the_summoner.attack.need_demon"));
            return;
        }
        List<DemonSpeciesRegistry.DemonAttack> attacks = unlockedAttacks(demon);
        if (attackIndex < 0 || attackIndex >= attacks.size()) {
            return;
        }
        Entity found = TheSummonerMod.findEntityAcrossLevels(level.getServer(), demon.getActiveEntityUuid());
        if (!(found instanceof Mob mob) || !mob.isAlive() || !(mob.level() instanceof ServerLevel demonLevel)) {
            return;
        }
        long now = level.getServer().getTickCount();
        Long last = LAST_ORDER.get(mob.getUUID());
        if (last != null && now - last < 30) {
            player.sendOverlayMessage(Component.translatable("msg.the_summoner.attack.cooldown", demon.getName()));
            return;
        }
        int cost = 6;
        if (!player.hasInfiniteMaterials() && !profile.consumeMana(cost)) {
            player.sendOverlayMessage(Component.translatable("msg.the_summoner.attack.mana", cost));
            return;
        }
        LAST_ORDER.put(mob.getUUID(), now);
        DemonSpeciesRegistry.DemonAttack attack = attacks.get(attackIndex);
        LivingEntity target = mob.getTarget();
        if (target != null && (!target.isAlive() || target == player)) {
            target = null;
        }
        if (target == null) {
            target = DemonAbilities.acquire(demonLevel, mob, player);
            if (target != null && mob instanceof com.thesummoner.entity.SummonableDemon summon
                    && DemonAbilities.isOffensive(demon.getSpecies(), attack)) {
                summon.commandTarget(target);
            }
        }
        DemonAbilities.cast(demonLevel, mob, target, attack, 1.0F);
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);
        player.sendOverlayMessage(Component.translatable("msg.the_summoner.attack.used", demon.getName(), attack.name()));
    }
}
