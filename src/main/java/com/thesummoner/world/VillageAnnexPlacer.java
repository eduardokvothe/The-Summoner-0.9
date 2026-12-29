package com.thesummoner.world;

import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.TheSummonerMod;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

import static com.thesummoner.world.AnnexSite.*;
import static com.thesummoner.world.AnnexBuilder.*;
import static com.thesummoner.world.AnnexResidents.*;
import static com.thesummoner.world.AnnexRepair.*;

/**
 * Acrescenta a cada vila um gabinete de demonologia e, quando o terreno permite,
 * uma guarnição contra incursões Orcs.
 */
public final class VillageAnnexPlacer {

    public static final String ELDER_TAG = "the_summoner_elder";
    private static final Map<String, PendingVillage> PENDING = new ConcurrentHashMap<>();
    private static int tick;

    private VillageAnnexPlacer() {
    }

    public static void register() {
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> {
            if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) {
                return;
            }
            for (var entry : chunk.getAllStarts().entrySet()) {
                if (StructureCompat.isSurfaceVillage(StructureCompat.holderOf(level, entry.getKey()))) {
                    queue(level, entry.getValue());
                }
            }
            int y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 8, 8);
            BlockPos sample = chunk.getPos().getMiddleBlockPosition(y);
            queue(level, level.structureManager().getStructureWithPieceAt(sample, StructureCompat::isSurfaceVillage));
        });

        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> PENDING.clear());

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tick++;
            if (tick % 40 != 0 || PENDING.isEmpty()) {
                return;
            }
            for (Map.Entry<String, PendingVillage> entry : PENDING.entrySet()) {
                PendingVillage pending = entry.getValue();
                if (pending.level.getServer() != server) {
                    continue;
                }
                if (tryFurnish(pending.level, entry.getKey(), pending)) {
                    PENDING.remove(entry.getKey());
                } else {
                    pending.attempts++;
                    if (pending.attempts > 30) {
                        PENDING.remove(entry.getKey());
                    }
                }
            }
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !(entity instanceof Villager villager)) {
                return InteractionResult.PASS;
            }
            if (!villager.entityTags().contains(ELDER_TAG)) {
                return InteractionResult.PASS;
            }
            serverPlayer.sendSystemMessage(Component.translatable("dialog.the_summoner.village_elder"));
            if (SummonerDataManager.villageHasVocansMap(villager.blockPosition(), serverPlayer.level())) {
                serverPlayer.sendSystemMessage(Component.translatable("dialog.the_summoner.village_elder_map"));
            }
            com.thesummoner.academy.BountyBoard.talkElder(serverPlayer);
            return InteractionResult.SUCCESS;
        });
    }

    private static void queue(ServerLevel level, StructureStart start) {
        if (start == null || start.getPieces().isEmpty()) {
            return;
        }
        String key = villageKey(level, start);
        if (SummonerDataManager.isVillageFurnished(key)) {
            return;
        }
        BlockPos center = start.getBoundingBox().getCenter();
        PENDING.putIfAbsent(key, new PendingVillage(level, start.getBoundingBox(),
                start.getChunkPos().getMiddleBlockPosition(center.getY())));
    }

    private static boolean tryFurnish(ServerLevel level, String key, PendingVillage pending) {
        if (SummonerDataManager.isVillageFurnished(key)) {
            return true;
        }
        SummonerDataManager.AnnexRecord old = SummonerDataManager.furnishedRecord(key);
        if (old != null && old.style() == 3) {
            return repairAnnexes(level, key, old);
        }
        if (old != null && old.style() < 3) {
            BlockPos oldOrigin = new BlockPos(old.x(), old.y(), old.z());
            if (!areaLoaded(level, oldOrigin.getX() - 2, oldOrigin.getZ() - 2, STUDY + 4, STUDY + 4)) {
                return false;
            }
            BlockPos elderOrigin = oldOrigin;
            if (old.style() < 2) {
                rebuildElderHouse(level, oldOrigin, old.hasMap());
                elderOrigin = oldOrigin.offset(-1, 0, -1);
            } else {
                clearElderPorch(level, elderOrigin);
            }
            rebuildNearbyGarrison(level, elderOrigin);
            SummonerDataManager.markVillageFurnished(key, old.hasMap(), elderOrigin);
            TheSummonerMod.LOGGER.info("Anexos de Hominum atualizados na vila {}", key);
            return true;
        }
        BlockPos elderSite = findSite(level, pending.box, pending.anchor, 0, STUDY);
        if (elderSite == null) {
            return false;
        }
        BlockPos elderPos = elderSite.offset(4, 1, 4);
        BlockPos biomePos = elderSite;
        int ax = pending.anchor.getX();
        int az = pending.anchor.getZ();
        if (level.getChunkSource().getChunkNow(ax >> 4, az >> 4) != null) {
            BlockPos villagePos = new BlockPos(ax, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ax, az), az);
            var villageBiome = level.getBiome(villagePos);
            if (villageBiome.is(net.minecraft.world.level.biome.Biomes.CHERRY_GROVE)
                    || villageBiome.is(net.minecraft.world.level.biome.Biomes.MUSHROOM_FIELDS)
                    || villageBiome.is(BiomeTags.IS_JUNGLE)) {
                biomePos = villagePos;
            }
        }
        Palette palette = paletteFor(level, biomePos);
        buildElderHouse(level, elderSite, palette);
        boolean map = level.getRandom().nextFloat() < 0.40F;
        fillElderChest(level, elderSite.offset(2, 1, 2), map);
        spawnElder(level, elderPos, biomePos == elderSite ? elderPos : biomePos);

        BlockPos garrisonSite = findSite(level, pending.box, elderSite, 12, GARRISON);
        if (garrisonSite != null) {
            buildGarrison(level, garrisonSite, palette);
            fillGarrisonChest(level, garrisonSite.offset(2, 1, 2));
            spawnGuard(level, garrisonSite.offset(3, 1, 4));
            spawnGuard(level, garrisonSite.offset(5, 1, 4));
        }

        SummonerDataManager.markVillageFurnished(key, map && chestHasMap(level, elderSite.offset(2, 1, 2)), elderSite);
        TheSummonerMod.LOGGER.info("Anexos de Hominum erguidos na vila {}", key);
        return true;
    }

    private static String villageKey(ServerLevel level, StructureStart start) {
        BlockPos center = start.getBoundingBox().getCenter();
        return level.dimension().identifier() + "@" + center.getX() + "," + center.getZ();
    }

    private static final class PendingVillage {
        private final ServerLevel level;
        private final BoundingBox box;
        private final BlockPos anchor;
        private int attempts;

        private PendingVillage(ServerLevel level, BoundingBox box, BlockPos anchor) {
            this.level = level;
            this.box = box;
            this.anchor = anchor;
        }
    }
}
