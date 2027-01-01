package com.thesummoner.demon;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Todas as especies de demonio e o que cada uma sabe fazer.
 * Para perguntar algo sobre uma especie, use esta classe; nao compare textos.
 */
public enum DemonSpecies {
    LESSER_MITE("lesser_mite", "Ácaro", Trait.VENOM_BOND, Trait.MITE, Trait.SCOUT),
    SCARAB_MITE("scarab_mite", null, Trait.VENOM_BOND, Trait.MITE, Trait.FLYER, Trait.SENSES),
    DAMSEL("damsel", null, Trait.VENOM_BOND, Trait.FLYER, Trait.SCOUT),
    PYRAUSTA("pyrausta", null, Trait.FIREPROOF_BOND, Trait.FLYER, Trait.SENSES, Trait.WARMTH),
    WILL_O_THE_WISP("will_o_the_wisp", null, Trait.FLYER, Trait.NIGHT_EYES),
    LAVELLAN("lavellan", null, Trait.VENOM_BOND, Trait.SENSES),
    JACKALOPE("jackalope", null, Trait.SWIFT),
    KAPPA("kappa", null, Trait.SWIMMER),
    BAKU("baku", null, Trait.FIELD_HEALER),
    COATL("coatl", null, Trait.VENOM_BOND, Trait.FIELD_HEALER),
    ENFIELD("enfield", null, Trait.GROUND_MOUNT, Trait.TRAVEL_MOUNT),
    CANID("canid", null, Trait.GROUND_MOUNT, Trait.TRAVEL_MOUNT, Trait.SENSES),
    VULPID("vulpid", null, Trait.SWIFT, Trait.SENSES),
    SALAMANDER("salamander", "Ignatius", Trait.FIREPROOF_BOND, Trait.WARMTH),
    GOLEM("golem", null, Trait.DIGGER),
    GORGON("gorgon", null, Trait.VENOM_BOND, Trait.NIGHT_EYES, Trait.DIGGER),
    GRYPHON("gryphon", null, Trait.FLYING_MOUNT, Trait.FLYER, Trait.TRAVEL_MOUNT),
    WYVERN("wyvern", null, Trait.FIREPROOF_BOND, Trait.FLYING_MOUNT, Trait.FLYER, Trait.WARMTH),
    PHOENIX("phoenix", null, Trait.FIREPROOF_BOND, Trait.FLYER, Trait.WARMTH, Trait.FIELD_HEALER),
    BARKLING("barkling", null, Trait.DIGGER),
    ARACH("arach", null, Trait.VENOM_BOND, Trait.NIGHT_EYES, Trait.SENSES),
    KAMAITACHI("kamaitachi", null, Trait.SWIFT),
    RAIJU("raiju", null, Trait.SWIFT),
    FELID("felid", null, Trait.NIGHT_EYES),
    ANUBID("anubid", null, Trait.SENSES),
    LYCAN("lycan", null, Trait.SENSES),
    CALADRIUS("caladrius", null, Trait.FLYER, Trait.FIELD_HEALER),
    GRYPHOWL("gryphowl", null, Trait.FLYER, Trait.SCOUT, Trait.NIGHT_EYES),
    CHAMROSH("chamrosh", null, Trait.FLYER, Trait.SCOUT),
    SHRIKE("shrike", null, Trait.FLYER, Trait.SCOUT),
    VESP("vesp", null, Trait.VENOM_BOND, Trait.FLYER, Trait.SCOUT),
    STRIX("strix", null, Trait.FLYER, Trait.NIGHT_EYES),
    HYDRA("hydra", null, Trait.GROUND_MOUNT, Trait.SWIMMER),
    SOBEK("sobek", null, Trait.SWIMMER),
    NANAUE("nanaue", null, Trait.SWIMMER),
    ONI("oni", null, Trait.DIGGER),
    HIPPOGRIFF("hippogriff", null, Trait.FLYING_MOUNT, Trait.FLYER, Trait.TRAVEL_MOUNT),
    SLEIPNIR("sleipnir", null, Trait.GROUND_MOUNT, Trait.TRAVEL_MOUNT),
    AHOOL("ahool", null, Trait.FLYING_MOUNT, Trait.FLYER, Trait.NIGHT_EYES, Trait.SENSES),
    WRAITH("wraith", null, Trait.ETHER_NATIVE, Trait.NIGHT_EYES),
    MANTICORE("manticore", null, Trait.ETHER_NATIVE),
    BARGHEST("barghest", null, Trait.ETHER_NATIVE, Trait.GROUND_MOUNT, Trait.TRAVEL_MOUNT),
    DRAKE("drake", null, Trait.FIREPROOF_BOND, Trait.FLYING_MOUNT, Trait.FLYER, Trait.WARMTH),
    ZARATAN("zaratan", null, Trait.SWIMMER, Trait.GROUND_MOUNT, Trait.TRAVEL_MOUNT),
    PERYTON("peryton", null, Trait.FLYING_MOUNT, Trait.FLYER, Trait.TRAVEL_MOUNT),
    ALICORN("alicorn", null, Trait.FLYING_MOUNT, Trait.FLYER, Trait.TRAVEL_MOUNT, Trait.FIELD_HEALER),
    POLARION("polarion", null, Trait.FLYER, Trait.FIELD_HEALER),
    HALCYON("halcyon", null, Trait.FLYER, Trait.SWIFT),
    NANDI("nandi", null, Trait.SENSES),
    CATOBLEPAS("catoblepas", null, Trait.VENOM_BOND),
    WENDIGO("wendigo", null, Trait.NIGHT_EYES, Trait.SENSES),
    MINOTAUR("minotaur", null, Trait.DIGGER),
    IFRIT("ifrit", null, Trait.FIREPROOF_BOND, Trait.WARMTH, Trait.ETHER_NATIVE),
    DRAGON("dragon", null, Trait.FIREPROOF_BOND, Trait.FLYING_MOUNT, Trait.FLYER, Trait.WARMTH),
    MARA("mara", null, Trait.GROUND_MOUNT, Trait.TRAVEL_MOUNT, Trait.SWIFT);

    public enum Trait {
        FIREPROOF_BOND, VENOM_BOND, GROUND_MOUNT, FLYING_MOUNT, ETHER_NATIVE, MITE, FLYER,
        SCOUT, NIGHT_EYES, TRAVEL_MOUNT, FIELD_HEALER, WARMTH, SENSES,
        SWIMMER, SWIFT, DIGGER
    }

    private static final String NAMESPACE = "the_summoner:";
    private static final Map<String, DemonSpecies> BY_PATH = new HashMap<>();

    static {
        for (DemonSpecies species : values()) {
            BY_PATH.put(species.path, species);
        }
        BY_PATH.put("mite", LESSER_MITE);
    }

    private final String path;
    @Nullable
    private final String nickname;
    private final Set<Trait> traits;

    DemonSpecies(String path, @Nullable String nickname, Trait... traits) {
        this.path = path;
        this.nickname = nickname;
        this.traits = Set.of(traits);
    }

    /** Ex.: "barkling". */
    public String path() {
        return path;
    }

    /** Ex.: "the_summoner:barkling". */
    public String id() {
        return NAMESPACE + path;
    }

    /** Nome proprio usado nos livros, ou nulo. */
    @Nullable
    public String nickname() {
        return nickname;
    }

    public boolean has(Trait trait) {
        return traits.contains(trait);
    }

    public boolean is(@Nullable String speciesId) {
        return of(speciesId) == this;
    }

    /** Aceita "the_summoner:barkling" ou "barkling". Devolve nulo se nao existir. */
    @Nullable
    public static DemonSpecies of(@Nullable String speciesId) {
        if (speciesId == null) {
            return null;
        }
        return BY_PATH.get(speciesId.substring(speciesId.indexOf(':') + 1));
    }

    public static boolean has(@Nullable String speciesId, Trait trait) {
        DemonSpecies species = of(speciesId);
        return species != null && species.has(trait);
    }
}
