package com.thesummoner.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thesummoner.TheSummonerMod;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Espalhamento aleatório que também se afasta de vilas de superfície adicionadas por outros mods. */
public final class VillageAvoidingPlacement extends RandomSpreadStructurePlacement {

    public static final MapCodec<VillageAvoidingPlacement> CODEC = RecordCodecBuilder.mapCodec(instance ->
            placementCodec(instance).and(instance.group(
                    Codec.intRange(1, 4096).fieldOf("spacing").forGetter(RandomSpreadStructurePlacement::spacing),
                    Codec.intRange(0, 4096).fieldOf("separation").forGetter(RandomSpreadStructurePlacement::separation),
                    RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR)
                            .forGetter(RandomSpreadStructurePlacement::spreadType)
            )).apply(instance, VillageAvoidingPlacement::new));

    private static final int AVOID_CHUNKS = 6;
    private static final Identifier VANILLA_VILLAGES = Identifier.fromNamespaceAndPath("minecraft", "villages");
    private static final Map<ChunkGeneratorStructureState, Context> CONTEXTS = new ConcurrentHashMap<>();
    private static final Map<ChunkGeneratorStructureState, List<ForeignVillage>> FOREIGN = new ConcurrentHashMap<>();

    private VillageAvoidingPlacement(Vec3i offset, FrequencyReductionMethod reduction, float frequency, int salt,
                                     Optional<ExclusionZone> exclusion, int spacing, int separation, RandomSpreadType spreadType) {
        super(offset, reduction, frequency, salt, exclusion, spacing, Math.min(separation, spacing - 1), spreadType);
    }

    public static void register() {
        Registry.register(BuiltInRegistries.STRUCTURE_PLACEMENT,
                Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "village_avoiding_spread"), CODEC);
        ServerLevelEvents.LOAD.register((server, level) -> {
            var source = level.getChunkSource();
            CONTEXTS.put(source.getGeneratorState(), new Context(source.getGenerator(),
                    LevelHeightAccessor.create(level.getMinY(), level.getHeight())));
        });
        ServerLevelEvents.UNLOAD.register((server, level) -> {
            ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
            CONTEXTS.remove(state);
            FOREIGN.remove(state);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            CONTEXTS.clear();
            FOREIGN.clear();
        });
    }

    @Override
    public boolean applyInteractionsWithOtherStructures(ChunkGeneratorStructureState state, int x, int z) {
        if (!super.applyInteractionsWithOtherStructures(state, x, z)) {
            return false;
        }
        List<ForeignVillage> villages = FOREIGN.computeIfAbsent(state, VillageAvoidingPlacement::scan);
        if (villages.isEmpty()) {
            return true;
        }
        Context context = CONTEXTS.get(state);
        NoiseBiomeResolver resolver = null;
        for (ForeignVillage village : villages) {
            ChunkPos candidate = nearbyCandidate(village.placement, state, x, z);
            if (candidate == null) {
                continue;
            }
            if (context == null) {
                if (sharesBiome(state, village)) {
                    return false;
                }
                continue;
            }
            if (resolver == null) {
                resolver = context.generator.getBiomeSource().createUncachedResolver(state.randomState());
            }
            int blockX = candidate.getMiddleBlockX();
            int blockZ = candidate.getMiddleBlockZ();
            int height = context.generator.getFirstOccupiedHeight(blockX, blockZ, Heightmap.Types.WORLD_SURFACE_WG,
                    context.heights, state.randomState());
            if (matches(village, resolver, blockX, height, blockZ)) {
                return false;
            }
        }
        return true;
    }

    private static boolean matches(ForeignVillage village, NoiseBiomeResolver resolver, int x, int y, int z) {
        Holder<Biome> biome = resolver.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z));
        for (Structure structure : village.structures) {
            if (structure.biomes().contains(biome)) {
                return true;
            }
        }
        return false;
    }

    private static ChunkPos nearbyCandidate(StructurePlacement placement, ChunkGeneratorStructureState state, int x, int z) {
        if (placement instanceof RandomSpreadStructurePlacement spread) {
            int spacing = spread.spacing();
            int minRegionX = Math.floorDiv(x - AVOID_CHUNKS, spacing);
            int maxRegionX = Math.floorDiv(x + AVOID_CHUNKS, spacing);
            int minRegionZ = Math.floorDiv(z - AVOID_CHUNKS, spacing);
            int maxRegionZ = Math.floorDiv(z + AVOID_CHUNKS, spacing);
            for (int rx = minRegionX; rx <= maxRegionX; rx++) {
                for (int rz = minRegionZ; rz <= maxRegionZ; rz++) {
                    ChunkPos pos = spread.getPotentialStructureChunk(state.getLevelSeed(), rx * spacing, rz * spacing);
                    if (pos.getChessboardDistance(x, z) <= AVOID_CHUNKS && spread.isStructureChunk(state, pos.x(), pos.z())) {
                        return pos;
                    }
                }
            }
            return null;
        }
        for (int dx = -AVOID_CHUNKS; dx <= AVOID_CHUNKS; dx++) {
            for (int dz = -AVOID_CHUNKS; dz <= AVOID_CHUNKS; dz++) {
                if (placement.isStructureChunk(state, x + dx, z + dz)) {
                    return new ChunkPos(x + dx, z + dz);
                }
            }
        }
        return null;
    }

    private boolean sharesBiome(ChunkGeneratorStructureState state, ForeignVillage village) {
        for (Holder<StructureSet> set : state.possibleStructureSets()) {
            if (set.value().placement() != this) {
                continue;
            }
            for (StructureSet.StructureSelectionEntry entry : set.value().structures()) {
                for (Holder<Biome> biome : entry.structure().value().biomes()) {
                    for (Structure other : village.structures) {
                        if (other.biomes().contains(biome)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static List<ForeignVillage> scan(ChunkGeneratorStructureState state) {
        List<ForeignVillage> found = new ArrayList<>();
        for (Holder<StructureSet> holder : state.possibleStructureSets()) {
            StructureSet set = holder.value();
            if (holder.is(VANILLA_VILLAGES) || set.placement() instanceof VillageAvoidingPlacement) {
                continue;
            }
            List<Structure> structures = new ArrayList<>();
            for (StructureSet.StructureSelectionEntry entry : set.structures()) {
                if (StructureCompat.isSurfaceVillage(entry.structure())) {
                    structures.add(entry.structure().value());
                }
            }
            if (!structures.isEmpty()) {
                found.add(new ForeignVillage(set.placement(), List.copyOf(structures)));
            }
        }
        return List.copyOf(found);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public MapCodec<RandomSpreadStructurePlacement> codec() {
        return (MapCodec) CODEC;
    }

    private record ForeignVillage(StructurePlacement placement, List<Structure> structures) {
    }

    private record Context(ChunkGenerator generator, LevelHeightAccessor heights) {
    }
}
