package com.thesummoner.item;

import com.thesummoner.block.SummoningLeatherBlock;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.network.ModNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Um pergaminho por especie: usar invoca e vincula exatamente aquele demonio. */
public class SpeciesScrollItem extends Item {

    private final String species;

    public SpeciesScrollItem(Properties properties, String species) {
        super(properties);
        this.species = species;
    }

    public String getSpecies() {
        return this.species;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (ScrollBond.isBound(stack)) {
            return com.thesummoner.demon.DemonVessel.toggle(serverPlayer, serverLevel, stack);
        }
        return bind(serverPlayer, serverLevel, stack,
                player.getX() + 1.1D, player.getY(), player.getZ() + 1.1D, 25);
    }

    /** Ritual sobre o Couro de Invocacao estendido (XP Arcano maior). */
    public InteractionResult bindOnPentacle(ServerPlayer player, ServerLevel level, BlockPos pos, ItemStack stack) {
        if (ScrollBond.isBound(stack)) {
            return com.thesummoner.demon.DemonVessel.toggle(player, level, stack);
        }
        InteractionResult result = bind(player, level, stack, pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D, 35);
        if (result == InteractionResult.SUCCESS) {
            SummoningLeatherBlock.spawnPentacleRingParticles(level, pos);
        }
        return result;
    }

    private InteractionResult bind(ServerPlayer player, ServerLevel level, ItemStack stack,
                                   double x, double y, double z, int arcaneXp) {
        var entry = DemonSpeciesRegistry.getById(this.species);
        if (entry == null) {
            return InteractionResult.FAIL;
        }
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        if (profile.getDemonCount() >= SummonerProfile.MAX_DEMON_SLOTS) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.bind.limit", SummonerProfile.MAX_DEMON_SLOTS));
            return InteractionResult.FAIL;
        }
        if (!profile.canBindDemon(entry.demonClass())) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.bind.fulfilment",
                    Component.translatable(DemonSpeciesRegistry.translationKey(entry.id())),
                    entry.demonClass(), profile.getRemainingFulfilment(), profile.getFulfilmentLevel()));
            return InteractionResult.FAIL;
        }

        com.thesummoner.demon.DemonSpecies known = com.thesummoner.demon.DemonSpecies.of(this.species);
        String baseName = known != null && known.nickname() != null ? known.nickname() : entry.name();
        String demonName = profile.generateDefaultDemonName(this.species, baseName);
        float maxHp = SummonerProfile.calculateMaxHealthForSpecies(this.species, 1);

        BoundDemon bound = profile.bindDemon(this.species, demonName, entry.demonClass(), maxHp, maxHp, false);
        Mob entity = SummoningLeatherBlock.spawnDemonEntity(level, player, bound, x, y, z);
        if (entity != null) {
            bound.setActiveEntityUuid(entity.getUUID());
        }

        profile.addSpellExperience(arcaneXp);
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);

        level.sendParticles(ParticleTypes.PORTAL, x, y + 0.5D, z, 40, 0.4D, 0.4D, 0.4D, 0.15D);
        level.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 0.85F);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.bind.success",
                demonName, Component.translatable(DemonSpeciesRegistry.translationKey(entry.id())), entry.demonClass()));

        ScrollBond.bind(stack, bound);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.bind.scroll_home", demonName));
        com.thesummoner.academy.AcademyQuest.onBind(player);
        com.thesummoner.academy.AcademyQuest.onSummon(player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (player.level().isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !(player.level() instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (target instanceof com.thesummoner.entity.SummonableDemon summon && summon.isOwnedBy(serverPlayer)) {
            return com.thesummoner.demon.DemonVessel.recallByEntity(serverPlayer, serverLevel, target)
                    ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }
        if (ScrollBond.isBound(stack)) {
            return InteractionResult.PASS;
        }
        return com.thesummoner.demon.DemonCapture.tryCapture(serverPlayer, serverLevel, target, stack, this.species);
    }
}
