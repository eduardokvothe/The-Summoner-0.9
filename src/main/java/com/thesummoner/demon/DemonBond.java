package com.thesummoner.demon;

import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.SummonerProfile;

/** Traços passivos do vínculo e quais demônios servem de montaria. */
public final class DemonBond {

    private DemonBond() {
    }

    public static boolean grantsFireImmunity(SummonerProfile profile) {
        for (BoundDemon demon : profile.getBoundDemons()) {
            if (isFireBond(demon.getSpecies())) {
                return true;
            }
        }
        return false;
    }

    public static boolean grantsPoisonImmunity(SummonerProfile profile) {
        for (BoundDemon demon : profile.getBoundDemons()) {
            if (isPoisonBond(demon.getSpecies())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isFireBond(String species) {
        return DemonSpecies.has(species, DemonSpecies.Trait.FIREPROOF_BOND);
    }

    public static boolean isPoisonBond(String species) {
        return DemonSpecies.has(species, DemonSpecies.Trait.VENOM_BOND);
    }

    public static boolean isRideable(String species) {
        return isGroundMount(species) || isFlyingMount(species);
    }

    public static boolean isGroundMount(String species) {
        return DemonSpecies.has(species, DemonSpecies.Trait.GROUND_MOUNT);
    }

    public static boolean isFlyingMount(String species) {
        return DemonSpecies.has(species, DemonSpecies.Trait.FLYING_MOUNT);
    }
}
