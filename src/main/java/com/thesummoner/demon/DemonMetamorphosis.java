package com.thesummoner.demon;

import com.thesummoner.block.SummoningLeatherBlock;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.entity.SummonableDemon;
import com.thesummoner.item.ScrollBond;
import com.thesummoner.network.ModNetworking;
import com.thesummoner.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Formas maiores: o demônio muda de espécie no pentáculo. */
public final class DemonMetamorphosis {

    public record Form(DemonSpecies from, DemonSpecies to, int level, int mana) {
    }

    private static final Form[] FORMS = {
            new Form(DemonSpecies.LESSER_MITE, DemonSpecies.SCARAB_MITE, 8, 20),
            new Form(DemonSpecies.CHAMROSH, DemonSpecies.GRYPHON, 16, 30),
            new Form(DemonSpecies.SALAMANDER, DemonSpecies.DRAKE, 20, 40)
    };

    private DemonMetamorphosis() {
    }

    @Nullable
    public static Form next(String speciesId) {
        DemonSpecies species = DemonSpecies.of(speciesId);
        if (species == null) {
            return null;
        }
        for (Form form : FORMS) {
            if (form.from() == species) {
                return form;
            }
        }
        return null;
    }

    public static void tryChange(ServerPlayer player, ServerLevel level, BlockPos pentacle) {
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        BoundDemon chosen = null;
        Form form = null;
        Mob body = null;
        for (BoundDemon demon : profile.getBoundDemons()) {
            Form candidate = next(demon.getSpecies());
            if (candidate == null || demon.isInfused() || demon.getActiveEntityUuid() == null) {
                continue;
            }
            Entity found = level.getEntity(demon.getActiveEntityUuid());
            if (!(found instanceof Mob mob) || !mob.isAlive() || mob.distanceToSqr(pentacle.getX() + 0.5D,
                    pentacle.getY(), pentacle.getZ() + 0.5D) > 36.0D) {
                continue;
            }
            chosen = demon;
            form = candidate;
            body = mob;
            break;
        }
        if (chosen == null || form == null || body == null) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.form.need_demon"));
            return;
        }
        if (chosen.getLevel() < form.level()) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.form.level",
                    chosen.getName(), form.level()));
            return;
        }
        var entry = DemonSpeciesRegistry.getById(form.to().id());
        if (entry == null) {
            return;
        }
        int extra = entry.demonClass() - chosen.getDemonClass();
        if (extra > 0 && profile.getRemainingFulfilment() < extra) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.form.fulfilment",
                    extra, profile.getRemainingFulfilment()));
            return;
        }
        if (!player.hasInfiniteMaterials() && !profile.consumeMana(form.mana())) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.spell.mana", form.mana()));
            return;
        }
        double x = body.getX();
        double y = body.getY();
        double z = body.getZ();
        body.discard();
        chosen.setSpecies(form.to().id());
        chosen.setDemonClass(entry.demonClass());
        chosen.setMaxHealth(SummonerProfile.calculateMaxHealthForSpecies(chosen.getSpecies(), chosen.getLevel()));
        chosen.setHealth(chosen.getMaxHealth());
        chosen.setInfused(false);
        Mob grown = SummoningLeatherBlock.spawnDemonEntity(level, player, chosen, x, y, z);
        if (grown == null) {
            chosen.setInfused(true);
            chosen.setActiveEntityUuid(null);
        } else {
            chosen.setActiveEntityUuid(grown.getUUID());
        }
        replaceScroll(player, chosen);
        profile.discoverSpecies(chosen.getSpecies());
        profile.addSpellExperience(25);
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);
        DemonEffects.spiral(level, DemonEffects.dust(0xF59E0B, 1.4F), player, 0.8D, 2.0D, 28);
        level.sendParticles(ParticleTypes.END_ROD, x, y + 0.6D, z, 24, 0.4D, 0.5D, 0.4D, 0.04D);
        level.playSound(null, pentacle, SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 1.0F, 0.8F);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.form.done", chosen.getName(),
                Component.translatable(DemonSpeciesRegistry.translationKey(chosen.getSpecies()))));
        com.thesummoner.advancement.SummonerAdvancements.grant(player, "greater_form");
        com.thesummoner.academy.AcademyQuest.onDiscover(player);
    }

    private static void replaceScroll(ServerPlayer player, BoundDemon demon) {
        Item scroll = ModItems.SPECIES_SCROLLS.get(demon.getSpecies());
        if (scroll == null) {
            return;
        }
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (demon.getBondId().equals(ScrollBond.bondId(stack))) {
                ItemStack next = new ItemStack(scroll);
                ScrollBond.bind(next, demon);
                inventory.setItem(i, next);
                return;
            }
        }
    }
}
