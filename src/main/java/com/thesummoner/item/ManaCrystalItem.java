package com.thesummoner.item;

import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.network.ModNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class ManaCrystalItem extends Item {

    public ManaCrystalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(serverPlayer.getUUID());
        if (!profile.hasDemon()) {
            serverPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.crystal.need_demon"));
            return InteractionResult.FAIL;
        }
        if (profile.getMana() >= profile.getMaxMana()) {
            return InteractionResult.FAIL;
        }
        profile.setMana(Math.min(profile.getMaxMana(), profile.getMana() + 20));
        player.getItemInHand(hand).shrink(1);
        SummonerDataManager.saveProfile(serverPlayer.getUUID());
        ModNetworking.syncProfile(serverPlayer, profile);
        serverPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.crystal.used", profile.getMana(), profile.getMaxMana()));
        return InteractionResult.SUCCESS;
    }
}
