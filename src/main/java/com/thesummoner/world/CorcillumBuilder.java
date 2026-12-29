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

/** Capital de Hominum: muralha, praça, palácio e mercado. */
final class CorcillumBuilder {

    static final int RADIUS = 14;
    static final Block MARK = Blocks.LODESTONE;

    private CorcillumBuilder() {
    }

    static boolean present(ServerLevel level, BlockPos origin) {
        return level.getBlockState(origin).is(MARK);
    }

    static void build(ServerLevel level, BlockPos origin) {
        flatten(level, origin);
        walls(level, origin);
        plaza(level, origin);
        palace(level, origin);
        house(level, origin.offset(-10, 0, -8), Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_STAIRS);
        house(level, origin.offset(6, 0, -8), Blocks.OAK_PLANKS, Blocks.OAK_STAIRS);
        market(level, origin);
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
                    set(level, new BlockPos(x, fill, z), Blocks.DIRT);
                }
                set(level, new BlockPos(x, base - 1, z), Blocks.GRASS_BLOCK);
                for (int dy = 0; dy <= 10; dy++) {
                    BlockPos pos = new BlockPos(x, base + dy, z);
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir()) {
                        set(level, pos, Blocks.AIR);
                    }
                }
            }
        }
    }

    private static void walls(ServerLevel level, BlockPos origin) {
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                if (Math.abs(dx) != RADIUS && Math.abs(dz) != RADIUS) {
                    continue;
                }
                boolean gate = dz == RADIUS && Math.abs(dx) <= 1;
                if (gate) {
                    set(level, origin.offset(dx, 0, dz), Blocks.STONE_BRICKS);
                    continue;
                }
                for (int dy = 0; dy <= 4; dy++) {
                    set(level, origin.offset(dx, dy, dz), dy == 4 && (dx + dz) % 2 == 0
                            ? Blocks.STONE_BRICK_WALL : Blocks.STONE_BRICKS);
                }
            }
        }
        set(level, origin.offset(-2, 1, RADIUS), Blocks.STONE_BRICK_WALL);
        set(level, origin.offset(2, 1, RADIUS), Blocks.STONE_BRICK_WALL);
        set(level, origin.offset(-2, 2, RADIUS), Blocks.LANTERN);
        set(level, origin.offset(2, 2, RADIUS), Blocks.LANTERN);
        set(level, origin.offset(0, 0, RADIUS + 1), Blocks.STONE_BRICK_STAIRS.defaultBlockState()
                .setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.SOUTH));
    }

    private static void plaza(ServerLevel level, BlockPos origin) {
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                set(level, origin.offset(dx, 0, dz), Blocks.POLISHED_ANDESITE);
            }
        }
        for (int[] p : new int[][]{{-4, -4}, {4, -4}, {-4, 4}, {4, 4}}) {
            set(level, origin.offset(p[0], 1, p[1]), Blocks.STONE_BRICK_WALL);
            set(level, origin.offset(p[0], 2, p[1]), Blocks.LANTERN);
        }
        set(level, origin.offset(0, 1, 3), Blocks.BELL);
    }

    private static void palace(ServerLevel level, BlockPos origin) {
        BlockPos base = origin.offset(-5, 0, -12);
        for (int dx = 0; dx < 11; dx++) {
            for (int dz = 0; dz < 8; dz++) {
                boolean edge = dx == 0 || dz == 0 || dx == 10 || dz == 7;
                set(level, base.offset(dx, 0, dz), Blocks.POLISHED_DEEPSLATE);
                for (int dy = 1; dy <= 5; dy++) {
                    if (!edge) {
                        set(level, base.offset(dx, dy, dz), Blocks.AIR);
                    } else if (dy == 5) {
                        set(level, base.offset(dx, dy, dz), Blocks.DARK_OAK_SLAB);
                    } else {
                        set(level, base.offset(dx, dy, dz), dy == 1 ? Blocks.DEEPSLATE_BRICKS : Blocks.STONE_BRICKS);
                    }
                }
            }
        }
        set(level, base.offset(5, 1, 7), Blocks.AIR);
        set(level, base.offset(5, 2, 7), Blocks.AIR);
        set(level, base.offset(5, 3, 7), Blocks.DARK_OAK_STAIRS.defaultBlockState()
                .setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.SOUTH));
        set(level, base.offset(2, 1, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        if (level.getBlockEntity(base.offset(2, 1, 2)) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.MANA_CRYSTAL, 3));
            chest.setItem(1, new ItemStack(ModItems.HOMINUM_BLADE));
            chest.setItem(2, new ItemStack(ModItems.SUMMONING_LEATHER));
            chest.setItem(3, new ItemStack(ModItems.HEALING_SALVE, 2));
            chest.setChanged();
        }
        set(level, base.offset(8, 1, 2), Blocks.BOOKSHELF);
        set(level, base.offset(8, 2, 2), Blocks.BOOKSHELF);
        set(level, base.offset(5, 1, 2), Blocks.LECTERN);
        set(level, base.offset(5, 4, 4), Blocks.LANTERN.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
    }

    private static void house(ServerLevel level, BlockPos origin, Block wall, Block stair) {
        for (int dx = 0; dx < 5; dx++) {
            for (int dz = 0; dz < 5; dz++) {
                boolean edge = dx == 0 || dz == 0 || dx == 4 || dz == 4;
                set(level, origin.offset(dx, 0, dz), Blocks.COBBLESTONE);
                for (int dy = 1; dy <= 3; dy++) {
                    set(level, origin.offset(dx, dy, dz), edge ? wall : Blocks.AIR);
                }
                set(level, origin.offset(dx, 4, dz), stair.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.StairBlock.FACING, dx < 2 ? Direction.EAST : Direction.WEST));
            }
        }
        set(level, origin.offset(2, 1, 4), Blocks.AIR);
        set(level, origin.offset(2, 2, 4), Blocks.AIR);
        set(level, origin.offset(1, 1, 1), Blocks.CRAFTING_TABLE);
    }

    private static void market(ServerLevel level, BlockPos origin) {
        for (int i = 0; i < 3; i++) {
            BlockPos stall = origin.offset(-8 + i * 6, 0, 8);
            set(level, stall, Blocks.OAK_FENCE);
            set(level, stall.above(), Blocks.OAK_FENCE);
            set(level, stall.above(2), Blocks.WOOL.white());
            set(level, stall.offset(1, 0, 0), Blocks.BARREL);
            set(level, stall.offset(1, 1, 0), Blocks.HAY_BLOCK);
        }
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        set(level, pos, block.defaultBlockState());
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 3);
    }
}
