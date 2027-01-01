package com.thesummoner.data;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SummonerProfile {

    public static final int MAX_DEMON_SLOTS = 6;

    private int fulfilmentLevel = 5;
    private int xpPoints = 0;
    private int mana = 0;
    private boolean manaShield = false;

    private List<BoundDemon> boundDemons = new ArrayList<>();
    private Set<String> discoveredSpecies = new LinkedHashSet<>();

    private int academyRank = AcademyCatalog.RANK_NONE;
    private List<String> completedMissions = new ArrayList<>();
    private List<String> activeMissions = new ArrayList<>();
    private Map<String, Integer> missionProgress = new LinkedHashMap<>();
    private int academyArenaWins = 0;
    private int tournamentWins = 0;
    private boolean tournamentChampion = false;
    private boolean academySummoned = false;
    private boolean academyRecalled = false;
    private boolean academyStudied = false;
    private Set<String> metProfessors = new LinkedHashSet<>();
    private String bountyType = "";
    private int bountyGoal = 0;
    private int bountyProgress = 0;

    // Campos legados da v0.3.x para migração automática sem perda de progresso
    private boolean hasDemon = false;
    private String demonSpecies = "the_summoner:salamander";
    private String demonName = "Ignatius";
    private int demonClass = 2;
    private int demonLevel = 1;
    private int demonXp = 0;
    private float demonHealth = 24.0F;
    private float demonMaxHealth = 24.0F;
    private boolean infused = true;

    public void sanitizeAfterLoad() {
        if (this.fulfilmentLevel < 2) {
            this.fulfilmentLevel = 5;
        }
        if (this.discoveredSpecies == null) {
            this.discoveredSpecies = new LinkedHashSet<>();
        }
        if (this.boundDemons == null) {
            this.boundDemons = new ArrayList<>();
        }
        if (this.completedMissions == null) {
            this.completedMissions = new ArrayList<>();
        }
        if (this.activeMissions == null) {
            this.activeMissions = new ArrayList<>();
        }
        if (this.missionProgress == null) {
            this.missionProgress = new LinkedHashMap<>();
        }
        if (this.metProfessors == null) {
            this.metProfessors = new LinkedHashSet<>();
        }
        if (this.bountyType == null) {
            this.bountyType = "";
        }
        if (this.academyRank < AcademyCatalog.RANK_NONE || this.academyRank > AcademyCatalog.RANK_MASTER) {
            this.academyRank = AcademyCatalog.RANK_NONE;
        }
        if (this.tournamentWins < 0 || this.tournamentWins > 3) {
            this.tournamentWins = 0;
        }

        // Migração automática de saves antigos v0.3.x
        if (this.hasDemon && this.boundDemons.isEmpty()) {
            String migratedSpecies = "the_summoner:mite".equals(this.demonSpecies)
                    ? "the_summoner:lesser_mite"
                    : (this.demonSpecies != null ? this.demonSpecies : "the_summoner:salamander");
            int migratedClass = this.demonClass > 0
                    ? this.demonClass
                    : (com.thesummoner.demon.DemonSpecies.LESSER_MITE.is(migratedSpecies) ? 1 : 2);
            int migratedLevel = Math.max(1, this.demonLevel);
            float migratedMaxHp = calculateMaxHealthForSpecies(migratedSpecies, migratedLevel);
            float migratedHp = (this.demonHealth > 0.0F && this.demonHealth <= migratedMaxHp)
                    ? this.demonHealth
                    : migratedMaxHp;

            BoundDemon migrated = new BoundDemon(
                    migratedSpecies,
                    this.demonName != null ? this.demonName : "Ignatius",
                    migratedClass,
                    migratedHp,
                    migratedMaxHp,
                    true
            );
            migrated.setLevel(migratedLevel);
            migrated.setXp(Math.max(0, this.demonXp));
            this.boundDemons.add(migrated);
            this.hasDemon = false;
        }

        if (this.discoveredSpecies.remove("the_summoner:mite")) {
            this.discoveredSpecies.add("the_summoner:lesser_mite");
        }

        this.boundDemons.removeIf(demon -> "the_summoner:gremlin".equals(demon.getSpecies())
                || "gremlin".equals(demon.getSpecies()));
        this.discoveredSpecies.remove("the_summoner:gremlin");
        this.discoveredSpecies.remove("gremlin");

        for (BoundDemon demon : this.boundDemons) {
            demon.sanitize();
            var entry = DemonSpeciesRegistry.getById(demon.getSpecies());
            if (entry != null) {
                demon.setDemonClass(entry.demonClass());
                demon.setMaxHealth(calculateMaxHealthForSpecies(demon.getSpecies(), demon.getLevel()));
                if (demon.getHealth() > demon.getMaxHealth()) {
                    demon.setHealth(demon.getMaxHealth());
                }
            }
            demon.setInfused(true);
            demon.setActiveEntityUuid(null);
            this.discoveredSpecies.add(demon.getSpecies());
        }

        if (this.mana > getMaxMana()) {
            this.mana = getMaxMana();
        }
    }

    public static float calculateMaxHealthForSpecies(String species, int level) {
        var entry = DemonSpeciesRegistry.getById(species);
        if (entry != null && !com.thesummoner.demon.DemonSpecies.SALAMANDER.is(species) && !com.thesummoner.demon.DemonSpecies.LESSER_MITE.is(species)) {
            return 12.0F + entry.demonClass() * 8.0F + (level - 1) * 2.0F;
        }
        int extraLevels = Math.max(0, level - 1);
        if (com.thesummoner.demon.DemonSpecies.LESSER_MITE.is(species)) {
            return 10.0F + extraLevels * 2.0F;
        }
        return 24.0F + extraLevels * 4.0F;
    }

    public int getFulfilmentLevel() {
        return fulfilmentLevel;
    }

    public int getXpPoints() {
        return xpPoints;
    }

    public int getUsedFulfilment() {
        int total = 0;
        for (BoundDemon demon : boundDemons) {
            total += demon.getDemonClass();
        }
        return total;
    }

    public int getRemainingFulfilment() {
        return Math.max(0, fulfilmentLevel - getUsedFulfilment());
    }

    public boolean canBindDemon(int demonClass) {
        return boundDemons.size() < MAX_DEMON_SLOTS && (getUsedFulfilment() + demonClass) <= fulfilmentLevel;
    }

    public int getMaxMana() {
        if (boundDemons.isEmpty()) return 0;
        int totalClass = 0;
        int bonusLevels = 0;
        for (BoundDemon demon : boundDemons) {
            totalClass += demon.getDemonClass();
            bonusLevels += Math.max(0, demon.getLevel() - 1);
        }
        return totalClass * 20 + (fulfilmentLevel * 2) + (bonusLevels * 5);
    }

    public int getMana() {
        return mana;
    }

    public void setMana(int mana) {
        this.mana = Math.max(0, Math.min(getMaxMana(), mana));
    }

    public boolean consumeMana(int amount) {
        if (this.mana < amount) return false;
        this.mana -= amount;
        return true;
    }

    public boolean isManaShield() {
        return manaShield;
    }

    public void setManaShield(boolean manaShield) {
        this.manaShield = manaShield;
    }

    public void addSpellExperience(int amount) {
        this.xpPoints += amount;
        while (this.xpPoints >= 100 && this.fulfilmentLevel < 100) {
            this.xpPoints -= 100;
            this.fulfilmentLevel++;
        }
    }

    public boolean hasDemon() {
        return !boundDemons.isEmpty();
    }

    public List<BoundDemon> getBoundDemons() {
        return boundDemons;
    }

    public int getDemonCount() {
        return boundDemons.size();
    }

    public boolean hasAnyInfused() {
        for (BoundDemon demon : boundDemons) {
            if (demon.isInfused()) return true;
        }
        return false;
    }

    public boolean hasAnyMaterialized() {
        for (BoundDemon demon : boundDemons) {
            if (!demon.isInfused()) return true;
        }
        return false;
    }

    public int getInfusedLesserMiteCount() {
        int count = 0;
        for (BoundDemon demon : boundDemons) {
            if (demon.isInfused() && com.thesummoner.demon.DemonSpecies.LESSER_MITE.is(demon.getSpecies())) {
                count++;
            }
        }
        return count;
    }

    public String generateDefaultDemonName(String species, String baseName) {
        int sameCount = 0;
        for (BoundDemon demon : boundDemons) {
            if (species.equals(demon.getSpecies())) {
                sameCount++;
            }
        }
        return sameCount == 0 ? baseName : (baseName + " #" + (sameCount + 1));
    }

    public BoundDemon bindDemon(String species, String name, int demonClass, float currentHp, float maxHp, boolean startsInfused) {
        int prevMaxMana = getMaxMana();
        BoundDemon demon = new BoundDemon(species, name, demonClass, currentHp, maxHp, startsInfused);
        this.boundDemons.add(demon);
        int newMaxMana = getMaxMana();
        if (prevMaxMana == 0) {
            this.mana = newMaxMana;
        } else {
            this.mana = Math.min(newMaxMana, this.mana + Math.max(0, newMaxMana - prevMaxMana));
        }
        discoverSpecies(species);
        return demon;
    }

    @Nullable
    public BoundDemon findDemonByBondId(@Nullable String bondId) {
        if (bondId == null || bondId.isBlank()) {
            return null;
        }
        for (BoundDemon demon : boundDemons) {
            if (bondId.equals(demon.getBondId())) {
                return demon;
            }
        }
        return null;
    }

    @Nullable
    public BoundDemon findDemonByEntityUuid(@Nullable UUID entityUuid) {
        if (entityUuid == null) return null;
        for (BoundDemon demon : boundDemons) {
            if (entityUuid.equals(demon.getActiveEntityUuid())) {
                return demon;
            }
        }
        return null;
    }

    public void releaseAllDemons() {
        this.boundDemons.clear();
        this.hasDemon = false;
        this.mana = 0;
    }

    @Nullable
    public BoundDemon releaseDemonAt(int index) {
        if (index < 0 || index >= boundDemons.size()) return null;
        BoundDemon removed = boundDemons.remove(index);
        if (boundDemons.isEmpty()) {
            this.mana = 0;
        } else if (this.mana > getMaxMana()) {
            this.mana = getMaxMana();
        }
        return removed;
    }

    public boolean discoverSpecies(String speciesId) {
        if (this.discoveredSpecies == null) {
            this.discoveredSpecies = new LinkedHashSet<>();
        }
        return this.discoveredSpecies.add(speciesId);
    }

    public Set<String> getDiscoveredSpecies() {
        if (this.discoveredSpecies == null) {
            this.discoveredSpecies = new LinkedHashSet<>();
        }
        return discoveredSpecies;
    }

    public int getAcademyRank() {
        return academyRank;
    }

    public void setAcademyRank(int academyRank) {
        this.academyRank = Math.max(AcademyCatalog.RANK_NONE, Math.min(AcademyCatalog.RANK_MASTER, academyRank));
    }

    public List<String> getCompletedMissions() {
        if (completedMissions == null) {
            completedMissions = new ArrayList<>();
        }
        return completedMissions;
    }

    public List<String> getActiveMissions() {
        if (activeMissions == null) {
            activeMissions = new ArrayList<>();
        }
        return activeMissions;
    }

    public Map<String, Integer> getMissionProgress() {
        if (missionProgress == null) {
            missionProgress = new LinkedHashMap<>();
        }
        return missionProgress;
    }

    public int progressOf(String missionId) {
        return getMissionProgress().getOrDefault(missionId, 0);
    }

    public void setProgress(String missionId, int value) {
        getMissionProgress().put(missionId, Math.max(0, value));
    }

    public boolean hasCompleted(String missionId) {
        return getCompletedMissions().contains(missionId);
    }

    public boolean isMissionActive(String missionId) {
        return getActiveMissions().contains(missionId);
    }

    public int getAcademyArenaWins() {
        return academyArenaWins;
    }

    public void addAcademyArenaWin() {
        this.academyArenaWins++;
    }

    public int getTournamentWins() {
        return Math.max(0, tournamentWins);
    }

    public void setTournamentWins(int tournamentWins) {
        this.tournamentWins = Math.max(0, Math.min(3, tournamentWins));
    }

    public boolean isTournamentChampion() {
        return tournamentChampion;
    }

    public void setTournamentChampion(boolean tournamentChampion) {
        this.tournamentChampion = tournamentChampion;
    }

    public boolean isAcademySummoned() {
        return academySummoned;
    }

    public void setAcademySummoned(boolean academySummoned) {
        this.academySummoned = academySummoned;
    }

    public boolean isAcademyRecalled() {
        return academyRecalled;
    }

    public void setAcademyRecalled(boolean academyRecalled) {
        this.academyRecalled = academyRecalled;
    }

    public boolean isAcademyStudied() {
        return academyStudied;
    }

    public void setAcademyStudied(boolean academyStudied) {
        this.academyStudied = academyStudied;
    }

    public boolean hasMetProfessor(String professor) {
        if (metProfessors == null) {
            metProfessors = new LinkedHashSet<>();
        }
        return metProfessors.contains(professor);
    }

    public void markMetProfessor(String professor) {
        if (metProfessors == null) {
            metProfessors = new LinkedHashSet<>();
        }
        metProfessors.add(professor);
    }

    public String getBountyType() {
        return bountyType == null ? "" : bountyType;
    }

    public int getBountyGoal() {
        return bountyGoal;
    }

    public int getBountyProgress() {
        return bountyProgress;
    }

    public boolean isBountyComplete() {
        return bountyGoal > 0 && bountyProgress >= bountyGoal;
    }

    public void setBounty(String type, int goal) {
        this.bountyType = type;
        this.bountyGoal = Math.max(1, goal);
        this.bountyProgress = 0;
    }

    public void addBountyProgress(int amount) {
        this.bountyProgress = Math.min(Math.max(this.bountyGoal, 0), this.bountyProgress + Math.max(0, amount));
    }

    public void clearBounty() {
        this.bountyType = "";
        this.bountyGoal = 0;
        this.bountyProgress = 0;
    }

    public void addFulfilment(int amount) {
        this.fulfilmentLevel = Math.min(100, this.fulfilmentLevel + Math.max(0, amount));
    }
}
