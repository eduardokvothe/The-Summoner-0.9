package com.thesummoner.item;

import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.network.ModNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Cajado de Vocans: dispara uma bola de fogo curta gastando mana. */
public class BattlemageStaffItem extends Item {

    public BattlemageStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(serverPlayer.getUUID());
        if (!profile.hasDemon()) {
            serverPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.staff.need_demon"));
            return InteractionResult.FAIL;
        }
        if (!serverPlayer.hasInfiniteMaterials() && !profile.consumeMana(8)) {
            serverPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.staff.mana"));
            return InteractionResult.FAIL;
        }
        Vec3 dir = serverPlayer.getLookAngle();
        SmallFireball fireball = new SmallFireball(serverLevel, serverPlayer, dir);
        fireball.setPos(serverPlayer.getX() + dir.x, serverPlayer.getEyeY() - 0.1D, serverPlayer.getZ() + dir.z);
        serverLevel.addFreshEntity(fireball);
        serverLevel.playSound(null, serverPlayer.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.8F, 1.15F);
        profile.addSpellExperience(3);
        SummonerDataManager.saveProfile(serverPlayer.getUUID());
        ModNetworking.syncProfile(serverPlayer, profile);
        player.getItemInHand(hand).hurtAndBreak(1, serverPlayer, hand);
        return InteractionResult.SUCCESS;
    }
}
