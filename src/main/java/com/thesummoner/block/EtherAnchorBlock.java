package com.thesummoner.block;

import com.thesummoner.world.EtherTravel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Âncora de obsidiana e ametista. Clique direito gasta mana e abre a porta do Éter. */
public class EtherAnchorBlock extends Block {

    public EtherAnchorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (EtherTravel.openPortal(serverPlayer, serverLevel, pos)) {
            return InteractionResult.SUCCESS;
        }
        serverPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.ether.anchor_fail"));
        return InteractionResult.FAIL;
    }
}
