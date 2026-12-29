package com.thesummoner.demon;

import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.entity.DemonEntity;
import com.thesummoner.entity.SummonableDemon;
import com.thesummoner.item.ScrollBond;
import com.thesummoner.network.ModNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Captura um demônio selvagem ou em frenesi com pergaminho ou couro. */
public final class DemonCapture {

    private DemonCapture() {
    }

    public static InteractionResult tryCapture(ServerPlayer player, ServerLevel level, LivingEntity target,
                                               ItemStack vessel, @Nullable String requiredSpecies) {
        if (!(target instanceof SummonableDemon wildDemon)) {
            return InteractionResult.PASS;
        }
        if (wildDemon.isTamed()) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.capture.already_bound"));
            return InteractionResult.FAIL;
        }
        if (target.entityTags().contains(com.thesummoner.academy.AcademyTournament.TAG)
                || target.entityTags().contains(com.thesummoner.academy.AcademyArena.ARENA_TAG)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.capture.arena"));
            return InteractionResult.FAIL;
        }
        if (target instanceof DemonEntity orcDemon && orcDemon.isOrcBound()) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.capture.orc_bound"));
            return InteractionResult.FAIL;
        }

        String species = wildDemon.getSpeciesId();
        if (requiredSpecies != null && !requiredSpecies.equals(species)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.capture.wrong_species"));
            return InteractionResult.FAIL;
        }
        var entry = DemonSpeciesRegistry.getById(species);
        if (entry == null) {
            return InteractionResult.PASS;
        }

        java.util.UUID previousOwner = SummonerDataManager.findOwnerOfBoundEntity(target.getUUID());
        if (previousOwner == null) {
            previousOwner = wildDemon.getFormerOwnerUUID();
        }
        if (previousOwner != null && previousOwner.equals(player.getUUID())) {
            return reclaim(player, level, target, wildDemon, vessel);
        }

        boolean isMite = DemonSpecies.LESSER_MITE.is(species);
        int demonClass = entry.demonClass();
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        if (profile.getDemonCount() >= SummonerProfile.MAX_DEMON_SLOTS) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.bind.limit", SummonerProfile.MAX_DEMON_SLOTS));
            return InteractionResult.FAIL;
        }
        if (!profile.canBindDemon(demonClass)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.capture.fulfilment",
                    Component.translatable(DemonSpeciesRegistry.translationKey(entry.id())),
                    demonClass, profile.getRemainingFulfilment(), profile.getFulfilmentLevel()));
            return InteractionResult.FAIL;
        }

        float healthRatio = target.getHealth() / target.getMaxHealth();
        double captureChance = wildDemon.isFrenzied()
                ? Math.min(0.85D, Math.max(0.25D, 1.05D - healthRatio * 0.6D))
                : isMite
                ? Math.min(1.0D, Math.max(0.80D, 1.35D - healthRatio * 0.5D))
                : Math.min(0.95D, Math.max(0.35D, 1.15D - healthRatio));

        if (level.getRandom().nextDouble() > captureChance) {
            level.sendParticles(ParticleTypes.SMOKE, target.getX(), target.getY() + 0.4D, target.getZ(), 20, 0.3D, 0.3D, 0.3D, 0.05D);
            level.playSound(null, target.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8F, 0.9F);
            player.sendSystemMessage(Component.translatable("msg.the_summoner.capture.resist",
                    String.format("%.0f", captureChance * 100)));
            return InteractionResult.SUCCESS;
        }

        if (previousOwner != null) {
            SummonerProfile oldProfile = SummonerDataManager.getProfile(previousOwner);
            BoundDemon old = oldProfile.findDemonByEntityUuid(target.getUUID());
            if (old != null) {
                oldProfile.getBoundDemons().remove(old);
                SummonerDataManager.saveProfile(previousOwner);
                ServerPlayer oldPlayer = level.getServer().getPlayerList().getPlayer(previousOwner);
                if (oldPlayer != null) {
                    ModNetworking.syncProfile(oldPlayer, oldProfile);
                    oldPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.capture.stolen", old.getName()));
                }
            }
        }

        DemonSpecies known = DemonSpecies.of(species);
        String baseName = known != null && known.nickname() != null ? known.nickname() : entry.name();
        String demonName = profile.generateDefaultDemonName(species, baseName);
        wildDemon.setOwner(player);
        target.setCustomName(Component.literal((isMite ? "§b" : "§6") + demonName));
        target.setCustomNameVisible(true);

        BoundDemon bound = profile.bindDemon(species, demonName, demonClass, target.getHealth(), target.getMaxHealth(), false);
        int capturedLevel = wildDemon.getCombatLevel();
        if (capturedLevel > 1) {
            bound.setLevel(capturedLevel);
            float scaled = SummonerProfile.calculateMaxHealthForSpecies(species, capturedLevel);
            bound.setMaxHealth(scaled);
            bound.setHealth(Math.min(scaled, Math.max(1.0F, target.getHealth() * (scaled / Math.max(1.0F, target.getMaxHealth())))));
        }
        bound.setActiveEntityUuid(target.getUUID());
        profile.addSpellExperience(35);
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);

        level.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + 0.4D, target.getZ(), 35, 0.3D, 0.3D, 0.3D, 0.1D);
        level.playSound(null, target.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9F, 1.2F);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.capture.success",
                demonName, Component.translatable(DemonSpeciesRegistry.translationKey(entry.id()))));
        com.thesummoner.academy.AcademyQuest.onBind(player);
        com.thesummoner.academy.AcademyQuest.onCapture(player);
        com.thesummoner.academy.AcademyQuest.onSummon(player);
        if (vessel != null && !vessel.isEmpty() && !ScrollBond.isBound(vessel)) {
            ScrollBond.bind(vessel, bound);
        }
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult reclaim(ServerPlayer player, ServerLevel level, LivingEntity target,
                                             SummonableDemon wildDemon, ItemStack vessel) {
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        BoundDemon bound = profile.findDemonByEntityUuid(target.getUUID());
        if (bound == null) {
            return InteractionResult.FAIL;
        }
        wildDemon.setOwner(player);
        bound.setInfused(false);
        bound.setActiveEntityUuid(target.getUUID());
        bound.setHealth(target.getHealth());
        bound.setResummonCooldown(0);
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);
        level.playSound(null, target.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8F, 1.3F);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.capture.reclaim", bound.getName()));
        if (vessel != null && !vessel.isEmpty() && !ScrollBond.isBound(vessel)) {
            ScrollBond.bind(vessel, bound);
        }
        return InteractionResult.SUCCESS;
    }
}
