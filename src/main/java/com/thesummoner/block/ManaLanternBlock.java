package com.thesummoner.block;

import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.network.ModNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ManaLanternBlock extends Block {

    public static final int COOLDOWN_TICKS = 20 * 60;
    private static final Map<UUID, Long> READY_AT = new HashMap<>();

    public ManaLanternBlock(Properties properties) {
        super(properties);
    }

    public static void clearCooldowns() {
        READY_AT.clear();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(serverPlayer.getUUID());
        if (!profile.hasDemon()) {
            serverPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.crystal.need_demon"));
            return InteractionResult.FAIL;
        }
        long now = serverLevel.getServer().getTickCount();
        long ready = READY_AT.getOrDefault(serverPlayer.getUUID(), 0L);
        if (now < ready) {
            serverPlayer.sendOverlayMessage(Component.translatable("msg.the_summoner.lantern.cooldown", (ready - now + 19) / 20));
            return InteractionResult.FAIL;
        }
        if (profile.getMana() >= profile.getMaxMana()) {
            serverPlayer.sendOverlayMessage(Component.translatable("msg.the_summoner.lantern.full"));
            return InteractionResult.FAIL;
        }
        // A espera vale para o jogador, então várias lanternas juntas não aceleram a recarga.
        READY_AT.put(serverPlayer.getUUID(), now + COOLDOWN_TICKS);
        profile.setMana(Math.min(profile.getMaxMana(), profile.getMana() + 8));
        SummonerDataManager.saveProfile(serverPlayer.getUUID());
        ModNetworking.syncProfile(serverPlayer, profile);
        serverLevel.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                20, 0.3D, 0.3D, 0.3D, 0.4D);
        serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.2F);
        serverPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.lantern.used"));
        return InteractionResult.SUCCESS;
    }
}
