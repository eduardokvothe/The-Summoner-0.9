package com.thesummoner.world;

import com.thesummoner.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Pirâmide orc: degraus de arenito, câmara dos ovos e altar no topo. */
final class OrcPyramidBuilder {

    static final int RADIUS = 12;
    static final int HEIGHT = 11;
    static final Block MARK = Blocks.CHISELED_RED_SANDSTONE;

    private OrcPyramidBuilder() {
    }

    static boolean present(ServerLevel level, BlockPos origin) {
        return level.getBlockState(origin.above(HEIGHT)).is(MARK) || level.getBlockState(origin).is(MARK);
    }

    static BlockPos summit(BlockPos origin) {
        return origin.above(HEIGHT + 1);
    }

    static BlockPos pit(BlockPos origin) {
        return origin.below(3);
    }

    static void build(ServerLevel level, BlockPos origin) {
        flatten(level, origin);
        for (int step = 0; step < HEIGHT; step++) {
            int reach = RADIUS - step;
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    boolean edge = Math.abs(dx) == reach || Math.abs(dz) == reach;
                    Block block = edge ? Blocks.CUT_RED_SANDSTONE : Blocks.RED_SANDSTONE;
                    set(level, origin.offset(dx, step, dz), block);
                    if (!edge && step > 0 && step < HEIGHT - 1) {
                        set(level, origin.offset(dx, step, dz), Blocks.AIR);
                    }
                }
            }
        }
        set(level, origin.above(HEIGHT), MARK);
        set(level, origin.above(HEIGHT).north(), Blocks.RED_SANDSTONE);
        set(level, origin.above(HEIGHT).south(), Blocks.RED_SANDSTONE);
        set(level, origin.above(HEIGHT).east(), Blocks.RED_SANDSTONE);
        set(level, origin.above(HEIGHT).west(), Blocks.RED_SANDSTONE);
        stairs(level, origin);
        chamber(level, origin);
        eggPit(level, origin);
        set(level, origin, MARK);
    }

    private static void flatten(ServerLevel level, BlockPos origin) {
        int base = origin.getY();
        for (int dx = -RADIUS - 1; dx <= RADIUS + 1; dx++) {
            for (int dz = -RADIUS - 1; dz <= RADIUS + 1; dz++) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                for (int fill = Math.min(y, base); fill < base; fill++) {
                    set(level, new BlockPos(x, fill, z), Blocks.RED_SANDSTONE);
                }
                for (int dy = 0; dy <= HEIGHT + 3; dy++) {
                    BlockPos pos = new BlockPos(x, base + dy, z);
                    if (!level.getBlockState(pos).isAir()) {
                        set(level, pos, Blocks.AIR);
                    }
                }
            }
        }
    }

    private static void stairs(ServerLevel level, BlockPos origin) {
        for (int step = 0; step < HEIGHT; step++) {
            int z = RADIUS - step;
            set(level, origin.offset(0, step, z), Blocks.RED_SANDSTONE_STAIRS.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.SOUTH));
            set(level, origin.offset(0, step + 1, z), Blocks.AIR);
            set(level, origin.offset(0, step + 2, z), Blocks.AIR);
        }
        set(level, origin.offset(0, 1, RADIUS), Blocks.AIR);
        set(level, origin.offset(0, 2, RADIUS), Blocks.AIR);
        set(level, origin.offset(0, 1, RADIUS - 1), Blocks.AIR);
        set(level, origin.offset(0, 2, RADIUS - 1), Blocks.AIR);
    }

    private static void chamber(ServerLevel level, BlockPos origin) {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = 1; dy <= 3; dy++) {
                    set(level, origin.offset(dx, dy, dz), Blocks.AIR);
                }
                set(level, origin.offset(dx, 0, dz), Blocks.CUT_RED_SANDSTONE);
            }
        }
        set(level, origin.offset(2, 1, -2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        if (level.getBlockEntity(origin.offset(2, 1, -2)) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.ORC_TOKEN, 3));
            chest.setItem(1, new ItemStack(ModItems.MANA_CRYSTAL, 2));
            chest.setItem(2, new ItemStack(ModItems.ETHER_SHARD, 2));
            chest.setChanged();
        }
        set(level, origin.offset(-2, 1, -2), Blocks.BONE_BLOCK);
        set(level, origin.offset(0, 1, 0), Blocks.SOUL_LANTERN);
    }

    private static void eggPit(ServerLevel level, BlockPos origin) {
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -4; dy <= -1; dy++) {
                    boolean wall = Math.abs(dx) == 4 || Math.abs(dz) == 4 || dy == -4;
                    set(level, origin.offset(dx, dy, dz), wall ? Blocks.RED_SANDSTONE : Blocks.AIR);
                }
            }
        }
        set(level, origin.offset(0, -1, 0), Blocks.LADDER.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.SOUTH));
        set(level, origin.offset(0, -2, 0), Blocks.LADDER.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.SOUTH));
        set(level, origin.offset(0, -3, 0), Blocks.LADDER.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.SOUTH));
        set(level, origin.offset(0, 0, 0), Blocks.AIR);
        for (int i = 0; i < 6; i++) {
            set(level, origin.offset(-2 + (i % 3) * 2, -3, -2 + (i / 3) * 3), Blocks.TURTLE_EGG);
        }
        set(level, origin.offset(3, -3, 3), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        if (level.getBlockEntity(origin.offset(3, -3, 3)) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.SUMMONER_CHALK, 4));
            chest.setItem(1, new ItemStack(net.minecraft.world.item.Items.BONE, 6));
            chest.setChanged();
        }
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        set(level, pos, block.defaultBlockState());
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 3);
    }
}
