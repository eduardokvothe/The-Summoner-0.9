package com.thesummoner.loot;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.SummonerDataManager;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public class VillageLootInjector {

    public static void register() {
        LootTableEvents.MODIFY_DROPS.register((holder, context, drops) -> {
            var keyOpt = holder.unwrapKey();
            if (keyOpt.isEmpty()) {
                return;
            }

            Identifier tableId = keyOpt.get().identifier();
            if (!tableId.getPath().startsWith("chests/village/")) {
                return;
            }

            ServerLevel serverLevel = context.getLevel();
            Vec3 origin = context.getOptional(LootContextParams.ORIGIN);
            if (origin == null) {
                return;
            }

            BlockPos chestPos = BlockPos.containing(origin);
            // Agrupa baus proximos (area de 192 blocos) como uma unica vila.
            // Nao usa findNearestMapStructure, que pode travar o jogo carregando chunks.
            // Vilas subterrâneas têm uma marcação própria, separada da vila de superfície acima delas.
            int layer = com.thesummoner.world.StructureCompat.insideUndergroundVillage(serverLevel, chestPos) ? -64 : 0;
            BlockPos villageCenter = new BlockPos(
                    Math.floorDiv(chestPos.getX(), 192) * 192, layer, Math.floorDiv(chestPos.getZ(), 192) * 192);

            if (SummonerDataManager.tryClaimVillage(serverLevel.dimension(), villageCenter)) {
                drops.add(new ItemStack(ScrollRarity.randomVillageScroll(serverLevel.getRandom()), 1));
                TheSummonerMod.LOGGER.info(
                        "Pergaminho de Invocação colocado na vila em {} (baú: {})",
                        villageCenter.toShortString(),
                        tableId
                );
            }
        });
    }
}
