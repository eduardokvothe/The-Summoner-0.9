package com.thesummoner.world;

import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.entity.HominumGuardEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

import static com.thesummoner.world.VillageAnnexPlacer.ELDER_TAG;
import static com.thesummoner.world.AnnexSite.*;
import static com.thesummoner.world.AnnexBuilder.*;
import static com.thesummoner.world.AnnexResidents.*;

/** Atualizacao de anexos gerados por versoes antigas. */
final class AnnexRepair {
    private AnnexRepair() {
    }

    static boolean repairAnnexes(ServerLevel level, String key, SummonerDataManager.AnnexRecord old) {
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

    static void clearElderPorch(ServerLevel level, BlockPos origin) {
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

    static void repairNearbyGarrisons(ServerLevel level, BlockPos center) {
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

    static void rebuildElderHouse(ServerLevel level, BlockPos oldOrigin, boolean hadMap) {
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

    static void rebuildNearbyGarrison(ServerLevel level, BlockPos elderOrigin) {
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

    static BlockPos findOldGarrison(ServerLevel level, BlockPos elderOrigin) {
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
}
