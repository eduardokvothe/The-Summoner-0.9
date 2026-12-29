package com.thesummoner.demon;

import com.thesummoner.advancement.SummonerAdvancements;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.network.ModNetworking;
import com.thesummoner.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Transferência de demônios para o couro vestível e para a tatuagem. */
public final class WornVessels {

    public static final int CALL = 0;
    public static final int TO_LEATHER = 1;
    public static final int TATTOO = 2;
    public static final int SEW = 3;

    private WornVessels() {
    }

    public static void handle(ServerPlayer player, String bondId, int action) {
        if (player.isSpectator() || !player.isAlive() || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        if (action == SEW) {
            sew(player, level);
            return;
        }
        BoundDemon demon = profile.findDemonByBondId(bondId);
        if (demon == null) {
            return;
        }
        switch (action) {
            case CALL -> call(player, level, profile, demon);
            case TO_LEATHER -> toLeather(player, level, profile, demon);
            case TATTOO -> tattoo(player, level, profile, demon);
            default -> {
            }
        }
    }

    private static void call(ServerPlayer player, ServerLevel level, SummonerProfile profile, BoundDemon demon) {
        if (!demon.isInfused()) {
            DemonVessel.recall(player, level, profile, demon);
            return;
        }
        if (!VesselKind.canCall(player, demon)) {
            player.sendSystemMessage(Component.translatable(demon.getVessel() == VesselKind.LEATHER
                    ? "msg.the_summoner.worn.missing" : "msg.the_summoner.worn.need_vessel", demon.getName()));
            return;
        }
        DemonVessel.summon(player, level, profile, demon);
    }

    private static void toLeather(ServerPlayer player, ServerLevel level, SummonerProfile profile, BoundDemon demon) {
        ItemStack leather = VesselKind.wornLeather(player);
        if (leather.isEmpty()) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.worn.wear_first"));
            return;
        }
        if (demon.getVessel() == VesselKind.TATTOO || VesselKind.canCall(player, demon)) {
            return;
        }
        String id = VesselKind.ensureId(leather);
        long used = profile.getBoundDemons().stream()
                .filter(other -> other.getVessel() == VesselKind.LEATHER && id.equals(other.getVesselId()))
                .count();
        if (used >= VesselKind.LEATHER_CAPACITY) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.worn.full", VesselKind.LEATHER_CAPACITY));
            return;
        }
        demon.setVessel(VesselKind.LEATHER, id);
        save(player, profile);
        level.playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
        DemonEffects.ring(level, ParticleTypes.WITCH, player.position().add(0, 1.1, 0), 0.7D, 16);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.worn.stored", demon.getName(), used + 1, VesselKind.LEATHER_CAPACITY));
    }

    private static void tattoo(ServerPlayer player, ServerLevel level, SummonerProfile profile, BoundDemon demon) {
        if (demon.getVessel() == VesselKind.TATTOO) {
            return;
        }
        if (demon.getVessel() != VesselKind.LEATHER || !VesselKind.canCall(player, demon)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.tattoo.need_leather", demon.getName()));
            return;
        }
        boolean creative = player.hasInfiniteMaterials();
        if (!creative && demon.getLevel() < VesselKind.TATTOO_LEVEL) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.tattoo.level", demon.getName(), VesselKind.TATTOO_LEVEL));
            return;
        }
        ItemStack ink = find(player, ModItems.TATTOO_INK);
        if (ink.isEmpty() && !creative) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.tattoo.no_ink"));
            return;
        }
        int cost = VesselKind.tattooCost(profile.getMaxMana());
        if (!creative && !profile.consumeMana(cost)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.spell.mana", cost));
            return;
        }
        if (!creative) {
            ink.shrink(1);
        }
        demon.setVessel(VesselKind.TATTOO, null);
        profile.addSpellExperience(20);
        save(player, profile);
        level.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 0.8F);
        DemonEffects.spiral(level, DemonEffects.dust(0x4F46E5, 1.3F), player, 0.6D, 1.9D, 30);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.tattoo.done", demon.getName()));
        SummonerAdvancements.grant(player, "vessel_tattoo");
    }

    /** Costura o couro vestível carregado num peitoral comum, sem exigir que o jogador abra mão da armadura. */
    private static void sew(ServerPlayer player, ServerLevel level) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack leather = find(player, ModItems.WORN_LEATHER);
        if (!canSewInto(chest) || leather.isEmpty()) {
            return;
        }
        VesselKind.setId(chest, VesselKind.ensureId(leather));
        var lore = chest.getOrDefault(DataComponents.LORE, net.minecraft.world.item.component.ItemLore.EMPTY);
        chest.set(DataComponents.LORE, lore.withLineAdded(Component.translatable("item.the_summoner.worn_leather.sewn")));
        leather.shrink(1);
        player.inventoryMenu.broadcastChanges();
        level.playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.0F, 1.2F);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.worn.sewn", chest.getHoverName()));
    }

    public static boolean canSewInto(ItemStack chest) {
        var equippable = chest.get(DataComponents.EQUIPPABLE);
        return !chest.isEmpty() && !VesselKind.holdsVessel(chest) && equippable != null
                && equippable.slot() == EquipmentSlot.CHEST;
    }

    public static ItemStack find(net.minecraft.world.entity.player.Player player, net.minecraft.world.item.Item item) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(item)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void save(ServerPlayer player, SummonerProfile profile) {
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);
    }
}
