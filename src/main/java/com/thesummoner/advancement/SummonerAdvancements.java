package com.thesummoner.advancement;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.SummonerProfile;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/** Concede as conquistas do invocador. */
public final class SummonerAdvancements {

    private SummonerAdvancements() {
    }

    public static void grant(ServerPlayer player, String path) {
        AdvancementHolder holder = player.level().getServer().getAdvancements()
                .get(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, path));
        if (holder != null) {
            player.getAdvancements().award(holder, "done");
        }
    }

    public static void checkProfile(ServerPlayer player, SummonerProfile profile) {
        grant(player, "root");
        if (profile.hasDemon()) {
            grant(player, "first_summon");
        }
        for (BoundDemon demon : profile.getBoundDemons()) {
            if (demon.getLevel() >= 5) {
                grant(player, "demon_five");
                break;
            }
        }
        if (profile.getAcademyRank() >= 1) {
            grant(player, "vocans_novice");
        }
        if (profile.getAcademyRank() >= 3) {
            grant(player, "battlemage");
        }
        if (profile.getAcademyRank() >= 4) {
            grant(player, "master_summoner");
        }
        if (profile.getDiscoveredSpecies().size() >= 10) {
            grant(player, "demonologist");
        }
    }
}
