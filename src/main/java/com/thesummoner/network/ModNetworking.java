package com.thesummoner.network;

import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.phys.Vec3;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ModNetworking {

    public static void registerPayloads() {
        PayloadTypeRegistry.clientboundPlay().register(SyncSummonerProfilePayload.TYPE, SyncSummonerProfilePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestSyncProfilePayload.TYPE, RequestSyncProfilePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CastSpellPayload.TYPE, CastSpellPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RecallDemonPayload.TYPE, RecallDemonPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DemonAttackPayload.TYPE, DemonAttackPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DemonTargetPayload.TYPE, DemonTargetPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ToggleTargetingPayload.TYPE, ToggleTargetingPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenAcademyPayload.TYPE, OpenAcademyPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(AcademyActionPayload.TYPE, AcademyActionPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SelectDemonPayload.TYPE, SelectDemonPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(VesselActionPayload.TYPE, VesselActionPayload.CODEC);
    }

    private static final Map<UUID, Long> LAST_CAST = new HashMap<>();

    private static void cast(ServerPlayer player, int spell) {
        if ((spell != 0 && spell != 1) || player.isSpectator() || !player.isAlive()
                || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        long now = level.getServer().getTickCount();
        Long last = LAST_CAST.get(player.getUUID());
        if (last != null && now >= last && now - last < 20) {
            return;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        boolean droppingShield = spell == 1 && profile.isManaShield();
        int cost = droppingShield ? 0 : (spell == 0 ? 10 : 15);
        if (cost > 0 && !player.hasInfiniteMaterials() && !profile.consumeMana(cost)) {
            player.sendOverlayMessage(Component.translatable("msg.the_summoner.spell.mana", cost));
            return;
        }
        LAST_CAST.put(player.getUUID(), now);
        if (spell == 0) {
            Vec3 dir = player.getLookAngle();
            SmallFireball fireball = new SmallFireball(level, player, dir);
            fireball.setPos(player.getX() + dir.x, player.getEyeY() - 0.1D, player.getZ() + dir.z);
            level.addFreshEntity(fireball);
            level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.8F, 1.0F);
        } else if (profile.isManaShield()) {
            profile.setManaShield(false);
            player.removeEffect(MobEffects.ABSORPTION);
            player.sendOverlayMessage(Component.translatable("msg.the_summoner.shield.down"));
            level.playSound(null, player.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.7F, 1.3F);
        } else {
            profile.setManaShield(true);
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 40, 1, false, false));
            player.sendOverlayMessage(Component.translatable("msg.the_summoner.shield.up", com.thesummoner.TheSummonerMod.SHIELD_DRAIN));
            level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8F, 1.4F);
        }
        SummonerDataManager.saveProfile(player.getUUID());
        syncProfile(player, profile);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(VesselActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> com.thesummoner.demon.WornVessels.handle(player, payload.bondId(), payload.action()));
        });

        ServerPlayNetworking.registerGlobalReceiver(SelectDemonPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> com.thesummoner.demon.DemonCommand.select(player, payload.bondId()));
        });

        ServerPlayNetworking.registerGlobalReceiver(CastSpellPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> cast(player, payload.spell()));
        });

        ServerPlayNetworking.registerGlobalReceiver(RecallDemonPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                if (!(player.level() instanceof ServerLevel level)) {
                    return;
                }
                var profile = com.thesummoner.data.SummonerDataManager.getProfile(player.getUUID());
                var demon = profile.findDemonByBondId(payload.bondId());
                if (demon != null) {
                    com.thesummoner.demon.DemonVessel.recall(player, level, profile, demon);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(DemonAttackPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> com.thesummoner.demon.DemonCombat.order(player, payload.bondId(), payload.attackIndex()));
        });

        ServerPlayNetworking.registerGlobalReceiver(ToggleTargetingPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> com.thesummoner.demon.DemonCommand.setTargeting(player, payload.targeting()));
        });

        ServerPlayNetworking.registerGlobalReceiver(DemonTargetPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> com.thesummoner.demon.DemonCommand.assign(player, payload.bondId(), payload.entityId()));
        });

        ServerPlayNetworking.registerGlobalReceiver(AcademyActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> com.thesummoner.academy.AcademyQuest.handle(
                    player, payload.professor(), payload.action(), payload.missionId()));
        });

        ServerPlayNetworking.registerGlobalReceiver(RequestSyncProfilePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                syncProfile(player, profile);
            });
        });
    }

    public static void syncProfile(ServerPlayer player, SummonerProfile profile) {
        if (ServerPlayNetworking.canSend(player, SyncSummonerProfilePayload.TYPE)) {
            ServerPlayNetworking.send(player, SyncSummonerProfilePayload.fromProfile(profile));
        }
    }
}
