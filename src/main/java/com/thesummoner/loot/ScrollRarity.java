package com.thesummoner.loot;

import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.registry.ModItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;

import java.util.List;

/** Raridade dos pergaminhos: quanto maior a classe do demonio, mais raro. */
public final class ScrollRarity {

    /** Peso (em 100) de cada classe, da 1 a 5, nos baus de vila. */
    private static final int[] CLASS_WEIGHT = {40, 30, 18, 9, 3};
    /** Chance de um Orc largar o pergaminho do seu demonio, por classe. */
    private static final float[] ORC_DROP_CHANCE = {0.50F, 0.40F, 0.33F, 0.20F, 0.10F};

    private ScrollRarity() {
    }

    public static float orcDropChance(int demonClass) {
        return ORC_DROP_CHANCE[Math.max(1, Math.min(5, demonClass)) - 1];
    }

    public static Item randomVillageScroll(RandomSource random) {
        int roll = random.nextInt(100);
        int demonClass = 1;
        for (int i = 0; i < CLASS_WEIGHT.length; i++) {
            if (roll < CLASS_WEIGHT[i]) {
                demonClass = i + 1;
                break;
            }
            roll -= CLASS_WEIGHT[i];
        }
        int wanted = demonClass;
        List<DemonSpeciesRegistry.DemonEntry> pool = DemonSpeciesRegistry.getAll().stream()
                .filter(entry -> entry.demonClass() == wanted)
                .toList();
        return ModItems.SPECIES_SCROLLS.get(pool.get(random.nextInt(pool.size())).id());
    }
}
