package com.thesummoner.combat;

import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.world.EtherTravel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Níveis de ameaça no estilo Pixelmon: longe do spawn e fundo no Éter,
 * Orcs e demônios selvagens sobem de nível e continuam perigosos.
 */
public final class ThreatScale {

    public static final int MAX_LEVEL = 50;

    private ThreatScale() {
    }

    public static int rollLevel(ServerLevel level, BlockPos pos, RandomSource random) {
        int floor = 1;
        int ceiling = 8;
        double dist = Math.sqrt(pos.distToCenterSqr(level.getRespawnData().pos().getX(), pos.getY(), level.getRespawnData().pos().getZ()));
        if (level.dimension() == EtherTravel.ETHER) {
            floor = 18;
            ceiling = 36;
        } else if (dist > 2500) {
            floor = 22;
            ceiling = 40;
        } else if (dist > 1200) {
            floor = 12;
            ceiling = 28;
        } else if (dist > 400) {
            floor = 5;
            ceiling = 16;
        }
        int nearby = nearbyPlayerPower(level, pos);
        if (nearby > 0) {
            floor = Math.max(floor, nearby - 4);
            ceiling = Math.max(ceiling, nearby + 3);
        }
        int rolled = floor + random.nextInt(Math.max(1, ceiling - floor + 1));
        return Math.max(1, Math.min(MAX_LEVEL, rolled));
    }

    public static int demonClassForLevel(int level, RandomSource random) {
        int min;
        int max;
        if (level <= 6) {
            min = 1;
            max = 3;
        } else if (level <= 14) {
            min = 3;
            max = 6;
        } else if (level <= 24) {
            min = 5;
            max = 9;
        } else if (level <= 36) {
            min = 8;
            max = 12;
        } else {
            min = 10;
            max = 15;
        }
        if (level >= 30 && random.nextFloat() < 0.25F) {
            return 12 + random.nextInt(4);
        }
        return min + random.nextInt(max - min + 1);
    }

    public static int demonLevelForOrc(int orcLevel, RandomSource random) {
        return Math.max(1, Math.min(MAX_LEVEL, orcLevel + random.nextInt(3) - 1));
    }

    public static float healthMultiplier(int level) {
        return 1.0F + (Math.max(1, level) - 1) * 0.055F;
    }

    public static float damageBonus(int level) {
        return (Math.max(1, level) - 1) * 0.22F;
    }

    public static float demonHealth(String species, int level) {
        return DemonSpeciesRegistry.getById(species) == null
                ? 20.0F
                : com.thesummoner.data.SummonerProfile.calculateMaxHealthForSpecies(species, level);
    }

    private static int nearbyPlayerPower(ServerLevel level, BlockPos pos) {
        int best = 0;
        for (Player player : level.players()) {
            if (player.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()) > 96 * 96) {
                continue;
            }
            if (!(player instanceof ServerPlayer serverPlayer)) {
                continue;
            }
            SummonerProfile profile = SummonerDataManager.getProfile(serverPlayer.getUUID());
            int power = Math.max(profile.getAcademyRank() * 6, 1);
            for (var demon : profile.getBoundDemons()) {
                power = Math.max(power, demon.getLevel());
            }
            best = Math.max(best, power);
        }
        return best;
    }

    public static boolean isDangerBiome(Level level, BlockPos pos) {
        var biome = level.getBiome(pos);
        return biome.is(net.minecraft.tags.BiomeTags.IS_JUNGLE) || level.dimension() == EtherTravel.ETHER;
    }
}
