package com.thesummoner.world;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jetbrains.annotations.Nullable;

/**
 * Localiza estruturas do mod para teste.
 * As de jigsaw usam a busca do jogo. As construidas no tick usam a mesma regra de geracao.
 */
public final class StructureLocate {

    public static final String[] KINDS = {
            "vocans", "jungle_camp", "savanna_camp", "orc_camp",
            "corcillum", "pyramid", "tower", "shrine", "ruin", "habitat"
    };

    private StructureLocate() {
    }

    public record Found(String kind, BlockPos pos, boolean confirmed) {
    }

    @Nullable
    public static Found find(ServerLevel level, BlockPos from, String kind) {
        return switch (kind) {
            case "vocans" -> jigsaw(level, from, "vocans", "on_vocans_maps");
            case "jungle_camp" -> jigsaw(level, from, "jungle_camp", "jungle_camp");
            case "savanna_camp" -> jigsaw(level, from, "savanna_camp", "savanna_camp");
            case "orc_camp" -> jigsaw(level, from, "orc_camp", "orc_camps");
            case "corcillum", "pyramid", "tower", "shrine", "ruin" -> expedition(level, from, kind);
            case "habitat" -> habitat(level, from);
            default -> null;
        };
    }

    @Nullable
    private static Found jigsaw(ServerLevel level, BlockPos from, String kind, String tag) {
        if (level.dimension() != Level.OVERWORLD) {
            return null;
        }
        TagKey<Structure> key = TagKey.create(Registries.STRUCTURE,
                Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, tag));
        BlockPos pos = level.findNearestMapStructure(key, from, 100, false);
        return pos == null ? null : new Found(kind, pos, true);
    }

    @Nullable
    private static Found expedition(ServerLevel level, BlockPos from, String kind) {
        boolean ether = "ruin".equals(kind);
        if (ether != (level.dimension() == EtherTravel.ETHER)) {
            return null;
        }
        if (!ether && level.dimension() != Level.OVERWORLD) {
            return null;
        }
        Found confirmed = nearestRecorded(level, from, kind);
        if (confirmed != null) {
            return confirmed;
        }
        int originCx = from.getX() >> 4;
        int originCz = from.getZ() >> 4;
        Found best = null;
        double bestDist = Double.MAX_VALUE;
        for (int radius = 0; radius <= 96; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue;
                    }
                    int cx = originCx + dx;
                    int cz = originCz + dz;
                    int x = (cx << 4) + 8;
                    int z = (cz << 4) + 8;
                    if (!matches(kind, x, z)) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(x, from.getY(), z);
                    boolean built = chunkReady(level, x, z) && marker(level, kind, x, z);
                    double dist = from.distSqr(pos);
                    if (built) {
                        return new Found(kind, surface(level, x, z), true);
                    }
                    if (dist < bestDist) {
                        bestDist = dist;
                        best = new Found(kind, pos, false);
                    }
                }
            }
            if (best != null && radius > 8) {
                return best;
            }
        }
        return best;
    }

    @Nullable
    private static Found nearestRecorded(ServerLevel level, BlockPos from, String kind) {
        Found best = null;
        double bestDist = Double.MAX_VALUE;
        for (WorldExpeditionPlacer.Landmark landmark : WorldExpeditionPlacer.landmarksNear(level, from.getX(), from.getZ(), 128)) {
            if (!kind.equals(landmark.kind())) {
                continue;
            }
            double dist = from.distSqr(landmark.pos());
            if (dist < bestDist) {
                bestDist = dist;
                best = new Found(kind, landmark.pos(), true);
            }
        }
        return best;
    }

    private static boolean matches(String kind, int x, int z) {
        return switch (kind) {
            case "tower" -> Math.floorMod(x * 31 + z * 17, 97) == 0;
            case "shrine" -> Math.floorMod(x * 13 + z * 29, 113) == 0
                    && Math.floorMod(x * 31 + z * 17, 97) != 0;
            case "corcillum" -> Math.floorMod(x * 41 + z * 11, 211) == 0;
            case "pyramid" -> Math.floorMod(x * 23 + z * 37, 173) == 0;
            case "ruin" -> Math.floorMod(x * 11 + z * 23, 73) == 0;
            default -> false;
        };
    }

    private static boolean marker(ServerLevel level, String kind, int x, int z) {
        BlockPos origin = surface(level, x, z);
        return switch (kind) {
            case "corcillum" -> CorcillumBuilder.present(level, origin);
            case "pyramid" -> OrcPyramidBuilder.present(level, origin);
            case "tower" -> level.getBlockState(origin).is(Blocks.COBBLED_DEEPSLATE);
            case "shrine" -> level.getBlockState(origin).is(ModBlocks.PENTACLE_STONE);
            case "ruin" -> level.getBlockState(origin.above()).is(ModBlocks.ETHER_CRYSTAL);
            default -> false;
        };
    }

    @Nullable
    private static Found habitat(ServerLevel level, BlockPos from) {
        if (level.dimension() != Level.OVERWORLD && level.dimension() != EtherTravel.ETHER) {
            return null;
        }
        long salt = level.dimension() == EtherTravel.ETHER ? 1L : 0L;
        int originCx = from.getX() >> 4;
        int originCz = from.getZ() >> 4;
        for (int radius = 0; radius <= 64; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue;
                    }
                    int x = ((originCx + dx) << 4) + 8;
                    int z = ((originCz + dz) << 4) + 8;
                    long hash = mix(level.getSeed() ^ (((long) x << 32) ^ (z & 0xFFFFFFFFL)));
                    long mod = level.dimension() == EtherTravel.ETHER ? 24L : 64L;
                    if (Math.floorMod(hash, mod) != 0) {
                        continue;
                    }
                    boolean built = DemonHabitats.hasHabitat(level, x, z);
                    return new Found("habitat", chunkReady(level, x, z) ? surface(level, x, z) : new BlockPos(x, from.getY(), z), built);
                }
            }
        }
        return null;
    }

    private static boolean chunkReady(ServerLevel level, int x, int z) {
        return level.getChunkSource().getChunkNow(x >> 4, z >> 4) != null;
    }

    private static BlockPos surface(ServerLevel level, int x, int z) {
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        return new BlockPos(x, y, z);
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }
}
