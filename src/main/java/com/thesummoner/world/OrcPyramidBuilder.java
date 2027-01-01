package com.thesummoner.world;

import com.thesummoner.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Pirâmide orc na selva: escadaria, câmara, cavernas, ovos e cela. */
final class OrcPyramidBuilder {

    static final int RADIUS = 12;
    static final int HEIGHT = 11;
    static final Block MARK = Blocks.CHISELED_RED_SANDSTONE;

    private OrcPyramidBuilder() {
    }

    static boolean present(ServerLevel level, BlockPos origin) {
        return level.getBlockState(origin.above(HEIGHT)).is(MARK)
                || level.getBlockState(origin.offset(2, 0, 0)).is(MARK)
                || level.getBlockState(origin).is(MARK);
    }

    static BlockPos summit(BlockPos origin) {
        return origin.above(HEIGHT + 1);
    }

    static BlockPos pit(BlockPos origin) {
        return origin.below(3);
    }

    static BlockPos cell(BlockPos origin) {
        return origin.offset(7, -3, 0);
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
        stairs(level, origin);
        chamber(level, origin);
        caves(level, origin);
        set(level, origin.offset(2, 0, 0), MARK);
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
        // Poco da escada: o chao fica aberto e a escada se apoia na parede norte.
        set(level, origin, Blocks.AIR);
        ladder(level, origin.offset(0, -1, 0));
        ladder(level, origin.offset(0, -2, 0));
        ladder(level, origin.offset(0, -3, 0));
    }

    private static void caves(ServerLevel level, BlockPos origin) {
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -4; dy <= -1; dy++) {
                    boolean wall = Math.abs(dx) == 4 || Math.abs(dz) == 4 || dy == -4;
                    set(level, origin.offset(dx, dy, dz), wall ? Blocks.RED_SANDSTONE : Blocks.AIR);
                }
            }
        }
        // Tunel e camaras laterais, como a rede sob a piramide.
        for (int dx = 4; dx <= 9; dx++) {
            for (int dy = -3; dy <= -1; dy++) {
                set(level, origin.offset(dx, dy, 0), Blocks.AIR);
                set(level, origin.offset(dx, -4, 0), Blocks.RED_SANDSTONE);
                set(level, origin.offset(dx, dy, 1), Blocks.RED_SANDSTONE);
                set(level, origin.offset(dx, dy, -1), Blocks.RED_SANDSTONE);
            }
        }
        for (int dx = 6; dx <= 9; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = -3; dy <= -1; dy++) {
                    boolean wall = dx == 9 || Math.abs(dz) == 2 || dy == -3;
                    set(level, origin.offset(dx, dy, dz), wall ? Blocks.RED_SANDSTONE : Blocks.AIR);
                }
                set(level, origin.offset(dx, -4, dz), Blocks.RED_SANDSTONE);
            }
        }
        set(level, origin.offset(6, -3, 0), Blocks.IRON_BARS);
        set(level, origin.offset(6, -2, 0), Blocks.IRON_BARS);
        set(level, origin.offset(6, -1, 0), Blocks.AIR);
        ladder(level, origin.offset(0, -1, 0));
        ladder(level, origin.offset(0, -2, 0));
        ladder(level, origin.offset(0, -3, 0));
        int eggs = 0;
        for (int dx = -3; dx <= 3 && eggs < 12; dx++) {
            for (int dz = -3; dz <= 3 && eggs < 12; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                if ((dx + dz) % 2 == 0) {
                    set(level, origin.offset(dx, -3, dz), Blocks.TURTLE_EGG);
                    eggs++;
                }
            }
        }
        set(level, origin.offset(-3, -3, 3), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        if (level.getBlockEntity(origin.offset(-3, -3, 3)) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.SUMMONER_CHALK, 4));
            chest.setItem(1, new ItemStack(net.minecraft.world.item.Items.BONE, 6));
            chest.setChanged();
        }
        set(level, origin.offset(8, -2, 0), Blocks.SOUL_LANTERN);
    }

    private static void ladder(ServerLevel level, BlockPos pos) {
        set(level, pos.north(), Blocks.RED_SANDSTONE);
        set(level, pos, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        set(level, pos, block.defaultBlockState());
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 3);
    }
}
