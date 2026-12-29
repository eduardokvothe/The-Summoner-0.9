package com.thesummoner.data;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class BoundDemon {

    private String species;
    private String name;
    private int demonClass;
    private int level = 1;
    private int xp = 0;
    private float health;
    private float maxHealth;
    private boolean infused = true;
    private String bondId;
    private int resummonCooldown;
    private int vessel;
    private String vesselId;

    @Nullable
    private transient UUID activeEntityUuid;

    public BoundDemon() {
    }

    public BoundDemon(String species, String name, int demonClass, float currentHp, float maxHp, boolean infused) {
        this.species = species;
        this.name = name;
        this.demonClass = demonClass;
        this.level = 1;
        this.xp = 0;
        this.maxHealth = maxHp;
        this.health = Math.max(1.0F, Math.min(maxHp, currentHp));
        this.infused = infused;
        this.bondId = UUID.randomUUID().toString();
    }

    public void sanitize() {
        if (this.species == null || this.species.isBlank()) {
            this.species = "the_summoner:salamander";
        }
        if ("the_summoner:mite".equals(this.species)) {
            this.species = "the_summoner:lesser_mite";
        }
        boolean mite = com.thesummoner.demon.DemonSpecies.LESSER_MITE.is(this.species);
        if (this.name == null || this.name.isBlank()) {
            this.name = mite ? "Ácaro" : "Ignatius";
        }
        if (this.demonClass < 1) {
            this.demonClass = mite ? 1 : 2;
        }
        if (this.vessel < 0 || this.vessel > com.thesummoner.demon.VesselKind.TATTOO
                || (this.vessel == com.thesummoner.demon.VesselKind.LEATHER && (this.vesselId == null || this.vesselId.isBlank()))) {
            this.vessel = com.thesummoner.demon.VesselKind.SCROLL;
            this.vesselId = null;
        }
        if (this.level < 1) {
            this.level = 1;
        }
        if (this.bondId == null || this.bondId.isBlank()) {
            this.bondId = UUID.randomUUID().toString();
        }
        if (this.resummonCooldown < 0) {
            this.resummonCooldown = 0;
        }
        this.maxHealth = SummonerProfile.calculateMaxHealthForSpecies(this.species, this.level);
        if (this.health <= 0.0F || this.health > this.maxHealth) {
            this.health = this.maxHealth;
        }
    }

    public boolean addExperience(int amount) {
        int prevLevel = this.level;
        this.xp += amount;
        while (this.xp >= 100 && this.level < 50) {
            this.xp -= 100;
            this.level++;
            this.maxHealth = SummonerProfile.calculateMaxHealthForSpecies(this.species, this.level);
            this.health = this.maxHealth;
        }
        return this.level > prevLevel;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getDemonClass() {
        return demonClass;
    }

    public void setDemonClass(int demonClass) {
        this.demonClass = demonClass;
    }

    public int getLevel() {
        return Math.max(1, level);
    }

    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    public int getXp() {
        return xp;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }

    public float getHealth() {
        return health;
    }

    public void setHealth(float health) {
        this.health = Math.max(1.0F, Math.min(this.maxHealth, health));
    }

    public float getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(float maxHealth) {
        this.maxHealth = maxHealth;
    }

    public boolean isInfused() {
        return infused;
    }

    public void setInfused(boolean infused) {
        this.infused = infused;
    }

    @Nullable
    public UUID getActiveEntityUuid() {
        return activeEntityUuid;
    }

    public void setActiveEntityUuid(@Nullable UUID activeEntityUuid) {
        this.activeEntityUuid = activeEntityUuid;
    }

    public String getBondId() {
        if (this.bondId == null || this.bondId.isBlank()) {
            this.bondId = UUID.randomUUID().toString();
        }
        return this.bondId;
    }

    public void setBondId(String bondId) {
        this.bondId = bondId;
    }

    public int getResummonCooldown() {
        return Math.max(0, resummonCooldown);
    }

    public void setResummonCooldown(int resummonCooldown) {
        this.resummonCooldown = Math.max(0, resummonCooldown);
    }

    public boolean isOnResummonCooldown() {
        return getResummonCooldown() > 0;
    }

    public int getVessel() {
        return vessel;
    }

    public String getVesselId() {
        return vesselId == null ? "" : vesselId;
    }

    public void setVessel(int vessel, @Nullable String vesselId) {
        this.vessel = vessel;
        this.vesselId = vesselId;
    }
}
