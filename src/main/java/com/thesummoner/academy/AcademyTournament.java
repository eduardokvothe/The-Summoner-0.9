package com.thesummoner.academy;

import com.thesummoner.data.AcademyCatalog;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.entity.EtherDemonEntity;
import com.thesummoner.entity.HominumGuardEntity;
import com.thesummoner.network.ModNetworking;
import com.thesummoner.registry.ModEntities;
import com.thesummoner.registry.ModItems;
import com.thesummoner.world.VocansCampus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Torneio de fim de ano na arena de Vocans. */
public final class AcademyTournament {

    public static final String TAG = "the_summoner_tournament";

    private static final Map<UUID, Match> MATCHES = new ConcurrentHashMap<>();

    private AcademyTournament() {
    }

    public static boolean busy(UUID player) {
        return MATCHES.containsKey(player);
    }

    public static void start(ServerPlayer player, ServerLevel level, SummonerProfile profile) {
        if (MATCHES.containsKey(player.getUUID()) || AcademyArena.busy(player.getUUID())) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.arena.busy"));
            return;
        }
        if (profile.getAcademyRank() < AcademyCatalog.RANK_NOVICE) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.tournament.need_rank"));
            return;
        }
        if (profile.isTournamentChampion()) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.tournament.already"));
            return;
        }
        if (!profile.hasAnyMaterialized()) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.arena.need_demon"));
            return;
        }
        BlockPos origin = VocansCampus.academyOrigin(level, player.blockPosition());
        if (origin == null) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.arena.need_academy"));
            return;
        }
        // Scipio fica fora da areia. Quem fala com ele na academia e levado a arena.
        if (!VocansCampus.isInArena(player, origin)) {
            player.teleportTo(origin.getX() + 23.5D, origin.getY() + 2.0D, origin.getZ() + 12.5D);
        }
        int round = Math.min(3, profile.getTournamentWins() + 1);
        List<UUID> foes = spawnRound(level, origin, player, round);
        if (foes.isEmpty()) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.arena.failed"));
            return;
        }
        MATCHES.put(player.getUUID(), new Match(origin, foes, round));
        player.sendSystemMessage(Component.translatable("msg.the_summoner.tournament.start", round));
    }

    public static void tick(ServerLevel level) {
        if (MATCHES.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Match>> it = MATCHES.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Match> entry = it.next();
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(entry.getKey());
            Match match = entry.getValue();
            if (player == null || !player.isAlive()) {
                cleanup(level, match);
                it.remove();
                continue;
            }
            // O tick passa por todos os mundos. So o mundo da luta pode anular a rodada.
            if (player.level() != level) {
                continue;
            }
            if (!VocansCampus.isInArena(player, match.origin)) {
                cleanup(level, match);
                it.remove();
                player.sendSystemMessage(Component.translatable("msg.the_summoner.tournament.left"));
                continue;
            }
            boolean anyAlive = false;
            for (UUID foeId : match.foes) {
                Entity foe = level.getEntity(foeId);
                if (foe instanceof Mob mob && mob.isAlive()) {
                    anyAlive = true;
                    mob.setTarget(player);
                }
            }
            if (!anyAlive) {
                cleanup(level, match);
                it.remove();
                win(player, match.round);
            }
        }
    }

    public static void clear(ServerPlayer player) {
        Match match = MATCHES.remove(player.getUUID());
        if (match != null && player.level() instanceof ServerLevel level) {
            cleanup(level, match);
        }
    }

    private static void win(ServerPlayer player, int round) {
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        profile.setTournamentWins(Math.max(profile.getTournamentWins(), round));
        player.sendSystemMessage(Component.translatable("msg.the_summoner.tournament.round_won", round));
        if (round >= 3) {
            profile.setTournamentChampion(true);
            profile.addFulfilment(4);
            profile.addSpellExperience(80);
            player.addItem(new ItemStack(ModItems.HOMINUM_BLADE));
            player.addItem(new ItemStack(ModItems.MANA_CRYSTAL, 4));
            player.sendSystemMessage(Component.translatable("msg.the_summoner.tournament.champion"));
            com.thesummoner.advancement.SummonerAdvancements.grant(player, "tournament_champion");
        }
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);
    }

    private static List<UUID> spawnRound(ServerLevel level, BlockPos origin, ServerPlayer player, int round) {
        List<UUID> foes = new ArrayList<>();
        HominumGuardEntity cadet = ModEntities.HOMINUM_GUARD.create(level, EntitySpawnReason.EVENT);
        if (cadet != null) {
            cadet.setPos(origin.getX() + 23.5D, origin.getY() + 2.0D, origin.getZ() + 8.5D);
            cadet.setPersistenceRequired();
            cadet.addTag(TAG);
            cadet.setCustomName(Component.translatable("entity.the_summoner.tournament_cadet", round));
            cadet.setCustomNameVisible(true);
            cadet.setTarget(player);
            level.addFreshEntity(cadet);
            foes.add(cadet.getUUID());
        }
        String species = round == 1 ? "the_summoner:canid" : round == 2 ? "the_summoner:felid" : "the_summoner:gryphon";
        var type = ModEntities.ETHER_DEMONS.get(species);
        if (type != null) {
            EtherDemonEntity demon = new EtherDemonEntity(type, level);
            demon.setPos(origin.getX() + 21.5D, origin.getY() + 2.0D, origin.getZ() + 9.5D);
            demon.applyCombatLevel(6 + round * 4);
            demon.setPersistenceRequired();
            demon.addTag(TAG);
            demon.setTarget(player);
            level.addFreshEntity(demon);
            foes.add(demon.getUUID());
        }
        return foes;
    }

    private static void cleanup(ServerLevel level, Match match) {
        AABB box = new AABB(match.origin).inflate(48.0D);
        for (Entity entity : level.getEntities((Entity) null, box, e -> e.entityTags().contains(TAG))) {
            entity.discard();
        }
        for (UUID id : match.foes) {
            Entity entity = level.getEntity(id);
            if (entity != null) {
                entity.discard();
            }
        }
    }

    private record Match(BlockPos origin, List<UUID> foes, int round) {
    }
}
