package com.thesummoner.world;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.academy.AcademyArena;
import com.thesummoner.entity.ScholarEntity;
import com.thesummoner.registry.ModEntities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Mantém os postos de Vocans ocupados e reconhece biblioteca e arena. */
public final class VocansCampus {

    private static final ResourceKey<Structure> VOCANS = ResourceKey.create(
            Registries.STRUCTURE, Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "vocans_academy"));

    private static final Map<String, PendingAcademy> PENDING = new ConcurrentHashMap<>();
    private static int tick;

    private VocansCampus() {
    }

    public static void register() {
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> {
            if (level.dimension() != Level.OVERWORLD) {
                return;
            }
            int y = chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 8, 8);
            BlockPos sample = chunk.getPos().getMiddleBlockPosition(y);
            StructureStart start = structureAt(level, sample);
            if (start == null || start.getPieces().isEmpty()) {
                return;
            }
            BlockPos origin = new BlockPos(start.getBoundingBox().minX(), start.getBoundingBox().minY(), start.getBoundingBox().minZ());
            String key = level.dimension().identifier() + "@" + origin.getX() + "," + origin.getZ();
            PENDING.putIfAbsent(key, new PendingAcademy(level, origin));
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tick++;
            for (ServerLevel level : server.getAllLevels()) {
                if (tick % 10 == 0) {
                    AcademyArena.tick(level);
                    com.thesummoner.academy.AcademyTournament.tick(level);
                }
            }
            if (tick % 40 != 0 || PENDING.isEmpty()) {
                return;
            }
            for (Map.Entry<String, PendingAcademy> entry : PENDING.entrySet()) {
                PendingAcademy pending = entry.getValue();
                if (pending.level.getServer() != server) {
                    continue;
                }
                if (ensureFaculty(pending.level, pending.origin)) {
                    PENDING.remove(entry.getKey());
                } else {
                    pending.attempts++;
                    if (pending.attempts > 40) {
                        PENDING.remove(entry.getKey());
                    }
                }
            }
        });
    }

    public static boolean isInLibrary(ServerPlayer player) {
        BlockPos origin = academyOrigin(player.level() instanceof ServerLevel level ? level : null, player.blockPosition());
        if (origin == null) {
            return false;
        }
        BlockPos rel = player.blockPosition().offset(-origin.getX(), -origin.getY(), -origin.getZ());
        return rel.getX() >= 30 && rel.getX() <= 42 && rel.getZ() >= 8 && rel.getZ() <= 28 && rel.getY() >= 1 && rel.getY() <= 10;
    }

    public static boolean isInArena(ServerPlayer player, BlockPos origin) {
        BlockPos rel = player.blockPosition().offset(-origin.getX(), -origin.getY(), -origin.getZ());
        return rel.getX() >= 14 && rel.getX() <= 32 && rel.getZ() >= 3 && rel.getZ() <= 18 && rel.getY() >= 0 && rel.getY() <= 8;
    }

    @Nullable
    public static BlockPos academyOrigin(@Nullable ServerLevel level, BlockPos pos) {
        if (level == null) {
            return null;
        }
        StructureStart start = structureAt(level, pos);
        if (start == null || start.getPieces().isEmpty()) {
            return null;
        }
        return new BlockPos(start.getBoundingBox().minX(), start.getBoundingBox().minY(), start.getBoundingBox().minZ());
    }

    @Nullable
    private static StructureStart structureAt(ServerLevel level, BlockPos pos) {
        Structure structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(VOCANS);
        if (structure == null) {
            return null;
        }
        StructureStart start = level.structureManager().getStructureWithPieceAt(pos.getX(), pos.getY(), pos.getZ(), structure);
        if (start != null && !start.getPieces().isEmpty()) {
            return start;
        }
        return level.structureManager().getStructureWithPieceAt(pos.getX(), 64, pos.getZ(), structure);
    }

    private static boolean ensureFaculty(ServerLevel level, BlockPos origin) {
        if (!level.getChunkSource().hasChunk((origin.getX() + 23) >> 4, (origin.getZ() + 23) >> 4)) {
            return false;
        }
        placeIfMissing(level, origin, "provost_scipio", 23, 2, 23);
        placeIfMissing(level, origin, "captain_lovett", 14, 2, 28);
        placeIfMissing(level, origin, "captain_arcturus", 20, 2, 31);
        placeIfMissing(level, origin, "major_goodwin", 31, 2, 28);
        placeIfMissing(level, origin, "sir_caulder", 23, 2, 13);
        com.thesummoner.world.WorldExpeditionPlacer.spawnNpc(level, origin.offset(26, 2, 20), "vocans_quartermaster");
        return true;
    }

    private static void placeIfMissing(ServerLevel level, BlockPos origin, String name, int x, int y, int z) {
        BlockPos post = origin.offset(x, y, z);
        AABB box = new AABB(post).inflate(6.0D);
        var type = ModEntities.SCHOLARS.get(name);
        if (type == null) {
            return;
        }
        for (Entity entity : level.getEntities((Entity) null, box, e -> e.getType() == type)) {
            return;
        }
        ScholarEntity scholar = type.create(level, EntitySpawnReason.STRUCTURE);
        if (scholar == null) {
            return;
        }
        scholar.setPos(post.getX() + 0.5D, post.getY(), post.getZ() + 0.5D);
        scholar.setCustomName(Component.translatable("entity.the_summoner." + name));
        scholar.setCustomNameVisible(true);
        scholar.setPersistenceRequired();
        level.addFreshEntity(scholar);
    }

    private static final class PendingAcademy {
        private final ServerLevel level;
        private final BlockPos origin;
        private int attempts;

        private PendingAcademy(ServerLevel level, BlockPos origin) {
            this.level = level;
            this.origin = origin;
        }
    }
}
