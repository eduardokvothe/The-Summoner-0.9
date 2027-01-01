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

/** Capital de Hominum: muralha, praca, palacio de marmore e bairro anao. */
final class CorcillumBuilder {

    static final int RADIUS = 22;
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
        house(level, origin.offset(-16, 0, -6), Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_STAIRS);
        house(level, origin.offset(12, 0, -6), Blocks.OAK_PLANKS, Blocks.OAK_STAIRS);
        house(level, origin.offset(-16, 0, 8), Blocks.BIRCH_PLANKS, Blocks.BIRCH_STAIRS);
        market(level, origin);
        dwarfHall(level, origin);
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
                for (int dy = 0; dy <= 14; dy++) {
                    BlockPos pos = new BlockPos(x, base + dy, z);
                    if (!level.getBlockState(pos).isAir()) {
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
                for (int dy = 0; dy <= 5; dy++) {
                    set(level, origin.offset(dx, dy, dz), dy == 5 && (dx + dz) % 2 == 0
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
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                set(level, origin.offset(dx, 0, dz), Blocks.POLISHED_ANDESITE);
            }
        }
        for (int[] p : new int[][]{{-6, -6}, {6, -6}, {-6, 6}, {6, 6}}) {
            set(level, origin.offset(p[0], 1, p[1]), Blocks.STONE_BRICK_WALL);
            set(level, origin.offset(p[0], 2, p[1]), Blocks.LANTERN);
        }
        set(level, origin.offset(0, 1, 4), Blocks.BELL);
    }

    private static void palace(ServerLevel level, BlockPos origin) {
        BlockPos base = origin.offset(-7, 0, -18);
        for (int dx = 0; dx < 15; dx++) {
            for (int dz = 0; dz < 10; dz++) {
                boolean edge = dx == 0 || dz == 0 || dx == 14 || dz == 9;
                set(level, base.offset(dx, 0, dz), Blocks.SMOOTH_QUARTZ);
                for (int dy = 1; dy <= 6; dy++) {
                    if (!edge) {
                        set(level, base.offset(dx, dy, dz), Blocks.AIR);
                    } else {
                        set(level, base.offset(dx, dy, dz), dy == 1 ? Blocks.QUARTZ_BRICKS : Blocks.QUARTZ_BLOCK);
                    }
                }
                set(level, base.offset(dx, 7, dz), Blocks.SMOOTH_QUARTZ);
            }
        }
        // Cupula central.
        for (int dx = 5; dx <= 9; dx++) {
            for (int dz = 3; dz <= 6; dz++) {
                set(level, base.offset(dx, 8, dz), Blocks.QUARTZ_BLOCK);
            }
        }
        for (int dx = 6; dx <= 8; dx++) {
            for (int dz = 4; dz <= 5; dz++) {
                set(level, base.offset(dx, 9, dz), Blocks.QUARTZ_BLOCK);
            }
        }
        set(level, base.offset(7, 10, 4), Blocks.QUARTZ_BLOCK);
        set(level, base.offset(7, 1, 9), Blocks.AIR);
        set(level, base.offset(7, 2, 9), Blocks.AIR);
        set(level, base.offset(7, 3, 9), Blocks.AIR);
        set(level, base.offset(3, 1, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        if (level.getBlockEntity(base.offset(3, 1, 2)) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.MANA_CRYSTAL, 3));
            chest.setItem(1, new ItemStack(ModItems.HOMINUM_BLADE));
            chest.setItem(2, new ItemStack(ModItems.SUMMONING_LEATHER));
            chest.setItem(3, new ItemStack(ModItems.HEALING_SALVE, 2));
            chest.setChanged();
        }
        set(level, base.offset(11, 1, 2), Blocks.BOOKSHELF);
        set(level, base.offset(11, 2, 2), Blocks.BOOKSHELF);
        set(level, base.offset(7, 1, 2), Blocks.LECTERN);
        set(level, base.offset(7, 6, 4), Blocks.LANTERN.defaultBlockState()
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
        for (int i = 0; i < 4; i++) {
            BlockPos stall = origin.offset(-9 + i * 6, 0, 12);
            set(level, stall, Blocks.OAK_FENCE);
            set(level, stall.above(), Blocks.OAK_FENCE);
            set(level, stall.above(2), Blocks.WOOL.white());
            set(level, stall.offset(1, 0, 0), Blocks.BARREL);
            set(level, stall.offset(1, 1, 0), Blocks.HAY_BLOCK);
        }
    }

    private static void dwarfHall(ServerLevel level, BlockPos origin) {
        BlockPos mouth = origin.offset(14, 0, 2);
        for (int dy = 0; dy >= -4; dy--) {
            set(level, mouth.offset(0, dy, 0), Blocks.AIR);
            set(level, mouth.offset(1, dy, 0), Blocks.AIR);
            set(level, mouth.offset(0, dy, -1), Blocks.STONE_BRICKS);
            set(level, mouth.offset(1, dy, -1), Blocks.STONE_BRICKS);
        }
        for (int dx = 0; dx <= 6; dx++) {
            for (int dz = 0; dz <= 5; dz++) {
                for (int dy = -4; dy <= -1; dy++) {
                    boolean wall = dx == 0 || dz == 0 || dx == 6 || dz == 5 || dy == -4 || dy == -1;
                    set(level, mouth.offset(dx, dy, dz), wall ? Blocks.DEEPSLATE_BRICKS : Blocks.AIR);
                }
            }
        }
        set(level, mouth.offset(0, -3, 0), Blocks.AIR);
        set(level, mouth.offset(1, -3, 0), Blocks.AIR);
        set(level, mouth.offset(3, -3, 3), Blocks.SMITHING_TABLE);
        set(level, mouth.offset(4, -3, 3), Blocks.ANVIL);
        set(level, mouth.offset(2, -3, 2), Blocks.LANTERN);
        set(level, mouth.offset(5, -3, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        if (level.getBlockEntity(mouth.offset(5, -3, 2)) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 4));
            chest.setItem(1, new ItemStack(net.minecraft.world.item.Items.GUNPOWDER, 3));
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
