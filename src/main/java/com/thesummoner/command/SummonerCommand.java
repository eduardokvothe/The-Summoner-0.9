package com.thesummoner.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestLiteralString;
import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.network.ModNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class SummonerCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("summoner")
                .then(Commands.literal("status")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                            player.sendSystemMessage(Component.translatable("msg.the_summoner.command.header"));
                            player.sendSystemMessage(Component.translatable("msg.the_summoner.command.status",
                                    profile.getUsedFulfilment(), profile.getFulfilmentLevel(),
                                    profile.getMana(), profile.getMaxMana()));
                            if (!profile.hasDemon()) {
                                player.sendSystemMessage(Component.translatable("msg.the_summoner.command.none"));
                            } else {
                                var demons = profile.getBoundDemons();
                                for (int i = 0; i < demons.size(); i++) {
                                    BoundDemon d = demons.get(i);
                                    player.sendSystemMessage(Component.translatable("msg.the_summoner.command.demon_line",
                                            i + 1, d.getName(), d.getLevel(), d.getDemonClass(),
                                            String.format("%.1f/%.1f", d.getHealth(), d.getMaxHealth()),
                                            Component.translatable(d.isInfused()
                                                    ? "msg.the_summoner.state.infused"
                                                    : "msg.the_summoner.state.materialized")));
                                }
                            }
                            return 1;
                        }))
                .then(Commands.literal("release")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                            if (!profile.hasDemon()) {
                                player.sendSystemMessage(Component.translatable("msg.the_summoner.command.none"));
                                return 0;
                            }
                            for (BoundDemon demon : profile.getBoundDemons()) {
                                if (demon.getActiveEntityUuid() != null) {
                                    Entity e = TheSummonerMod.findEntityAcrossLevels(ctx.getSource().getServer(), demon.getActiveEntityUuid());
                                    if (e != null) {
                                        e.discard();
                                    }
                                }
                            }
                            int count = profile.getDemonCount();
                            profile.releaseAllDemons();
                            SummonerDataManager.saveProfile(player.getUUID());
                            ModNetworking.syncProfile(player, profile);
                            player.sendSystemMessage(Component.translatable("msg.the_summoner.command.released_all", count));
                            return 1;
                        })
                        .then(Commands.argument("slot", IntegerArgument.integer(1, SummonerProfile.MAX_DEMON_SLOTS))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                                    int slot = IntegerArgument.getInteger(ctx, "slot");
                                    BoundDemon removed = profile.releaseDemonAt(slot - 1);
                                    if (removed == null) {
                                        player.sendSystemMessage(Component.translatable("msg.the_summoner.command.bad_slot"));
                                        return 0;
                                    }
                                    if (removed.getActiveEntityUuid() != null) {
                                        Entity e = TheSummonerMod.findEntityAcrossLevels(ctx.getSource().getServer(), removed.getActiveEntityUuid());
                                        if (e != null) {
                                            e.discard();
                                        }
                                    }
                                    SummonerDataManager.saveProfile(player.getUUID());
                                    ModNetworking.syncProfile(player, profile);
                                    player.sendSystemMessage(Component.translatable("msg.the_summoner.command.released", removed.getName()));
                                    return 1;
                                })))
                .then(Commands.literal("help")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            player.sendSystemMessage(Component.translatable("msg.the_summoner.command.help"));
                            return 1;
                        }))
                .then(Commands.literal("locate")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            player.sendSystemMessage(Component.translatable("msg.the_summoner.command.locate_help",
                                    String.join(", ", com.thesummoner.world.StructureLocate.KINDS)));
                            return 1;
                        })
                        .then(Commands.argument("kind", StringArgument.word())
                                .suggests(SuggestLiteralString.suggestLiteral(
                                        com.thesummoner.world.StructureLocate.KINDS))
                                .executes(ctx -> locate(ctx.getSource(), StringArgument.getString(ctx, "kind")))))
                .then(Commands.literal("discover_all")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                            for (var entry : DemonSpeciesRegistry.getAll()) {
                                profile.discoverSpecies(entry.id());
                            }
                            SummonerDataManager.saveProfile(player.getUUID());
                            ModNetworking.syncProfile(player, profile);
                            player.sendSystemMessage(Component.translatable("msg.the_summoner.command.discover_all"));
                            return 1;
                        }))
        );
    }

    private static int locate(CommandSourceStack source, String kind) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        var found = com.thesummoner.world.StructureLocate.find(player.level(), player.blockPosition(), kind);
        if (found == null) {
            player.sendSystemMessage(Component.translatable("msg.the_summoner.command.locate_none", kind));
            return 0;
        }
        int dist = (int) Math.sqrt(player.blockPosition().distSqr(found.pos()));
        player.sendSystemMessage(Component.translatable(
                found.confirmed() ? "msg.the_summoner.command.locate_found" : "msg.the_summoner.command.locate_candidate",
                found.kind(), found.pos().getX(), found.pos().getY(), found.pos().getZ(), dist));
        return 1;
    }
}
