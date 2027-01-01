package com.thesummoner.registry;

import com.thesummoner.demon.DemonSpecies;
import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.entity.EtherDemonEntity;
import java.util.LinkedHashMap;
import java.util.Map;
import com.thesummoner.entity.LesserMiteEntity;
import com.thesummoner.entity.OrcEntity;
import com.thesummoner.entity.GoblinEntity;
import com.thesummoner.entity.HominumGuardEntity;
import com.thesummoner.entity.ScholarEntity;
import com.thesummoner.entity.WarRhinoEntity;
import com.thesummoner.entity.SummonerBossEntity;
import com.thesummoner.entity.SummonerNpcEntity;
import net.minecraft.world.entity.Entity;
import com.thesummoner.entity.DemonEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

public class ModEntities {

    public static final Identifier LESSER_MITE_ID =
            Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "lesser_mite");

    public static final ResourceKey<EntityType<?>> LESSER_MITE_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, LESSER_MITE_ID);

    public static final EntityType<LesserMiteEntity> LESSER_MITE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            LESSER_MITE_ID,
            EntityType.Builder.of(LesserMiteEntity::new, MobCategory.CREATURE)
                    .sized(0.45F, 0.35F)
                    .build(LESSER_MITE_KEY)
    );

    public static final Identifier SALAMANDER_ID =
            Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "salamander");

    public static final ResourceKey<EntityType<?>> SALAMANDER_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, SALAMANDER_ID);

    public static final EntityType<DemonEntity> SALAMANDER = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            SALAMANDER_ID,
            EntityType.Builder.of(DemonEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 0.45F)
                    .eyeHeight(0.3F)
                    .fireImmune()
                    .build(SALAMANDER_KEY)
    );

    public static final Identifier IMP_DEMON_ID =
            Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "imp_demon");

    public static final ResourceKey<EntityType<?>> IMP_DEMON_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, IMP_DEMON_ID);

    public static final EntityType<DemonEntity> IMP_DEMON = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            IMP_DEMON_ID,
            EntityType.Builder.of(DemonEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 0.45F)
                    .eyeHeight(0.3F)
                    .fireImmune()
                    .build(IMP_DEMON_KEY)
    );

    public static final Map<String, EntityType<EtherDemonEntity>> ETHER_DEMONS = new LinkedHashMap<>();

    static {
        ether("scarab_mite", 0.5F, 0.4F);
        ether("damsel", 0.8F, 0.6F);
        ether("pyrausta", 0.7F, 0.6F);
        ether("will_o_the_wisp", 0.35F, 0.55F);
        ether("lavellan", 0.55F, 0.5F);
        ether("jackalope", 0.5F, 0.7F);
        ether("kappa", 0.9F, 1.0F);
        ether("baku", 0.9F, 0.9F);
        ether("coatl", 1.1F, 0.9F);
        ether("enfield", 0.8F, 1.1F);
        ether("canid", 1.0F, 1.3F);
        ether("vulpid", 0.7F, 0.9F);
        ether("golem", 1.2F, 2.2F);
        ether("gorgon", 0.8F, 1.6F);
        ether("gryphon", 1.6F, 1.8F);
        ether("wyvern", 2.0F, 2.4F);
        ether("phoenix", 0.9F, 1.3F);
        ether("barkling", 1.1F, 0.9F);
        ether("arach", 1.4F, 0.8F);
        ether("kamaitachi", 0.7F, 0.6F);
        ether("raiju", 0.8F, 0.7F);
        ether("felid", 1.1F, 1.0F);
        ether("anubid", 0.7F, 1.9F);
        ether("lycan", 0.8F, 2.0F);
        ether("caladrius", 0.8F, 0.9F);
        ether("gryphowl", 0.7F, 0.8F);
        ether("chamrosh", 0.9F, 1.0F);
        ether("shrike", 1.0F, 0.8F);
        ether("vesp", 0.6F, 0.5F);
        ether("strix", 0.9F, 1.0F);
        ether("hydra", 1.8F, 1.6F);
        ether("sobek", 0.9F, 1.7F);
        ether("nanaue", 1.0F, 1.9F);
        ether("oni", 1.1F, 2.4F);
        ether("hippogriff", 1.6F, 1.9F);
        ether("sleipnir", 1.4F, 1.8F);
        ether("ahool", 1.8F, 2.2F);
        ether("wraith", 0.7F, 1.9F);
        ether("manticore", 1.4F, 1.5F);
        ether("barghest", 1.1F, 1.3F);
        ether("drake", 2.2F, 2.2F);
        ether("zaratan", 2.4F, 1.6F);
        ether("peryton", 1.5F, 2.0F);
        ether("alicorn", 1.6F, 2.1F);
        ether("polarion", 0.9F, 1.0F);
        ether("halcyon", 0.9F, 1.0F);
        ether("nandi", 1.4F, 1.8F);
        ether("catoblepas", 1.6F, 1.7F);
        ether("wendigo", 0.9F, 2.4F);
        ether("minotaur", 1.1F, 2.3F);
        ether("ifrit", 0.8F, 2.1F);
        ether("dragon", 2.6F, 2.6F);
        ether("mara", 1.1F, 1.4F);
    }

    public static final EntityType<SummonerBossEntity> ORC_WARLORD = add("orc_warlord",
            EntityType.Builder.<SummonerBossEntity>of(SummonerBossEntity::new, MobCategory.MONSTER)
                    .sized(1.05F, 2.35F).eyeHeight(2.05F).fireImmune());
    public static final EntityType<SummonerBossEntity> ETHER_WARDEN = add("ether_warden",
            EntityType.Builder.<SummonerBossEntity>of(SummonerBossEntity::new, MobCategory.MONSTER)
                    .sized(0.9F, 2.4F).eyeHeight(2.1F).fireImmune());

    public static final Map<String, EntityType<SummonerNpcEntity>> NPCS = new LinkedHashMap<>();

    static {
        for (String name : new String[]{"vocans_quartermaster", "wandering_summoner", "ether_scout", "corcillum_herald", "lady_cavendish"}) {
            NPCS.put(name, add(name, EntityType.Builder.<SummonerNpcEntity>of(SummonerNpcEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F).eyeHeight(1.62F)));
        }
    }

    public static final EntityType<OrcEntity> ORC_WARRIOR = orc("orc_warrior");
    public static final EntityType<OrcEntity> ORC_ARCHER = orc("orc_archer");
    public static final EntityType<OrcEntity> ORC_SHAMAN = orc("orc_shaman");

    public static final EntityType<HominumGuardEntity> HOMINUM_GUARD = add("hominum_guard",
            EntityType.Builder.<HominumGuardEntity>of(HominumGuardEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F).eyeHeight(1.62F));

    public static final EntityType<com.thesummoner.entity.GremlinEntity> GREMLIN = add("gremlin",
            EntityType.Builder.<com.thesummoner.entity.GremlinEntity>of(com.thesummoner.entity.GremlinEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.3F).eyeHeight(1.1F));

    public static final EntityType<GoblinEntity> GOBLIN = add("goblin",
            EntityType.Builder.<GoblinEntity>of(GoblinEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.2F).eyeHeight(1.0F));

    public static final EntityType<WarRhinoEntity> WAR_RHINO = add("war_rhino",
            EntityType.Builder.<WarRhinoEntity>of(WarRhinoEntity::new, MobCategory.CREATURE)
                    .sized(1.7F, 1.95F).eyeHeight(1.4F));

    public static final Map<String, EntityType<ScholarEntity>> SCHOLARS = new LinkedHashMap<>();

    static {
        for (String name : new String[]{"provost_scipio", "captain_arcturus", "captain_lovett", "major_goodwin", "sir_caulder"}) {
            SCHOLARS.put(name, add(name, EntityType.Builder.<ScholarEntity>of(ScholarEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F).eyeHeight(1.62F)));
        }
    }

    private static <T extends Entity> EntityType<T> add(String name, EntityType.Builder<T> builder) {
        Identifier id = Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, name);
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(key));
    }

    private static EntityType<OrcEntity> orc(String name) {
        Identifier id = Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, name);
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, id,
                EntityType.Builder.<OrcEntity>of(OrcEntity::new, MobCategory.CREATURE)
                        .sized(0.9F, 2.2F)
                        .eyeHeight(1.95F)
                        .build(key));
    }

    private static void registerOrc(EntityType<OrcEntity> type, OrcEntity.Kind kind, int weight) {
        FabricDefaultAttributeRegistry.register(type, OrcEntity.createAttributes(kind));
        SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PathfinderMob::checkMobSpawnRules);
        // Grupos de 1 a 3: sozinhos ou em bando.
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_JUNGLE)
                        .or(BiomeSelectors.tag(BiomeTags.IS_SAVANNA))
                        .or(BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP, Biomes.PLAINS)),
                MobCategory.CREATURE, type, weight, 1, 3);
    }

    private static void ether(String name, float width, float height) {
        Identifier id = Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, name);
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
        ETHER_DEMONS.put("the_summoner:" + name, Registry.register(BuiltInRegistries.ENTITY_TYPE, id,
                EntityType.Builder.<EtherDemonEntity>of(EtherDemonEntity::new, MobCategory.CREATURE)
                        .sized(width, height)
                        .eyeHeight(height * 0.75F)
                        .build(key)));
    }

    public static void registerEntities() {
        registerOrc(ORC_WARRIOR, OrcEntity.Kind.WARRIOR, 5);
        registerOrc(ORC_ARCHER, OrcEntity.Kind.ARCHER, 3);
        registerOrc(ORC_SHAMAN, OrcEntity.Kind.SHAMAN, 2);

        ETHER_DEMONS.forEach((species, type) -> {
            FabricDefaultAttributeRegistry.register(type,
                    EtherDemonEntity.createAttributes(DemonSpeciesRegistry.getById(species).demonClass()));
            SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PathfinderMob::checkMobSpawnRules);
            // Os demonios grandes e raros aparecem longe das florestas comuns.
            var biomes = switch (DemonSpecies.of(species)) {
                case GRYPHON, WYVERN, GORGON,
                        CHAMROSH, AHOOL, DRAKE, DRAGON, POLARION, PERYTON ->
                        BiomeSelectors.tag(BiomeTags.IS_MOUNTAIN);
                case PHOENIX, ANUBID ->
                        BiomeSelectors.tag(BiomeTags.IS_BADLANDS).or(BiomeSelectors.includeByKey(Biomes.DESERT));
                case HYDRA, SOBEK, ZARATAN ->
                        BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP);
                case SLEIPNIR, HIPPOGRIFF, JACKALOPE, ALICORN, HALCYON, MARA ->
                        BiomeSelectors.tag(BiomeTags.IS_SAVANNA).or(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.MEADOW));
                case ARACH, GOLEM ->
                        BiomeSelectors.tag(BiomeTags.IS_JUNGLE).or(BiomeSelectors.tag(BiomeTags.IS_MOUNTAIN));
                case FELID, NANAUE, ONI, VESP,
                        STRIX, KAMAITACHI, SHRIKE, COATL, CATOBLEPAS, WENDIGO, MINOTAUR, NANDI ->
                        BiomeSelectors.tag(BiomeTags.IS_JUNGLE);
                case LYCAN, BARKLING, RAIJU, GRYPHOWL,
                        CALADRIUS ->
                        BiomeSelectors.tag(BiomeTags.IS_FOREST).or(BiomeSelectors.tag(BiomeTags.IS_TAIGA));
                default -> BiomeSelectors.tag(BiomeTags.IS_FOREST).or(BiomeSelectors.tag(BiomeTags.IS_JUNGLE));
            };
            int weight = switch (DemonSpecies.of(species)) {
                case GRYPHON, WYVERN, GORGON, PHOENIX,
                        NANAUE, ONI, HIPPOGRIFF, SLEIPNIR,
                        AHOOL, HYDRA, DRAKE, DRAGON, ZARATAN, WENDIGO,
                        MINOTAUR, NANDI, IFRIT, ALICORN, PERYTON -> 1;
                default -> 2;
            };
            // Os nativos do Éter nascem em bandos controlados por DemonHabitats.
            if (DemonSpecies.has(species, DemonSpecies.Trait.ETHER_NATIVE)) {
                return;
            }
            BiomeModifications.addSpawn(biomes, MobCategory.CREATURE, type, weight, 1, 1);
        });

        FabricDefaultAttributeRegistry.register(HOMINUM_GUARD, HominumGuardEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GOBLIN, GoblinEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GREMLIN, com.thesummoner.entity.GremlinEntity.createAttributes());
        SpawnPlacements.register(GREMLIN, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PathfinderMob::checkMobSpawnRules);
        BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_JUNGLE), MobCategory.CREATURE, GREMLIN, 6, 2, 4);
        FabricDefaultAttributeRegistry.register(WAR_RHINO, WarRhinoEntity.createAttributes());
        SCHOLARS.values().forEach(type ->
                FabricDefaultAttributeRegistry.register(type, ScholarEntity.createAttributes()));
        FabricDefaultAttributeRegistry.register(ORC_WARLORD, SummonerBossEntity.createAttributes(false));
        FabricDefaultAttributeRegistry.register(ETHER_WARDEN, SummonerBossEntity.createAttributes(true));
        NPCS.values().forEach(type ->
                FabricDefaultAttributeRegistry.register(type, SummonerNpcEntity.createAttributes()));

        FabricDefaultAttributeRegistry.register(LESSER_MITE, LesserMiteEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SALAMANDER, DemonEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(IMP_DEMON, DemonEntity.createAttributes());

        SpawnPlacements.register(
                LESSER_MITE,
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                PathfinderMob::checkMobSpawnRules
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_FOREST)
                        .or(BiomeSelectors.tag(BiomeTags.IS_JUNGLE)),
                MobCategory.CREATURE,
                LESSER_MITE,
                10,
                1,
                3
        );

        SpawnPlacements.register(
                SALAMANDER,
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                PathfinderMob::checkMobSpawnRules
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_SAVANNA)
                        .or(BiomeSelectors.tag(BiomeTags.IS_BADLANDS))
                        .or(BiomeSelectors.includeByKey(Biomes.DESERT, Biomes.BASALT_DELTAS)),
                MobCategory.CREATURE,
                SALAMANDER,
                8,
                1,
                2
        );
    }
}
