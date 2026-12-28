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

/** Quando o conjurador cai, o demônio fica selvagem por alguns segundos. */
public final class DemonFrenzy {

    public static final int FRENZY_TICKS = 240;
    public static final int RESUMMON_COOLDOWN = 20 * 90;

    private DemonFrenzy() {
    }

    public static void onSummonerDeath(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        boolean any = false;
        for (BoundDemon demon : profile.getBoundDemons()) {
            if (demon.isInfused() || demon.getActiveEntityUuid() == null) {
                continue;
            }
            Entity found = TheSummonerMod.findEntityAcrossLevels(level.getServer(), demon.getActiveEntityUuid());
            if (found instanceof LivingEntity living && living instanceof SummonableDemon summon && living.isAlive()) {
                summon.beginFrenzy(FRENZY_TICKS);
                any = true;
            } else {
                demon.setInfused(true);
                demon.setActiveEntityUuid(null);
            }
        }
        if (any) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.frenzy.start"));
        }
        SummonerDataManager.saveProfile(player.getUUID());
    }

    public static void finish(LivingEntity entity) {
        if (!(entity instanceof SummonableDemon)) {
            return;
        }
        java.util.UUID ownerId = SummonerDataManager.findOwnerOfBoundEntity(entity.getUUID());
        if (ownerId == null && entity instanceof SummonableDemon summon) {
            ownerId = summon.getFormerOwnerUUID();
        }
        if (ownerId == null) {
            return;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(ownerId);
        BoundDemon bound = profile.findDemonByEntityUuid(entity.getUUID());
        if (bound == null) {
            return;
        }
        bound.setInfused(true);
        bound.setActiveEntityUuid(null);
        bound.setHealth(1.0F);
        bound.setResummonCooldown(RESUMMON_COOLDOWN);
        SummonerDataManager.saveProfile(ownerId);
        ServerPlayer owner = entity.level().getServer() != null
                ? entity.level().getServer().getPlayerList().getPlayer(ownerId)
                : null;
        if (owner != null) {
            owner.sendSystemMessage(Component.translatable("msg.the_summoner.frenzy.returned", bound.getName()));
            com.thesummoner.network.ModNetworking.syncProfile(owner, profile);
        }
    }

    public static void dissipate(ServerPlayer owner, BoundDemon bound) {
        bound.setInfused(true);
        bound.setActiveEntityUuid(null);
        bound.setHealth(1.0F);
        bound.setResummonCooldown(RESUMMON_COOLDOWN);
        owner.sendSystemMessage(Component.translatable("msg.the_summoner.frenzy.dissipated", bound.getName()));
    }
}
