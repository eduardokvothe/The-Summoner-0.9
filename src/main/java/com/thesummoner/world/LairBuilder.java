package com.thesummoner.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Tocas, ninhos e ossadas. */
abstract class LairBuilder extends HabitatCanvas {
    LairBuilder(ServerLevel level, BlockPos origin, RandomSource random, Holder<Biome> biome, boolean ether) {
        super(level, origin, random, biome, ether);
    }

    /** Toca escavada numa elevação, com entrada virada ao sul e ossos na porta. */
    BlockPos den(boolean stony) {
        Block mound = stony ? Blocks.STONE : soil;
        clear(5, 5);
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -5; dz <= 2; dz++) {
                for (int dy = 0; dy <= 4; dy++) {
                    double d = (dx * dx) / 16.0 + (dy * dy) / 16.0 + ((dz + 1.5) * (dz + 1.5)) / 12.0;
                    if (d > 1.0) {
                        continue;
                    }
                    boolean hollow = Math.abs(dx) <= 2 && dy <= 2 && dz >= -3;
                    if (hollow) {
                        set(dx, dy, dz, Blocks.AIR);
                    } else {
                        Block filler = mound;
                        if (r.nextInt(4) == 0) {
                            filler = rock;
                        } else if (r.nextInt(3) == 0) {
                            filler = stony ? Blocks.ANDESITE : dead ? Blocks.SOUL_SAND : sandy ? Blocks.SANDSTONE : Blocks.ROOTED_DIRT;
                        }
                        set(dx, dy, dz, filler);
                    }
                }
            }
        }
        for (int dz = -2; dz <= 3; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = 0; dy <= 1 + (dx == 0 ? 1 : 0); dy++) {
                    set(dx, dy, dz, Blocks.AIR);
                }
            }
        }
        set(-2, 0, -2, ether ? Blocks.SOUL_SOIL : Blocks.HAY_BLOCK);
        set(2, 0, -2, Blocks.BONE_BLOCK);
        set(1, 0, -3, Blocks.SKELETON_SKULL);
        stash(-1, 0, -3, new ItemStack(Items.BONE, 3 + r.nextInt(4)), new ItemStack(Items.LEATHER, 2));
        for (int dy = 0; dy <= 2; dy++) {
            pillar(-2, dy, 2, Blocks.BONE_BLOCK, Direction.Axis.Y);
            pillar(2, dy, 2, Blocks.BONE_BLOCK, Direction.Axis.Y);
        }
        scatterBones(4, 4);
        return front();
    }

    /** Ninho grande de galhos e palha sobre um pedestal de pedra. */
    BlockPos nest() {
        clear(5, 10);
        for (int dy = 0; dy < 4; dy++) {
            int rad = dy < 2 ? 1 : 0;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    set(dx, dy, dz, rock);
                }
            }
        }
        int y = 4;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > 3.4) {
                    continue;
                }
                if (d > 2.2) {
                    Direction.Axis axis = Math.abs(dx) > Math.abs(dz) ? Direction.Axis.Z : Direction.Axis.X;
                    pillar(dx, y, dz, log, axis);
                    pillar(dx, y + 1, dz, log, axis);
                    if (r.nextInt(3) == 0) {
                        pillar(dx, y + 2, dz, log, axis);
                    }
                } else {
                    set(dx, y, dz, Blocks.HAY_BLOCK);
                    if (r.nextInt(5) == 0) {
                        set(dx, y + 1, dz, Blocks.MOSS_CARPET);
                    }
                }
            }
        }
        set(-1, y + 1, 0, Blocks.CALCITE);
        set(1, y + 1, -1, Blocks.CALCITE);
        if (r.nextBoolean()) {
            set(0, y + 1, 1, Blocks.BONE_BLOCK);
        }
        scatterBones(5, 4);
        stash(2, 0, 2, new ItemStack(Items.FEATHER, 4 + r.nextInt(5)), new ItemStack(Items.EGG, 2));
        return o.offset(0, 0, 4);
    }

    /** Ossada espalhada com a carcaça de uma presa grande. */
    BlockPos bones() {
        clear(5, 6);
        for (int dz = -4; dz <= 4; dz++) {
            pillar(0, 0, dz, Blocks.BONE_BLOCK, Direction.Axis.Z);
        }
        for (int dz = -3; dz <= 2; dz += 2) {
            for (int side : new int[]{-1, 1}) {
                pillar(side, 0, dz, Blocks.BONE_BLOCK, Direction.Axis.X);
                pillar(side * 2, 1, dz, Blocks.BONE_BLOCK, Direction.Axis.Y);
                pillar(side * 2, 2, dz, Blocks.BONE_BLOCK, Direction.Axis.Y);
                pillar(side, 3, dz, Blocks.BONE_BLOCK, Direction.Axis.X);
            }
        }
        set(0, 0, -5, Blocks.SKELETON_SKULL);
        set(0, 1, -4, Blocks.SKELETON_SKULL);
        scatterBones(9, 5);
        set(3, 0, 3, Blocks.BONE_BLOCK);
        set(3, 1, 3, Blocks.SKELETON_SKULL);
        stash(-3, 0, 3, new ItemStack(Items.BONE, 4 + r.nextInt(4)), new ItemStack(Items.BEEF, 2));
        return o.offset(0, 0, 5);
    }

    /** Várias tocas baixas abertas na terra. */
    BlockPos burrow() {
        clear(5, 4);
        for (int[] p : new int[][]{{-3, -2}, {2, -3}, {1, 3}, {3, 0}}) {
            int x = p[0];
            int z = p[1];
            set(x, -2, z, soil);
            set(x, -1, z, Blocks.AIR);
            set(x - 1, 0, z, soil);
            set(x + 1, 0, z, soil);
            set(x, 0, z - 1, soil);
            set(x, 1, z - 1, soil);
            set(x - 1, 0, z - 1, rock);
            set(x + 1, 0, z - 1, soil);
        }
        scatterBones(3, 5);
        stash(-2, 0, 3, new ItemStack(ether ? Items.IRON_NUGGET : Items.WHEAT_SEEDS, 3 + r.nextInt(4)),
                new ItemStack(Items.GOLD_NUGGET, 2));
        return o;
    }

    /** Abrigo sob um tronco caído coberto de musgo. */
    BlockPos hollow() {
        clear(5, 5);
        for (int dx = -4; dx <= 4; dx++) {
            pillar(dx, 2, -1, log, Direction.Axis.X);
            pillar(dx, 2, 0, log, Direction.Axis.X);
            if (r.nextBoolean()) {
                if (dead) {
                    pillar(dx, 3, -1, Blocks.DARK_OAK_LOG, Direction.Axis.X);
                } else {
                    set(dx, 3, -1, Blocks.MOSS_CARPET);
                }
            }
        }
        for (int dy = 0; dy <= 1; dy++) {
            pillar(-4, dy, -1, log, Direction.Axis.Y);
            pillar(-4, dy, 0, log, Direction.Axis.Y);
            for (int dz = -1; dz <= 0; dz++) {
                set(4, dy, dz, rock);
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            set(dx, 0, -2, dx % 2 == 0 ? rock : soil);
            set(dx, 1, -2, rock);
        }
        set(-2, 0, 0, ether ? Blocks.SOUL_SOIL : Blocks.MOSS_CARPET);
        set(1, 0, -1, Blocks.BONE_BLOCK);
        stash(2, 0, -1, new ItemStack(Items.LEATHER, 2 + r.nextInt(2)), new ItemStack(Items.STICK, 4));
        scatterBones(3, 4);
        return o.offset(0, 0, 3);
    }
}
