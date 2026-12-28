package com.thesummoner.demon;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.entity.SummonableDemon;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Marca o alvo do demônio selecionado no HUD. */
public final class DemonCommand {

    private static final Set<UUID> TARGETING = ConcurrentHashMap.newKeySet();
    private static final java.util.Map<UUID, String> SELECTED = new ConcurrentHashMap<>();

    public static void select(ServerPlayer player, String bondId) {
        if (bondId == null || bondId.isEmpty()) {
            SELECTED.remove(player.getUUID());
        } else {
            SELECTED.put(player.getUUID(), bondId);
        }
    }

    @org.jetbrains.annotations.Nullable
    public static BoundDemon selected(ServerPlayer player, SummonerProfile profile) {
        String bondId = SELECTED.get(player.getUUID());
        BoundDemon demon = bondId == null ? null : profile.findDemonByBondId(bondId);
        if (demon != null && !demon.isInfused() && demon.getActiveEntityUuid() != null) {
            return demon;
        }
        for (BoundDemon other : profile.getBoundDemons()) {
            if (!other.isInfused() && other.getActiveEntityUuid() != null) {
                return other;
            }
        }
        return null;
    }

    private DemonCommand() {
    }

    public static void setTargeting(ServerPlayer player, boolean targeting) {
        if (targeting) {
            TARGETING.add(player.getUUID());
        } else {
            TARGETING.remove(player.getUUID());
        }
    }

    public static boolean isTargeting(ServerPlayer player) {
        return TARGETING.contains(player.getUUID());
    }

    public static void clear(ServerPlayer player) {
        TARGETING.remove(player.getUUID());
    }

    public static void forget(ServerPlayer player) {
        TARGETING.remove(player.getUUID());
        SELECTED.remove(player.getUUID());
    }

    public static boolean assign(ServerPlayer player, String bondId, int entityId) {
        if (!(player.level() instanceof ServerLevel level) || player.isSpectator()) {
            return false;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        BoundDemon demon = profile.findDemonByBondId(bondId);
        if (demon == null || demon.isInfused() || demon.getActiveEntityUuid() == null) {
            player.sendOverlayMessage(Component.translatable("msg.the_summoner.target.need_demon"));
            return false;
        }
        Entity foundDemon = TheSummonerMod.findEntityAcrossLevels(level.getServer(), demon.getActiveEntityUuid());
        Entity foundTarget = level.getEntity(entityId);
        if (!(foundDemon instanceof Mob mob) || !(foundDemon instanceof SummonableDemon summon) || !mob.isAlive()) {
            return false;
        }
        if (!(foundTarget instanceof LivingEntity target) || !target.isAlive() || target == player || target == mob) {
            player.sendOverlayMessage(Component.translatable("msg.the_summoner.target.invalid"));
            return false;
        }
        if (target instanceof SummonableDemon ally && player.getUUID().equals(ally.getOwnerUUID())) {
            player.sendOverlayMessage(Component.translatable("msg.the_summoner.target.ally"));
            return false;
        }
        if (target instanceof com.thesummoner.entity.ScholarEntity
                || target instanceof net.minecraft.world.entity.npc.villager.Villager) {
            player.sendOverlayMessage(Component.translatable("msg.the_summoner.target.not_enemy"));
            return false;
        }
        if (player.distanceToSqr(target) > 56.0D * 56.0D) {
            player.sendOverlayMessage(Component.translatable("msg.the_summoner.target.far"));
            return false;
        }
        summon.commandTarget(target);
        mob.getNavigation().moveTo(target, 1.35D);
        TARGETING.remove(player.getUUID());
        player.sendOverlayMessage(Component.translatable("msg.the_summoner.target.marked", demon.getName(), target.getName()));
        return true;
    }
}
