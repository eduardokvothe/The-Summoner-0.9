package com.thesummoner.item;

import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.network.ModNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class BakersJournalItem extends Item {

    public static final String SPELL_WYRDLIGHT = "wyrdlight";
    public static final String SPELL_SHIELD = "shield";
    public static final String SPELL_FURNACE = "furnace";
    public static final String SPELL_HASTE = "haste";
    public static final String SPELL_MEND = "mend";
    public static final String SPELL_LEAP = "leap";
    public static final String SPELL_WARD = "ward";

    private static final String OWNER = "baker_owner";
    private static final String SPELLS = "baker_spells";
    private static final String SELECTED = "baker_selected";

    public BakersJournalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        ItemStack stack = player.getItemInHand(hand);
        stampOwner(stack, serverPlayer);
        SummonerProfile profile = SummonerDataManager.getProfile(serverPlayer.getUUID());
        if (!profile.hasDemon()) {
            serverPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.baker.need_demon"));
            return InteractionResult.FAIL;
        }

        List<String> spells = unlockedSpells(stack);
        if (serverPlayer.isShiftKeyDown()) {
            String next = cycle(stack, spells);
            refreshLore(stack);
            serverPlayer.sendSystemMessage(Component.translatable("msg.the_summoner.baker.selected",
                    Component.translatable("spell.the_summoner." + next)));
            return InteractionResult.SUCCESS;
        }

        String spell = selectedSpell(stack, spells);
        return cast(serverPlayer, serverLevel, profile, spell);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        String owner = ownerName(stack);
        if (!owner.isBlank()) {
            tooltip.accept(Component.translatable("tooltip.the_summoner.baker.owner", owner));
        } else {
            tooltip.accept(Component.translatable("tooltip.the_summoner.baker.unclaimed"));
        }
        tooltip.accept(Component.translatable("tooltip.the_summoner.baker.spells"));
        for (String spell : unlockedSpells(stack)) {
            tooltip.accept(Component.translatable("tooltip.the_summoner.baker.spell_line",
                    Component.translatable("spell.the_summoner." + spell)));
        }
        tooltip.accept(Component.translatable("tooltip.the_summoner.baker.hint"));
    }

    public static boolean hasSpell(ItemStack journal, String spellId) {
        return unlockedSpells(journal).contains(spellId);
    }

    public static void addSpell(ItemStack journal, String spellId) {
        CompoundTag tag = tagOf(journal);
        Set<String> spells = spellSet(tag);
        spells.add(spellId);
        tag.putString(SPELLS, String.join(",", spells));
        journal.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        refreshLore(journal);
    }

    public static void stampOwner(ItemStack journal, ServerPlayer player) {
        CompoundTag tag = tagOf(journal);
        if (tag.getStringOr(OWNER, "").isBlank()) {
            tag.putString(OWNER, player.getScoreboardName());
            journal.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            refreshLore(journal);
        }
    }

    private InteractionResult cast(ServerPlayer player, ServerLevel level, SummonerProfile profile, String spell) {
        return switch (spell) {
            case SPELL_SHIELD -> castShield(player, level, profile);
            case SPELL_FURNACE -> castFurnace(player, level, profile);
            case SPELL_HASTE -> castEffect(player, level, profile, 8, MobEffects.SPEED, 200, 1,
                    "msg.the_summoner.baker.haste", ParticleTypes.CLOUD);
            case SPELL_MEND -> castMend(player, level, profile);
            case SPELL_LEAP -> castEffect(player, level, profile, 8, MobEffects.JUMP_BOOST, 200, 1,
                    "msg.the_summoner.baker.leap", ParticleTypes.CLOUD);
            case SPELL_WARD -> castEffect(player, level, profile, 10, MobEffects.RESISTANCE, 200, 0,
                    "msg.the_summoner.baker.ward", ParticleTypes.ENCHANT);
            default -> castWyrdlight(player, level, profile);
        };
    }

    private InteractionResult castWyrdlight(ServerPlayer player, ServerLevel level, SummonerProfile profile) {
        if (!profile.consumeMana(5)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.baker.mana", 5));
            return InteractionResult.FAIL;
        }
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
        finishCast(player, level, profile, 6, ParticleTypes.GLOW, "msg.the_summoner.baker.wyrdlight");
        return InteractionResult.SUCCESS;
    }

    private InteractionResult castShield(ServerPlayer player, ServerLevel level, SummonerProfile profile) {
        if (!profile.consumeMana(15)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.baker.mana", 15));
            return InteractionResult.FAIL;
        }
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 1));
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 240, 1));
        finishCast(player, level, profile, 12, ParticleTypes.SOUL_FIRE_FLAME, "msg.the_summoner.baker.shield");
        return InteractionResult.SUCCESS;
    }

    private InteractionResult castFurnace(ServerPlayer player, ServerLevel level, SummonerProfile profile) {
        if (!profile.consumeMana(6)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.baker.mana", 6));
            return InteractionResult.FAIL;
        }
        int lit = 0;
        BlockPos origin = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-4, -2, -4), origin.offset(4, 2, 4))) {
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof AbstractFurnaceBlock)) {
                continue;
            }
            if (level.getBlockEntity(pos) instanceof AbstractFurnaceBlockEntity furnace) {
                if (furnace.getItem(1).isEmpty()) {
                    furnace.setItem(1, new ItemStack(Items.CHARCOAL));
                }
                furnace.setChanged();
            }
            if (state.hasProperty(AbstractFurnaceBlock.LIT) && !state.getValue(AbstractFurnaceBlock.LIT)) {
                level.setBlock(pos, state.setValue(AbstractFurnaceBlock.LIT, true), 3);
            }
            lit++;
        }
        if (lit == 0) {
            profile.setMana(profile.getMana() + 6);
            player.sendSystemMessage(Component.translatable("msg.the_summoner.baker.no_furnace"));
            return InteractionResult.FAIL;
        }
        finishCast(player, level, profile, 8, ParticleTypes.FLAME, "msg.the_summoner.baker.furnace");
        return InteractionResult.SUCCESS;
    }

    private InteractionResult castMend(ServerPlayer player, ServerLevel level, SummonerProfile profile) {
        if (!profile.consumeMana(12)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.baker.mana", 12));
            return InteractionResult.FAIL;
        }
        player.heal(6.0F);
        finishCast(player, level, profile, 10, ParticleTypes.HEART, "msg.the_summoner.baker.mend");
        return InteractionResult.SUCCESS;
    }

    private InteractionResult castEffect(ServerPlayer player, ServerLevel level, SummonerProfile profile, int mana,
                                         net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
                                         int ticks, int amplifier, String message, net.minecraft.core.particles.ParticleOptions particles) {
        if (!profile.consumeMana(mana)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.baker.mana", mana));
            return InteractionResult.FAIL;
        }
        player.addEffect(new MobEffectInstance(effect, ticks, amplifier));
        finishCast(player, level, profile, 8, particles, message);
        return InteractionResult.SUCCESS;
    }

    private void finishCast(ServerPlayer player, ServerLevel level, SummonerProfile profile, int xp,
                            net.minecraft.core.particles.ParticleOptions particles, String message) {
        profile.addSpellExperience(xp);
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);
        Vec3 look = player.getLookAngle();
        level.sendParticles(particles, player.getX() + look.x, player.getEyeY() - 0.2D, player.getZ() + look.z,
                24, 0.3D, 0.3D, 0.3D, 0.03D);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.2F);
        player.sendSystemMessage(Component.translatable(message));
    }

    private static String cycle(ItemStack stack, List<String> spells) {
        CompoundTag tag = tagOf(stack);
        String current = tag.getStringOr(SELECTED, SPELL_WYRDLIGHT);
        int index = Math.max(0, spells.indexOf(current));
        String next = spells.get((index + 1) % spells.size());
        tag.putString(SELECTED, next);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return next;
    }

    private static String selectedSpell(ItemStack stack, List<String> spells) {
        String selected = tagOf(stack).getStringOr(SELECTED, SPELL_WYRDLIGHT);
        return spells.contains(selected) ? selected : SPELL_WYRDLIGHT;
    }

    private static List<String> unlockedSpells(ItemStack stack) {
        List<String> spells = new ArrayList<>();
        spells.add(SPELL_WYRDLIGHT);
        spells.add(SPELL_SHIELD);
        spells.addAll(spellSet(tagOf(stack)));
        return spells;
    }

    private static Set<String> spellSet(CompoundTag tag) {
        Set<String> spells = new LinkedHashSet<>();
        String raw = tag.getStringOr(SPELLS, "");
        if (!raw.isBlank()) {
            for (String part : raw.split(",")) {
                if (!part.isBlank()) {
                    spells.add(part.trim());
                }
            }
        }
        return spells;
    }

    private static String ownerName(ItemStack stack) {
        return tagOf(stack).getStringOr(OWNER, "");
    }

    private static CompoundTag tagOf(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null || data.isEmpty() ? new CompoundTag() : data.copyTag();
    }

    private static void refreshLore(ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        String owner = ownerName(stack);
        if (!owner.isBlank()) {
            lines.add(Component.translatable("tooltip.the_summoner.baker.owner", owner));
        }
        for (String spell : unlockedSpells(stack)) {
            lines.add(Component.translatable("tooltip.the_summoner.baker.spell_line",
                    Component.translatable("spell.the_summoner." + spell)));
        }
        stack.set(DataComponents.LORE, new ItemLore(lines));
    }
}
