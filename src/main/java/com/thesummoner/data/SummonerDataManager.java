package com.thesummoner.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.thesummoner.TheSummonerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SummonerDataManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<UUID, SummonerProfile> PROFILES = new ConcurrentHashMap<>();
    private static final Set<String> CLAIMED_VILLAGES = ConcurrentHashMap.newKeySet();
    private static final Map<String, AnnexRecord> FURNISHED_VILLAGES = new ConcurrentHashMap<>();
    private static Path storageDir;

    public record AnnexRecord(boolean hasMap, int x, int y, int z, int style) {
        public AnnexRecord(boolean hasMap, int x, int y, int z) {
            this(hasMap, x, y, z, 0);
        }
    }

    public static void loadServer(MinecraftServer server) {
        PROFILES.clear();
        CLAIMED_VILLAGES.clear();
        storageDir = server.getWorldPath(LevelResource.ROOT).resolve("the_summoner");
        try {
            Files.createDirectories(storageDir);
        } catch (IOException e) {
            TheSummonerMod.LOGGER.error("Falha ao criar pasta de dados de The Summoner", e);
        }
        loadClaimedVillages();
        loadFurnishedVillages();
    }

    private static void loadClaimedVillages() {
        if (storageDir == null) return;
        Path file = storageDir.resolve("claimed_villages.json");
        if (Files.exists(file)) {
            try {
                String json = Files.readString(file);
                Type listType = new TypeToken<List<String>>() {}.getType();
                List<String> loaded = GSON.fromJson(json, listType);
                if (loaded != null) {
                    CLAIMED_VILLAGES.addAll(loaded);
                }
            } catch (Exception e) {
                TheSummonerMod.LOGGER.error("Erro ao ler claimed_villages.json", e);
            }
        }
    }

    public static synchronized boolean tryClaimVillage(ResourceKey<Level> dimension, BlockPos villageCenter) {
        String key = dimension.identifier().toString()
                + "@" + villageCenter.getX() + "," + villageCenter.getY() + "," + villageCenter.getZ();
        if (CLAIMED_VILLAGES.add(key)) {
            saveClaimedVillages();
            return true;
        }
        return false;
    }

    public static synchronized void saveClaimedVillages() {
        if (storageDir == null) return;
        Path file = storageDir.resolve("claimed_villages.json");
        try {
            List<String> sorted = new ArrayList<>(CLAIMED_VILLAGES);
            sorted.sort(String::compareTo);
            Files.writeString(file, GSON.toJson(sorted));
        } catch (IOException e) {
            TheSummonerMod.LOGGER.error("Erro ao salvar claimed_villages.json", e);
        }
    }

    public static boolean isVillageFurnished(String key) {
        AnnexRecord record = FURNISHED_VILLAGES.get(key);
        return record != null && record.style() >= 4;
    }

    public static AnnexRecord furnishedRecord(String key) {
        return FURNISHED_VILLAGES.get(key);
    }

    public static synchronized void markVillageFurnished(String key, boolean hasMap, BlockPos elderHouse) {
        FURNISHED_VILLAGES.put(key, new AnnexRecord(hasMap, elderHouse.getX(), elderHouse.getY(), elderHouse.getZ(), 4));
        saveFurnishedVillages();
    }

    public static boolean villageHasVocansMap(BlockPos near, net.minecraft.world.level.Level level) {
        String prefix = level.dimension().identifier() + "@";
        for (Map.Entry<String, AnnexRecord> entry : FURNISHED_VILLAGES.entrySet()) {
            if (!entry.getKey().startsWith(prefix) || !entry.getValue().hasMap()) {
                continue;
            }
            AnnexRecord record = entry.getValue();
            if (near.distSqr(new BlockPos(record.x(), record.y(), record.z())) <= 48 * 48) {
                return true;
            }
        }
        return false;
    }

    private static void loadFurnishedVillages() {
        FURNISHED_VILLAGES.clear();
        if (storageDir == null) return;
        Path file = storageDir.resolve("village_annexes.json");
        if (!Files.exists(file)) return;
        try {
            Type type = new TypeToken<Map<String, AnnexRecord>>() {}.getType();
            Map<String, AnnexRecord> loaded = GSON.fromJson(Files.readString(file), type);
            if (loaded != null) {
                FURNISHED_VILLAGES.putAll(loaded);
            }
        } catch (Exception e) {
            TheSummonerMod.LOGGER.error("Erro ao ler village_annexes.json", e);
        }
    }

    private static void saveFurnishedVillages() {
        if (storageDir == null) return;
        try {
            Files.writeString(storageDir.resolve("village_annexes.json"), GSON.toJson(FURNISHED_VILLAGES));
        } catch (IOException e) {
            TheSummonerMod.LOGGER.error("Erro ao salvar village_annexes.json", e);
        }
    }

    public static SummonerProfile getProfile(UUID playerUuid) {
        return PROFILES.computeIfAbsent(playerUuid, SummonerDataManager::loadFromDisk);
    }

    @Nullable
    public static UUID findOwnerOfBoundEntity(@Nullable UUID entityUuid) {
        if (entityUuid == null) {
            return null;
        }
        for (Map.Entry<UUID, SummonerProfile> entry : PROFILES.entrySet()) {
            if (entry.getValue().findDemonByEntityUuid(entityUuid) != null) {
                return entry.getKey();
            }
        }
        return null;
    }

    private static SummonerProfile loadFromDisk(UUID playerUuid) {
        if (storageDir == null) {
            SummonerProfile fresh = new SummonerProfile();
            fresh.sanitizeAfterLoad();
            return fresh;
        }
        Path file = storageDir.resolve(playerUuid.toString() + ".json");
        if (Files.exists(file)) {
            try {
                String json = Files.readString(file);
                SummonerProfile loaded = GSON.fromJson(json, SummonerProfile.class);
                if (loaded != null) {
                    loaded.sanitizeAfterLoad();
                    return loaded;
                }
            } catch (Exception e) {
                TheSummonerMod.LOGGER.error("Erro ao ler perfil de Invocador para " + playerUuid, e);
            }
        }
        SummonerProfile fresh = new SummonerProfile();
        fresh.sanitizeAfterLoad();
        return fresh;
    }

    public static void saveProfile(UUID playerUuid) {
        if (storageDir == null) return;
        SummonerProfile profile = PROFILES.get(playerUuid);
        if (profile == null) return;

        Path file = storageDir.resolve(playerUuid.toString() + ".json");
        try {
            Files.writeString(file, GSON.toJson(profile));
        } catch (IOException e) {
            TheSummonerMod.LOGGER.error("Erro ao salvar perfil de Invocador para " + playerUuid, e);
        }
    }

    public static void saveAll() {
        for (UUID uuid : PROFILES.keySet()) {
            saveProfile(uuid);
        }
        saveClaimedVillages();
        saveFurnishedVillages();
    }
}
