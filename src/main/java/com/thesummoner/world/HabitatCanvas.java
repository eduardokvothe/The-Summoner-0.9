package com.thesummoner.world;

import com.thesummoner.registry.ModItems;
import com.thesummoner.TheSummonerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Ferramentas de construcao das moradias. */
abstract class HabitatCanvas {
    final ServerLevel level;
    final BlockPos o;
    final RandomSource r;
    final boolean ether;
    final boolean dead;
    final boolean sandy;
    final Block soil;
    final Block rock;
    final Block log;
    final Block grass;

    HabitatCanvas(ServerLevel level, BlockPos origin, RandomSource random, Holder<Biome> biome, boolean ether) {
        this.level = level;
        this.o = origin;
        this.r = random;
        this.ether = ether;
        this.dead = biome.is(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "deadlands"));
        this.sandy = biome.is(Biomes.DESERT) || biome.is(BiomeTags.IS_BADLANDS);
        this.soil = dead ? Blocks.SOUL_SOIL : ether ? Blocks.PODZOL : biome.is(BiomeTags.IS_BADLANDS) ? Blocks.TERRACOTTA
                : sandy ? Blocks.SMOOTH_SANDSTONE : Blocks.COARSE_DIRT;
        this.rock = dead ? Blocks.BLACKSTONE : ether ? Blocks.TUFF : biome.is(BiomeTags.IS_BADLANDS) ? Blocks.DYED_TERRACOTTA.orange()
                : sandy ? Blocks.SANDSTONE : biome.is(BiomeTags.IS_MOUNTAIN) ? Blocks.STONE : Blocks.COBBLESTONE;
        this.log = ether ? Blocks.DARK_OAK_LOG : biome.is(BiomeTags.IS_JUNGLE) ? Blocks.JUNGLE_LOG
                : biome.is(BiomeTags.IS_SAVANNA) || sandy ? Blocks.ACACIA_LOG
                : biome.is(BiomeTags.IS_TAIGA) || biome.is(BiomeTags.IS_MOUNTAIN) ? Blocks.SPRUCE_LOG : Blocks.OAK_LOG;
        this.grass = sandy || dead ? Blocks.DEAD_BUSH : Blocks.SHORT_GRASS;
    }

    void set(int dx, int dy, int dz, Block block) {
        set(dx, dy, dz, block.defaultBlockState());
    }

    void set(int dx, int dy, int dz, BlockState state) {
        level.setBlock(o.offset(dx, dy, dz), state, 2);
    }

    void pillar(int dx, int dy, int dz, Block block, Direction.Axis axis) {
        BlockState state = block.defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        set(dx, dy, dz, state);
    }

    int ground(int dx, int dz) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o.getX() + dx, o.getZ() + dz) - o.getY();
    }

    void clear(int radius, int height) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius + 1) {
                    continue;
                }
                int g = ground(dx, dz);
                for (int dy = Math.min(g, 0) - 1; dy < -1; dy++) {
                    set(dx, dy, dz, soil);
                }
                set(dx, -1, dz, soil == Blocks.SMOOTH_SANDSTONE ? Blocks.SAND : soil);
                for (int dy = 0; dy < Math.max(height, g + 1); dy++) {
                    BlockState state = level.getBlockState(o.offset(dx, dy, dz));
                    if (!state.isAir() && !state.is(BlockTags.LEAVES)) {
                        set(dx, dy, dz, Blocks.AIR);
                    } else if (state.is(BlockTags.LEAVES) && dy < 3) {
                        set(dx, dy, dz, Blocks.AIR);
                    }
                }
            }
        }
    }

    void scatterBones(int count, int radius) {
        for (int i = 0; i < count; i++) {
            int dx = r.nextInt(radius * 2 + 1) - radius;
            int dz = r.nextInt(radius * 2 + 1) - radius;
            BlockPos at = o.offset(dx, 0, dz);
            BlockState below = level.getBlockState(at.below());
            if (!level.getBlockState(at).isAir() || below.isAir() || !below.getFluidState().isEmpty()) {
                continue;
            }
            switch (r.nextInt(4)) {
                case 0 -> set(dx, 0, dz, Blocks.SKELETON_SKULL.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.SkullBlock.ROTATION, r.nextInt(16)));
                case 1 -> pillar(dx, -1, dz, Blocks.BONE_BLOCK, Direction.Axis.X);
                case 2 -> pillar(dx, -1, dz, Blocks.BONE_BLOCK, Direction.Axis.Z);
                default -> pillar(dx, 0, dz, Blocks.BONE_BLOCK, Direction.Axis.X);
            }
        }
    }

    void stash(int dx, int dy, int dz, ItemStack... loot) {
        set(dx, dy, dz, Blocks.BARREL);
        if (level.getBlockEntity(o.offset(dx, dy, dz)) instanceof BarrelBlockEntity barrel) {
            for (int i = 0; i < loot.length; i++) {
                barrel.setItem(i * 9 + r.nextInt(8), loot[i]);
            }
            if (ether) {
                barrel.setItem(26, new ItemStack(ModItems.ETHER_SHARD, 1 + r.nextInt(2)));
            }
            barrel.setChanged();
        }
    }

    BlockPos front() {
        return o.offset(0, 0, 5);
    }
}
