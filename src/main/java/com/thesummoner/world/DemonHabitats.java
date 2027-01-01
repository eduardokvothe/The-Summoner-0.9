package com.thesummoner.world;

import com.thesummoner.entity.DemonEntity;
import com.thesummoner.entity.SummonableDemon;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.Queue;
import java.util.Set;

import static com.thesummoner.world.HabitatTable.*;
import static com.thesummoner.world.WildPacks.*;

/** Moradias dos demônios selvagens e bandos que circulam pelo Éter. */
public final class DemonHabitats {

    private record Site(ServerLevel level, int x, int z, int attempts) {
    }

    private static final Queue<Site> PENDING = new ConcurrentLinkedQueue<>();
    private static final LongOpenHashSet BUILT = new LongOpenHashSet();

    private static final Set<String> PREDATORS = Set.of("canid", "barghest", "wraith", "manticore", "felid",
            "lycan", "shrike", "vesp", "strix", "ahool", "nanaue", "oni", "gorgon", "wyvern", "drake", "dragon",
            "raiju", "kamaitachi", "wendigo", "minotaur", "nandi", "ifrit", "catoblepas");

    private DemonHabitats() {
    }

    public static boolean isPredator(String species) {
        return PREDATORS.contains(species.substring(species.indexOf(':') + 1));
    }

    public static void alertPack(ServerLevel level, DemonEntity member, LivingEntity attacker) {
        if (attacker instanceof net.minecraft.world.entity.player.Player player && player.isCreative()) {
            return;
        }
        if (attacker instanceof SummonableDemon other && other.getOwnerUUID() == null) {
            return;
        }
        for (DemonEntity mate : level.getEntitiesOfClass(DemonEntity.class, member.getBoundingBox().inflate(16.0D))) {
            if (mate != member && mate.getType() == member.getType() && mate.getOwnerUUID() == null
                    && !mate.isOrcBound() && !mate.isFrenzied() && mate.getTarget() == null) {
                mate.setTarget(attacker);
                mate.setLastHurtByMob(attacker);
            }
        }
    }

    public static void register() {
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> {
            if (!generated) {
                return;
            }
            int x = chunk.getPos().getMiddleBlockX();
            int z = chunk.getPos().getMiddleBlockZ();
            long hash = mix(level.getSeed() ^ (((long) x << 32) ^ (z & 0xFFFFFFFFL)));
            if (level.dimension() == EtherTravel.ETHER && Math.floorMod(hash, 24L) == 0) {
                PENDING.add(new Site(level, x, z, 0));
            } else if (level.dimension() == Level.OVERWORLD && Math.floorMod(hash, 64L) == 0) {
                PENDING.add(new Site(level, x, z, 0));
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int count = Math.min(PENDING.size(), 4);
            for (int i = 0; i < count; i++) {
                Site site = PENDING.poll();
                if (site == null) {
                    break;
                }
                ServerLevel level = site.level();
                if (level.getServer() != server) {
                    continue;
                }
                if (level.getChunkSource().getChunkNow(site.x() >> 4, site.z() >> 4) == null) {
                    if (site.attempts() < 200) {
                        PENDING.add(new Site(level, site.x(), site.z(), site.attempts() + 1));
                    }
                    continue;
                }
                buildHabitat(level, site.x(), site.z());
            }
            if (server.getTickCount() % 200 == 0) {
                ServerLevel ether = server.getLevel(EtherTravel.ETHER);
                if (ether != null && ether.getGameRules().get(GameRules.SPAWN_MOBS)) {
                    for (ServerPlayer player : ether.players()) {
                        if (!player.isSpectator()) {
                            roamPack(ether, player);
                        }
                    }
                }
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            PENDING.clear();
            BUILT.clear();
        });
    }

    public static boolean hasHabitat(ServerLevel level, int x, int z) {
        int cx = ((x >> 4) << 4) + 8;
        int cz = ((z >> 4) << 4) + 8;
        return BUILT.contains(BlockPos.asLong(cx, level.dimension() == EtherTravel.ETHER ? 1 : 0, cz));
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }

    private static void buildHabitat(ServerLevel level, int x, int z) {
        BlockPos origin = surface(level, x, z);
        if (!standable(level, origin)) {
            return;
        }
        long key = BlockPos.asLong(x, level.dimension() == EtherTravel.ETHER ? 1 : 0, z);
        if (BUILT.contains(key)) {
            return;
        }
        for (int[] o : new int[][]{{-4, 0}, {4, 0}, {0, -4}, {0, 4}}) {
            BlockPos edge = surface(level, x + o[0], z + o[1]);
            if (Math.abs(edge.getY() - origin.getY()) > 3 || !standable(level, edge)) {
                return;
            }
        }
        if (StructureCompat.blocksExpeditionSite(level, origin, 5)) {
            return;
        }
        RandomSource random = RandomSource.create(mix(level.getSeed() + x * 31L + z * 17L));
        boolean ether = level.dimension() == EtherTravel.ETHER;
        Holder<Biome> biome = level.getBiome(origin);
        Kind[] kinds = ether ? etherKinds(level, origin) : overworldKinds(biome);
        if (kinds.length == 0) {
            return;
        }
        Kind kind = kinds[random.nextInt(kinds.length)];
        // Evita misturar uma moradia com as outras estruturas pontuais do mod.
        if (occupiedByOurSite(level, origin)) {
            return;
        }
        BUILT.add(key);
        String species = pick(kind, random, level, origin);
        BlockPos spawn = new HabitatBuilder(level, origin, random, biome, ether).build(kind.habitat(), species);
        if (!level.getGameRules().get(GameRules.SPAWN_MOBS)) {
            return;
        }
        int size;
        if (ether) {
            size = 3 + random.nextInt(3);
        } else {
            int demonClass = classOf(species);
            size = demonClass >= 10 ? 1 : demonClass >= 7 ? 1 + random.nextInt(2) : 2 + random.nextInt(3);
        }
        spawnGroup(level, species, surface(level, spawn.getX(), spawn.getZ()), size, true);
    }

    private static boolean occupiedByOurSite(ServerLevel level, BlockPos origin) {
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int dy = -1; dy <= 3; dy++) {
                    BlockState state = level.getBlockState(origin.offset(dx, dy, dz));
                    if (state.is(Blocks.CHEST) || state.is(Blocks.COBBLED_DEEPSLATE) || state.is(Blocks.POLISHED_DEEPSLATE)
                            || state.is(Blocks.DEEPSLATE_BRICKS) || state.is(com.thesummoner.registry.ModBlocks.ETHER_ANCHOR)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
