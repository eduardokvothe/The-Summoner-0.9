package com.thesummoner.academy;

import com.thesummoner.data.SummonerProfile;
import com.thesummoner.world.VocansCampus;
import com.thesummoner.entity.GoblinEntity;
import com.thesummoner.entity.OrcEntity;
import com.thesummoner.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Combates de treino na arena sul de Vocans. */
public final class AcademyArena {

    public static final String ARENA_TAG = "the_summoner_arena";

    private static final Map<UUID, Bout> BOUTS = new ConcurrentHashMap<>();

    private AcademyArena() {
    }

    public static boolean busy(UUID player) {
        return BOUTS.containsKey(player);
    }

    public static void start(ServerPlayer player, ServerLevel level, SummonerProfile profile) {
        if (BOUTS.containsKey(player.getUUID()) || AcademyTournament.busy(player.getUUID())) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.arena.busy"));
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
        if (!VocansCampus.isInArena(player, origin)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.arena.go_south"));
            return;
        }
        int bout = Math.min(3, profile.getAcademyArenaWins() + 1);
        List<UUID> foes = spawnBout(level, origin, player, bout);
        if (foes.isEmpty()) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.arena.failed"));
            return;
        }
        BOUTS.put(player.getUUID(), new Bout(origin, foes, bout));
        player.sendSystemMessage(Component.translatable("msg.the_summoner.arena.start", bout));
    }

    public static void tick(ServerLevel level) {
        if (BOUTS.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Bout>> it = BOUTS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Bout> entry = it.next();
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(entry.getKey());
            Bout bout = entry.getValue();
            if (player == null || !player.isAlive()) {
                cleanup(level, bout);
                it.remove();
                continue;
            }
            if (player.level() != level) {
                continue;
            }
            if (!VocansCampus.isInArena(player, bout.origin) || player.distanceToSqr(
                    bout.origin.getX() + 23.5D, player.getY(), bout.origin.getZ() + 10.5D) > 28 * 28) {
                cleanup(level, bout);
                it.remove();
                player.sendSystemMessage(Component.translatable("msg.the_summoner.arena.left"));
                continue;
            }
            boolean anyAlive = false;
            for (UUID foeId : bout.foes) {
                Entity foe = level.getEntity(foeId);
                if (foe instanceof Mob mob && mob.isAlive()) {
                    anyAlive = true;
                    mob.setTarget(player);
                }
            }
            if (!anyAlive) {
                cleanup(level, bout);
                it.remove();
                AcademyQuest.onArenaWin(player);
            }
        }
    }

    public static void clear(ServerPlayer player) {
        Bout bout = BOUTS.remove(player.getUUID());
        if (bout != null && player.level() instanceof ServerLevel level) {
            cleanup(level, bout);
        }
    }

    private static List<UUID> spawnBout(ServerLevel level, BlockPos origin, ServerPlayer player, int bout) {
        List<UUID> foes = new ArrayList<>();
        if (bout <= 1) {
            spawn(level, ModEntities.GOBLIN.create(level, EntitySpawnReason.EVENT), origin.offset(20, 2, 8), player, foes, bout);
            spawn(level, ModEntities.GOBLIN.create(level, EntitySpawnReason.EVENT), origin.offset(26, 2, 8), player, foes, bout);
        } else if (bout == 2) {
            spawn(level, ModEntities.ORC_WARRIOR.create(level, EntitySpawnReason.EVENT), origin.offset(23, 2, 8), player, foes, bout);
        } else {
            spawn(level, ModEntities.ORC_SHAMAN.create(level, EntitySpawnReason.EVENT), origin.offset(22, 2, 8), player, foes, bout);
            spawn(level, ModEntities.GOBLIN.create(level, EntitySpawnReason.EVENT), origin.offset(26, 2, 9), player, foes, bout);
        }
        return foes;
    }

    private static void spawn(ServerLevel level, Mob mob, BlockPos pos, ServerPlayer player, List<UUID> foes, int bout) {
        if (mob == null) {
            return;
        }
        mob.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        mob.setPersistenceRequired();
        mob.addTag(ARENA_TAG);
        mob.setTarget(player);
        if (mob instanceof OrcEntity orc) {
            orc.applyThreat(Math.min(30, 4 + bout * 6), false);
        }
        level.addFreshEntity(mob);
        foes.add(mob.getUUID());
    }

    private static void cleanup(ServerLevel level, Bout bout) {
        AABB box = new AABB(bout.origin).inflate(48.0D);
        for (Entity entity : level.getEntities((Entity) null, box, e -> e.entityTags().contains(ARENA_TAG))) {
            entity.discard();
        }
        for (UUID id : bout.foes) {
            Entity entity = level.getEntity(id);
            if (entity != null) {
                entity.discard();
            }
        }
    }

    private record Bout(BlockPos origin, List<UUID> foes, int index) {
    }
}
