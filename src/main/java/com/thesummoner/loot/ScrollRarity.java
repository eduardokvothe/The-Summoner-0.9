package com.thesummoner.loot;

import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.registry.ModItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;

import java.util.List;

/** Raridade dos pergaminhos: quanto maior a classe do demonio, mais raro. */
public final class ScrollRarity {

    /** Faixas da escala dos livros: 1-3, 4-6, 7-9, 10-12, 13 ou mais. */
    private static final int[] BAND_WEIGHT = {40, 30, 18, 9, 3};
    private static final float[] ORC_DROP_CHANCE = {0.50F, 0.40F, 0.33F, 0.20F, 0.10F};

    private ScrollRarity() {
    }

    public static int band(int demonClass) {
        if (demonClass <= 3) return 0;
        if (demonClass <= 6) return 1;
        if (demonClass <= 9) return 2;
        if (demonClass <= 12) return 3;
        return 4;
    }

    public static float orcDropChance(int demonClass) {
        return ORC_DROP_CHANCE[band(demonClass)];
    }

    public static Item randomVillageScroll(RandomSource random) {
        int roll = random.nextInt(100);
        int wantedBand = 0;
        for (int i = 0; i < BAND_WEIGHT.length; i++) {
            if (roll < BAND_WEIGHT[i]) {
                wantedBand = i;
                break;
            }
            roll -= BAND_WEIGHT[i];
        }
        int band = wantedBand;
        List<DemonSpeciesRegistry.DemonEntry> pool = DemonSpeciesRegistry.getAll().stream()
                .filter(entry -> band(entry.demonClass()) == band)
                .toList();
        if (pool.isEmpty()) {
            pool = DemonSpeciesRegistry.getAll();
        }
        return ModItems.SPECIES_SCROLLS.get(pool.get(random.nextInt(pool.size())).id());
    }
}
