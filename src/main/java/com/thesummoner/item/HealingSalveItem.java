package com.thesummoner.item;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.network.ModNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Unguento de campanha: cura o demônio materializado selecionado, ou o invocador. */
public class HealingSalveItem extends Item {

    public HealingSalveItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(serverPlayer.getUUID());
        BoundDemon healed = null;
        // Agachar usa o unguento no próprio invocador.
        BoundDemon demon = serverPlayer.isShiftKeyDown() ? null
                : com.thesummoner.demon.DemonCommand.selected(serverPlayer, profile);
        if (demon != null) {
            Entity found = TheSummonerMod.findEntityAcrossLevels(serverPlayer.level().getServer(), demon.getActiveEntityUuid());
            if (found instanceof LivingEntity living && living.isAlive()) {
                if (living.getHealth() >= living.getMaxHealth()) {
                    if (serverPlayer.getHealth() >= serverPlayer.getMaxHealth()) {
                        serverPlayer.sendOverlayMessage(Component.translatable("msg.the_summoner.salve.full", demon.getName()));
                        return InteractionResult.FAIL;
                    }
                } else {
                    living.heal(8.0F);
                    demon.setHealth(living.getHealth());
                    healed = demon;
                    if (living.level() instanceof net.minecraft.server.level.ServerLevel demonLevel) {
                        demonLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART,
                                living.getX(), living.getY() + living.getBbHeight(), living.getZ(), 5, 0.3D, 0.2D, 0.3D, 0.0D);
                    }
                }
            }
        }
        if (healed == null) {
            if (serverPlayer.getHealth() >= serverPlayer.getMaxHealth()) {
                serverPlayer.sendOverlayMessage(Component.translatable("msg.the_summoner.salve.full", serverPlayer.getName()));
                return InteractionResult.FAIL;
            }
            serverPlayer.heal(6.0F);
            serverPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.salve.self"));
        } else {
            serverPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.salve.demon", healed.getName()));
        }
        if (!serverPlayer.hasInfiniteMaterials()) {
            player.getItemInHand(hand).shrink(1);
        }
        SummonerDataManager.saveProfile(serverPlayer.getUUID());
        ModNetworking.syncProfile(serverPlayer, profile);
        return InteractionResult.SUCCESS;
    }
}
