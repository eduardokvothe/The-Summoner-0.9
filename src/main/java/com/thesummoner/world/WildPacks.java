package com.thesummoner.world;

import com.thesummoner.combat.ThreatScale;
import com.thesummoner.entity.DemonEntity;
import com.thesummoner.entity.LesserMiteEntity;
import com.thesummoner.TheSummonerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;

import static com.thesummoner.world.HabitatTable.*;

/** Grupos de demonios selvagens gerados no mundo. */
final class WildPacks {
    private WildPacks() {
    }

    static void roamPack(ServerLevel level, ServerPlayer player) {
        int nearby = level.getEntitiesOfClass(DemonEntity.class, player.getBoundingBox().inflate(72.0D),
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

    static void spawnGroup(ServerLevel level, String species, BlockPos center, int size, boolean residents) {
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
            if (mob instanceof DemonEntity demon) {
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

    static BlockPos surface(ServerLevel level, int x, int z) {
        return new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    static boolean standable(ServerLevel level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        BlockState at = level.getBlockState(pos);
        return !below.isAir() && below.getFluidState().isEmpty() && !below.is(BlockTags.LEAVES) && !below.is(BlockTags.LOGS)
                && !below.is(Blocks.MAGMA_BLOCK) && !below.is(Blocks.CAMPFIRE) && !below.is(Blocks.SOUL_CAMPFIRE)
                && !below.is(Blocks.CACTUS) && at.getFluidState().isEmpty() && !at.is(Blocks.COBWEB);
    }
}
