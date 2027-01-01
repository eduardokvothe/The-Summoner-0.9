package com.thesummoner.world;

import com.thesummoner.combat.ThreatScale;
import com.thesummoner.TheSummonerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

import java.util.ArrayList;
import java.util.List;

/** Quais moradias e especies aparecem em cada bioma. */
final class HabitatTable {
    enum Habitat { DEN, NEST, BONES, HIVE, WEB, EMBERS, MARSH, SHRINE, MEADOW, BURROW, HOLLOW }

    record Kind(Habitat habitat, String... species) {
    }

    static final Kind[] DEADLANDS = {
            new Kind(Habitat.DEN, "barghest", "canid"),
            new Kind(Habitat.SHRINE, "wraith"),
            new Kind(Habitat.BONES, "barghest", "nanaue", "oni"),
            new Kind(Habitat.NEST, "shrike", "strix"),
            new Kind(Habitat.EMBERS, "drake", "salamander", "ifrit"),
            new Kind(Habitat.DEN, "wendigo", "minotaur", "nandi"),
            new Kind(Habitat.HOLLOW, "vulpid", "felid"),
    };

    static final Kind[] HUNTING_FIELDS = {
            new Kind(Habitat.BONES, "manticore", "lycan"),
            new Kind(Habitat.BURROW, "lavellan", "kamaitachi", "mara"),
            new Kind(Habitat.NEST, "chamrosh", "gryphowl", "shrike", "ahool", "polarion", "halcyon"),
            new Kind(Habitat.HIVE, "vesp", "scarab_mite"),
            new Kind(Habitat.DEN, "canid", "enfield", "lycan"),
            new Kind(Habitat.MEADOW, "jackalope", "sleipnir", "baku"),
            new Kind(Habitat.HOLLOW, "barkling", "raiju", "felid"),
            new Kind(Habitat.WEB, "arach"),
    };

    private HabitatTable() {
    }

    static Kind[] etherKinds(ServerLevel level, BlockPos pos) {
        boolean dead = level.getBiome(pos).is(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "deadlands"));
        return dead ? DEADLANDS : HUNTING_FIELDS;
    }

    static Kind[] overworldKinds(Holder<Biome> biome) {
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_BEACH)) {
            return new Kind[0];
        }
        if (biome.is(BiomeTags.IS_MOUNTAIN) && !biome.is(Biomes.MEADOW)) {
            return new Kind[]{new Kind(Habitat.NEST, "chamrosh", "gryphon", "ahool"),
                    new Kind(Habitat.WEB, "arach"), new Kind(Habitat.DEN, "gorgon"),
                    new Kind(Habitat.EMBERS, "wyvern", "drake", "dragon"),
                    new Kind(Habitat.SHRINE, "golem"),
                    new Kind(Habitat.NEST, "polarion", "peryton")};
        }
        if (biome.is(BiomeTags.IS_BADLANDS) || biome.is(Biomes.DESERT)) {
            return new Kind[]{new Kind(Habitat.EMBERS, "salamander", "phoenix"), new Kind(Habitat.SHRINE, "anubid"),
                    new Kind(Habitat.BURROW, "salamander"), new Kind(Habitat.BONES, "anubid")};
        }
        if (biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) {
            return new Kind[]{new Kind(Habitat.MARSH, "kappa", "sobek", "hydra", "zaratan"), new Kind(Habitat.SHRINE, "will_o_the_wisp")};
        }
        if (biome.is(BiomeTags.IS_JUNGLE)) {
            return new Kind[]{new Kind(Habitat.HIVE, "vesp", "lesser_mite", "scarab_mite"), new Kind(Habitat.WEB, "arach"),
                    new Kind(Habitat.NEST, "shrike", "strix", "damsel"), new Kind(Habitat.HOLLOW, "felid", "kamaitachi", "coatl", "pyrausta"),
                    new Kind(Habitat.BONES, "nanaue", "oni", "catoblepas", "mara")};
        }
        if (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA)) {
            return new Kind[]{new Kind(Habitat.DEN, "canid", "vulpid", "lycan", "enfield"),
                    new Kind(Habitat.HOLLOW, "barkling", "raiju", "baku"), new Kind(Habitat.BURROW, "lavellan", "lesser_mite"),
                    new Kind(Habitat.NEST, "gryphowl", "caladrius", "damsel"), new Kind(Habitat.HIVE, "scarab_mite")};
        }
        if (biome.is(BiomeTags.IS_SAVANNA) || biome.is(Biomes.PLAINS) || biome.is(Biomes.SUNFLOWER_PLAINS) || biome.is(Biomes.MEADOW)) {
            return new Kind[]{new Kind(Habitat.MEADOW, "jackalope", "sleipnir", "hippogriff", "alicorn", "mara"),
                    new Kind(Habitat.NEST, "hippogriff", "shrike", "peryton", "halcyon"),
                    biome.is(BiomeTags.IS_SAVANNA) ? new Kind(Habitat.EMBERS, "salamander") : new Kind(Habitat.DEN, "enfield", "canid")};
        }
        return new Kind[0];
    }

    static String pick(Kind kind, RandomSource random, ServerLevel level, BlockPos pos) {
        List<String> fitting = new ArrayList<>();
        boolean ether = level.dimension() == EtherTravel.ETHER;
        int maxClass = 4;
        if (!ether) {
            int threat = ThreatScale.rollLevel(level, pos, random);
            maxClass = threat <= 8 ? 4 : threat <= 16 ? 7 : threat <= 28 ? 10 : 15;
        }
        for (String species : kind.species()) {
            int demonClass = classOf(species);
            // Os colossos de classe alta aparecem com menos frequência nos bandos do Éter.
            if (demonClass <= maxClass || (ether && random.nextInt(4) == 0)) {
                fitting.add(species);
            }
        }
        if (fitting.isEmpty()) {
            String weakest = kind.species()[0];
            for (String species : kind.species()) {
                if (classOf(species) < classOf(weakest)) {
                    weakest = species;
                }
            }
            return weakest;
        }
        return fitting.get(random.nextInt(fitting.size()));
    }

    static int classOf(String species) {
        var entry = com.thesummoner.data.DemonSpeciesRegistry.getById(TheSummonerMod.MOD_ID + ":" + species);
        return entry == null ? 2 : entry.demonClass();
    }
}
