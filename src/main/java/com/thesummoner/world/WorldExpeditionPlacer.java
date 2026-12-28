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
            if (!generated) {
                return;
            }
            RandomSource random = level.getRandom();
            int x = chunk.getPos().getMiddleBlockX();
            int z = chunk.getPos().getMiddleBlockZ();
            if (level.dimension() == Level.OVERWORLD) {
                if (Math.floorMod(x * 31 + z * 17, 97) == 0 && random.nextFloat() < 0.55F) {
                    PENDING.add(new Pending(level, x, z, Site.TOWER));
                } else if (Math.floorMod(x * 13 + z * 29, 113) == 0 && random.nextFloat() < 0.45F) {
                    PENDING.add(new Pending(level, x, z, Site.SHRINE));
                } else if (Math.floorMod(x * 7 + z * 19, 89) == 0 && random.nextFloat() < 0.25F) {
                    PENDING.add(new Pending(level, x + 2, z + 2, Site.WANDERER));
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
                if (level.getChunkSource().getChunkNow(pending.x >> 4, pending.z >> 4) == null) {
                    if (++pending.attempts <= 200) {
                        PENDING.add(pending);
                    }
                    continue;
                }
                BlockPos origin = surface(level, pending.x, pending.z);
                if ((pending.site == Site.TOWER || pending.site == Site.SHRINE || pending.site == Site.RUIN)
                        && (DemonHabitats.hasHabitat(level, pending.x, pending.z)
                        || StructureCompat.blocksExpeditionSite(level, origin, pending.site == Site.RUIN ? 3 : 2))) {
                    continue;
                }
                switch (pending.site) {
                    case TOWER -> placeOrcTower(level, origin);
                    case SHRINE -> placeShrine(level, origin);
                    case WANDERER -> spawnNpc(level, origin, "wandering_summoner");
                    case RUIN -> placeEtherRuin(level, origin);
                }
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            PENDING.clear();
            PLACED.clear();
        });
    }

    private enum Site { TOWER, SHRINE, WANDERER, RUIN }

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

    private static BlockPos surface(ServerLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        return new BlockPos(x, y, z);
    }

    private static void placeOrcTower(ServerLevel level, BlockPos origin) {
        String key = "tower@" + origin.getX() + "," + origin.getZ();
        if (!PLACED.add(key) || level.getBlockState(origin).is(Blocks.COBBLED_DEEPSLATE)) {
            return;
        }
        for (int dy = 0; dy <= 8; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (dy == 0) {
                        level.setBlock(pos, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), 3);
                    } else if (edge) {
                        level.setBlock(pos, dy == 8 ? Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState()
                                : Blocks.COBBLED_DEEPSLATE.defaultBlockState(), 3);
                    } else {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        level.setBlock(origin.offset(0, 1, 2), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(origin.offset(0, 2, 2), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(origin.offset(0, 1, 0), Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(origin.offset(0, 1, 0)) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.ORC_TOKEN, 2));
            chest.setItem(1, new ItemStack(ModItems.HEALING_SALVE));
            chest.setChanged();
        }
        spawnBoss(level, origin.offset(0, 1, 0), false);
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
