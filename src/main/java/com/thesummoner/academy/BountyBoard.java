package com.thesummoner.academy;

import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.entity.SummonerNpcEntity;
import com.thesummoner.loot.ScrollRarity;
import com.thesummoner.network.ModNetworking;
import com.thesummoner.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Missões aleatórias de anciãos, intendentes e invocadores errantes. */
public final class BountyBoard {

    private BountyBoard() {
    }

    public static void talk(ServerPlayer player, SummonerNpcEntity npc) {
        String role = npc.role();
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        if (!profile.hasMetProfessor(role)) {
            profile.markMetProfessor(role);
            player.sendSystemMessage(Component.translatable("dialog.the_summoner." + role));
        }
        if ("vocans_quartermaster".equals(role) && player.isShiftKeyDown()) {
            trade(player);
            return;
        }
        if ("lady_cavendish".equals(role)) {
            player.sendSystemMessage(Component.translatable("dialog.the_summoner.lady_cavendish"));
            SummonerDataManager.saveProfile(player.getUUID());
            return;
        }
        if ("corcillum_herald".equals(role)) {
            player.sendSystemMessage(Component.translatable("dialog.the_summoner.corcillum_herald_hint"));
            SummonerDataManager.saveProfile(player.getUUID());
            return;
        }
        handleBounty(player, profile, role);
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);
    }

    public static void talkElder(ServerPlayer player) {
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        handleBounty(player, profile, "village_elder");
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);
    }

    public static void onKill(ServerPlayer player, String kind) {
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        if (kind.equals(profile.getBountyType()) && !profile.isBountyComplete()) {
            profile.addBountyProgress(1);
            SummonerDataManager.saveProfile(player.getUUID());
            ModNetworking.syncProfile(player, profile);
        }
    }

    public static void onBossKill(ServerPlayer player, String boss) {
        onKill(player, boss);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.boss.down",
                Component.translatable("entity.the_summoner." + boss)));
    }

    public static void onCapture(ServerPlayer player) {
        onKill(player, "capture");
    }

    private static void handleBounty(ServerPlayer player, SummonerProfile profile, String giver) {
        if (profile.getBountyType() == null || profile.getBountyType().isBlank()) {
            offer(player, profile, giver);
            return;
        }
        if (profile.getBountyProgress() >= profile.getBountyGoal()) {
            complete(player, profile);
            return;
        }
        player.sendSystemMessage(Component.translatable("msg.the_summoner.bounty.progress",
                Component.translatable("bounty.the_summoner." + profile.getBountyType()),
                profile.getBountyProgress(), profile.getBountyGoal()));
    }

    private static void offer(ServerPlayer player, SummonerProfile profile, String giver) {
        String[] pool = switch (giver) {
            case "ether_scout" -> new String[]{"ether_shard", "ether_warden", "capture"};
            case "vocans_quartermaster" -> new String[]{"orc_hunt", "capture", "orc_warlord"};
            case "wandering_summoner" -> new String[]{"capture", "orc_hunt", "ether_shard"};
            default -> new String[]{"orc_hunt", "capture"};
        };
        String type = pool[player.getRandom().nextInt(pool.length)];
        int goal = switch (type) {
            case "orc_hunt" -> 4;
            case "capture" -> 1;
            case "ether_shard" -> 3;
            default -> 1;
        };
        profile.setBounty(type, goal);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.bounty.offer",
                Component.translatable("bounty.the_summoner." + type), goal));
    }

    private static void complete(ServerPlayer player, SummonerProfile profile) {
        String type = profile.getBountyType();
        profile.clearBounty();
        profile.addSpellExperience(18);
        player.addItem(new ItemStack(Items.EMERALD, 3));
        player.addItem(new ItemStack(ModItems.MANA_CRYSTAL, 1));
        if ("orc_warlord".equals(type) || "ether_warden".equals(type) || player.getRandom().nextFloat() < 0.35F) {
            player.addItem(new ItemStack(ScrollRarity.randomVillageScroll(player.getRandom())));
        }
        player.sendSystemMessage(Component.translatable("msg.the_summoner.bounty.complete"));
        com.thesummoner.advancement.SummonerAdvancements.grant(player, "bounty_hunter");
    }

    private static void trade(ServerPlayer player) {
        if (!player.getInventory().contains(stack -> stack.is(ModItems.ORC_TOKEN))) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.trade.need_token"));
            return;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.ORC_TOKEN)) {
                stack.shrink(1);
                break;
            }
        }
        int roll = player.getRandom().nextInt(4);
        ItemStack reward = switch (roll) {
            case 0 -> new ItemStack(ModItems.MANA_CRYSTAL, 2);
            case 1 -> new ItemStack(ModItems.HEALING_SALVE, 2);
            case 2 -> new ItemStack(ScrollRarity.randomVillageScroll(player.getRandom()));
            default -> new ItemStack(ModItems.BAKERS_PAGE_MEND);
        };
        player.addItem(reward);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.trade.done"));
    }
}
