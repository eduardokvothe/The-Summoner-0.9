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
        return species != null && (species.endsWith(":salamander")
                || species.endsWith(":phoenix")
                || species.endsWith(":wyvern")
                || species.endsWith(":pyrausta")
                || species.endsWith(":drake"));
    }

    public static boolean isPoisonBond(String species) {
        return species != null && (species.endsWith(":lesser_mite")
                || species.endsWith(":scarab_mite")
                || species.endsWith(":gorgon")
                || species.endsWith(":lavellan")
                || species.endsWith(":damsel")
                || species.endsWith(":coatl")
                || species.endsWith(":arach")
                || species.endsWith(":vesp")
                || species.endsWith(":mite"));
    }

    public static boolean isRideable(String species) {
        return isGroundMount(species) || isFlyingMount(species);
    }

    public static boolean isGroundMount(String species) {
        return species != null && (species.endsWith(":canid") || species.endsWith(":sleipnir") || species.endsWith(":hydra"));
    }

    public static boolean isFlyingMount(String species) {
        return species != null && (species.endsWith(":gryphon") || species.endsWith(":wyvern")
                || species.endsWith(":hippogriff") || species.endsWith(":ahool")
                || species.endsWith(":drake"));
    }
}
