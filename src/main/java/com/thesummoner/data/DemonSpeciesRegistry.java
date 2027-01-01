package com.thesummoner.data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DemonSpeciesRegistry {

    public record DemonAttack(
            String name,
            int unlockLevel,
            String typeLabel,
            String description
    ) {}

    public record DemonEntry(
            String id,
            int number,
            String name,
            int demonClass,
            String element,
            String habitat,
            String description,
            List<DemonAttack> attacks,
            Map<Character, Integer> palette,
            String[] spriteRows
    ) {}

    private static final Map<String, DemonEntry> ENTRIES = new LinkedHashMap<>();

    static {
        FoundingDemons.load();
        CatalogDemons.load();
        LateDemons.load();
    }

    static void register(DemonEntry entry) {
        ENTRIES.put(entry.id(), entry);
    }

    public static List<DemonEntry> getAll() {
        return List.copyOf(ENTRIES.values());
    }

    public static String translationKey(String id) {
        String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        if ("mite".equals(path)) {
            path = "lesser_mite";
        }
        return "species.the_summoner." + path;
    }

    public static DemonEntry getById(String id) {
        if ("the_summoner:mite".equals(id)) {
            return ENTRIES.get("the_summoner:lesser_mite");
        }
        return ENTRIES.get(id);
    }

    public static Map<String, DemonEntry> getMap() {
        return Collections.unmodifiableMap(ENTRIES);
    }
}
