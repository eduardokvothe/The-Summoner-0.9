package com.thesummoner.block;

import com.thesummoner.demon.DemonMetamorphosis;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Pedra de pentáculo: com a mão vazia, conduz a forma maior de um demônio próximo. */
public class PentacleStoneBlock extends Block {

    public PentacleStoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        DemonMetamorphosis.tryChange(serverPlayer, serverLevel, pos);
        return InteractionResult.SUCCESS;
    }
}
