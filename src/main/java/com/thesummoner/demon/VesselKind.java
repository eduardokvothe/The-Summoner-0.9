package com.thesummoner.demon;

import com.thesummoner.data.BoundDemon;
import com.thesummoner.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.UUID;

/** Onde um demônio está guardado: pergaminho, couro vestível ou tatuagem. */
public final class VesselKind {

    public static final int SCROLL = 0;
    public static final int LEATHER = 1;
    public static final int TATTOO = 2;

    public static final int LEATHER_CAPACITY = 3;
    public static final int TATTOO_LEVEL = 5;
    public static final int TATTOO_COST = 30;
    public static final int TATTOO_SUMMON_COST = 3;

    private static final String KEY = "the_summoner_vessel";

    private VesselKind() {
    }

    public static String translationKey(int vessel) {
        return switch (vessel) {
            case LEATHER -> "vessel.the_summoner.leather";
            case TATTOO -> "vessel.the_summoner.tattoo";
            default -> "vessel.the_summoner.scroll";
        };
    }

    /** O couro vestido no peito, ou um peitoral que recebeu esse couro costurado. */
    public static ItemStack wornLeather(Player player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        return holdsVessel(chest) ? chest : ItemStack.EMPTY;
    }

    public static boolean holdsVessel(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(ModItems.WORN_LEATHER) || !idOf(stack).isEmpty());
    }

    public static String idOf(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null || data.isEmpty() ? "" : data.copyTag().getStringOr(KEY, "");
    }

    public static String ensureId(ItemStack stack) {
        String id = idOf(stack);
        if (id.isEmpty()) {
            id = UUID.randomUUID().toString();
            setId(stack, id);
        }
        return id;
    }

    public static void setId(ItemStack stack, String id) {
        CustomData existing = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = existing == null || existing.isEmpty() ? new CompoundTag() : existing.copyTag();
        tag.putString(KEY, id);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static boolean canCall(Player player, BoundDemon demon) {
        return switch (demon.getVessel()) {
            case TATTOO -> true;
            case LEATHER -> {
                String worn = idOf(wornLeather(player));
                yield !worn.isEmpty() && worn.equals(demon.getVesselId());
            }
            default -> false;
        };
    }

    public static int tattooCost(int maxMana) {
        return Math.max(1, Math.min(TATTOO_COST, maxMana * 3 / 4));
    }
}
