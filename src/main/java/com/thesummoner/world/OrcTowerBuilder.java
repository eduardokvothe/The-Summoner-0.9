package com.thesummoner.world;

import com.thesummoner.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Torre orc 9x9: terreo (suprimentos), arsenal, sala do Senhor da Guerra e terraco com ameias.
 * Uma escada na parede oeste liga os andares. O bau principal fica no canto oposto ao chefe.
 */
final class OrcTowerBuilder {

    static final int RADIUS = 4;
    private static final int FIRST_FLOOR = 5;
    private static final int BOSS_FLOOR = 10;
    private static final int ROOF = 15;
    private static final int LADDER_X = -RADIUS + 1;

    private OrcTowerBuilder() {
    }

    /** Onde o chefe deve nascer. */
    static BlockPos bossPos(BlockPos origin) {
        return origin.offset(1, BOSS_FLOOR + 1, 1);
    }

    static void build(ServerLevel level, BlockPos origin) {
        foundation(level, origin);
        shell(level, origin);
        floor(level, origin, FIRST_FLOOR, Blocks.SPRUCE_PLANKS);
        floor(level, origin, BOSS_FLOOR, Blocks.SPRUCE_PLANKS);
        floor(level, origin, ROOF, Blocks.DEEPSLATE_BRICKS);
        battlements(level, origin);
        doorAndWindows(level, origin);
        ladder(level, origin);
        furnish(level, origin);
    }

    /** Preenche o vao abaixo da torre em terreno irregular. */
    private static void foundation(ServerLevel level, BlockPos origin) {
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                for (int dy = -1; dy >= -6; dy--) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!level.getBlockState(pos).canBeReplaced()) {
                        break;
                    }
                    set(level, pos, Blocks.COBBLED_DEEPSLATE);
                }
            }
        }
    }

    private static void shell(ServerLevel level, BlockPos origin) {
        for (int dy = 0; dy <= ROOF; dy++) {
            for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    boolean wall = Math.abs(dx) == RADIUS || Math.abs(dz) == RADIUS;
                    boolean corner = Math.abs(dx) == RADIUS && Math.abs(dz) == RADIUS;
                    Block block = dy == 0 ? Blocks.COBBLED_DEEPSLATE
                            : corner ? Blocks.POLISHED_DEEPSLATE
                            : wall ? Blocks.COBBLED_DEEPSLATE
                            : Blocks.AIR;
                    set(level, origin.offset(dx, dy, dz), block);
                }
            }
        }
    }

    private static void floor(ServerLevel level, BlockPos origin, int height, Block block) {
        for (int dx = -RADIUS + 1; dx < RADIUS; dx++) {
            for (int dz = -RADIUS + 1; dz < RADIUS; dz++) {
                set(level, origin.offset(dx, height, dz), block);
            }
        }
    }

    private static void battlements(ServerLevel level, BlockPos origin) {
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                if (Math.abs(dx) != RADIUS && Math.abs(dz) != RADIUS) {
                    set(level, origin.offset(dx, ROOF + 1, dz), Blocks.AIR);
                    set(level, origin.offset(dx, ROOF + 2, dz), Blocks.AIR);
                    continue;
                }
                set(level, origin.offset(dx, ROOF + 1, dz), Blocks.COBBLED_DEEPSLATE);
                set(level, origin.offset(dx, ROOF + 2, dz),
                        (dx + dz) % 2 == 0 ? Blocks.COBBLED_DEEPSLATE : Blocks.AIR);
            }
        }
    }

    private static void doorAndWindows(ServerLevel level, BlockPos origin) {
        for (int dy = 1; dy <= 3; dy++) {
            set(level, origin.offset(0, dy, RADIUS), Blocks.AIR);
            // Libera a frente da porta caso o terreno suba ali.
            set(level, origin.offset(0, dy, RADIUS + 1), Blocks.AIR);
        }
        set(level, origin.offset(0, 0, RADIUS + 1), Blocks.COBBLED_DEEPSLATE);
        for (int floor : new int[] {FIRST_FLOOR, BOSS_FLOOR}) {
            for (int dy = floor + 2; dy <= floor + 3; dy++) {
                set(level, origin.offset(0, dy, -RADIUS), Blocks.AIR);
                set(level, origin.offset(0, dy, RADIUS), Blocks.AIR);
                set(level, origin.offset(RADIUS, dy, 0), Blocks.AIR);
            }
        }
    }

    private static void ladder(ServerLevel level, BlockPos origin) {
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST);
        for (int dy = 1; dy <= ROOF; dy++) {
            level.setBlock(origin.offset(LADDER_X, dy, 0), ladder, 3);
        }
    }

    private static void furnish(ServerLevel level, BlockPos origin) {
        for (int floor : new int[] {0, FIRST_FLOOR, BOSS_FLOOR, ROOF}) {
            set(level, origin.offset(RADIUS - 1, floor + 1, RADIUS - 1), Blocks.LANTERN);
            set(level, origin.offset(-RADIUS + 1, floor + 1, -RADIUS + 1), Blocks.LANTERN);
        }
        set(level, origin.offset(2, 1, -3), Blocks.BARREL);
        set(level, origin.offset(3, 1, -2), Blocks.BARREL);
        set(level, origin.offset(3, 1, -3), Blocks.HAY_BLOCK);
        chest(level, origin.offset(1, 1, -3), new ItemStack(ModItems.HEALING_SALVE));
        set(level, origin.offset(3, FIRST_FLOOR + 1, 1), Blocks.ANVIL);
        set(level, origin.offset(3, FIRST_FLOOR + 1, -1), Blocks.GRINDSTONE);
        chest(level, origin.offset(1, FIRST_FLOOR + 1, -3), new ItemStack(ModItems.MANA_CRYSTAL));
        set(level, origin.offset(2, BOSS_FLOOR + 1, -3), Blocks.BONE_BLOCK);
        chest(level, origin.offset(3, BOSS_FLOOR + 1, -3),
                new ItemStack(ModItems.ORC_TOKEN, 2), new ItemStack(ModItems.HEALING_SALVE));
    }

    private static void chest(ServerLevel level, BlockPos pos, ItemStack... loot) {
        set(level, pos, Blocks.CHEST);
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            for (int slot = 0; slot < loot.length; slot++) {
                chest.setItem(slot, loot[slot]);
            }
            chest.setChanged();
        }
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), 3);
    }
}
