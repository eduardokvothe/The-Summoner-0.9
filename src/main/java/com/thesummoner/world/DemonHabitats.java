package com.thesummoner.world;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.combat.ThreatScale;
import com.thesummoner.entity.LesserMiteEntity;
import com.thesummoner.entity.SalamanderEntity;
import com.thesummoner.entity.SummonableDemon;
import com.thesummoner.registry.ModItems;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Moradias dos demônios selvagens e bandos que circulam pelo Éter. */
public final class DemonHabitats {

    private enum Habitat { DEN, NEST, BONES, HIVE, WEB, EMBERS, MARSH, SHRINE, MEADOW, BURROW, HOLLOW }

    private record Kind(Habitat habitat, String... species) {
    }

    private record Site(ServerLevel level, int x, int z, int attempts) {
    }

    private static final Queue<Site> PENDING = new ConcurrentLinkedQueue<>();
    private static final LongOpenHashSet BUILT = new LongOpenHashSet();

    private static final Set<String> PREDATORS = Set.of("canid", "barghest", "wraith", "manticore", "gremlin", "felid",
            "lycan", "shrike", "vesp", "strix", "ahool", "nanaue", "oni", "gorgon", "wyvern", "drake", "raiju", "kamaitachi");

    private static final Kind[] DEADLANDS = {
            new Kind(Habitat.DEN, "barghest", "canid"),
            new Kind(Habitat.SHRINE, "wraith"),
            new Kind(Habitat.BONES, "barghest", "nanaue", "oni"),
            new Kind(Habitat.NEST, "shrike", "strix"),
            new Kind(Habitat.EMBERS, "drake", "salamander"),
            new Kind(Habitat.HOLLOW, "vulpid", "felid"),
    };

    private static final Kind[] HUNTING_FIELDS = {
            new Kind(Habitat.BONES, "manticore", "lycan"),
            new Kind(Habitat.BURROW, "gremlin", "lavellan", "kamaitachi"),
            new Kind(Habitat.NEST, "chamrosh", "gryphowl", "shrike", "ahool"),
            new Kind(Habitat.HIVE, "vesp", "scarab_mite"),
            new Kind(Habitat.DEN, "canid", "enfield", "lycan"),
            new Kind(Habitat.MEADOW, "jackalope", "sleipnir", "baku"),
            new Kind(Habitat.HOLLOW, "barkling", "raiju", "felid"),
            new Kind(Habitat.WEB, "arach"),
    };

    private DemonHabitats() {
    }

    public static boolean isPredator(String species) {
        return PREDATORS.contains(species.substring(species.indexOf(':') + 1));
    }

    public static void alertPack(ServerLevel level, SalamanderEntity member, LivingEntity attacker) {
        if (attacker instanceof net.minecraft.world.entity.player.Player player && player.isCreative()) {
            return;
        }
        if (attacker instanceof SummonableDemon other && other.getOwnerUUID() == null) {
            return;
        }
        for (SalamanderEntity mate : level.getEntitiesOfClass(SalamanderEntity.class, member.getBoundingBox().inflate(16.0D))) {
            if (mate != member && mate.getType() == member.getType() && mate.getOwnerUUID() == null
                    && !mate.isOrcBound() && !mate.isFrenzied() && mate.getTarget() == null) {
                mate.setTarget(attacker);
                mate.setLastHurtByMob(attacker);
            }
        }
    }

    public static void register() {
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> {
            if (!generated) {
                return;
            }
            int x = chunk.getPos().getMiddleBlockX();
            int z = chunk.getPos().getMiddleBlockZ();
            long hash = mix(level.getSeed() ^ (((long) x << 32) ^ (z & 0xFFFFFFFFL)));
            if (level.dimension() == EtherTravel.ETHER && Math.floorMod(hash, 24L) == 0) {
                PENDING.add(new Site(level, x, z, 0));
            } else if (level.dimension() == Level.OVERWORLD && Math.floorMod(hash, 64L) == 0) {
                PENDING.add(new Site(level, x, z, 0));
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int count = Math.min(PENDING.size(), 4);
            for (int i = 0; i < count; i++) {
                Site site = PENDING.poll();
                if (site == null) {
                    break;
                }
                ServerLevel level = site.level();
                if (level.getServer() != server) {
                    continue;
                }
                if (level.getChunkSource().getChunkNow(site.x() >> 4, site.z() >> 4) == null) {
                    if (site.attempts() < 200) {
                        PENDING.add(new Site(level, site.x(), site.z(), site.attempts() + 1));
                    }
                    continue;
                }
                buildHabitat(level, site.x(), site.z());
            }
            if (server.getTickCount() % 200 == 0) {
                ServerLevel ether = server.getLevel(EtherTravel.ETHER);
                if (ether != null && ether.getGameRules().get(GameRules.SPAWN_MOBS)) {
                    for (ServerPlayer player : ether.players()) {
                        if (!player.isSpectator()) {
                            roamPack(ether, player);
                        }
                    }
                }
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            PENDING.clear();
            BUILT.clear();
        });
    }

    public static boolean hasHabitat(ServerLevel level, int x, int z) {
        int cx = ((x >> 4) << 4) + 8;
        int cz = ((z >> 4) << 4) + 8;
        return BUILT.contains(BlockPos.asLong(cx, level.dimension() == EtherTravel.ETHER ? 1 : 0, cz));
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }

    private static Kind[] etherKinds(ServerLevel level, BlockPos pos) {
        boolean dead = level.getBiome(pos).is(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "deadlands"));
        return dead ? DEADLANDS : HUNTING_FIELDS;
    }

    private static Kind[] overworldKinds(Holder<Biome> biome) {
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_BEACH)) {
            return new Kind[0];
        }
        if (biome.is(BiomeTags.IS_MOUNTAIN) && !biome.is(Biomes.MEADOW)) {
            return new Kind[]{new Kind(Habitat.NEST, "chamrosh", "gryphon", "ahool"),
                    new Kind(Habitat.WEB, "arach"), new Kind(Habitat.DEN, "gorgon"),
                    new Kind(Habitat.EMBERS, "wyvern", "drake"),
                    new Kind(Habitat.SHRINE, "golem")};
        }
        if (biome.is(BiomeTags.IS_BADLANDS) || biome.is(Biomes.DESERT)) {
            return new Kind[]{new Kind(Habitat.EMBERS, "salamander", "phoenix"), new Kind(Habitat.SHRINE, "anubid"),
                    new Kind(Habitat.BURROW, "salamander"), new Kind(Habitat.BONES, "anubid")};
        }
        if (biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) {
            return new Kind[]{new Kind(Habitat.MARSH, "kappa", "sobek", "hydra"), new Kind(Habitat.SHRINE, "will_o_the_wisp")};
        }
        if (biome.is(BiomeTags.IS_JUNGLE)) {
            return new Kind[]{new Kind(Habitat.HIVE, "vesp", "lesser_mite", "scarab_mite"), new Kind(Habitat.WEB, "arach"),
                    new Kind(Habitat.NEST, "shrike", "strix", "damsel"), new Kind(Habitat.HOLLOW, "felid", "kamaitachi", "coatl", "pyrausta"),
                    new Kind(Habitat.BONES, "nanaue", "oni")};
        }
        if (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA)) {
            return new Kind[]{new Kind(Habitat.DEN, "canid", "vulpid", "lycan", "enfield"),
                    new Kind(Habitat.HOLLOW, "barkling", "raiju", "baku"), new Kind(Habitat.BURROW, "lavellan", "lesser_mite"),
                    new Kind(Habitat.NEST, "gryphowl", "caladrius", "damsel"), new Kind(Habitat.HIVE, "scarab_mite")};
        }
        if (biome.is(BiomeTags.IS_SAVANNA) || biome.is(Biomes.PLAINS) || biome.is(Biomes.SUNFLOWER_PLAINS) || biome.is(Biomes.MEADOW)) {
            return new Kind[]{new Kind(Habitat.MEADOW, "jackalope", "sleipnir", "hippogriff"),
                    new Kind(Habitat.NEST, "hippogriff", "shrike"),
                    biome.is(BiomeTags.IS_SAVANNA) ? new Kind(Habitat.EMBERS, "salamander") : new Kind(Habitat.DEN, "enfield", "canid")};
        }
        return new Kind[0];
    }

    private static void roamPack(ServerLevel level, ServerPlayer player) {
        int nearby = level.getEntitiesOfClass(SalamanderEntity.class, player.getBoundingBox().inflate(72.0D),
                demon -> demon.getOwnerUUID() == null && !demon.isOrcBound()).size();
        if (nearby >= 12) {
            return;
        }
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < 6; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = 32 + random.nextInt(20);
            int x = player.getBlockX() + (int) (Math.cos(angle) * distance);
            int z = player.getBlockZ() + (int) (Math.sin(angle) * distance);
            if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) {
                continue;
            }
            BlockPos ground = surface(level, x, z);
            if (!standable(level, ground)) {
                continue;
            }
            Kind[] kinds = etherKinds(level, ground);
            Kind kind = kinds[random.nextInt(kinds.length)];
            spawnGroup(level, pick(kind, random, level, ground), ground, 3 + random.nextInt(3), false);
            return;
        }
    }

    private static String pick(Kind kind, RandomSource random, ServerLevel level, BlockPos pos) {
        List<String> fitting = new ArrayList<>();
        boolean ether = level.dimension() == EtherTravel.ETHER;
        int maxClass = 4;
        if (!ether) {
            int threat = ThreatScale.rollLevel(level, pos, random);
            maxClass = threat <= 8 ? 3 : threat <= 16 ? 4 : 5;
        }
        for (String species : kind.species()) {
            int demonClass = classOf(species);
            // Os colossos de classe 5 aparecem com menos frequência nos bandos do Éter.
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

    private static int classOf(String species) {
        var entry = com.thesummoner.data.DemonSpeciesRegistry.getById(TheSummonerMod.MOD_ID + ":" + species);
        return entry == null ? 2 : entry.demonClass();
    }

    private static void spawnGroup(ServerLevel level, String species, BlockPos center, int size, boolean residents) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, species));
        if (type == null) {
            return;
        }
        RandomSource random = level.getRandom();
        int base = ThreatScale.rollLevel(level, center, random);
        List<BlockPos> spots = new ArrayList<>();
        for (int tries = 0; tries < 30 && spots.size() < size; tries++) {
            int radius = residents ? 5 : 3;
            int x = center.getX() + random.nextInt(radius * 2 + 1) - radius;
            int z = center.getZ() + random.nextInt(radius * 2 + 1) - radius;
            if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) {
                continue;
            }
            BlockPos spot = surface(level, x, z);
            if (Math.abs(spot.getY() - center.getY()) <= 3 && standable(level, spot)) {
                spots.add(spot);
            }
        }
        if (spots.isEmpty()) {
            if (!residents && !standable(level, center)) {
                return;
            }
            spots.add(center);
        }
        int found = spots.size();
        while (spots.size() < size) {
            spots.add(spots.get(spots.size() % found));
        }
        for (int i = 0; i < size; i++) {
            if (!(type.create(level, EntitySpawnReason.NATURAL) instanceof Mob mob)) {
                return;
            }
            BlockPos spot = spots.get(i);
            mob.snapTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            for (int lift = 1; lift <= 4 && !level.noBlockCollision(mob, mob.getBoundingBox()); lift++) {
                mob.snapTo(spot.getX() + 0.5D, spot.getY() + lift, spot.getZ() + 0.5D);
            }
            int combat = i == 0 ? base + 1 : Math.max(1, base - 2 + random.nextInt(3));
            if (mob instanceof SalamanderEntity demon) {
                demon.applyCombatLevel(combat);
            } else if (mob instanceof LesserMiteEntity mite) {
                mite.applyCombatLevel(combat);
            }
            if (residents) {
                mob.setHomeTo(center, 14);
                mob.setPersistenceRequired();
            }
            level.addFreshEntity(mob);
        }
    }

    private static BlockPos surface(ServerLevel level, int x, int z) {
        return new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    private static boolean standable(ServerLevel level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        BlockState at = level.getBlockState(pos);
        return !below.isAir() && below.getFluidState().isEmpty() && !below.is(BlockTags.LEAVES) && !below.is(BlockTags.LOGS)
                && !below.is(Blocks.MAGMA_BLOCK) && !below.is(Blocks.CAMPFIRE) && !below.is(Blocks.SOUL_CAMPFIRE)
                && !below.is(Blocks.CACTUS) && at.getFluidState().isEmpty() && !at.is(Blocks.COBWEB);
    }

    private static void buildHabitat(ServerLevel level, int x, int z) {
        BlockPos origin = surface(level, x, z);
        if (!standable(level, origin)) {
            return;
        }
        long key = BlockPos.asLong(x, level.dimension() == EtherTravel.ETHER ? 1 : 0, z);
        if (BUILT.contains(key)) {
            return;
        }
        for (int[] o : new int[][]{{-4, 0}, {4, 0}, {0, -4}, {0, 4}}) {
            BlockPos edge = surface(level, x + o[0], z + o[1]);
            if (Math.abs(edge.getY() - origin.getY()) > 3 || !standable(level, edge)) {
                return;
            }
        }
        if (StructureCompat.blocksExpeditionSite(level, origin, 5)) {
            return;
        }
        RandomSource random = RandomSource.create(mix(level.getSeed() + x * 31L + z * 17L));
        boolean ether = level.dimension() == EtherTravel.ETHER;
        Holder<Biome> biome = level.getBiome(origin);
        Kind[] kinds = ether ? etherKinds(level, origin) : overworldKinds(biome);
        if (kinds.length == 0) {
            return;
        }
        Kind kind = kinds[random.nextInt(kinds.length)];
        // Evita misturar uma moradia com as outras estruturas pontuais do mod.
        if (occupiedByOurSite(level, origin)) {
            return;
        }
        BUILT.add(key);
        String species = pick(kind, random, level, origin);
        Builder b = new Builder(level, origin, random, biome, ether);
        BlockPos spawn = switch (kind.habitat()) {
            case DEN -> b.den(species.equals("gorgon"));
            case NEST -> b.nest();
            case BONES -> b.bones();
            case HIVE -> b.hive();
            case WEB -> b.web();
            case EMBERS -> b.embers();
            case MARSH -> b.marsh();
            case SHRINE -> b.shrine(species);
            case MEADOW -> b.meadow();
            case BURROW -> b.burrow();
            case HOLLOW -> b.hollow();
        };
        if (!level.getGameRules().get(GameRules.SPAWN_MOBS)) {
            return;
        }
        int size;
        if (ether) {
            size = 3 + random.nextInt(3);
        } else {
            int demonClass = classOf(species);
            size = demonClass >= 5 ? 1 : demonClass >= 4 ? 1 + random.nextInt(2) : 2 + random.nextInt(3);
        }
        spawnGroup(level, species, surface(level, spawn.getX(), spawn.getZ()), size, true);
    }

    private static boolean occupiedByOurSite(ServerLevel level, BlockPos origin) {
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int dy = -1; dy <= 3; dy++) {
                    BlockState state = level.getBlockState(origin.offset(dx, dy, dz));
                    if (state.is(Blocks.CHEST) || state.is(Blocks.COBBLED_DEEPSLATE) || state.is(Blocks.POLISHED_DEEPSLATE)
                            || state.is(Blocks.DEEPSLATE_BRICKS) || state.is(com.thesummoner.registry.ModBlocks.ETHER_ANCHOR)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static final class Builder {
        final ServerLevel level;
        final BlockPos o;
        final RandomSource r;
        final boolean ether;
        final boolean dead;
        final boolean sandy;
        final Block soil;
        final Block rock;
        final Block log;
        final Block grass;

        Builder(ServerLevel level, BlockPos origin, RandomSource random, Holder<Biome> biome, boolean ether) {
            this.level = level;
            this.o = origin;
            this.r = random;
            this.ether = ether;
            this.dead = biome.is(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "deadlands"));
            this.sandy = biome.is(Biomes.DESERT) || biome.is(BiomeTags.IS_BADLANDS);
            this.soil = dead ? Blocks.SOUL_SOIL : ether ? Blocks.PODZOL : biome.is(BiomeTags.IS_BADLANDS) ? Blocks.TERRACOTTA
                    : sandy ? Blocks.SMOOTH_SANDSTONE : Blocks.COARSE_DIRT;
            this.rock = dead ? Blocks.BLACKSTONE : ether ? Blocks.TUFF : biome.is(BiomeTags.IS_BADLANDS) ? Blocks.DYED_TERRACOTTA.orange()
                    : sandy ? Blocks.SANDSTONE : biome.is(BiomeTags.IS_MOUNTAIN) ? Blocks.STONE : Blocks.COBBLESTONE;
            this.log = ether ? Blocks.DARK_OAK_LOG : biome.is(BiomeTags.IS_JUNGLE) ? Blocks.JUNGLE_LOG
                    : biome.is(BiomeTags.IS_SAVANNA) || sandy ? Blocks.ACACIA_LOG
                    : biome.is(BiomeTags.IS_TAIGA) || biome.is(BiomeTags.IS_MOUNTAIN) ? Blocks.SPRUCE_LOG : Blocks.OAK_LOG;
            this.grass = sandy || dead ? Blocks.DEAD_BUSH : Blocks.SHORT_GRASS;
        }

        void set(int dx, int dy, int dz, Block block) {
            set(dx, dy, dz, block.defaultBlockState());
        }

        void set(int dx, int dy, int dz, BlockState state) {
            level.setBlock(o.offset(dx, dy, dz), state, 2);
        }

        void pillar(int dx, int dy, int dz, Block block, Direction.Axis axis) {
            BlockState state = block.defaultBlockState();
            if (state.hasProperty(RotatedPillarBlock.AXIS)) {
                state = state.setValue(RotatedPillarBlock.AXIS, axis);
            }
            set(dx, dy, dz, state);
        }

        int ground(int dx, int dz) {
            return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o.getX() + dx, o.getZ() + dz) - o.getY();
        }

        void clear(int radius, int height) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz > radius * radius + 1) {
                        continue;
                    }
                    int g = ground(dx, dz);
                    for (int dy = Math.min(g, 0) - 1; dy < -1; dy++) {
                        set(dx, dy, dz, soil);
                    }
                    set(dx, -1, dz, soil == Blocks.SMOOTH_SANDSTONE ? Blocks.SAND : soil);
                    for (int dy = 0; dy < Math.max(height, g + 1); dy++) {
                        BlockState state = level.getBlockState(o.offset(dx, dy, dz));
                        if (!state.isAir() && !state.is(BlockTags.LEAVES)) {
                            set(dx, dy, dz, Blocks.AIR);
                        } else if (state.is(BlockTags.LEAVES) && dy < 3) {
                            set(dx, dy, dz, Blocks.AIR);
                        }
                    }
                }
            }
        }

        void scatterBones(int count, int radius) {
            for (int i = 0; i < count; i++) {
                int dx = r.nextInt(radius * 2 + 1) - radius;
                int dz = r.nextInt(radius * 2 + 1) - radius;
                BlockPos at = o.offset(dx, 0, dz);
                BlockState below = level.getBlockState(at.below());
                if (!level.getBlockState(at).isAir() || below.isAir() || !below.getFluidState().isEmpty()) {
                    continue;
                }
                switch (r.nextInt(4)) {
                    case 0 -> set(dx, 0, dz, Blocks.SKELETON_SKULL.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.SkullBlock.ROTATION, r.nextInt(16)));
                    case 1 -> pillar(dx, -1, dz, Blocks.BONE_BLOCK, Direction.Axis.X);
                    case 2 -> pillar(dx, -1, dz, Blocks.BONE_BLOCK, Direction.Axis.Z);
                    default -> pillar(dx, 0, dz, Blocks.BONE_BLOCK, Direction.Axis.X);
                }
            }
        }

        void stash(int dx, int dy, int dz, ItemStack... loot) {
            set(dx, dy, dz, Blocks.BARREL);
            if (level.getBlockEntity(o.offset(dx, dy, dz)) instanceof BarrelBlockEntity barrel) {
                for (int i = 0; i < loot.length; i++) {
                    barrel.setItem(i * 9 + r.nextInt(8), loot[i]);
                }
                if (ether) {
                    barrel.setItem(26, new ItemStack(ModItems.ETHER_SHARD, 1 + r.nextInt(2)));
                }
                barrel.setChanged();
            }
        }

        BlockPos front() {
            return o.offset(0, 0, 5);
        }

        /** Toca escavada numa elevação, com entrada virada ao sul e ossos na porta. */
        BlockPos den(boolean stony) {
            Block mound = stony ? Blocks.STONE : soil;
            clear(5, 5);
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -5; dz <= 2; dz++) {
                    for (int dy = 0; dy <= 4; dy++) {
                        double d = (dx * dx) / 16.0 + (dy * dy) / 16.0 + ((dz + 1.5) * (dz + 1.5)) / 12.0;
                        if (d > 1.0) {
                            continue;
                        }
                        boolean hollow = Math.abs(dx) <= 2 && dy <= 2 && dz >= -3;
                        if (hollow) {
                            set(dx, dy, dz, Blocks.AIR);
                        } else {
                            Block filler = mound;
                            if (r.nextInt(4) == 0) {
                                filler = rock;
                            } else if (r.nextInt(3) == 0) {
                                filler = stony ? Blocks.ANDESITE : dead ? Blocks.SOUL_SAND : sandy ? Blocks.SANDSTONE : Blocks.ROOTED_DIRT;
                            }
                            set(dx, dy, dz, filler);
                        }
                    }
                }
            }
            for (int dz = -2; dz <= 3; dz++) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = 0; dy <= 1 + (dx == 0 ? 1 : 0); dy++) {
                        set(dx, dy, dz, Blocks.AIR);
                    }
                }
            }
            set(-2, 0, -2, ether ? Blocks.SOUL_SOIL : Blocks.HAY_BLOCK);
            set(2, 0, -2, Blocks.BONE_BLOCK);
            set(1, 0, -3, Blocks.SKELETON_SKULL);
            stash(-1, 0, -3, new ItemStack(Items.BONE, 3 + r.nextInt(4)), new ItemStack(Items.LEATHER, 2));
            for (int dy = 0; dy <= 2; dy++) {
                pillar(-2, dy, 2, Blocks.BONE_BLOCK, Direction.Axis.Y);
                pillar(2, dy, 2, Blocks.BONE_BLOCK, Direction.Axis.Y);
            }
            scatterBones(4, 4);
            return front();
        }

        /** Ninho grande de galhos e palha sobre um pedestal de pedra. */
        BlockPos nest() {
            clear(5, 10);
            for (int dy = 0; dy < 4; dy++) {
                int rad = dy < 2 ? 1 : 0;
                for (int dx = -rad; dx <= rad; dx++) {
                    for (int dz = -rad; dz <= rad; dz++) {
                        set(dx, dy, dz, rock);
                    }
                }
            }
            int y = 4;
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d > 3.4) {
                        continue;
                    }
                    if (d > 2.2) {
                        Direction.Axis axis = Math.abs(dx) > Math.abs(dz) ? Direction.Axis.Z : Direction.Axis.X;
                        pillar(dx, y, dz, log, axis);
                        pillar(dx, y + 1, dz, log, axis);
                        if (r.nextInt(3) == 0) {
                            pillar(dx, y + 2, dz, log, axis);
                        }
                    } else {
                        set(dx, y, dz, Blocks.HAY_BLOCK);
                        if (r.nextInt(5) == 0) {
                            set(dx, y + 1, dz, Blocks.MOSS_CARPET);
                        }
                    }
                }
            }
            set(-1, y + 1, 0, Blocks.CALCITE);
            set(1, y + 1, -1, Blocks.CALCITE);
            if (r.nextBoolean()) {
                set(0, y + 1, 1, Blocks.BONE_BLOCK);
            }
            scatterBones(5, 4);
            stash(2, 0, 2, new ItemStack(Items.FEATHER, 4 + r.nextInt(5)), new ItemStack(Items.EGG, 2));
            return o.offset(0, 0, 4);
        }

        /** Ossada espalhada com a carcaça de uma presa grande. */
        BlockPos bones() {
            clear(5, 6);
            for (int dz = -4; dz <= 4; dz++) {
                pillar(0, 0, dz, Blocks.BONE_BLOCK, Direction.Axis.Z);
            }
            for (int dz = -3; dz <= 2; dz += 2) {
                for (int side : new int[]{-1, 1}) {
                    pillar(side, 0, dz, Blocks.BONE_BLOCK, Direction.Axis.X);
                    pillar(side * 2, 1, dz, Blocks.BONE_BLOCK, Direction.Axis.Y);
                    pillar(side * 2, 2, dz, Blocks.BONE_BLOCK, Direction.Axis.Y);
                    pillar(side, 3, dz, Blocks.BONE_BLOCK, Direction.Axis.X);
                }
            }
            set(0, 0, -5, Blocks.SKELETON_SKULL);
            set(0, 1, -4, Blocks.SKELETON_SKULL);
            scatterBones(9, 5);
            set(3, 0, 3, Blocks.BONE_BLOCK);
            set(3, 1, 3, Blocks.SKELETON_SKULL);
            stash(-3, 0, 3, new ItemStack(Items.BONE, 4 + r.nextInt(4)), new ItemStack(Items.BEEF, 2));
            return o.offset(0, 0, 5);
        }

        /** Colmeia pendente de um tronco torto. */
        BlockPos hive() {
            clear(4, 8);
            for (int dy = 0; dy <= 5; dy++) {
                pillar(-2, dy, 0, log, Direction.Axis.Y);
            }
            for (int dx = -1; dx <= 1; dx++) {
                pillar(dx, 5, 0, log, Direction.Axis.X);
            }
            for (int dy = 1; dy <= 4; dy++) {
                int rad = dy == 1 || dy == 4 ? 1 : 2;
                for (int dx = -rad; dx <= rad; dx++) {
                    for (int dz = -rad; dz <= rad; dz++) {
                        if (dx + 1 <= -2 || dx * dx + dz * dz > rad * rad + 1) {
                            continue;
                        }
                        set(dx + 1, dy, dz, (dy + dx) % 2 == 0 ? Blocks.HONEYCOMB_BLOCK : Blocks.BEE_NEST);
                    }
                }
            }
            set(1, 2, 2, Blocks.AIR);
            for (int i = 0; i < 10; i++) {
                int dx = r.nextInt(9) - 4;
                int dz = r.nextInt(9) - 4;
                if (level.getBlockState(o.offset(dx, 0, dz)).isAir() && !level.getBlockState(o.offset(dx, -1, dz)).isAir()) {
                    if (!ether && !sandy) {
                        set(dx, -1, dz, Blocks.GRASS_BLOCK);
                        set(dx, 0, dz, r.nextBoolean() ? Blocks.POPPY : Blocks.DANDELION);
                    }
                }
            }
            stash(-2, 0, 2, new ItemStack(Items.HONEYCOMB, 2 + r.nextInt(3)), new ItemStack(Items.HONEY_BOTTLE));
            return o.offset(0, 0, 4);
        }

        /** Teias esticadas entre troncos secos. */
        BlockPos web() {
            clear(5, 7);
            int[][] posts = {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
            for (int[] p : posts) {
                int h = 3 + r.nextInt(2);
                for (int dy = 0; dy < h; dy++) {
                    pillar(p[0], dy, p[1], log, Direction.Axis.Y);
                }
            }
            for (int i = -2; i <= 2; i++) {
                pillar(i, 3, -3, log, Direction.Axis.X);
                pillar(-3, 3, i, log, Direction.Axis.Z);
                set(i, 2, -3, Blocks.COBWEB);
                set(i, 1, -3, Blocks.COBWEB);
                set(-3, 2, i, Blocks.COBWEB);
            }
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if ((Math.abs(dx) == Math.abs(dz) || dx == 0 || dz == 0) && r.nextInt(4) != 0) {
                        set(dx, 3, dz, Blocks.COBWEB);
                    }
                }
            }
            set(0, 0, 0, Blocks.BONE_BLOCK);
            set(0, 1, 0, Blocks.SKELETON_SKULL);
            set(-1, 1, -2, Blocks.COBWEB);
            set(-2, 1, 0, Blocks.COBWEB);
            stash(1, 0, -1, new ItemStack(Items.STRING, 4 + r.nextInt(4)), new ItemStack(Items.SPIDER_EYE, 2));
            return front();
        }

        /** Cratera chamuscada para os demônios de fogo. */
        BlockPos embers() {
            clear(5, 5);
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d > 5.2) {
                        continue;
                    }
                    Block floor = d < 1.6 ? Blocks.SHROOMLIGHT : d < 2.6 ? Blocks.NETHERRACK
                            : r.nextInt(3) == 0 ? Blocks.BASALT : Blocks.BLACKSTONE;
                    set(dx, -1, dz, floor);
                    if (d > 4 && r.nextInt(3) == 0) {
                        set(dx, 0, dz, r.nextBoolean() ? Blocks.BASALT : Blocks.BLACKSTONE);
                    }
                }
            }
            for (int[] p : new int[][]{{-3, -3}, {3, -2}, {-3, 2}}) {
                int h = 2 + r.nextInt(3);
                for (int dy = 0; dy < h; dy++) {
                    pillar(p[0], dy, p[1], Blocks.BASALT, Direction.Axis.Y);
                }
            }
            pillar(0, 0, 0, Blocks.BASALT, Direction.Axis.Y);
            set(0, 1, 0, Blocks.GLOWSTONE);
            set(0, 2, 0, Blocks.BLACKSTONE_SLAB);
            scatterBones(3, 4);
            stash(2, 0, 1, new ItemStack(Items.COAL, 3 + r.nextInt(3)), new ItemStack(Items.BLAZE_POWDER));
            return o.offset(0, 0, 4);
        }

        /** Poça lamacenta cercada de pedras musgosas. */
        BlockPos marsh() {
            clear(5, 4);
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d > 5.2) {
                        continue;
                    }
                    set(dx, -1, dz, Blocks.MUD);
                    if (d < 3) {
                        set(dx, -3, dz, Blocks.MUD);
                        set(dx, -2, dz, Blocks.WATER);
                        set(dx, -1, dz, Blocks.WATER);
                        if (d < 2.2 && r.nextInt(5) == 0) {
                            set(dx, 0, dz, Blocks.LILY_PAD);
                        }
                    } else if (d < 4.2) {
                        set(dx, -2, dz, Blocks.MUD);
                    }
                    if (d > 3.5 && r.nextInt(5) == 0) {
                        set(dx, 0, dz, Blocks.MOSSY_COBBLESTONE);
                    }
                }
            }
            pillar(-4, 0, 0, Blocks.MANGROVE_LOG, Direction.Axis.Y);
            pillar(-4, 1, 0, Blocks.MANGROVE_LOG, Direction.Axis.Y);
            set(-4, 2, 0, Blocks.LANTERN);
            stash(4, 0, -1, new ItemStack(Items.COD, 3), new ItemStack(Items.LILY_PAD, 2));
            return o.offset(0, 0, 5);
        }

        /** Círculo de pedras para espíritos, luzes e colossos. */
        BlockPos shrine(String species) {
            clear(5, 7);
            boolean spirit = species.equals("wraith");
            boolean wisp = species.equals("will_o_the_wisp");
            boolean desert = species.equals("anubid");
            Block pillar = spirit ? Blocks.BLACKSTONE : wisp ? Blocks.MOSSY_COBBLESTONE : desert ? Blocks.CHISELED_SANDSTONE : Blocks.STONE;
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) <= 4) {
                        set(dx, -1, dz, desert ? Blocks.SANDSTONE : spirit ? Blocks.OBSIDIAN : Blocks.MOSSY_COBBLESTONE);
                    }
                }
            }
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3.0;
                int dx = (int) Math.round(Math.cos(a) * 4);
                int dz = (int) Math.round(Math.sin(a) * 4);
                int h = 2 + r.nextInt(3);
                for (int dy = 0; dy < h; dy++) {
                    set(dx, dy, dz, pillar);
                }
                if (spirit || wisp) {
                    set(dx, h, dz, Blocks.SOUL_LANTERN);
                } else if (desert && i % 2 == 0) {
                    set(dx, h, dz, Blocks.SKELETON_SKULL);
                }
            }
            if (spirit) {
                set(0, 0, 0, Blocks.CRYING_OBSIDIAN);
                set(0, 1, 0, Blocks.SOUL_LANTERN);
            } else if (wisp) {
                set(0, 0, 0, Blocks.SHROOMLIGHT);
            } else {
                set(0, 0, 0, pillar);
                set(0, 1, 0, pillar);
            }
            stash(1, 0, 1, new ItemStack(spirit || wisp ? Items.GLOWSTONE_DUST : Items.FLINT, 3),
                    new ItemStack(desert ? Items.GOLD_NUGGET : Items.AMETHYST_SHARD, 2));
            return o.offset(0, 0, 3);
        }

        /** Campo de pasto com trilha pisada. */
        BlockPos meadow() {
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    if (dx * dx + dz * dz > 26) {
                        continue;
                    }
                    int g = ground(dx, dz);
                    BlockState top = level.getBlockState(o.offset(dx, g - 1, dz));
                    if (!top.is(BlockTags.DIRT) && !top.is(Blocks.GRASS_BLOCK)) {
                        continue;
                    }
                    if (Math.abs(dx) <= 1) {
                        set(dx, g - 1, dz, dead ? Blocks.SOUL_SOIL : Blocks.DIRT_PATH);
                        set(dx, g, dz, Blocks.AIR);
                        continue;
                    }
                    if (level.getBlockState(o.offset(dx, g, dz)).isAir() && r.nextInt(3) == 0) {
                        set(dx, g, dz, grass);
                    }
                }
            }
            set(-3, ground(-3, 0), 0, Blocks.HAY_BLOCK);
            set(-2, ground(-2, 1), 1, Blocks.HAY_BLOCK);
            set(3, ground(3, -1), -1, rock);
            set(3, ground(3, 0), 0, rock);
            stash(4, ground(4, 2), 2, new ItemStack(Items.WHEAT, 4), new ItemStack(Items.RABBIT_HIDE, 2));
            return o;
        }

        /** Várias tocas baixas abertas na terra. */
        BlockPos burrow() {
            clear(5, 4);
            for (int[] p : new int[][]{{-3, -2}, {2, -3}, {1, 3}, {3, 0}}) {
                int x = p[0];
                int z = p[1];
                set(x, -2, z, soil);
                set(x, -1, z, Blocks.AIR);
                set(x - 1, 0, z, soil);
                set(x + 1, 0, z, soil);
                set(x, 0, z - 1, soil);
                set(x, 1, z - 1, soil);
                set(x - 1, 0, z - 1, rock);
                set(x + 1, 0, z - 1, soil);
            }
            scatterBones(3, 5);
            stash(-2, 0, 3, new ItemStack(ether ? Items.IRON_NUGGET : Items.WHEAT_SEEDS, 3 + r.nextInt(4)),
                    new ItemStack(Items.GOLD_NUGGET, 2));
            return o;
        }

        /** Abrigo sob um tronco caído coberto de musgo. */
        BlockPos hollow() {
            clear(5, 5);
            for (int dx = -4; dx <= 4; dx++) {
                pillar(dx, 2, -1, log, Direction.Axis.X);
                pillar(dx, 2, 0, log, Direction.Axis.X);
                if (r.nextBoolean()) {
                    if (dead) {
                        pillar(dx, 3, -1, Blocks.DARK_OAK_LOG, Direction.Axis.X);
                    } else {
                        set(dx, 3, -1, Blocks.MOSS_CARPET);
                    }
                }
            }
            for (int dy = 0; dy <= 1; dy++) {
                pillar(-4, dy, -1, log, Direction.Axis.Y);
                pillar(-4, dy, 0, log, Direction.Axis.Y);
                for (int dz = -1; dz <= 0; dz++) {
                    set(4, dy, dz, rock);
                }
            }
            for (int dx = -3; dx <= 3; dx++) {
                set(dx, 0, -2, dx % 2 == 0 ? rock : soil);
                set(dx, 1, -2, rock);
            }
            set(-2, 0, 0, ether ? Blocks.SOUL_SOIL : Blocks.MOSS_CARPET);
            set(1, 0, -1, Blocks.BONE_BLOCK);
            stash(2, 0, -1, new ItemStack(Items.LEATHER, 2 + r.nextInt(2)), new ItemStack(Items.STICK, 4));
            scatterBones(3, 4);
            return o.offset(0, 0, 3);
        }
    }

}
