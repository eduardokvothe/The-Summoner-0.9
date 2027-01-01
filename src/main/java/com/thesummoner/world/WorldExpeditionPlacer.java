package com.thesummoner.world;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.entity.SummonerBossEntity;
import com.thesummoner.entity.SummonerNpcEntity;
import com.thesummoner.registry.ModBlocks;
import com.thesummoner.registry.ModEntities;
import com.thesummoner.registry.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Torres orcs, santuários de invocação e ruínas do Éter. */
public final class WorldExpeditionPlacer {

    private static final Set<String> PLACED = ConcurrentHashMap.newKeySet();
    private static final Queue<Pending> PENDING = new ConcurrentLinkedQueue<>();

    private WorldExpeditionPlacer() {
    }

    public static void register() {
        // Durante o CHUNK_LOAD o chunk ainda nao esta pronto: acessar o mundo aqui trava o servidor.
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> {
            int x = chunk.getPos().getMiddleBlockX();
            int z = chunk.getPos().getMiddleBlockZ();
            if (!generated) {
                if (level.dimension() == Level.OVERWORLD || level.dimension() == EtherTravel.ETHER) {
                    PENDING.add(new Pending(level, x, z, Site.REMEMBER));
                }
                return;
            }
            RandomSource random = level.getRandom();
            if (level.dimension() == Level.OVERWORLD) {
                if (Math.floorMod(x * 31 + z * 17, 97) == 0 && random.nextFloat() < 0.55F) {
                    PENDING.add(new Pending(level, x, z, Site.TOWER));
                } else if (Math.floorMod(x * 13 + z * 29, 113) == 0 && random.nextFloat() < 0.45F) {
                    PENDING.add(new Pending(level, x, z, Site.SHRINE));
                } else if (Math.floorMod(x * 7 + z * 19, 89) == 0 && random.nextFloat() < 0.25F) {
                    PENDING.add(new Pending(level, x + 2, z + 2, Site.WANDERER));
                } else if (Math.floorMod(x * 41 + z * 11, 211) == 0 && random.nextFloat() < 0.70F) {
                    PENDING.add(new Pending(level, x, z, Site.CORCILLUM));
                } else if (Math.floorMod(x * 23 + z * 37, 173) == 0 && random.nextFloat() < 0.65F) {
                    PENDING.add(new Pending(level, x, z, Site.PYRAMID));
                }
            } else if (level.dimension() == EtherTravel.ETHER) {
                if (Math.floorMod(x * 11 + z * 23, 73) == 0) {
                    PENDING.add(new Pending(level, x, z, Site.RUIN));
                }
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int count = PENDING.size();
            for (int i = 0; i < count; i++) {
                Pending pending = PENDING.poll();
                if (pending == null) {
                    break;
                }
                ServerLevel level = pending.level;
                if (level.getServer() != server) {
                    continue;
                }
                int reach = pending.site == Site.CORCILLUM ? CorcillumBuilder.RADIUS + 2
                        : pending.site == Site.PYRAMID ? OrcPyramidBuilder.RADIUS + 2 : 0;
                if (!areaReady(level, pending.x, pending.z, reach)) {
                    if (++pending.attempts <= 200) {
                        PENDING.add(pending);
                    }
                    continue;
                }
                if (pending.site == Site.REMEMBER) {
                    remember(level, pending.x, pending.z);
                    continue;
                }
                BlockPos origin = surface(level, pending.x, pending.z);
                int radius = pending.site == Site.CORCILLUM ? CorcillumBuilder.RADIUS
                        : pending.site == Site.PYRAMID ? OrcPyramidBuilder.RADIUS
                        : pending.site == Site.RUIN ? 3 : pending.site == Site.TOWER ? OrcTowerBuilder.RADIUS : 2;
                if ((pending.site == Site.TOWER || pending.site == Site.SHRINE || pending.site == Site.RUIN
                        || pending.site == Site.CORCILLUM || pending.site == Site.PYRAMID)
                        && (DemonHabitats.hasHabitat(level, pending.x, pending.z)
                        || StructureCompat.blocksExpeditionSite(level, origin, radius))) {
                    continue;
                }
                switch (pending.site) {
                    case TOWER -> placeOrcTower(level, origin);
                    case SHRINE -> placeShrine(level, origin);
                    case WANDERER -> spawnNpc(level, origin, "wandering_summoner");
                    case RUIN -> placeEtherRuin(level, origin);
                    case CORCILLUM -> placeCorcillum(level, origin);
                    case PYRAMID -> placePyramid(level, origin);
                }
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            PENDING.clear();
            PLACED.clear();
            LANDMARKS.clear();
        });
    }

    private enum Site { TOWER, SHRINE, WANDERER, RUIN, CORCILLUM, PYRAMID, REMEMBER }

    public record Landmark(String kind, BlockPos pos) {
    }

    private static final Map<String, Landmark> LANDMARKS = new ConcurrentHashMap<>();

    private static final class Pending {
        private final ServerLevel level;
        private final int x;
        private final int z;
        private final Site site;
        private int attempts;

        private Pending(ServerLevel level, int x, int z, Site site) {
            this.level = level;
            this.x = x;
            this.z = z;
            this.site = site;
        }
    }

    public static List<Landmark> landmarksNear(ServerLevel level, int x, int z, int chunkRadius) {
        List<Landmark> found = new ArrayList<>();
        int reach = chunkRadius * 16;
        for (Landmark landmark : LANDMARKS.values()) {
            if (Math.abs(landmark.pos.getX() - x) <= reach && Math.abs(landmark.pos.getZ() - z) <= reach
                    && (landmark.kind().equals("ruin") == (level.dimension() == EtherTravel.ETHER))) {
                found.add(landmark);
            }
        }
        return found;
    }

    private static boolean areaReady(ServerLevel level, int x, int z, int reach) {
        if (reach <= 0) {
            return level.getChunkSource().getChunkNow(x >> 4, z >> 4) != null;
        }
        for (int cx = (x - reach) >> 4; cx <= (x + reach) >> 4; cx++) {
            for (int cz = (z - reach) >> 4; cz <= (z + reach) >> 4; cz++) {
                if (level.getChunkSource().getChunkNow(cx, cz) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void remember(ServerLevel level, int x, int z) {
        BlockPos origin = surface(level, x, z);
        if (CorcillumBuilder.present(level, origin)) {
            LANDMARKS.putIfAbsent("corcillum@" + x + "," + z, new Landmark("corcillum", origin));
        } else if (OrcPyramidBuilder.present(level, origin)) {
            LANDMARKS.putIfAbsent("pyramid@" + x + "," + z, new Landmark("pyramid", origin));
        } else if (level.getBlockState(origin).is(Blocks.COBBLED_DEEPSLATE)) {
            LANDMARKS.putIfAbsent("tower@" + x + "," + z, new Landmark("tower", origin));
        } else if (level.getBlockState(origin).is(ModBlocks.PENTACLE_STONE)) {
            LANDMARKS.putIfAbsent("shrine@" + x + "," + z, new Landmark("shrine", origin));
        } else if (level.dimension() == EtherTravel.ETHER && level.getBlockState(origin.above()).is(ModBlocks.ETHER_CRYSTAL)) {
            LANDMARKS.putIfAbsent("ruin@" + x + "," + z, new Landmark("ruin", origin));
        }
    }

    private static void placeCorcillum(ServerLevel level, BlockPos origin) {
        String key = "corcillum@" + origin.getX() + "," + origin.getZ();
        if (!PLACED.add(key) || CorcillumBuilder.present(level, origin)) {
            LANDMARKS.putIfAbsent(key, new Landmark("corcillum", origin));
            return;
        }
        var biome = level.getBiome(origin);
        if (biome.is(net.minecraft.tags.BiomeTags.IS_OCEAN) || biome.is(net.minecraft.tags.BiomeTags.IS_RIVER)
                || biome.is(net.minecraft.tags.BiomeTags.IS_BEACH) || biome.is(net.minecraft.tags.BiomeTags.IS_JUNGLE)) {
            return;
        }
        CorcillumBuilder.build(level, origin);
        LANDMARKS.put(key, new Landmark("corcillum", origin));
        spawnNpc(level, origin.offset(0, 1, 2), "corcillum_herald");
        spawnGuard(level, origin.offset(-3, 1, 12));
        spawnGuard(level, origin.offset(3, 1, 12));
        spawnGuard(level, origin.offset(0, 1, -6));
        TheSummonerMod.LOGGER.info("Corcillum erguida em {}", origin.toShortString());
    }

    private static void placePyramid(ServerLevel level, BlockPos origin) {
        String key = "pyramid@" + origin.getX() + "," + origin.getZ();
        if (!PLACED.add(key) || OrcPyramidBuilder.present(level, origin)) {
            LANDMARKS.putIfAbsent(key, new Landmark("pyramid", origin));
            return;
        }
        var biome = level.getBiome(origin);
        if (!biome.is(net.minecraft.tags.BiomeTags.IS_JUNGLE)) {
            return;
        }
        OrcPyramidBuilder.build(level, origin);
        LANDMARKS.put(key, new Landmark("pyramid", origin));
        spawnBoss(level, OrcPyramidBuilder.summit(origin), false);
        spawnPrisoner(level, OrcPyramidBuilder.cell(origin));
        var boss = level.getEntitiesOfClass(SummonerBossEntity.class, new net.minecraft.world.phys.AABB(OrcPyramidBuilder.summit(origin)).inflate(4.0D));
        if (!boss.isEmpty()) {
            boss.get(0).addTag("the_summoner_khan");
            boss.get(0).setCustomName(Component.translatable("entity.the_summoner.orc_khan"));
        }
        spawnOrc(level, origin.offset(2, 1, 2), true);
        spawnOrc(level, origin.offset(-2, 1, 1), false);
        for (int i = 0; i < 4; i++) {
            var goblin = ModEntities.GOBLIN.create(level, EntitySpawnReason.STRUCTURE);
            if (goblin == null) {
                continue;
            }
            BlockPos pit = OrcPyramidBuilder.pit(origin).offset(i - 1, 0, (i % 2) * 2 - 1);
            goblin.setPos(pit.getX() + 0.5D, pit.getY(), pit.getZ() + 0.5D);
            goblin.setPersistenceRequired();
            level.addFreshEntity(goblin);
        }
        TheSummonerMod.LOGGER.info("Pirâmide orc erguida em {}", origin.toShortString());
    }

    private static void spawnPrisoner(ServerLevel level, BlockPos pos) {
        var npc = ModEntities.NPCS.get("lady_cavendish");
        if (npc == null) {
            return;
        }
        var prisoner = npc.create(level, EntitySpawnReason.STRUCTURE);
        if (prisoner == null) {
            return;
        }
        prisoner.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        prisoner.setCustomName(Component.translatable("entity.the_summoner.lady_cavendish"));
        prisoner.setCustomNameVisible(true);
        prisoner.setPersistenceRequired();
        level.addFreshEntity(prisoner);
    }

    private static void spawnGuard(ServerLevel level, BlockPos pos) {
        var guard = ModEntities.HOMINUM_GUARD.create(level, EntitySpawnReason.STRUCTURE);
        if (guard == null) {
            return;
        }
        guard.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        guard.setCustomName(Component.translatable("entity.the_summoner.hominum_guard"));
        guard.setCustomNameVisible(true);
        guard.setPersistenceRequired();
        level.addFreshEntity(guard);
    }

    private static void spawnOrc(ServerLevel level, BlockPos pos, boolean shaman) {
        var type = shaman ? ModEntities.ORC_SHAMAN : ModEntities.ORC_WARRIOR;
        var orc = type.create(level, EntitySpawnReason.STRUCTURE);
        if (orc == null) {
            return;
        }
        orc.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        orc.applyThreat(18, shaman);
        orc.setPersistenceRequired();
        level.addFreshEntity(orc);
    }

    private static BlockPos surface(ServerLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        return new BlockPos(x, y, z);
    }

    private static void placeOrcTower(ServerLevel level, BlockPos origin) {
        String key = "tower@" + origin.getX() + "," + origin.getZ();
        if (!PLACED.add(key) || level.getBlockState(origin).is(Blocks.COBBLED_DEEPSLATE)) {
            return;
        }
        OrcTowerBuilder.build(level, origin);
        spawnBoss(level, OrcTowerBuilder.bossPos(origin), false);
        LANDMARKS.put(key, new Landmark("tower", origin));
        TheSummonerMod.LOGGER.info("Torre orc erguida em {}", origin.toShortString());
    }

    private static void placeShrine(ServerLevel level, BlockPos origin) {
        String key = "shrine@" + origin.getX() + "," + origin.getZ();
        if (!PLACED.add(key) || level.getBlockState(origin).is(ModBlocks.PENTACLE_STONE)) {
            return;
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                level.setBlock(origin.offset(dx, 0, dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
            }
        }
        level.setBlock(origin, ModBlocks.PENTACLE_STONE.defaultBlockState(), 3);
        level.setBlock(origin.offset(2, 1, 2), ModBlocks.MANA_LANTERN.defaultBlockState(), 3);
        level.setBlock(origin.offset(-2, 1, -2), ModBlocks.MANA_LANTERN.defaultBlockState(), 3);
        level.setBlock(origin.offset(0, 1, 0), Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(origin.offset(0, 1, 0)) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.MANA_CRYSTAL, 2));
            chest.setItem(1, new ItemStack(ModItems.SUMMONER_CHALK, 4));
            chest.setChanged();
        }
        LANDMARKS.put(key, new Landmark("shrine", origin));
    }

    private static void placeEtherRuin(ServerLevel level, BlockPos origin) {
        String key = "ruin@" + origin.getX() + "," + origin.getZ();
        if (!PLACED.add(key) || level.getBlockState(origin.offset(0, 1, 0)).is(ModBlocks.ETHER_CRYSTAL)) {
            return;
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                level.setBlock(origin.offset(dx, 0, dz), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
                if (Math.abs(dx) == 3 || Math.abs(dz) == 3) {
                    level.setBlock(origin.offset(dx, 1, dz), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 3);
                    if ((dx + dz) % 2 == 0) {
                        level.setBlock(origin.offset(dx, 2, dz), Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState(), 3);
                    }
                }
            }
        }
        level.setBlock(origin.offset(0, 1, 0), ModBlocks.ETHER_CRYSTAL.defaultBlockState(), 3);
        level.setBlock(origin.offset(2, 1, 0), Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(origin.offset(2, 1, 0)) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.ETHER_SHARD, 4));
            chest.setItem(1, new ItemStack(ModItems.MANA_CRYSTAL, 2));
            chest.setChanged();
        }
        spawnNpc(level, origin.offset(-2, 1, 0), "ether_scout");
        spawnBoss(level, origin.offset(0, 1, 2), true);
        LANDMARKS.put(key, new Landmark("ruin", origin));
        TheSummonerMod.LOGGER.info("Ruína do Éter erguida em {}", origin.toShortString());
    }

    private static void spawnBoss(ServerLevel level, BlockPos pos, boolean ether) {
        var type = ether ? ModEntities.ETHER_WARDEN : ModEntities.ORC_WARLORD;
        SummonerBossEntity boss = type.create(level, EntitySpawnReason.STRUCTURE);
        if (boss == null) {
            return;
        }
        boss.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        boss.setCustomName(Component.translatable(ether ? "entity.the_summoner.ether_warden" : "entity.the_summoner.orc_warlord"));
        boss.setCustomNameVisible(true);
        level.addFreshEntity(boss);
    }

    public static void spawnNpc(ServerLevel level, BlockPos pos, String role) {
        var type = ModEntities.NPCS.get(role);
        if (type == null) {
            return;
        }
        if (!level.getEntitiesOfClass(SummonerNpcEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(8.0D),
                npc -> role.equals(npc.role())).isEmpty()) {
            return;
        }
        SummonerNpcEntity npc = type.create(level, EntitySpawnReason.STRUCTURE);
        if (npc == null) {
            return;
        }
        npc.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        npc.setCustomName(Component.translatable("entity.the_summoner." + role));
        npc.setCustomNameVisible(true);
        npc.setPersistenceRequired();
        level.addFreshEntity(npc);
    }
}
