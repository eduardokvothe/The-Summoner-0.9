package com.thesummoner.item;

import com.thesummoner.data.BoundDemon;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

/** O pergaminho deixa de ser gasto e passa a ser a casa do demônio vinculado. */
public final class ScrollBond {

    private static final String BOND = "the_summoner_bond";
    private static final String NAME = "the_summoner_name";
    private static final String SPECIES = "the_summoner_species";

    private ScrollBond() {
    }

    public static boolean isBound(ItemStack stack) {
        return bondId(stack) != null;
    }

    @Nullable
    public static String bondId(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || data.isEmpty()) {
            return null;
        }
        String id = data.copyTag().getStringOr(BOND, "");
        return id.isBlank() ? null : id;
    }

    public static void bind(ItemStack stack, BoundDemon demon) {
        CompoundTag tag = new CompoundTag();
        CustomData existing = stack.get(DataComponents.CUSTOM_DATA);
        if (existing != null && !existing.isEmpty()) {
            tag = existing.copyTag();
        }
        tag.putString(BOND, demon.getBondId());
        tag.putString(NAME, demon.getName());
        tag.putString(SPECIES, demon.getSpecies());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        stack.set(DataComponents.ITEM_NAME, Component.literal(demon.getName()));
        stack.setCount(1);
    }
}
