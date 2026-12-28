package com.thesummoner.world;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.entity.HominumGuardEntity;
import com.thesummoner.loot.ScrollRarity;
import com.thesummoner.loot.VocansMap;
import com.thesummoner.registry.ModEntities;
import com.thesummoner.registry.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Acrescenta a cada vila um gabinete de demonologia e, quando o terreno permite,
 * uma guarnição contra incursões Orcs.
 */
public final class VillageAnnexPlacer {

    public static final String ELDER_TAG = "the_summoner_elder";
    private static final int HOUSE = 7;
    private static final int GARRISON = 9;
    private static final int STUDY = 9;
    private static final Map<String, PendingVillage> PENDING = new ConcurrentHashMap<>();
    private static int tick;

    private VillageAnnexPlacer() {
    }

    public static void register() {
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> {
            if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) {
                return;
            }
            for (var entry : chunk.getAllStarts().entrySet()) {
                if (StructureCompat.isSurfaceVillage(StructureCompat.holderOf(level, entry.getKey()))) {
                    queue(level, entry.getValue());
                }
            }
            int y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 8, 8);
            BlockPos sample = chunk.getPos().getMiddleBlockPosition(y);
            queue(level, level.structureManager().getStructureWithPieceAt(sample, StructureCompat::isSurfaceVillage));
        });

        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> PENDING.clear());

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tick++;
            if (tick % 40 != 0 || PENDING.isEmpty()) {
                return;
            }
            for (Map.Entry<String, PendingVillage> entry : PENDING.entrySet()) {
                PendingVillage pending = entry.getValue();
                if (pending.level.getServer() != server) {
                    continue;
                }
                if (tryFurnish(pending.level, entry.getKey(), pending)) {
                    PENDING.remove(entry.getKey());
                } else {
                    pending.attempts++;
                    if (pending.attempts > 30) {
                        PENDING.remove(entry.getKey());
                    }
                }
            }
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !(entity instanceof Villager villager)) {
                return InteractionResult.PASS;
            }
            if (!villager.entityTags().contains(ELDER_TAG)) {
                return InteractionResult.PASS;
            }
            serverPlayer.sendSystemMessage(Component.translatable("dialog.the_summoner.village_elder"));
            if (SummonerDataManager.villageHasVocansMap(villager.blockPosition(), serverPlayer.level())) {
                serverPlayer.sendSystemMessage(Component.translatable("dialog.the_summoner.village_elder_map"));
            }
            com.thesummoner.academy.BountyBoard.talkElder(serverPlayer);
            return InteractionResult.SUCCESS;
        });
    }

    private static void queue(ServerLevel level, StructureStart start) {
        if (start == null || start.getPieces().isEmpty()) {
            return;
        }
        String key = villageKey(level, start);
        if (SummonerDataManager.isVillageFurnished(key)) {
            return;
        }
        BlockPos center = start.getBoundingBox().getCenter();
        PENDING.putIfAbsent(key, new PendingVillage(level, start.getBoundingBox(),
                start.getChunkPos().getMiddleBlockPosition(center.getY())));
    }

    private static boolean tryFurnish(ServerLevel level, String key, PendingVillage pending) {
        if (SummonerDataManager.isVillageFurnished(key)) {
            return true;
        }
        SummonerDataManager.AnnexRecord old = SummonerDataManager.furnishedRecord(key);
        if (old != null && old.style() == 3) {
            return repairAnnexes(level, key, old);
        }
        if (old != null && old.style() < 3) {
            BlockPos oldOrigin = new BlockPos(old.x(), old.y(), old.z());
            if (!areaLoaded(level, oldOrigin.getX() - 2, oldOrigin.getZ() - 2, STUDY + 4, STUDY + 4)) {
                return false;
            }
            BlockPos elderOrigin = oldOrigin;
            if (old.style() < 2) {
                rebuildElderHouse(level, oldOrigin, old.hasMap());
                elderOrigin = oldOrigin.offset(-1, 0, -1);
            } else {
                clearElderPorch(level, elderOrigin);
            }
            rebuildNearbyGarrison(level, elderOrigin);
            SummonerDataManager.markVillageFurnished(key, old.hasMap(), elderOrigin);
            TheSummonerMod.LOGGER.info("Anexos de Hominum atualizados na vila {}", key);
            return true;
        }
        BlockPos elderSite = findSite(level, pending.box, pending.anchor, 0, STUDY);
        if (elderSite == null) {
            return false;
        }
        BlockPos elderPos = elderSite.offset(4, 1, 4);
        BlockPos biomePos = elderSite;
        int ax = pending.anchor.getX();
        int az = pending.anchor.getZ();
        if (level.getChunkSource().getChunkNow(ax >> 4, az >> 4) != null) {
            BlockPos villagePos = new BlockPos(ax, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ax, az), az);
            var villageBiome = level.getBiome(villagePos);
            if (villageBiome.is(net.minecraft.world.level.biome.Biomes.CHERRY_GROVE)
                    || villageBiome.is(net.minecraft.world.level.biome.Biomes.MUSHROOM_FIELDS)
                    || villageBiome.is(BiomeTags.IS_JUNGLE)) {
                biomePos = villagePos;
            }
        }
        Palette palette = paletteFor(level, biomePos);
        buildElderHouse(level, elderSite, palette);
        boolean map = level.getRandom().nextFloat() < 0.40F;
        fillElderChest(level, elderSite.offset(2, 1, 2), map);
        spawnElder(level, elderPos, biomePos == elderSite ? elderPos : biomePos);

        BlockPos garrisonSite = findSite(level, pending.box, elderSite, 12, GARRISON);
        if (garrisonSite != null) {
            buildGarrison(level, garrisonSite, palette);
            fillGarrisonChest(level, garrisonSite.offset(2, 1, 2));
            spawnGuard(level, garrisonSite.offset(3, 1, 4));
            spawnGuard(level, garrisonSite.offset(5, 1, 4));
        }

        SummonerDataManager.markVillageFurnished(key, map && chestHasMap(level, elderSite.offset(2, 1, 2)), elderSite);
        TheSummonerMod.LOGGER.info("Anexos de Hominum erguidos na vila {}", key);
        return true;
    }

    private static boolean repairAnnexes(ServerLevel level, String key, SummonerDataManager.AnnexRecord old) {
        BlockPos origin = new BlockPos(old.x(), old.y(), old.z());
        if (!areaLoaded(level, origin.getX(), origin.getZ(), STUDY + 1, STUDY + 1)) {
            return false;
        }
        if (!areaLoaded(level, origin.getX() - 48, origin.getZ() - 48, 96, 96)) {
            return false;
        }
        clearElderPorch(level, origin);
        repairNearbyGarrisons(level, origin);
        SummonerDataManager.markVillageFurnished(key, old.hasMap(), origin);
        return true;
    }

    private static void clearElderPorch(ServerLevel level, BlockPos origin) {
        BlockPos front = origin.offset(4, 1, STUDY);
        if (level.getBlockState(front).is(Blocks.DARK_OAK_SLAB)) {
            level.setBlock(front, Blocks.AIR.defaultBlockState(), 3);
            placeStep(level, front.below(), Blocks.DARK_OAK_STAIRS);
            if (level.getBlockState(origin.offset(3, 1, STUDY)).is(Blocks.DARK_OAK_FENCE)
                    && level.getBlockState(origin.offset(5, 1, STUDY)).is(Blocks.DARK_OAK_FENCE)) {
                level.setBlock(origin.offset(3, 2, STUDY), Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(origin.offset(5, 2, STUDY), Blocks.AIR.defaultBlockState(), 3);
                porchPosts(level, origin);
            }
        }
    }

    private static void repairNearbyGarrisons(ServerLevel level, BlockPos center) {
        for (int dx = -140; dx <= 140; dx++) {
            for (int dz = -140; dz <= 140; dz++) {
                int x = center.getX() + dx;
                int z = center.getZ() + dz;
                var chunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
                if (chunk == null) {
                    continue;
                }
                int top = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x & 15, z & 15);
                if (!chunk.getBlockState(new BlockPos(x, top, z)).is(Blocks.STONE_BRICK_WALL)) {
                    continue;
                }
                // O topo da torre fica 9 blocos acima do chão da guarnição.
                BlockPos garrison = new BlockPos(x, top - 9, z);
                var far = level.getChunkSource().getChunkNow((x + GARRISON) >> 4, (z + GARRISON) >> 4);
                if (far != null
                        && level.getBlockState(garrison.offset(1, 1, 1)).is(Blocks.LADDER)
                        && level.getBlockState(garrison.offset(1, 5, 1)).is(Blocks.SPRUCE_SLAB)
                        && level.getBlockState(garrison.offset(GARRISON - 1, 5, GARRISON - 1)).is(Blocks.STONE_BRICK_SLAB)) {
                    roofGarrison(level, garrison);
                    if (level.getBlockState(garrison.offset(3, 1, GARRISON)).is(Blocks.STONE_BRICK_STAIRS)
                            && level.getBlockState(garrison.offset(5, 1, GARRISON)).is(Blocks.STONE_BRICK_STAIRS)) {
                        garrisonEntrance(level, garrison);
                    }
                }
            }
        }
    }

    private static void porchPosts(ServerLevel level, BlockPos origin) {
        for (int x : new int[]{3, 5}) {
            level.setBlock(origin.offset(x, 0, STUDY), Blocks.STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(origin.offset(x, 1, STUDY), Blocks.DARK_OAK_FENCE.defaultBlockState(), 3);
            level.setBlock(origin.offset(x, 2, STUDY), Blocks.SOUL_LANTERN.defaultBlockState(), 3);
        }
    }

    private static void placeStep(ServerLevel level, BlockPos pos, net.minecraft.world.level.block.Block stairs) {
        for (int dy = 1; dy <= 2; dy++) {
            BlockState above = level.getBlockState(pos.above(dy));
            if (!above.isAir() && isReplaceable(above)) {
                level.setBlock(pos.above(dy), Blocks.AIR.defaultBlockState(), 3);
            }
        }
        if (!isReplaceable(level.getBlockState(pos))) {
            return;
        }
        if (isReplaceable(level.getBlockState(pos.below())) && !level.getBlockState(pos.below(2)).isAir()) {
            level.setBlock(pos.below(), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        }
        level.setBlock(pos, stairs.defaultBlockState()
                .setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.NORTH), 3);
    }

    private static boolean chestHasMap(ServerLevel level, BlockPos chestPos) {
        if (!(level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest)) {
            return false;
        }
        for (int i = 0; i < chest.getContainerSize(); i++) {
            if (chest.getItem(i).is(Items.FILLED_MAP)) {
                return true;
            }
        }
        return false;
    }

    private static BlockPos findSite(ServerLevel level, BoundingBox box, BlockPos avoid, int minDistance, int size) {
        int centerX = box.getCenter().getX();
        int centerZ = box.getCenter().getZ();
        int edge = Math.max(box.getXSpan(), box.getZSpan()) / 2;
        int[] rings = {box.getXSpan() / 2 + 6, box.getXSpan() / 2 + 12, box.getXSpan() / 2 + 18, 28, 36,
                edge + 6, edge + 12, edge + 18};
        int reach = Math.min(8, (edge + 32) / 16 + 1);
        List<StructureStart> occupied = null;
        for (int radius : rings) {
            for (int step = 0; step < 16; step++) {
                double angle = step * (Math.PI / 8.0D);
                int x = centerX + (int) Math.round(Math.cos(angle) * radius) - size / 2;
                int z = centerZ + (int) Math.round(Math.sin(angle) * radius) - size / 2;
                BlockPos origin = surfaceOrigin(level, x, z, size);
                if (origin == null) {
                    continue;
                }
                if (avoid != null && origin.distSqr(avoid) < (long) minDistance * minDistance) {
                    continue;
                }
                if (!canPlace(level, origin, size)) {
                    continue;
                }
                if (occupied == null) {
                    occupied = StructureCompat.surfaceStartsNear(level, centerX, centerZ, reach);
                }
                BoundingBox footprint = new BoundingBox(origin.getX() - 1, origin.getY() - 2, origin.getZ() - 1,
                        origin.getX() + size, origin.getY() + 12, origin.getZ() + size + 1);
                if (!StructureCompat.overlapsPiece(occupied, footprint)) {
                    return origin;
                }
            }
        }
        return null;
    }

    private static BlockPos surfaceOrigin(ServerLevel level, int x, int z, int size) {
        if (!areaLoaded(level, x, z, size, size)) {
            return null;
        }
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + size / 2, z + size / 2);
        return new BlockPos(x, y, z);
    }

    private static boolean canPlace(ServerLevel level, BlockPos origin, int size) {
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (int dx = 0; dx < size; dx++) {
            for (int dz = 0; dz < size; dz++) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                if (!level.getChunkSource().hasChunk(x >> 4, z >> 4)) {
                    return false;
                }
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                minY = Math.min(minY, y);
                maxY = Math.max(maxY, y);
                BlockPos ground = new BlockPos(x, y - 1, z);
                BlockState groundState = level.getBlockState(ground);
                if (groundState.isAir() || !groundState.getFluidState().isEmpty() || groundState.is(BlockTags.LEAVES)) {
                    return false;
                }
                for (int dy = 0; dy < 12; dy++) {
                    BlockState state = level.getBlockState(new BlockPos(x, y + dy, z));
                    if (!isReplaceable(state)) {
                        return false;
                    }
                }
            }
        }
        return maxY - minY <= 2;
    }

    private static boolean isReplaceable(BlockState state) {
        return state.isAir()
                || state.is(BlockTags.REPLACEABLE)
                || state.is(BlockTags.FLOWERS)
                || state.is(Blocks.SNOW)
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN);
    }

    private static boolean areaLoaded(ServerLevel level, int x, int z, int w, int d) {
        for (int cx = x >> 4; cx <= (x + w) >> 4; cx++) {
            for (int cz = z >> 4; cz <= (z + d) >> 4; cz++) {
                if (!level.getChunkSource().hasChunk(cx, cz)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void rebuildElderHouse(ServerLevel level, BlockPos oldOrigin, boolean hadMap) {
        List<ItemStack> saved = new ArrayList<>();
        BlockPos oldChest = oldOrigin.offset(2, 1, 2);
        if (level.getBlockEntity(oldChest) instanceof ChestBlockEntity chest) {
            for (int i = 0; i < chest.getContainerSize(); i++) {
                ItemStack stack = chest.getItem(i);
                if (!stack.isEmpty()) {
                    saved.add(stack.copy());
                }
            }
        }
        for (int dx = -1; dx <= HOUSE; dx++) {
            for (int dz = -1; dz <= HOUSE; dz++) {
                for (int dy = 0; dy <= 6; dy++) {
                    level.setBlock(oldOrigin.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
        BlockPos origin = oldOrigin.offset(-1, 0, -1);
        Palette palette = paletteFor(level, origin);
        buildElderHouse(level, origin, palette);
        BlockPos chestPos = origin.offset(2, 1, 2);
        if (saved.isEmpty()) {
            fillElderChest(level, chestPos, hadMap);
        } else if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            for (int i = 0; i < saved.size() && i < chest.getContainerSize(); i++) {
                chest.setItem(i, saved.get(i));
            }
            chest.setChanged();
        }
        boolean elderNear = false;
        for (var villager : level.getEntitiesOfClass(Villager.class, new AABB(origin).inflate(10.0D))) {
            if (villager.entityTags().contains(ELDER_TAG)) {
                villager.teleportTo(origin.getX() + 4.5D, origin.getY() + 1.0D, origin.getZ() + 4.5D);
                elderNear = true;
                break;
            }
        }
        if (!elderNear) {
            spawnElder(level, origin.offset(4, 1, 4));
        }
    }

    private static void buildElderHouse(ServerLevel level, BlockPos origin, Palette palette) {
        flatten(level, origin, Blocks.STONE_BRICKS.defaultBlockState(), STUDY, 8);
        // Porão de pedra, corpo de madeira escura e telhado íngreme.
        for (int dx = 0; dx < STUDY; dx++) {
            for (int dz = 0; dz < STUDY; dz++) {
                boolean edge = dx == 0 || dz == 0 || dx == STUDY - 1 || dz == STUDY - 1;
                boolean corner = (dx == 0 || dx == STUDY - 1) && (dz == 0 || dz == STUDY - 1);
                level.setBlock(origin.offset(dx, 0, dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
                for (int dy = 1; dy <= 4; dy++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!edge) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    } else if (corner) {
                        level.setBlock(pos, Blocks.DARK_OAK_LOG.defaultBlockState(), 3);
                    } else if (dy == 1) {
                        level.setBlock(pos, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
                    } else {
                        level.setBlock(pos, Blocks.DARK_OAK_PLANKS.defaultBlockState(), 3);
                    }
                }
            }
        }
        // Telhado em duas águas.
        for (int i = 0; i < 5; i++) {
            for (int dz = 0; dz < STUDY; dz++) {
                level.setBlock(origin.offset(i, 5 + i, dz), Blocks.DARK_OAK_STAIRS.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.EAST), 3);
                level.setBlock(origin.offset(STUDY - 1 - i, 5 + i, dz), Blocks.DARK_OAK_STAIRS.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.WEST), 3);
            }
        }
        for (int dz = 0; dz < STUDY; dz++) {
            level.setBlock(origin.offset(4, 9, dz), Blocks.DARK_OAK_SLAB.defaultBlockState(), 3);
        }
        // Porta, alpendre e janelas estreitas.
        level.setBlock(origin.offset(4, 1, STUDY - 1), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(origin.offset(4, 2, STUDY - 1), Blocks.AIR.defaultBlockState(), 3);
        placeStep(level, origin.offset(4, 0, STUDY), Blocks.DARK_OAK_STAIRS);
        porchPosts(level, origin);
        level.setBlock(origin.offset(0, 2, 3), Blocks.STAINED_GLASS_PANE.purple().defaultBlockState(), 3);
        level.setBlock(origin.offset(0, 2, 5), Blocks.STAINED_GLASS_PANE.purple().defaultBlockState(), 3);
        level.setBlock(origin.offset(STUDY - 1, 2, 3), Blocks.STAINED_GLASS_PANE.purple().defaultBlockState(), 3);
        level.setBlock(origin.offset(STUDY - 1, 2, 5), Blocks.STAINED_GLASS_PANE.purple().defaultBlockState(), 3);
        level.setBlock(origin.offset(2, 3, 0), Blocks.IRON_BARS.defaultBlockState(), 3);
        level.setBlock(origin.offset(6, 3, 0), Blocks.IRON_BARS.defaultBlockState(), 3);
        // Gabinete: pentáculo, estantes, atril e mesa de mapas.
        for (int dx = 3; dx <= 5; dx++) {
            for (int dz = 3; dz <= 5; dz++) {
                level.setBlock(origin.offset(dx, 0, dz), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 3);
            }
        }
        level.setBlock(origin.offset(4, 0, 4), Blocks.AMETHYST_BLOCK.defaultBlockState(), 3);
        level.setBlock(origin.offset(1, 1, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(1, 2, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(1, 3, 1), Blocks.CHISELED_BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(2, 1, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(2, 2, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 1, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 2, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 3, 1), Blocks.CHISELED_BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(6, 1, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(6, 2, 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(origin.offset(4, 1, 1), Blocks.LECTERN.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LecternBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(origin.offset(2, 1, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(origin.offset(6, 1, 2), Blocks.CARTOGRAPHY_TABLE.defaultBlockState(), 3);
        level.setBlock(origin.offset(1, 1, 6), Blocks.BREWING_STAND.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 1, 6), Blocks.CANDLE.defaultBlockState(), 3);
        level.setBlock(origin.offset(4, 4, 4), Blocks.SOUL_LANTERN.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true), 3);
        level.setBlock(origin.offset(7, 5, 1), Blocks.DARK_OAK_LOG.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 6, 1), Blocks.DARK_OAK_LOG.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 7, 1), Blocks.CAMPFIRE.defaultBlockState(), 3);
        level.setBlock(origin.offset(1, 1, 3), Blocks.CARPET.purple().defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 1, 3), Blocks.CARPET.purple().defaultBlockState(), 3);
    }

    private static void rebuildNearbyGarrison(ServerLevel level, BlockPos elderOrigin) {
        BlockPos old = findOldGarrison(level, elderOrigin);
        Palette palette = paletteFor(level, elderOrigin);
        if (old != null) {
            List<ItemStack> saved = new ArrayList<>();
            BlockPos chestPos = old.offset(2, 1, 2);
            if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
                for (int i = 0; i < chest.getContainerSize(); i++) {
                    ItemStack stack = chest.getItem(i);
                    if (!stack.isEmpty()) {
                        saved.add(stack.copy());
                    }
                }
            }
            for (int dx = -1; dx <= HOUSE; dx++) {
                for (int dz = -1; dz <= HOUSE; dz++) {
                    for (int dy = 0; dy <= 6; dy++) {
                        level.setBlock(old.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
            BlockPos origin = old.offset(-1, 0, -1);
            if (!areaLoaded(level, origin.getX(), origin.getZ(), GARRISON, GARRISON)) {
                return;
            }
            buildGarrison(level, origin, palette);
            BlockPos newChest = origin.offset(2, 1, 2);
            if (saved.isEmpty()) {
                fillGarrisonChest(level, newChest);
            } else if (level.getBlockEntity(newChest) instanceof ChestBlockEntity chest) {
                for (int i = 0; i < saved.size() && i < chest.getContainerSize(); i++) {
                    chest.setItem(i, saved.get(i));
                }
                chest.setChanged();
            }
            for (HominumGuardEntity guard : level.getEntitiesOfClass(HominumGuardEntity.class, new AABB(origin).inflate(16.0D))) {
                guard.teleportTo(origin.getX() + 4.5D, origin.getY() + 1.0D, origin.getZ() + 4.5D);
            }
            return;
        }
        BlockPos site = findSite(level, new BoundingBox(
                elderOrigin.getX() - 36, elderOrigin.getY() - 8, elderOrigin.getZ() - 36,
                elderOrigin.getX() + 36, elderOrigin.getY() + 16, elderOrigin.getZ() + 36), elderOrigin, 12, GARRISON);
        if (site != null) {
            buildGarrison(level, site, palette);
            fillGarrisonChest(level, site.offset(2, 1, 2));
            spawnGuard(level, site.offset(3, 1, 4));
            spawnGuard(level, site.offset(5, 1, 4));
        }
    }

    private static BlockPos findOldGarrison(ServerLevel level, BlockPos elderOrigin) {
        for (int dx = -40; dx <= 40; dx++) {
            for (int dz = -40; dz <= 40; dz++) {
                BlockPos sample = elderOrigin.offset(dx, 0, dz);
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sample.getX(), sample.getZ()) - 1;
                BlockPos origin = new BlockPos(sample.getX(), y, sample.getZ());
                if (!level.getBlockState(origin).is(Blocks.COBBLESTONE)) {
                    continue;
                }
                boolean box = true;
                for (int x = 0; x < HOUSE && box; x++) {
                    for (int z = 0; z < HOUSE; z++) {
                        if (!level.getBlockState(origin.offset(x, 0, z)).is(Blocks.COBBLESTONE)
                                && !level.getBlockState(origin.offset(x, 1, z)).is(Blocks.COBBLESTONE)) {
                            box = false;
                            break;
                        }
                    }
                }
                if (box && level.getBlockState(origin.offset(3, 1, HOUSE - 1)).isAir()) {
                    return origin;
                }
            }
        }
        return null;
    }

    private static void buildGarrison(ServerLevel level, BlockPos origin, Palette palette) {
        flatten(level, origin, Blocks.STONE_BRICKS.defaultBlockState(), GARRISON, 12);
        for (int dx = 0; dx < GARRISON; dx++) {
            for (int dz = 0; dz < GARRISON; dz++) {
                boolean edge = dx == 0 || dz == 0 || dx == GARRISON - 1 || dz == GARRISON - 1;
                boolean corner = (dx == 0 || dx == GARRISON - 1) && (dz == 0 || dz == GARRISON - 1);
                level.setBlock(origin.offset(dx, 0, dz), Blocks.COBBLESTONE.defaultBlockState(), 3);
                for (int dy = 1; dy <= 4; dy++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!edge) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    } else if (corner) {
                        level.setBlock(pos, Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    } else if (dy == 1) {
                        level.setBlock(pos, Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    } else if (dy == 3 && (dx == 4 || dz == 4) && !(dx == 4 && dz == GARRISON - 1)) {
                        level.setBlock(pos, Blocks.IRON_BARS.defaultBlockState(), 3);
                    } else {
                        level.setBlock(pos, palette.log.defaultBlockState(), 3);
                    }
                }
            }
        }
        roofGarrison(level, origin);
        level.setBlock(origin.offset(1, 8, 0), Blocks.WALL_BANNER.blue().defaultBlockState()
                .setValue(net.minecraft.world.level.block.WallBannerBlock.FACING, Direction.NORTH), 3);

        level.setBlock(origin.offset(4, 1, GARRISON - 1), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(origin.offset(4, 2, GARRISON - 1), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(origin.offset(4, 3, GARRISON - 1), Blocks.STONE_BRICK_STAIRS.defaultBlockState()
                .setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.SOUTH), 3);
        garrisonEntrance(level, origin);

        level.setBlock(origin.offset(2, 1, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 3);
        level.setBlock(origin.offset(6, 1, 2), Blocks.SMITHING_TABLE.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 1, 2), Blocks.GRINDSTONE.defaultBlockState(), 3);
        level.setBlock(origin.offset(2, 1, 6), Blocks.FLETCHING_TABLE.defaultBlockState(), 3);
        level.setBlock(origin.offset(6, 1, 6), Blocks.BARREL.defaultBlockState(), 3);
        level.setBlock(origin.offset(7, 1, 6), Blocks.ANVIL.defaultBlockState(), 3);
        level.setBlock(origin.offset(4, 1, 3), Blocks.CARPET.blue().defaultBlockState(), 3);
        level.setBlock(origin.offset(3, 1, 6), Blocks.BED.red().defaultBlockState()
                .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.SOUTH)
                .setValue(net.minecraft.world.level.block.AbstractBedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT), 3);
        level.setBlock(origin.offset(3, 1, 7), Blocks.BED.red().defaultBlockState()
                .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.SOUTH)
                .setValue(net.minecraft.world.level.block.AbstractBedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 3);
        level.setBlock(origin.offset(4, 4, 4), Blocks.LANTERN.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true), 3);
        level.setBlock(origin.offset(7, 1, 4), Blocks.CAMPFIRE.defaultBlockState(), 3);
    }

    /** Telhado caminhável com ameias apoiadas e escada que atravessa o teto. */
    private static void roofGarrison(ServerLevel level, BlockPos origin) {
        for (int dx = 0; dx < GARRISON; dx++) {
            for (int dz = 0; dz < GARRISON; dz++) {
                boolean edge = dx == 0 || dz == 0 || dx == GARRISON - 1 || dz == GARRISON - 1;
                if (edge) {
                    level.setBlock(origin.offset(dx, 5, dz), Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    level.setBlock(origin.offset(dx, 6, dz), ((dx + dz) % 2 == 0)
                            ? Blocks.STONE_BRICK_WALL.defaultBlockState() : Blocks.STONE_BRICK_SLAB.defaultBlockState(), 3);
                } else {
                    level.setBlock(origin.offset(dx, 5, dz), Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
                }
            }
        }
        // Torre de vigia no canto noroeste.
        for (int dy = 1; dy <= 8; dy++) {
            level.setBlock(origin.offset(0, dy, 0), Blocks.STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(origin.offset(1, dy, 0), Blocks.STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(origin.offset(0, dy, 1), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        }
        for (int dy = 1; dy <= 5; dy++) {
            level.setBlock(origin.offset(1, dy, 1), Blocks.LADDER.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.SOUTH), 3);
        }
        for (int dy = 6; dy <= 9; dy++) {
            level.setBlock(origin.offset(1, dy, 1), Blocks.AIR.defaultBlockState(), 3);
        }
        level.setBlock(origin.offset(0, 9, 0), Blocks.STONE_BRICK_WALL.defaultBlockState(), 3);
        level.setBlock(origin.offset(1, 9, 0), Blocks.LANTERN.defaultBlockState(), 3);
        level.setBlock(origin.offset(0, 9, 1), Blocks.STONE_BRICK_WALL.defaultBlockState(), 3);
    }

    private static void garrisonEntrance(ServerLevel level, BlockPos origin) {
        placeStep(level, origin.offset(4, 0, GARRISON), Blocks.STONE_BRICK_STAIRS);
        for (int x : new int[]{3, 5}) {
            level.setBlock(origin.offset(x, 2, GARRISON), Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(origin.offset(x, 0, GARRISON), Blocks.STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(origin.offset(x, 1, GARRISON), Blocks.LANTERN.defaultBlockState(), 3);
        }
    }

    private static void flatten(ServerLevel level, BlockPos origin, BlockState foundation, int size, int clear) {
        int base = origin.getY();
        for (int dx = 0; dx < size; dx++) {
            for (int dz = 0; dz < size; dz++) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                for (int fill = Math.min(y, base); fill < base; fill++) {
                    level.setBlock(new BlockPos(x, fill, z), foundation, 3);
                }
                level.setBlock(new BlockPos(x, base - 1, z), foundation, 3);
                for (int dy = 0; dy < clear; dy++) {
                    BlockPos pos = new BlockPos(x, base + dy, z);
                    if (isReplaceable(level.getBlockState(pos)) || level.getBlockState(pos).is(BlockTags.LEAVES)) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
    }

    private static void fillElderChest(ServerLevel level, BlockPos pos, boolean wantMap) {
        if (!(level.getBlockEntity(pos) instanceof ChestBlockEntity chest)) {
            return;
        }
        chest.setItem(0, new ItemStack(Items.BOOK, 3));
        chest.setItem(1, new ItemStack(Items.PAPER, 6));
        chest.setItem(2, new ItemStack(Items.INK_SAC, 2));
        chest.setItem(3, new ItemStack(Items.FEATHER, 2));
        if (level.getRandom().nextFloat() < 0.35F) {
            chest.setItem(4, new ItemStack(ModItems.SUMMONING_LEATHER));
        }
        if (level.getRandom().nextFloat() < 0.20F) {
            chest.setItem(5, new ItemStack(ModItems.BAKERS_JOURNAL));
        } else if (level.getRandom().nextFloat() < 0.25F) {
            chest.setItem(5, new ItemStack(ScrollRarity.randomVillageScroll(level.getRandom())));
        }
        if (level.getRandom().nextFloat() < 0.30F) {
            Item[] pages = {
                    ModItems.BAKERS_PAGE_FURNACE, ModItems.BAKERS_PAGE_HASTE, ModItems.BAKERS_PAGE_MEND,
                    ModItems.BAKERS_PAGE_LEAP, ModItems.BAKERS_PAGE_WARD
            };
            chest.setItem(6, new ItemStack(pages[level.getRandom().nextInt(pages.length)]));
        }
        if (wantMap) {
            ItemStack map = VocansMap.create(level, pos);
            if (!map.isEmpty()) {
                chest.setItem(8, map);
            }
        }
        chest.setChanged();
    }

    private static void fillGarrisonChest(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof ChestBlockEntity chest)) {
            return;
        }
        chest.setItem(0, new ItemStack(Items.IRON_SWORD));
        chest.setItem(1, new ItemStack(Items.SHIELD));
        chest.setItem(2, new ItemStack(Items.BREAD, 4));
        chest.setItem(3, new ItemStack(Items.ARROW, 12));
        chest.setItem(4, new ItemStack(Items.LEATHER_CHESTPLATE));
        chest.setChanged();
    }

    private static void spawnElder(ServerLevel level, BlockPos pos) {
        spawnElder(level, pos, pos);
    }

    private static void spawnElder(ServerLevel level, BlockPos pos, BlockPos biomePos) {
        Villager elder = net.minecraft.world.entity.EntityTypes.VILLAGER.create(level, net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
        if (elder == null) {
            return;
        }
        var professions = level.registryAccess().lookupOrThrow(Registries.VILLAGER_PROFESSION);
        var types = level.registryAccess().lookupOrThrow(Registries.VILLAGER_TYPE);
        elder.setVillagerData(new VillagerData(
                types.getOrThrow(VillagerType.byBiome(level.getBiome(biomePos))),
                professions.getOrThrow(VillagerProfession.LIBRARIAN),
                5
        ));
        elder.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        elder.setCustomName(Component.translatable("entity.the_summoner.village_elder"));
        elder.setCustomNameVisible(true);
        elder.setPersistenceRequired();
        elder.addTag(ELDER_TAG);
        elder.setPermanentlyInvulnerable(true);
        level.addFreshEntity(elder);
    }

    private static void spawnGuard(ServerLevel level, BlockPos pos) {
        HominumGuardEntity guard = ModEntities.HOMINUM_GUARD.create(level, net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
        if (guard == null) {
            return;
        }
        guard.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        guard.setCustomName(Component.translatable("entity.the_summoner.hominum_guard"));
        guard.setCustomNameVisible(true);
        guard.setPersistenceRequired();
        level.addFreshEntity(guard);
    }

    private static Palette paletteFor(ServerLevel level, BlockPos pos) {
        var biome = level.getBiome(pos);
        if (biome.is(net.minecraft.world.level.biome.Biomes.CHERRY_GROVE)) {
            return new Palette(Blocks.CHERRY_PLANKS, Blocks.CHERRY_LOG, Blocks.CHERRY_PLANKS, Blocks.CHERRY_PLANKS);
        }
        if (biome.is(net.minecraft.world.level.biome.Biomes.MUSHROOM_FIELDS)) {
            return new Palette(Blocks.MUSHROOM_STEM, Blocks.MUSHROOM_STEM, Blocks.RED_MUSHROOM_BLOCK, Blocks.MUSHROOM_STEM);
        }
        if (biome.is(BiomeTags.IS_JUNGLE)) {
            return new Palette(Blocks.JUNGLE_PLANKS, Blocks.JUNGLE_LOG, Blocks.JUNGLE_PLANKS, Blocks.JUNGLE_PLANKS);
        }
        if (biome.is(BiomeTags.IS_SAVANNA)) {
            return new Palette(Blocks.ACACIA_PLANKS, Blocks.ACACIA_LOG, Blocks.ACACIA_PLANKS, Blocks.ACACIA_PLANKS);
        }
        if (biome.is(BiomeTags.IS_TAIGA) || biome.is(BiomeTags.SPAWNS_SNOW_FOXES) || level.getBiome(pos).is(BiomeTags.IS_MOUNTAIN)) {
            return new Palette(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS);
        }
        if (level.getBlockState(pos.below()).is(Blocks.SAND) || level.getBlockState(pos.below()).is(Blocks.SANDSTONE)) {
            return new Palette(Blocks.SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.SANDSTONE);
        }
        return new Palette(Blocks.OAK_PLANKS, Blocks.OAK_LOG, Blocks.OAK_PLANKS, Blocks.OAK_PLANKS);
    }

    private static String villageKey(ServerLevel level, StructureStart start) {
        BlockPos center = start.getBoundingBox().getCenter();
        return level.dimension().identifier() + "@" + center.getX() + "," + center.getZ();
    }

    private record Palette(net.minecraft.world.level.block.Block foundation, net.minecraft.world.level.block.Block log,
                           net.minecraft.world.level.block.Block roof, net.minecraft.world.level.block.Block wall) {
    }

    private static final class PendingVillage {
        private final ServerLevel level;
        private final BoundingBox box;
        private final BlockPos anchor;
        private int attempts;

        private PendingVillage(ServerLevel level, BoundingBox box, BlockPos anchor) {
            this.level = level;
            this.box = box;
            this.anchor = anchor;
        }
    }
}
