package com.thesummoner.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import static com.thesummoner.world.AnnexSite.*;

/** Construcao do gabinete e da guarnicao das vilas. */
final class AnnexBuilder {
    private AnnexBuilder() {
    }

    static final int HOUSE = 7;
    static final int GARRISON = 9;
    static final int STUDY = 9;

    static void porchPosts(ServerLevel level, BlockPos origin) {
        for (int x : new int[]{3, 5}) {
            level.setBlock(origin.offset(x, 0, STUDY), Blocks.STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(origin.offset(x, 1, STUDY), Blocks.DARK_OAK_FENCE.defaultBlockState(), 3);
            level.setBlock(origin.offset(x, 2, STUDY), Blocks.SOUL_LANTERN.defaultBlockState(), 3);
        }
    }

    static void placeStep(ServerLevel level, BlockPos pos, net.minecraft.world.level.block.Block stairs) {
        for (int dy = 1; dy <= 2; dy++) {
            BlockState above = level.getBlockState(pos.above(dy));
            if (!above.isAir() && isReplaceable(above)) {
                level.setBlock(pos.above(dy), Blocks.AIR.defaultBlockState(), 3);
            }
        }
        if (!isReplaceable(level.getBlockState(pos))) {
            return;
        }
        if (isReplaceable(level.getBlockState(pos.below())) && !level.getBlockState(pos.below(2)).isAir()) {
            level.setBlock(pos.below(), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        }
        level.setBlock(pos, stairs.defaultBlockState()
                .setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.NORTH), 3);
    }

    static void buildElderHouse(ServerLevel level, BlockPos origin, Palette palette) {
        flatten(level, origin, Blocks.STONE_BRICKS.defaultBlockState(), STUDY, 8);
        // Porão de pedra, corpo de madeira escura e telhado íngreme.
        for (int dx = 0; dx < STUDY; dx++) {
            for (int dz = 0; dz < STUDY; dz++) {
                boolean edge = dx == 0 || dz == 0 || dx == STUDY - 1 || dz == STUDY - 1;
                boolean corner = (dx == 0 || dx == STUDY - 1) && (dz == 0 || dz == STUDY - 1);
                level.setBlock(origin.offset(dx, 0, dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
                for (int dy = 1; dy <= 4; dy++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!edge) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    } else if (corner) {
                        level.setBlock(pos, Blocks.DARK_OAK_LOG.defaultBlockState(), 3);
                    } else if (dy == 1) {
                        level.setBlock(pos, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
                    } else {
                        level.setBlock(pos, Blocks.DARK_OAK_PLANKS.defaultBlockState(), 3);
                    }
                }
            }
        }
        // Telhado em duas águas.
        for (int i = 0; i < 5; i++) {
            for (int dz = 0; dz < STUDY; dz++) {
                level.setBlock(origin.offset(i, 5 + i, dz), Blocks.DARK_OAK_STAIRS.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.EAST), 3);
                level.setBlock(origin.offset(STUDY - 1 - i, 5 + i, dz), Blocks.DARK_OAK_STAIRS.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.WEST), 3);
            }
        }
        for (int dz = 0; dz < STUDY; dz++) {
            level.setBlock(origin.offset(4, 9, dz), Blocks.DARK_OAK_SLAB.defaultBlockState(), 3);
        }
        // Porta, alpendre e janelas estreitas.
        level.setBlock(origin.offset(4, 1, STUDY - 1), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(origin.offset(4, 2, STUDY - 1), Blocks.AIR.defaultBlockState(), 3);
        placeStep(level, origin.offset(4, 0, STUDY), Blocks.DARK_OAK_STAIRS);
        porchPosts(level, origin);
        level.setBlock(origin.offset(0, 2, 3), Blocks.STAINED_GLASS_PANE.purple().defaultBlockState(), 3);
        level.setBlock(origin.offset(0, 2, 5), Blocks.STAINED_GLASS_PANE.purple().defaultBlockState(), 3);
        level.setBlock(origin.offset(STUDY - 1, 2, 3), Blocks.STAINED_GLASS_PANE.purple().defaultBlockState(), 3);
        level.setBlock(origin.offset(STUDY - 1, 2, 5), Blocks.STAINED_GLASS_PANE.purple().defaultBlockState(), 3);
        level.setBlock(origin.offset(2, 3, 0), Blocks.IRON_BARS.defaultBlockState(), 3);
        level.setBlock(origin.offset(6, 3, 0), Blocks.IRON_BARS.defaultBlockState(), 3);
        // Gabinete: pentáculo, estantes, atril e mesa de mapas.
        for (int dx = 3; dx <= 5; dx++) {
            for (int dz = 3; dz <= 5; dz++) {
                level.setBlock(origin.offset(dx, 0, dz), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 3);
            }
        }
        level.setBlock(origin.offset(4, 0, 4), Blocks.AMETHYST_BLOCK.defaultBlockState(), 3);
        level.setBlock(origin.offset(1, 1, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(1, 2, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(1, 3, 1), Blocks.CHISELED_BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(2, 1, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(2, 2, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 1, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 2, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 3, 1), Blocks.CHISELED_BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(6, 1, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(6, 2, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(4, 1, 1), Blocks.LECTERN.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LecternBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(origin.offset(2, 1, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(origin.offset(6, 1, 2), Blocks.CARTOGRAPHY_TABLE.defaultBlockState(), 3);
        level.setBlock(origin.offset(1, 1, 6), Blocks.BREWING_STAND.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 1, 6), Blocks.CANDLE.defaultBlockState(), 3);
        level.setBlock(origin.offset(4, 4, 4), Blocks.SOUL_LANTERN.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true), 3);
        level.setBlock(origin.offset(7, 5, 1), Blocks.DARK_OAK_LOG.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 6, 1), Blocks.DARK_OAK_LOG.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 7, 1), Blocks.CAMPFIRE.defaultBlockState(), 3);
        level.setBlock(origin.offset(1, 1, 3), Blocks.CARPET.purple().defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 1, 3), Blocks.CARPET.purple().defaultBlockState(), 3);
    }

    static void buildGarrison(ServerLevel level, BlockPos origin, Palette palette) {
        flatten(level, origin, Blocks.STONE_BRICKS.defaultBlockState(), GARRISON, 12);
        for (int dx = 0; dx < GARRISON; dx++) {
            for (int dz = 0; dz < GARRISON; dz++) {
                boolean edge = dx == 0 || dz == 0 || dx == GARRISON - 1 || dz == GARRISON - 1;
                boolean corner = (dx == 0 || dx == GARRISON - 1) && (dz == 0 || dz == GARRISON - 1);
                level.setBlock(origin.offset(dx, 0, dz), Blocks.COBBLESTONE.defaultBlockState(), 3);
                for (int dy = 1; dy <= 4; dy++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!edge) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    } else if (corner) {
                        level.setBlock(pos, Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    } else if (dy == 1) {
                        level.setBlock(pos, Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    } else if (dy == 3 && (dx == 4 || dz == 4) && !(dx == 4 && dz == GARRISON - 1)) {
                        level.setBlock(pos, Blocks.IRON_BARS.defaultBlockState(), 3);
                    } else {
                        level.setBlock(pos, palette.log.defaultBlockState(), 3);
                    }
                }
            }
        }
        roofGarrison(level, origin);
        level.setBlock(origin.offset(1, 8, 0), Blocks.WALL_BANNER.blue().defaultBlockState()
                .setValue(net.minecraft.world.level.block.WallBannerBlock.FACING, Direction.NORTH), 3);

        level.setBlock(origin.offset(4, 1, GARRISON - 1), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(origin.offset(4, 2, GARRISON - 1), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(origin.offset(4, 3, GARRISON - 1), Blocks.STONE_BRICK_STAIRS.defaultBlockState()
                .setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.SOUTH), 3);
        garrisonEntrance(level, origin);

        level.setBlock(origin.offset(2, 1, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(origin.offset(6, 1, 2), Blocks.SMITHING_TABLE.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 1, 2), Blocks.GRINDSTONE.defaultBlockState(), 3);
        level.setBlock(origin.offset(2, 1, 6), Blocks.FLETCHING_TABLE.defaultBlockState(), 3);
        level.setBlock(origin.offset(6, 1, 6), Blocks.BARREL.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 1, 6), Blocks.ANVIL.defaultBlockState(), 3);
        level.setBlock(origin.offset(4, 1, 3), Blocks.CARPET.blue().defaultBlockState(), 3);
        level.setBlock(origin.offset(3, 1, 6), Blocks.BED.red().defaultBlockState()
                .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.SOUTH)
                .setValue(net.minecraft.world.level.block.AbstractBedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT), 3);
        level.setBlock(origin.offset(3, 1, 7), Blocks.BED.red().defaultBlockState()
                .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.SOUTH)
                .setValue(net.minecraft.world.level.block.AbstractBedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 3);
        level.setBlock(origin.offset(4, 4, 4), Blocks.LANTERN.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true), 3);
        level.setBlock(origin.offset(7, 1, 4), Blocks.CAMPFIRE.defaultBlockState(), 3);
    }

    /** Telhado caminhável com ameias apoiadas e escada que atravessa o teto. */
    static void roofGarrison(ServerLevel level, BlockPos origin) {
        for (int dx = 0; dx < GARRISON; dx++) {
            for (int dz = 0; dz < GARRISON; dz++) {
                boolean edge = dx == 0 || dz == 0 || dx == GARRISON - 1 || dz == GARRISON - 1;
                if (edge) {
                    level.setBlock(origin.offset(dx, 5, dz), Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    level.setBlock(origin.offset(dx, 6, dz), ((dx + dz) % 2 == 0)
                            ? Blocks.STONE_BRICK_WALL.defaultBlockState() : Blocks.STONE_BRICK_SLAB.defaultBlockState(), 3);
                } else {
                    level.setBlock(origin.offset(dx, 5, dz), Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
                }
            }
        }
        // Torre de vigia no canto noroeste.
        for (int dy = 1; dy <= 8; dy++) {
            level.setBlock(origin.offset(0, dy, 0), Blocks.STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(origin.offset(1, dy, 0), Blocks.STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(origin.offset(0, dy, 1), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        }
        for (int dy = 1; dy <= 5; dy++) {
            level.setBlock(origin.offset(1, dy, 1), Blocks.LADDER.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.SOUTH), 3);
        }
        for (int dy = 6; dy <= 9; dy++) {
            level.setBlock(origin.offset(1, dy, 1), Blocks.AIR.defaultBlockState(), 3);
        }
        level.setBlock(origin.offset(0, 9, 0), Blocks.STONE_BRICK_WALL.defaultBlockState(), 3);
        level.setBlock(origin.offset(1, 9, 0), Blocks.LANTERN.defaultBlockState(), 3);
        level.setBlock(origin.offset(0, 9, 1), Blocks.STONE_BRICK_WALL.defaultBlockState(), 3);
    }

    static void garrisonEntrance(ServerLevel level, BlockPos origin) {
        placeStep(level, origin.offset(4, 0, GARRISON), Blocks.STONE_BRICK_STAIRS);
        for (int x : new int[]{3, 5}) {
            level.setBlock(origin.offset(x, 2, GARRISON), Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(origin.offset(x, 0, GARRISON), Blocks.STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(origin.offset(x, 1, GARRISON), Blocks.LANTERN.defaultBlockState(), 3);
        }
    }

    static void flatten(ServerLevel level, BlockPos origin, BlockState foundation, int size, int clear) {
        int base = origin.getY();
        for (int dx = 0; dx < size; dx++) {
            for (int dz = 0; dz < size; dz++) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                for (int fill = Math.min(y, base); fill < base; fill++) {
                    level.setBlock(new BlockPos(x, fill, z), foundation, 3);
                }
                level.setBlock(new BlockPos(x, base - 1, z), foundation, 3);
                for (int dy = 0; dy < clear; dy++) {
                    BlockPos pos = new BlockPos(x, base + dy, z);
                    if (isReplaceable(level.getBlockState(pos)) || level.getBlockState(pos).is(BlockTags.LEAVES)) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
    }

    static Palette paletteFor(ServerLevel level, BlockPos pos) {
        var biome = level.getBiome(pos);
        if (biome.is(net.minecraft.world.level.biome.Biomes.CHERRY_GROVE)) {
            return new Palette(Blocks.CHERRY_PLANKS, Blocks.CHERRY_LOG, Blocks.CHERRY_PLANKS, Blocks.CHERRY_PLANKS);
        }
        if (biome.is(net.minecraft.world.level.biome.Biomes.MUSHROOM_FIELDS)) {
            return new Palette(Blocks.MUSHROOM_STEM, Blocks.MUSHROOM_STEM, Blocks.RED_MUSHROOM_BLOCK, Blocks.MUSHROOM_STEM);
        }
        if (biome.is(BiomeTags.IS_JUNGLE)) {
            return new Palette(Blocks.JUNGLE_PLANKS, Blocks.JUNGLE_LOG, Blocks.JUNGLE_PLANKS, Blocks.JUNGLE_PLANKS);
        }
        if (biome.is(BiomeTags.IS_SAVANNA)) {
            return new Palette(Blocks.ACACIA_PLANKS, Blocks.ACACIA_LOG, Blocks.ACACIA_PLANKS, Blocks.ACACIA_PLANKS);
        }
        if (biome.is(BiomeTags.IS_TAIGA) || biome.is(BiomeTags.SPAWNS_SNOW_FOXES) || level.getBiome(pos).is(BiomeTags.IS_MOUNTAIN)) {
            return new Palette(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS);
        }
        if (level.getBlockState(pos.below()).is(Blocks.SAND) || level.getBlockState(pos.below()).is(Blocks.SANDSTONE)) {
            return new Palette(Blocks.SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.SANDSTONE);
        }
        return new Palette(Blocks.OAK_PLANKS, Blocks.OAK_LOG, Blocks.OAK_PLANKS, Blocks.OAK_PLANKS);
    }

    record Palette(net.minecraft.world.level.block.Block foundation, net.minecraft.world.level.block.Block log,
                           net.minecraft.world.level.block.Block roof, net.minecraft.world.level.block.Block wall) {
    }
}
