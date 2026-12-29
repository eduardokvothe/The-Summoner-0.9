package com.thesummoner.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.List;

/** Procura de terreno livre para os anexos da vila. */
final class AnnexSite {
    private AnnexSite() {
    }

    static BlockPos findSite(ServerLevel level, BoundingBox box, BlockPos avoid, int minDistance, int size) {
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

    static BlockPos surfaceOrigin(ServerLevel level, int x, int z, int size) {
        if (!areaLoaded(level, x, z, size, size)) {
            return null;
        }
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + size / 2, z + size / 2);
        return new BlockPos(x, y, z);
    }

    static boolean canPlace(ServerLevel level, BlockPos origin, int size) {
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

    static boolean isReplaceable(BlockState state) {
        return state.isAir()
                || state.is(BlockTags.REPLACEABLE)
                || state.is(BlockTags.FLOWERS)
                || state.is(Blocks.SNOW)
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN);
    }

    static boolean areaLoaded(ServerLevel level, int x, int z, int w, int d) {
        for (int cx = x >> 4; cx <= (x + w) >> 4; cx++) {
            for (int cz = z >> 4; cz <= (z + d) >> 4; cz++) {
                if (!level.getChunkSource().hasChunk(cx, cz)) {
                    return false;
                }
            }
        }
        return true;
    }
}
