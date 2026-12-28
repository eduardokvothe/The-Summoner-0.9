package com.thesummoner.world;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.network.ModNetworking;
import com.thesummoner.registry.ModBlocks;
import com.thesummoner.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Porta do Éter, ar tóxico e traje selado. */
public final class EtherTravel {

    public static final ResourceKey<Level> ETHER = ResourceKey.create(
            Registries.DIMENSION, Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "ether"));

    public static final int PORTAL_COST = 25;

    private static final Map<UUID, Long> COOLDOWN = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> IN_PORTAL = new ConcurrentHashMap<>();

    private EtherTravel() {
    }

    public static boolean openPortal(ServerPlayer player, ServerLevel level, BlockPos anchor) {
        SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
        if (!player.hasInfiniteMaterials() && !profile.consumeMana(PORTAL_COST)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.ether.need_mana", PORTAL_COST));
            return true;
        }
        BlockPos base = anchor.above();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 2; dy++) {
                BlockPos pos = base.offset(dx, dy, 0);
                if (level.getBlockState(pos).isAir() || level.getBlockState(pos).is(ModBlocks.ETHER_PORTAL)) {
                    level.setBlock(pos, ModBlocks.ETHER_PORTAL.defaultBlockState(), 3);
                }
            }
        }
        SummonerDataManager.saveProfile(player.getUUID());
        ModNetworking.syncProfile(player, profile);
        level.sendParticles(ParticleTypes.PORTAL, anchor.getX() + 0.5D, anchor.getY() + 1.2D, anchor.getZ() + 0.5D,
                40, 0.6D, 0.8D, 0.2D, 0.4D);
        level.playSound(null, anchor, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.8F, 0.7F);
        player.sendSystemMessage(Component.translatable("msg.the_summoner.ether.opened"));
        return true;
    }

    public static void touchPortal(ServerPlayer player, ServerLevel level, BlockPos pos) {
        long now = level.getServer().getTickCount();
        Long last = COOLDOWN.get(player.getUUID());
        if (last != null && now - last < 60) {
            return;
        }
        int ticks = IN_PORTAL.getOrDefault(player.getUUID(), 0) + 1;
        IN_PORTAL.put(player.getUUID(), ticks);
        if (ticks < 25) {
            return;
        }
        IN_PORTAL.put(player.getUUID(), 0);
        COOLDOWN.put(player.getUUID(), now);
        if (level.dimension() == ETHER) {
            ServerLevel overworld = level.getServer().getLevel(Level.OVERWORLD);
            if (overworld != null) {
                teleport(player, overworld, player.getX(), player.getZ());
                player.sendSystemMessage(Component.translatable("msg.the_summoner.ether.return"));
            }
            return;
        }
        ServerLevel ether = level.getServer().getLevel(ETHER);
        if (ether == null) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.ether.missing"));
            return;
        }
        teleport(player, ether, player.getX(), player.getZ());
        placeReturnPortal(ether, player.blockPosition());
        player.sendSystemMessage(Component.translatable("msg.the_summoner.ether.enter"));
        com.thesummoner.advancement.SummonerAdvancements.grant(player, "ether_door");
        if (!wearingFullEtherSuit(player)) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.ether.toxic"));
        }
    }

    public static void tickPlayer(ServerPlayer player) {
        if (player.level().dimension() != ETHER || player.isCreative() || player.isSpectator()) {
            return;
        }
        if (wearingFullEtherSuit(player)) {
            return;
        }
        player.hurtServer((ServerLevel) player.level(), player.damageSources().magic(), 1.5F);
        player.sendOverlayMessage(Component.translatable("msg.the_summoner.ether.toxic_overlay"));
    }

    public static boolean wearingFullEtherSuit(ServerPlayer player) {
        return isEtherPiece(player.getItemBySlot(EquipmentSlot.HEAD), ModItems.ETHER_HELMET)
                && isEtherPiece(player.getItemBySlot(EquipmentSlot.CHEST), ModItems.ETHER_CHESTPLATE)
                && isEtherPiece(player.getItemBySlot(EquipmentSlot.LEGS), ModItems.ETHER_LEGGINGS)
                && isEtherPiece(player.getItemBySlot(EquipmentSlot.FEET), ModItems.ETHER_BOOTS);
    }

    private static boolean isEtherPiece(ItemStack stack, net.minecraft.world.item.Item item) {
        return !stack.isEmpty() && stack.is(item);
    }

    private static void teleport(ServerPlayer player, ServerLevel target, double x, double z) {
        int y = target.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
        player.teleportTo(target, x, y + 0.1D, z, Set.of(), player.getYRot(), player.getXRot(), true);
        player.setDeltaMovement(Vec3.ZERO);
    }

    private static void placeReturnPortal(ServerLevel ether, BlockPos near) {
        BlockPos ground = ether.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, near);
        BlockPos anchor = ground.offset(2, 0, 0);
        ether.setBlock(anchor, ModBlocks.ETHER_ANCHOR.defaultBlockState(), 3);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 1; dy <= 3; dy++) {
                ether.setBlock(anchor.offset(dx, dy, 0), ModBlocks.ETHER_PORTAL.defaultBlockState(), 3);
            }
        }
        ether.setBlock(anchor.below(), Blocks.OBSIDIAN.defaultBlockState(), 3);
    }
}
