package com.thesummoner.world;

import com.thesummoner.demon.DemonSpecies;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Escolhe e ergue a moradia de cada especie. */
final class HabitatBuilder extends LairBuilder {
    HabitatBuilder(ServerLevel level, BlockPos origin, RandomSource random, Holder<Biome> biome, boolean ether) {
        super(level, origin, random, biome, ether);
    }

    BlockPos build(HabitatTable.Habitat habitat, String species) {
        return switch (habitat) {
            case DEN -> den(DemonSpecies.GORGON.is(species));
            case NEST -> nest();
            case BONES -> bones();
            case HIVE -> hive();
            case WEB -> web();
            case EMBERS -> embers();
            case MARSH -> marsh();
            case SHRINE -> shrine(species);
            case MEADOW -> meadow();
            case BURROW -> burrow();
            case HOLLOW -> hollow();
        };
    }

    /** Colmeia pendente de um tronco torto. */
    BlockPos hive() {
        clear(4, 8);
        for (int dy = 0; dy <= 5; dy++) {
            pillar(-2, dy, 0, log, Direction.Axis.Y);
        }
        for (int dx = -1; dx <= 1; dx++) {
            pillar(dx, 5, 0, log, Direction.Axis.X);
        }
        for (int dy = 1; dy <= 4; dy++) {
            int rad = dy == 1 || dy == 4 ? 1 : 2;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (dx + 1 <= -2 || dx * dx + dz * dz > rad * rad + 1) {
                        continue;
                    }
                    set(dx + 1, dy, dz, (dy + dx) % 2 == 0 ? Blocks.HONEYCOMB_BLOCK : Blocks.BEE_NEST);
                }
            }
        }
        set(1, 2, 2, Blocks.AIR);
        for (int i = 0; i < 10; i++) {
            int dx = r.nextInt(9) - 4;
            int dz = r.nextInt(9) - 4;
            if (level.getBlockState(o.offset(dx, 0, dz)).isAir() && !level.getBlockState(o.offset(dx, -1, dz)).isAir()) {
                if (!ether && !sandy) {
                    set(dx, -1, dz, Blocks.GRASS_BLOCK);
                    set(dx, 0, dz, r.nextBoolean() ? Blocks.POPPY : Blocks.DANDELION);
                }
            }
        }
        stash(-2, 0, 2, new ItemStack(Items.HONEYCOMB, 2 + r.nextInt(3)), new ItemStack(Items.HONEY_BOTTLE));
        return o.offset(0, 0, 4);
    }

    /** Teias esticadas entre troncos secos. */
    BlockPos web() {
        clear(5, 7);
        int[][] posts = {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
        for (int[] p : posts) {
            int h = 3 + r.nextInt(2);
            for (int dy = 0; dy < h; dy++) {
                pillar(p[0], dy, p[1], log, Direction.Axis.Y);
            }
        }
        for (int i = -2; i <= 2; i++) {
            pillar(i, 3, -3, log, Direction.Axis.X);
            pillar(-3, 3, i, log, Direction.Axis.Z);
            set(i, 2, -3, Blocks.COBWEB);
            set(i, 1, -3, Blocks.COBWEB);
            set(-3, 2, i, Blocks.COBWEB);
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if ((Math.abs(dx) == Math.abs(dz) || dx == 0 || dz == 0) && r.nextInt(4) != 0) {
                    set(dx, 3, dz, Blocks.COBWEB);
                }
            }
        }
        set(0, 0, 0, Blocks.BONE_BLOCK);
        set(0, 1, 0, Blocks.SKELETON_SKULL);
        set(-1, 1, -2, Blocks.COBWEB);
        set(-2, 1, 0, Blocks.COBWEB);
        stash(1, 0, -1, new ItemStack(Items.STRING, 4 + r.nextInt(4)), new ItemStack(Items.SPIDER_EYE, 2));
        return front();
    }

    /** Cratera chamuscada para os demônios de fogo. */
    BlockPos embers() {
        clear(5, 5);
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > 5.2) {
                    continue;
                }
                Block floor = d < 1.6 ? Blocks.SHROOMLIGHT : d < 2.6 ? Blocks.NETHERRACK
                        : r.nextInt(3) == 0 ? Blocks.BASALT : Blocks.BLACKSTONE;
                set(dx, -1, dz, floor);
                if (d > 4 && r.nextInt(3) == 0) {
                    set(dx, 0, dz, r.nextBoolean() ? Blocks.BASALT : Blocks.BLACKSTONE);
                }
            }
        }
        for (int[] p : new int[][]{{-3, -3}, {3, -2}, {-3, 2}}) {
            int h = 2 + r.nextInt(3);
            for (int dy = 0; dy < h; dy++) {
                pillar(p[0], dy, p[1], Blocks.BASALT, Direction.Axis.Y);
            }
        }
        pillar(0, 0, 0, Blocks.BASALT, Direction.Axis.Y);
        set(0, 1, 0, Blocks.GLOWSTONE);
        set(0, 2, 0, Blocks.BLACKSTONE_SLAB);
        scatterBones(3, 4);
        stash(2, 0, 1, new ItemStack(Items.COAL, 3 + r.nextInt(3)), new ItemStack(Items.BLAZE_POWDER));
        return o.offset(0, 0, 4);
    }

    /** Poça lamacenta cercada de pedras musgosas. */
    BlockPos marsh() {
        clear(5, 4);
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > 5.2) {
                    continue;
                }
                set(dx, -1, dz, Blocks.MUD);
                if (d < 3) {
                    set(dx, -3, dz, Blocks.MUD);
                    set(dx, -2, dz, Blocks.WATER);
                    set(dx, -1, dz, Blocks.WATER);
                    if (d < 2.2 && r.nextInt(5) == 0) {
                        set(dx, 0, dz, Blocks.LILY_PAD);
                    }
                } else if (d < 4.2) {
                    set(dx, -2, dz, Blocks.MUD);
                }
                if (d > 3.5 && r.nextInt(5) == 0) {
                    set(dx, 0, dz, Blocks.MOSSY_COBBLESTONE);
                }
            }
        }
        pillar(-4, 0, 0, Blocks.MANGROVE_LOG, Direction.Axis.Y);
        pillar(-4, 1, 0, Blocks.MANGROVE_LOG, Direction.Axis.Y);
        set(-4, 2, 0, Blocks.LANTERN);
        stash(4, 0, -1, new ItemStack(Items.COD, 3), new ItemStack(Items.LILY_PAD, 2));
        return o.offset(0, 0, 5);
    }

    /** Círculo de pedras para espíritos, luzes e colossos. */
    BlockPos shrine(String species) {
        clear(5, 7);
        boolean spirit = DemonSpecies.WRAITH.is(species);
        boolean wisp = DemonSpecies.WILL_O_THE_WISP.is(species);
        boolean desert = DemonSpecies.ANUBID.is(species);
        Block pillar = spirit ? Blocks.BLACKSTONE : wisp ? Blocks.MOSSY_COBBLESTONE : desert ? Blocks.CHISELED_SANDSTONE : Blocks.STONE;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 4) {
                    set(dx, -1, dz, desert ? Blocks.SANDSTONE : spirit ? Blocks.OBSIDIAN : Blocks.MOSSY_COBBLESTONE);
                }
            }
        }
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3.0;
            int dx = (int) Math.round(Math.cos(a) * 4);
            int dz = (int) Math.round(Math.sin(a) * 4);
            int h = 2 + r.nextInt(3);
            for (int dy = 0; dy < h; dy++) {
                set(dx, dy, dz, pillar);
            }
            if (spirit || wisp) {
                set(dx, h, dz, Blocks.SOUL_LANTERN);
            } else if (desert && i % 2 == 0) {
                set(dx, h, dz, Blocks.SKELETON_SKULL);
            }
        }
        if (spirit) {
            set(0, 0, 0, Blocks.CRYING_OBSIDIAN);
            set(0, 1, 0, Blocks.SOUL_LANTERN);
        } else if (wisp) {
            set(0, 0, 0, Blocks.SHROOMLIGHT);
        } else {
            set(0, 0, 0, pillar);
            set(0, 1, 0, pillar);
        }
        stash(1, 0, 1, new ItemStack(spirit || wisp ? Items.GLOWSTONE_DUST : Items.FLINT, 3),
                new ItemStack(desert ? Items.GOLD_NUGGET : Items.AMETHYST_SHARD, 2));
        return o.offset(0, 0, 3);
    }

    /** Campo de pasto com trilha pisada. */
    BlockPos meadow() {
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                if (dx * dx + dz * dz > 26) {
                    continue;
                }
                int g = ground(dx, dz);
                BlockState top = level.getBlockState(o.offset(dx, g - 1, dz));
                if (!top.is(BlockTags.DIRT) && !top.is(Blocks.GRASS_BLOCK)) {
                    continue;
                }
                if (Math.abs(dx) <= 1) {
                    set(dx, g - 1, dz, dead ? Blocks.SOUL_SOIL : Blocks.DIRT_PATH);
                    set(dx, g, dz, Blocks.AIR);
                    continue;
                }
                if (level.getBlockState(o.offset(dx, g, dz)).isAir() && r.nextInt(3) == 0) {
                    set(dx, g, dz, grass);
                }
            }
        }
        set(-3, ground(-3, 0), 0, Blocks.HAY_BLOCK);
        set(-2, ground(-2, 1), 1, Blocks.HAY_BLOCK);
        set(3, ground(3, -1), -1, rock);
        set(3, ground(3, 0), 0, rock);
        stash(4, ground(4, 2), 2, new ItemStack(Items.WHEAT, 4), new ItemStack(Items.RABBIT_HIDE, 2));
        return o;
    }
}
