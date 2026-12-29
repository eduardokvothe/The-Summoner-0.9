package com.thesummoner.client;

import com.thesummoner.data.BoundDemon;
import com.thesummoner.network.SyncSummonerProfilePayload;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ClientSummonerCache {

    private static int fulfilmentLevel = 5;
    private static int xpPoints = 0;
    private static int mana = 0;
    private static int maxMana = 0;
    private static boolean manaShield = false;

    private static final List<BoundDemon> BOUND_DEMONS = new ArrayList<>();
    private static final Set<String> DISCOVERED_SPECIES = new LinkedHashSet<>();
    private static int academyRank = 0;
    private static int academyArenaWins = 0;
    private static int tournamentWins = 0;
    private static boolean tournamentChampion = false;
    private static final List<String> COMPLETED_MISSIONS = new ArrayList<>();
    private static final List<String> ACTIVE_MISSIONS = new ArrayList<>();
    private static final Map<String, Integer> MISSION_PROGRESS = new LinkedHashMap<>();

    public static void reset() {
        fulfilmentLevel = 5;
        xpPoints = 0;
        mana = 0;
        maxMana = 0;
        manaShield = false;
        BOUND_DEMONS.clear();
        DISCOVERED_SPECIES.clear();
        academyRank = 0;
        academyArenaWins = 0;
        tournamentWins = 0;
        tournamentChampion = false;
        COMPLETED_MISSIONS.clear();
        ACTIVE_MISSIONS.clear();
        MISSION_PROGRESS.clear();
    }

    public static void update(SyncSummonerProfilePayload payload) {
        fulfilmentLevel = payload.fulfilmentLevel();
        xpPoints = payload.xpPoints();
        mana = payload.mana();
        maxMana = payload.maxMana();
        manaShield = payload.manaShield();

        BOUND_DEMONS.clear();
        BOUND_DEMONS.addAll(payload.boundDemons());

        DISCOVERED_SPECIES.clear();
        DISCOVERED_SPECIES.addAll(payload.discoveredSpecies());
        academyRank = payload.academyRank();
        academyArenaWins = payload.academyArenaWins();
        tournamentWins = payload.tournamentWins();
        tournamentChampion = payload.tournamentChampion();
        COMPLETED_MISSIONS.clear();
        COMPLETED_MISSIONS.addAll(payload.completedMissions());
        ACTIVE_MISSIONS.clear();
        ACTIVE_MISSIONS.addAll(payload.activeMissions());
        MISSION_PROGRESS.clear();
        for (int i = 0; i < payload.missionProgressKeys().size(); i++) {
            MISSION_PROGRESS.put(payload.missionProgressKeys().get(i), payload.missionProgressValues().get(i));
        }
        for (BoundDemon d : BOUND_DEMONS) {
            if (d.getSpecies() != null) {
                DISCOVERED_SPECIES.add(d.getSpecies());
            }
        }
    }

    public static int getFulfilmentLevel() { return fulfilmentLevel; }
    public static int getXpPoints() { return xpPoints; }
    public static int getMana() { return mana; }
    public static int getMaxMana() { return maxMana; }
    public static boolean isManaShield() { return manaShield; }

    public static boolean hasDemon() {
        return !BOUND_DEMONS.isEmpty();
    }

    public static List<BoundDemon> getBoundDemons() {
        return List.copyOf(BOUND_DEMONS);
    }

    public static int getDemonCount() {
        return BOUND_DEMONS.size();
    }

    @Nullable
    public static BoundDemon getDemon(int index) {
        if (index < 0 || index >= BOUND_DEMONS.size()) return null;
        return BOUND_DEMONS.get(index);
    }

    public static int getUsedFulfilment() {
        int total = 0;
        for (BoundDemon d : BOUND_DEMONS) {
            total += d.getDemonClass();
        }
        return total;
    }

    public static int getRemainingFulfilment() {
        return Math.max(0, fulfilmentLevel - getUsedFulfilment());
    }

    public static int getInfusedLesserMiteCount() {
        int count = 0;
        for (BoundDemon d : BOUND_DEMONS) {
            if (d.isInfused() && com.thesummoner.demon.DemonSpecies.LESSER_MITE.is(d.getSpecies())) {
                count++;
            }
        }
        return count;
    }

    public static boolean isDiscovered(String speciesId) {
        return DISCOVERED_SPECIES.contains(speciesId);
    }

    public static int getDiscoveredCount() {
        return DISCOVERED_SPECIES.size();
    }

    public static int getAcademyRank() {
        return academyRank;
    }

    public static int getAcademyArenaWins() {
        return academyArenaWins;
    }

    public static int getTournamentWins() {
        return tournamentWins;
    }

    public static boolean isTournamentChampion() {
        return tournamentChampion;
    }

    public static boolean hasCompleted(String missionId) {
        return COMPLETED_MISSIONS.contains(missionId);
    }

    public static boolean isMissionActive(String missionId) {
        return ACTIVE_MISSIONS.contains(missionId);
    }

    public static int progressOf(String missionId) {
        return MISSION_PROGRESS.getOrDefault(missionId, 0);
    }

    public static List<String> getActiveMissions() {
        return List.copyOf(ACTIVE_MISSIONS);
    }

    public static int getCompletedMissionCount() {
        return COMPLETED_MISSIONS.size();
    }
}
