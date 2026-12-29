package com.thesummoner.registry;

import com.thesummoner.TheSummonerMod;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Map;

/** Materiais dos trajes de Vocans e do Éter. */
public final class ModArmor {

    public static final ResourceKey<EquipmentAsset> BATTLEMAGE_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "battlemage"));
    public static final ResourceKey<EquipmentAsset> ETHER_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "ether_suit"));

    public static final ArmorMaterial BATTLEMAGE = new ArmorMaterial(
            18,
            Map.of(
                    ArmorType.HELMET, 2,
                    ArmorType.CHESTPLATE, 6,
                    ArmorType.LEGGINGS, 5,
                    ArmorType.BOOTS, 2
            ),
            12,
            SoundEvents.ARMOR_EQUIP_IRON,
            0.0F,
            0.0F,
            ItemTags.REPAIRS_LEATHER_ARMOR,
            BATTLEMAGE_ASSET
    );

    public static final ArmorMaterial ETHER_SUIT = new ArmorMaterial(
            22,
            Map.of(
                    ArmorType.HELMET, 2,
                    ArmorType.CHESTPLATE, 5,
                    ArmorType.LEGGINGS, 4,
                    ArmorType.BOOTS, 2
            ),
            10,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            0.0F,
            0.0F,
            ItemTags.REPAIRS_LEATHER_ARMOR,
            ETHER_ASSET
    );

    public static final ResourceKey<EquipmentAsset> WORN_LEATHER_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "worn_leather"));

    public static final ArmorMaterial WORN_LEATHER = new ArmorMaterial(
            20,
            Map.of(
                    ArmorType.HELMET, 1,
                    ArmorType.CHESTPLATE, 4,
                    ArmorType.LEGGINGS, 2,
                    ArmorType.BOOTS, 1
            ),
            15,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            0.0F,
            0.0F,
            ItemTags.REPAIRS_LEATHER_ARMOR,
            WORN_LEATHER_ASSET
    );

    private ModArmor() {
    }
}
