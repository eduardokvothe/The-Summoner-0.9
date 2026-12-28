package com.thesummoner.loot;

import com.thesummoner.TheSummonerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/** Mapa de explorador que aponta para a Academia Vocans mais próxima. */
public final class VocansMap {

    public static final TagKey<Structure> VOCANS = TagKey.create(
            Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "on_vocans_maps")
    );

    private VocansMap() {
    }

    public static ItemStack create(ServerLevel level, BlockPos from) {
        BlockPos target = level.findNearestMapStructure(VOCANS, from, 100, false);
        if (target == null) {
            return ItemStack.EMPTY;
        }
        ItemStack map = MapItem.create(level, target.getX(), target.getZ(), (byte) 3, true, true);
        MapItemSavedData.addTargetDecoration(map, target, "+", MapDecorationTypes.TARGET_X);
        map.set(DataComponents.ITEM_NAME, Component.translatable("item.the_summoner.vocans_map"));
        return map;
    }
}
