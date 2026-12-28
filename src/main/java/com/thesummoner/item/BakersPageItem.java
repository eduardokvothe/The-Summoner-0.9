package com.thesummoner.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Página solta que se anexa ao Diário de Baker do inventário. */
public class BakersPageItem extends Item {

    private final String spellId;

    public BakersPageItem(Properties properties, String spellId) {
        super(properties);
        this.spellId = spellId;
    }

    public String spellId() {
        return spellId;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack page = player.getItemInHand(hand);
        ItemStack journal = findJournal(serverPlayer);
        if (journal.isEmpty()) {
            return InteractionResult.FAIL;
        }
        if (BakersJournalItem.hasSpell(journal, spellId)) {
            serverPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.baker.already"));
            return InteractionResult.FAIL;
        }
        BakersJournalItem.addSpell(journal, spellId);
        page.shrink(1);
        serverPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.baker.attached",
                Component.translatable("spell.the_summoner." + spellId)));
        com.thesummoner.advancement.SummonerAdvancements.grant(serverPlayer, "baker_page");
        return InteractionResult.SUCCESS;
    }

    private static ItemStack findJournal(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.getItem() instanceof BakersJournalItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
