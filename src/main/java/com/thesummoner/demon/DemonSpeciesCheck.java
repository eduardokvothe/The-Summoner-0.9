package com.thesummoner.demon;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.DemonSpeciesRegistry;

/** Avisa no log se o enum DemonSpecies e o DemonSpeciesRegistry ficarem diferentes. */
public final class DemonSpeciesCheck {

    private DemonSpeciesCheck() {
    }

    public static void run() {
        for (DemonSpecies species : DemonSpecies.values()) {
            if (DemonSpeciesRegistry.getById(species.id()) == null) {
                TheSummonerMod.LOGGER.error("Especie sem registro: {}", species.id());
            }
        }
        for (DemonSpeciesRegistry.DemonEntry entry : DemonSpeciesRegistry.getAll()) {
            if (DemonSpecies.of(entry.id()) == null) {
                TheSummonerMod.LOGGER.error("Especie fora do enum DemonSpecies: {}", entry.id());
            }
        }
    }
}
