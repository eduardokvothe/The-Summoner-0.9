package com.thesummoner.demon;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.block.SummoningLeatherBlock;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.entity.SummonableDemon;
import com.thesummoner.network.ModNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

/** Invoca ou recolhe um demônio como se o pergaminho fosse o seu recipiente. */
public final class DemonVessel {

    public static final int SUMMON_COST = 5;

    private DemonVessel() {
    }

    public static boolean isSummoningScroll(ItemStack stack) {
        return stack.getItem() instanceof com.thesummoner.item.SpeciesScrollItem;
    }

    public static InteractionResult toggle(ServerPlayer player, ServerLevel level, ItemStack stack) {
        String bondId = com.thesummoner.item.ScrollBond.bondId(stack);
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        BoundDemon demon = profile.findDemonByBondId(bondId);
        if (demon == null) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.vessel.unbound"));
            return InteractionResult.FAIL;
        }
        if (demon.isInfused()) {
            return summon(player, level, profile, demon);
        }
        recall(player, level, profile, demon);
        return InteractionResult.SUCCESS;
    }

    public static InteractionResult summon(ServerPlayer player, ServerLevel level, SummonerProfile profile, BoundDemon demon) {
        if (demon.isOnResummonCooldown()) {
            int seconds = (demon.getResummonCooldown() + 19) / 20;
            player.sendSystemMessage(Component.translatable("msg.the_summoner.vessel.cooldown", demon.getName(), seconds));
            return InteractionResult.FAIL;
        }
        boolean tattoo = demon.getVessel() == VesselKind.TATTOO;
        int cost = tattoo ? VesselKind.TATTOO_SUMMON_COST : SUMMON_COST;
        if (!player.hasInfiniteMaterials() && !profile.consumeMana(cost)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.vessel.mana", demon.getName(), cost));
            return InteractionResult.FAIL;
        }
        double x = player.getX() + player.getLookAngle().x * 1.6D;
        double y = player.getY();
        double z = player.getZ() + player.getLookAngle().z * 1.6D;
        Mob entity = SummoningLeatherBlock.spawnDemonEntity(level, player, demon, x, y, z);
        if (entity == null) {
            return InteractionResult.FAIL;
        }
        if (!level.noBlockCollision(entity, entity.getBoundingBox())) {
            x = player.getX();
            z = player.getZ();
            entity.setPos(x, y, z);
        }
        if (tattoo) {
            var at = entity.position().add(0.0D, 0.2D, 0.0D);
            DemonEffects.wave(level, DemonEffects.dust(0x818CF8, 1.2F), at, 1.6D);
            DemonEffects.ring(level, ParticleTypes.ENCHANT, at, 0.9D, 20);
        }
        demon.setInfused(false);
        demon.setActiveEntityUuid(entity.getUUID());
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);
        level.sendParticles(ParticleTypes.PORTAL, x, y + 0.4D, z, 28, 0.3D, 0.3D, 0.3D, 0.12D);
        level.playSound(null, player.blockPosition(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 0.9F, 1.2F);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.vessel.summoned", demon.getName()));
        com.thesummoner.academy.AcademyQuest.onSummon(player);
        return InteractionResult.SUCCESS;
    }

    public static boolean recallByEntity(ServerPlayer player, ServerLevel level, Entity entity) {
        if (!(entity instanceof SummonableDemon summon) || !summon.isOwnedBy(player)) {
            return false;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        BoundDemon demon = profile.findDemonByEntityUuid(entity.getUUID());
        if (demon == null) {
            for (BoundDemon candidate : profile.getBoundDemons()) {
                if (!candidate.isInfused() && candidate.getSpecies().equals(summon.getSpeciesId())
                        && (candidate.getActiveEntityUuid() == null || candidate.getActiveEntityUuid().equals(entity.getUUID()))) {
                    demon = candidate;
                    break;
                }
            }
        }
        if (demon == null) {
            return false;
        }
        return recall(player, level, profile, demon);
    }

    public static boolean recall(ServerPlayer player, ServerLevel level, SummonerProfile profile, BoundDemon demon) {
        if (demon.isInfused()) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.vessel.already", demon.getName()));
            return false;
        }
        if (demon.getActiveEntityUuid() != null) {
            Entity found = TheSummonerMod.findEntityAcrossLevels(level.getServer(), demon.getActiveEntityUuid());
            if (found instanceof LivingEntity living && living.isAlive()) {
                demon.setHealth(living.getHealth());
                if (living.level() instanceof ServerLevel entityLevel) {
                    entityLevel.sendParticles(ParticleTypes.END_ROD, living.getX(), living.getY() + 0.35D, living.getZ(), 18, 0.25D, 0.25D, 0.25D, 0.05D);
                }
                living.discard();
            }
        }
        demon.setInfused(true);
        demon.setActiveEntityUuid(null);
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.8F, 1.35F);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.vessel.recalled", demon.getName()));
        com.thesummoner.academy.AcademyQuest.onRecall(player);
        return true;
    }
}
