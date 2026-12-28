package com.thesummoner.world;

import com.thesummoner.TheSummonerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Reconhecimento de vilas de outros mods e checagem de sobreposição com estruturas do mundo. */
public final class StructureCompat {

    public static final TagKey<Structure> MODDED_VILLAGES = TagKey.create(Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "modded_villages"));
    public static final TagKey<Structure> UNDERGROUND_VILLAGES = TagKey.create(Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "underground_villages"));

    private StructureCompat() {
    }

    public static boolean isSurface(Structure structure) {
        GenerationStep.Decoration step = structure.step();
        return step == GenerationStep.Decoration.SURFACE_STRUCTURES
                || step == GenerationStep.Decoration.LOCAL_MODIFICATIONS;
    }

    public static boolean isUndergroundVillage(Holder<Structure> holder) {
        if (holder.is(UNDERGROUND_VILLAGES)) {
            return true;
        }
        return looksLikeModdedVillage(holder) && !isSurface(holder.value());
    }

    public static boolean isSurfaceVillage(Holder<Structure> holder) {
        if (holder.is(UNDERGROUND_VILLAGES)) {
            return false;
        }
        if (holder.is(StructureTags.VILLAGE) || holder.is(MODDED_VILLAGES)) {
            return isSurface(holder.value());
        }
        return looksLikeModdedVillage(holder) && isSurface(holder.value());
    }

    private static boolean looksLikeModdedVillage(Holder<Structure> holder) {
        var key = holder.unwrapKey();
        if (key.isEmpty()) {
            return false;
        }
        Identifier id = key.get().identifier();
        if ("minecraft".equals(id.getNamespace()) || TheSummonerMod.MOD_ID.equals(id.getNamespace())) {
            return false;
        }
        String path = id.getPath();
        int slash = path.lastIndexOf('/');
        if (slash >= 0) {
            path = path.substring(slash + 1);
        }
        return path.equals("village") || path.startsWith("village_") || path.endsWith("_village");
    }

    public static Holder<Structure> holderOf(ServerLevel level, Structure structure) {
        Registry<Structure> registry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        return registry.wrapAsHolder(structure);
    }

    /** Estruturas de superfície cujas peças passam pelos chunks carregados ao redor do ponto. */
    public static List<StructureStart> surfaceStartsNear(ServerLevel level, int x, int z, int chunkRadius) {
        List<StructureStart> starts = new ArrayList<>();
        Set<StructureStart> seen = new HashSet<>();
        int cx = x >> 4;
        int cz = z >> 4;
        for (int dx = -chunkRadius; dx <= chunkRadius; dx++) {
            for (int dz = -chunkRadius; dz <= chunkRadius; dz++) {
                ChunkAccess chunk = level.getChunkSource().getChunkNow(cx + dx, cz + dz);
                if (chunk == null || chunk.getAllReferences().isEmpty()) {
                    continue;
                }
                for (StructureStart start : level.structureManager().startsForStructure(cx + dx, cz + dz, StructureCompat::isSurface)) {
                    if (!start.getPieces().isEmpty() && seen.add(start)) {
                        starts.add(start);
                    }
                }
            }
        }
        return starts;
    }

    /** Se algum pedaço de estrutura de superfície ocupa o retângulo informado. */
    public static boolean overlapsPiece(List<StructureStart> starts, BoundingBox area) {
        for (StructureStart start : starts) {
            if (!near(start.getBoundingBox(), area)) {
                continue;
            }
            for (StructurePiece piece : start.getPieces()) {
                if (near(piece.getBoundingBox(), area)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean near(BoundingBox box, BoundingBox area) {
        return box.intersects(area.minX(), area.minY() - 8, area.minZ(), area.maxX(), area.maxY() + 8, area.maxZ());
    }

    /** Se o ponto cai dentro da área de uma vila de superfície ou sobre outra estrutura. */
    public static boolean blocksExpeditionSite(ServerLevel level, BlockPos origin, int radius) {
        BoundingBox area = new BoundingBox(origin.getX() - radius - 4, origin.getY() - 4, origin.getZ() - radius - 4,
                origin.getX() + radius + 4, origin.getY() + 12, origin.getZ() + radius + 4);
        List<StructureStart> starts = surfaceStartsNear(level, origin.getX(), origin.getZ(), 2);
        for (StructureStart start : starts) {
            if (isSurfaceVillage(holderOf(level, start.getStructure()))
                    && start.getBoundingBox().intersects(area.minX() - 12, area.minZ() - 12, area.maxX() + 12, area.maxZ() + 12)) {
                return true;
            }
        }
        return overlapsPiece(starts, area);
    }

    public static boolean insideUndergroundVillage(ServerLevel level, BlockPos pos) {
        ChunkAccess chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) {
            return false;
        }
        for (var entry : chunk.getAllReferences().entrySet()) {
            if (entry.getValue().isEmpty() || !isUndergroundVillage(holderOf(level, entry.getKey()))) {
                continue;
            }
            for (long packed : entry.getValue()) {
                ChunkAccess startChunk = level.getChunkSource().getChunkNow(
                        net.minecraft.world.level.ChunkPos.getX(packed), net.minecraft.world.level.ChunkPos.getZ(packed));
                if (startChunk == null) {
                    // Sem acesso ao início da estrutura, a profundidade do baú decide.
                    if (pos.getY() < level.getSeaLevel() - 32) {
                        return true;
                    }
                    continue;
                }
                StructureStart start = startChunk.getStartForStructure(entry.getKey());
                if (start != null && !start.getPieces().isEmpty() && start.getBoundingBox().isInside(pos)) {
                    return true;
                }
            }
        }
        return false;
    }
}
