package com.thesummoner.academy;

import com.thesummoner.data.AcademyCatalog;
import com.thesummoner.data.AcademyCatalog.Mission;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.entity.GoblinEntity;
import com.thesummoner.entity.OrcEntity;
import com.thesummoner.entity.ScholarEntity;
import com.thesummoner.entity.SummonableDemon;
import com.thesummoner.entity.WarRhinoEntity;
import com.thesummoner.loot.ScrollRarity;
import com.thesummoner.network.ModNetworking;
import com.thesummoner.network.OpenAcademyPayload;
import com.thesummoner.registry.ModItems;
import com.thesummoner.world.VocansCampus;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Matrícula, missões, entrega e promoção de posto em Vocans. */
public final class AcademyQuest {

    public static final int MAX_ACTIVE = 3;

    private AcademyQuest() {
    }

    public static void open(ServerPlayer player, ScholarEntity scholar) {
        String professor = BuiltInRegistries.ENTITY_TYPE.getKey(scholar.getType()).getPath();
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        if (profile.getAcademyRank() == AcademyCatalog.RANK_NONE && "provost_scipio".equals(professor)) {
            enroll(player, profile);
        }
        refreshProgress(profile);
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);
        if (ServerPlayNetworking.canSend(player, OpenAcademyPayload.TYPE)) {
            ServerPlayNetworking.send(player, new OpenAcademyPayload(professor));
        }
        if (!profile.hasMetProfessor(professor)) {
            profile.markMetProfessor(professor);
            SummonerDataManager.saveProfile(player.getUUID());
            player.sendSystemMessage(Component.translatable("dialog.the_summoner." + professor));
        }
    }

    public static void handle(ServerPlayer player, String professor, String action, String missionId) {
        if (!(player.level() instanceof ServerLevel level) || player.isSpectator()) {
            return;
        }
        // O cliente nao e confiavel: toda acao exige o professor certo por perto.
        if (!player.isAlive() || !isNearProfessor(player, level, professor)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.too_far"));
            return;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        switch (action) {
            case "accept" -> accept(player, profile, professor, missionId);
            case "turnin" -> turnIn(player, profile, professor, missionId);
            case "promote" -> promote(player, profile, professor);
            case "arena" -> AcademyArena.start(player, level, profile);
            case "tournament" -> AcademyTournament.start(player, level, profile);
            case "study" -> study(player, level, profile, professor);
            default -> {
            }
        }
        refreshProgress(profile);
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);
        if (!"arena".equals(action) && !"tournament".equals(action) && ServerPlayNetworking.canSend(player, OpenAcademyPayload.TYPE)) {
            ServerPlayNetworking.send(player, new OpenAcademyPayload(professor));
        }
    }

    /** Distancia maxima, em blocos, entre o aluno e o professor. */
    private static final double TALK_RANGE = 8.0D;

    private static boolean isNearProfessor(ServerPlayer player, ServerLevel level, String professor) {
        return !level.getEntitiesOfClass(ScholarEntity.class, player.getBoundingBox().inflate(TALK_RANGE),
                scholar -> scholar.isAlive()
                        && player.distanceToSqr(scholar) <= TALK_RANGE * TALK_RANGE
                        && BuiltInRegistries.ENTITY_TYPE.getKey(scholar.getType()).getPath().equals(professor))
                .isEmpty();
    }

    public static void onBind(ServerPlayer player) {
        bump(player, "bind", 1);
        com.thesummoner.advancement.SummonerAdvancements.grant(player, "first_summon");
        com.thesummoner.advancement.SummonerAdvancements.checkProfile(player, SummonerDataManager.getProfile(player.getUUID()));
    }

    public static void onSummon(ServerPlayer player) {
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        profile.setAcademySummoned(true);
        bump(player, "summon", 1);
    }

    public static void onRecall(ServerPlayer player) {
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        profile.setAcademyRecalled(true);
        bump(player, "recall", 1);
    }

    public static void onDiscover(ServerPlayer player) {
        bump(player, "discover", 1);
        com.thesummoner.advancement.SummonerAdvancements.checkProfile(player, SummonerDataManager.getProfile(player.getUUID()));
    }

    public static void onCapture(ServerPlayer player) {
        bump(player, "capture", 1);
        com.thesummoner.advancement.SummonerAdvancements.grant(player, "first_capture");
        com.thesummoner.academy.BountyBoard.onCapture(player);
    }

    public static void onKill(ServerPlayer player, LivingEntity victim) {
        if (victim instanceof ScholarEntity || victim instanceof ServerPlayer) {
            return;
        }
        boolean hostile = victim instanceof Monster
                || victim instanceof OrcEntity
                || victim instanceof GoblinEntity
                || victim instanceof WarRhinoEntity
                || (victim instanceof SummonableDemon demon && demon.getOwnerUUID() == null);
        if (!hostile) {
            return;
        }
        bump(player, "kill", 1);
        if (victim instanceof OrcEntity || victim instanceof GoblinEntity || victim instanceof WarRhinoEntity) {
            bump(player, "orc", 1);
            com.thesummoner.academy.BountyBoard.onKill(player, "orc_hunt");
        }
    }

    public static void onArenaWin(ServerPlayer player) {
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        profile.addAcademyArenaWin();
        bump(player, "arena", 1);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.arena_won"));
    }

    public static boolean canPromote(SummonerProfile profile) {
        return nextRank(profile) > profile.getAcademyRank() && missingForPromotion(profile).isEmpty();
    }

    public static int nextRank(SummonerProfile profile) {
        return Math.min(AcademyCatalog.RANK_MASTER, profile.getAcademyRank() + 1);
    }

    public static List<String> missingForPromotion(SummonerProfile profile) {
        List<String> missing = new ArrayList<>();
        int rank = profile.getAcademyRank();
        if (rank <= AcademyCatalog.RANK_NONE) {
            missing.add("msg.the_summoner.academy.need_enroll");
            return missing;
        }
        if (rank == AcademyCatalog.RANK_NOVICE) {
            if (!profile.hasDemon()) missing.add("msg.the_summoner.academy.need_bind");
            if (completedCount(profile) < 2) missing.add("msg.the_summoner.academy.need_missions_2");
        } else if (rank == AcademyCatalog.RANK_APPRENTICE) {
            if (completedCount(profile) < 6) missing.add("msg.the_summoner.academy.need_missions_6");
            if (profile.getAcademyArenaWins() < 1) missing.add("msg.the_summoner.academy.need_arena_1");
            if (profile.getDiscoveredSpecies().size() < 4) missing.add("msg.the_summoner.academy.need_species_4");
        } else if (rank == AcademyCatalog.RANK_BATTLEMAGE) {
            if (completedCount(profile) < 12) missing.add("msg.the_summoner.academy.need_missions_12");
            if (profile.getAcademyArenaWins() < 3) missing.add("msg.the_summoner.academy.need_arena_3");
            if (profile.getFulfilmentLevel() < 20) missing.add("msg.the_summoner.academy.need_fulfilment_20");
        }
        return missing;
    }

    public static int currentProgress(SummonerProfile profile, Mission mission) {
        return switch (mission.id()) {
            case "lovett_bind" -> profile.hasDemon() ? 1 : 0;
            case "lovett_call" -> (profile.isAcademySummoned() ? 1 : 0) + (profile.isAcademyRecalled() ? 1 : 0);
            case "lovett_three" -> profile.getDemonCount();
            case "goodwin_three", "goodwin_eight" -> profile.getDiscoveredSpecies().size();
            case "goodwin_study" -> profile.isAcademyStudied() ? 1 : 0;
            case "caulder_bout1" -> Math.min(1, profile.getAcademyArenaWins());
            case "caulder_bout2" -> Math.min(1, Math.max(0, profile.getAcademyArenaWins() - 1));
            case "caulder_bout3" -> Math.min(1, Math.max(0, profile.getAcademyArenaWins() - 2));
            case "scipio_rounds" -> professorCoverage(profile);
            default -> profile.progressOf(mission.id());
        };
    }

    public static boolean isComplete(SummonerProfile profile, Mission mission) {
        return currentProgress(profile, mission) >= mission.goal();
    }

    public static List<Mission> visibleMissions(SummonerProfile profile, String professor) {
        List<Mission> visible = new ArrayList<>();
        for (Mission mission : AcademyCatalog.forProfessor(professor)) {
            if (mission.repeatable()) {
                if (profile.getAcademyRank() >= AcademyCatalog.RANK_APPRENTICE
                        && uniqueDone(profile, professor)) {
                    visible.add(mission);
                }
                continue;
            }
            if (!profile.hasCompleted(mission.id()) || profile.isMissionActive(mission.id())) {
                visible.add(mission);
            }
        }
        return visible;
    }

    private static void enroll(ServerPlayer player, SummonerProfile profile) {
        profile.setAcademyRank(AcademyCatalog.RANK_NOVICE);
        profile.addSpellExperience(15);
        com.thesummoner.advancement.SummonerAdvancements.grant(player, "vocans_novice");
        player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.enrolled"));
        levelSound(player);
    }

    private static void accept(ServerPlayer player, SummonerProfile profile, String professor, String missionId) {
        Mission mission = AcademyCatalog.get(missionId);
        if (mission == null || !mission.professor().equals(professor)) {
            return;
        }
        if (profile.getAcademyRank() < AcademyCatalog.RANK_NOVICE) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.need_enroll"));
            return;
        }
        if (profile.hasCompleted(missionId) && !mission.repeatable()) {
            return;
        }
        if (profile.isMissionActive(missionId)) {
            return;
        }
        if (profile.getActiveMissions().size() >= MAX_ACTIVE) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.too_many", MAX_ACTIVE));
            return;
        }
        if (!unlocked(profile, mission)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.locked"));
            return;
        }
        profile.getActiveMissions().add(missionId);
        if (mission.repeatable()) {
            profile.setProgress(missionId, 0);
        }
        player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.accepted",
                Component.translatable(mission.title()), Component.translatable(mission.brief())));
    }

    private static void turnIn(ServerPlayer player, SummonerProfile profile, String professor, String missionId) {
        Mission mission = AcademyCatalog.get(missionId);
        if (mission == null || !mission.professor().equals(professor) || !profile.isMissionActive(missionId)) {
            return;
        }
        refreshProgress(profile);
        if (!isComplete(profile, mission)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.not_done",
                    Component.translatable(mission.hint())));
            return;
        }
        profile.getActiveMissions().remove(missionId);
        if (!mission.repeatable()) {
            profile.getCompletedMissions().add(missionId);
        } else {
            profile.setProgress(missionId, 0);
        }
        profile.addSpellExperience(mission.xp());
        giveReward(player, mission);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.completed",
                Component.translatable(mission.title()), mission.xp()));
        levelSound(player);
    }

    private static void promote(ServerPlayer player, SummonerProfile profile, String professor) {
        if (!"provost_scipio".equals(professor)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.only_scipio"));
            return;
        }
        if (profile.getAcademyRank() == AcademyCatalog.RANK_NONE) {
            enroll(player, profile);
            return;
        }
        List<String> missing = missingForPromotion(profile);
        if (!missing.isEmpty()) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.missing_header"));
            for (String line : missing) {
                player.sendSystemMessage(Component.translatable(line));
            }
            return;
        }
        int next = nextRank(profile);
        profile.setAcademyRank(next);
        int fulfilment = switch (next) {
            case AcademyCatalog.RANK_APPRENTICE -> 3;
            case AcademyCatalog.RANK_BATTLEMAGE -> 5;
            case AcademyCatalog.RANK_MASTER -> 8;
            default -> 0;
        };
        profile.addFulfilment(fulfilment);
        profile.addSpellExperience(20 * next);
        if (next == AcademyCatalog.RANK_BATTLEMAGE) {
            player.addItem(new ItemStack(ScrollRarity.randomVillageScroll(player.getRandom())));
        }
        if (next == AcademyCatalog.RANK_MASTER) {
            player.addItem(new ItemStack(Items.GOLDEN_APPLE, 2));
            player.addItem(new ItemStack(ModItems.SUMMONING_LEATHER));
        }
        player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.promoted",
                Component.translatable("rank.the_summoner." + next), fulfilment));
        com.thesummoner.advancement.SummonerAdvancements.checkProfile(player, profile);
        levelSound(player);
    }

    private static void study(ServerPlayer player, ServerLevel level, SummonerProfile profile, String professor) {
        if (!"major_goodwin".equals(professor)) {
            return;
        }
        if (!VocansCampus.isInLibrary(player)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.need_library"));
            return;
        }
        DemonSpeciesRegistry.DemonEntry revealed = null;
        for (DemonSpeciesRegistry.DemonEntry entry : DemonSpeciesRegistry.getAll()) {
            if (profile.discoverSpecies(entry.id())) {
                revealed = entry;
                break;
            }
        }
        if (revealed == null) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.library_done"));
            return;
        }
        profile.setAcademyStudied(true);
        profile.addSpellExperience(8);
        onDiscover(player);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.academy.library_reveal",
                Component.translatable(DemonSpeciesRegistry.translationKey(revealed.id()))));
        level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void bump(ServerPlayer player, String kind, int amount) {
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        boolean dirty = false;
        for (String id : List.copyOf(profile.getActiveMissions())) {
            Mission mission = AcademyCatalog.get(id);
            if (mission == null) {
                continue;
            }
            if (matches(mission.id(), kind)) {
                profile.setProgress(id, profile.progressOf(id) + amount);
                dirty = true;
            }
        }
        refreshProgress(profile);
        if (dirty) {
            SummonerDataManager.saveProfile(player.getUUID());
            ModNetworking.syncProfile(player, profile);
        }
    }

    private static boolean matches(String missionId, String kind) {
        return switch (kind) {
            case "kill" -> missionId.equals("arcturus_blood") || missionId.equals("arcturus_repeat");
            case "orc" -> missionId.equals("arcturus_orcs");
            case "capture" -> missionId.equals("arcturus_capture");
            case "discover" -> missionId.equals("goodwin_repeat");
            default -> false;
        };
    }

    public static void refreshProgress(SummonerProfile profile) {
        for (Mission mission : AcademyCatalog.all()) {
            if (profile.isMissionActive(mission.id()) || !mission.repeatable()) {
                int value = currentProgress(profile, mission);
                if (!mission.repeatable() || profile.isMissionActive(mission.id())) {
                    if (!mission.id().startsWith("arcturus_") && !mission.id().equals("goodwin_repeat")) {
                        profile.setProgress(mission.id(), value);
                    }
                }
            }
        }
    }

    private static boolean unlocked(SummonerProfile profile, Mission mission) {
        return switch (mission.id()) {
            case "lovett_call" -> profile.hasCompleted("lovett_bind") || profile.hasDemon();
            case "lovett_three" -> profile.hasCompleted("lovett_call");
            case "goodwin_study" -> profile.getAcademyRank() >= AcademyCatalog.RANK_NOVICE;
            case "goodwin_eight" -> profile.hasCompleted("goodwin_three");
            case "arcturus_orcs" -> profile.hasCompleted("arcturus_blood");
            case "arcturus_capture" -> profile.hasCompleted("arcturus_blood");
            case "caulder_bout2" -> profile.hasCompleted("caulder_bout1");
            case "caulder_bout3" -> profile.hasCompleted("caulder_bout2");
            case "scipio_rounds" -> profile.getAcademyRank() >= AcademyCatalog.RANK_NOVICE;
            default -> true;
        };
    }

    private static boolean uniqueDone(SummonerProfile profile, String professor) {
        for (Mission mission : AcademyCatalog.forProfessor(professor)) {
            if (!mission.repeatable() && !profile.hasCompleted(mission.id())) {
                return false;
            }
        }
        return true;
    }

    private static int completedCount(SummonerProfile profile) {
        int count = 0;
        for (String id : profile.getCompletedMissions()) {
            Mission mission = AcademyCatalog.get(id);
            if (mission != null && !mission.repeatable()) {
                count++;
            }
        }
        return count;
    }

    private static int professorCoverage(SummonerProfile profile) {
        int n = 0;
        if (doneAny(profile, "captain_lovett")) n++;
        if (doneAny(profile, "major_goodwin")) n++;
        if (doneAny(profile, "captain_arcturus")) n++;
        if (doneAny(profile, "sir_caulder")) n++;
        return n;
    }

    private static boolean doneAny(SummonerProfile profile, String professor) {
        for (Mission mission : AcademyCatalog.forProfessor(professor)) {
            if (!mission.repeatable() && profile.hasCompleted(mission.id())) {
                return true;
            }
        }
        return false;
    }

    private static void giveReward(ServerPlayer player, Mission mission) {
        player.addItem(new ItemStack(Items.BREAD, 2));
        if (mission.id().startsWith("caulder_")) {
            player.addItem(new ItemStack(Items.COOKED_BEEF, 2));
        }
        if (mission.id().startsWith("goodwin_")) {
            player.addItem(new ItemStack(Items.BOOK, 1));
        }
        if (mission.id().equals("lovett_three") || mission.id().equals("caulder_bout3")) {
            player.addItem(new ItemStack(ModItems.SUMMONING_LEATHER));
        }
    }

    private static void levelSound(ServerPlayer player) {
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 1.15F);
    }
}
