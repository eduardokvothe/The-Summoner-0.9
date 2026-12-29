package com.thesummoner.registry;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.item.BakersJournalItem;
import com.thesummoner.item.BakersPageItem;
import com.thesummoner.item.BattlemageStaffItem;
import com.thesummoner.item.HealingSalveItem;
import com.thesummoner.item.ManaCrystalItem;
import com.thesummoner.item.SpeciesScrollItem;
import com.thesummoner.item.SummoningLeatherItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public class ModItems {

    public static final Item SUMMONING_LEATHER = registerItem(
            "summoning_leather",
            props -> new SummoningLeatherItem(ModBlocks.SUMMONING_LEATHER, props.stacksTo(1))
    );

    public static final Item WORN_LEATHER = registerItem("worn_leather",
            props -> new Item(props.humanoidArmor(ModArmor.WORN_LEATHER, ArmorType.CHESTPLATE)));
    public static final Item TATTOO_INK = registerItem("tattoo_ink",
            props -> new Item(props.stacksTo(16)));

    public static final Item BAKERS_JOURNAL = registerItem(
            "bakers_journal",
            props -> new BakersJournalItem(props.stacksTo(1))
    );

    public static final Item BAKERS_PAGE_FURNACE = registerItem("bakers_page_furnace",
            props -> new BakersPageItem(props.stacksTo(16), BakersJournalItem.SPELL_FURNACE));
    public static final Item BAKERS_PAGE_HASTE = registerItem("bakers_page_haste",
            props -> new BakersPageItem(props.stacksTo(16), BakersJournalItem.SPELL_HASTE));
    public static final Item BAKERS_PAGE_MEND = registerItem("bakers_page_mend",
            props -> new BakersPageItem(props.stacksTo(16), BakersJournalItem.SPELL_MEND));
    public static final Item BAKERS_PAGE_LEAP = registerItem("bakers_page_leap",
            props -> new BakersPageItem(props.stacksTo(16), BakersJournalItem.SPELL_LEAP));
    public static final Item BAKERS_PAGE_WARD = registerItem("bakers_page_ward",
            props -> new BakersPageItem(props.stacksTo(16), BakersJournalItem.SPELL_WARD));

    public static final Map<String, Item> SPECIES_SCROLLS = registerScrolls();

    public static final Item ETHER_ANCHOR = registerItem("ether_anchor",
            props -> new BlockItem(ModBlocks.ETHER_ANCHOR, props.useBlockDescriptionPrefix()));

    public static final Item BATTLEMAGE_HELMET = armor("battlemage_helmet", ModArmor.BATTLEMAGE, ArmorType.HELMET);
    public static final Item BATTLEMAGE_CHESTPLATE = armor("battlemage_chestplate", ModArmor.BATTLEMAGE, ArmorType.CHESTPLATE);
    public static final Item BATTLEMAGE_LEGGINGS = armor("battlemage_leggings", ModArmor.BATTLEMAGE, ArmorType.LEGGINGS);
    public static final Item BATTLEMAGE_BOOTS = armor("battlemage_boots", ModArmor.BATTLEMAGE, ArmorType.BOOTS);

    public static final Item ETHER_HELMET = armor("ether_helmet", ModArmor.ETHER_SUIT, ArmorType.HELMET);
    public static final Item ETHER_CHESTPLATE = armor("ether_chestplate", ModArmor.ETHER_SUIT, ArmorType.CHESTPLATE);
    public static final Item ETHER_LEGGINGS = armor("ether_leggings", ModArmor.ETHER_SUIT, ArmorType.LEGGINGS);
    public static final Item ETHER_BOOTS = armor("ether_boots", ModArmor.ETHER_SUIT, ArmorType.BOOTS);

    public static final Item MANA_LANTERN = registerItem("mana_lantern",
            props -> new BlockItem(ModBlocks.MANA_LANTERN, props.useBlockDescriptionPrefix()));
    public static final Item ETHER_CRYSTAL = registerItem("ether_crystal",
            props -> new BlockItem(ModBlocks.ETHER_CRYSTAL, props.useBlockDescriptionPrefix()));
    public static final Item PENTACLE_STONE = registerItem("pentacle_stone",
            props -> new BlockItem(ModBlocks.PENTACLE_STONE, props.useBlockDescriptionPrefix()));

    public static final Item MANA_CRYSTAL = registerItem("mana_crystal",
            props -> new ManaCrystalItem(props.stacksTo(16)));
    public static final Item ETHER_SHARD = registerItem("ether_shard", props -> new Item(props.stacksTo(64)));
    public static final Item ORC_TOKEN = registerItem("orc_token", props -> new Item(props.stacksTo(64)));
    public static final Item SUMMONER_CHALK = registerItem("summoner_chalk", props -> new Item(props.stacksTo(16)));
    public static final Item HEALING_SALVE = registerItem("healing_salve",
            props -> new HealingSalveItem(props.stacksTo(16)));
    public static final Item BATTLEMAGE_STAFF = registerItem("battlemage_staff",
            props -> new BattlemageStaffItem(props.stacksTo(1).durability(250)));
    public static final Item HOMINUM_BLADE = registerItem("hominum_blade",
            props -> new Item(props.sword(net.minecraft.world.item.ToolMaterial.IRON, 4.0F, -2.3F)));
    public static final Item ETHER_GLAIVE = registerItem("ether_glaive",
            props -> new Item(props.sword(net.minecraft.world.item.ToolMaterial.DIAMOND, 3.0F, -2.6F).fireResistant()));

    private static Map<String, Item> registerScrolls() {
        Map<String, Item> scrolls = new LinkedHashMap<>();
        for (DemonSpeciesRegistry.DemonEntry entry : DemonSpeciesRegistry.getAll()) {
            String species = entry.id();
            String name = "scroll_" + species.substring(species.indexOf(':') + 1);
            scrolls.put(species, registerItem(name, props -> new SpeciesScrollItem(props.stacksTo(1), species)));
        }
        return scrolls;
    }

    public static final CreativeModeTab SUMMONER_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "main"),
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(SUMMONING_LEATHER))
                    .title(Component.translatable("itemGroup.the_summoner.main"))
                    .displayItems((context, entries) -> {
                        entries.accept(SUMMONING_LEATHER);
                        entries.accept(WORN_LEATHER);
                        entries.accept(TATTOO_INK);
                        entries.accept(BAKERS_JOURNAL);
                        entries.accept(BAKERS_PAGE_FURNACE);
                        entries.accept(BAKERS_PAGE_HASTE);
                        entries.accept(BAKERS_PAGE_MEND);
                        entries.accept(BAKERS_PAGE_LEAP);
                        entries.accept(BAKERS_PAGE_WARD);
                        entries.accept(ETHER_ANCHOR);
                        entries.accept(BATTLEMAGE_HELMET);
                        entries.accept(BATTLEMAGE_CHESTPLATE);
                        entries.accept(BATTLEMAGE_LEGGINGS);
                        entries.accept(BATTLEMAGE_BOOTS);
                        entries.accept(ETHER_HELMET);
                        entries.accept(ETHER_CHESTPLATE);
                        entries.accept(ETHER_LEGGINGS);
                        entries.accept(ETHER_BOOTS);
                        entries.accept(MANA_LANTERN);
                        entries.accept(ETHER_CRYSTAL);
                        entries.accept(PENTACLE_STONE);
                        entries.accept(MANA_CRYSTAL);
                        entries.accept(ETHER_SHARD);
                        entries.accept(ORC_TOKEN);
                        entries.accept(SUMMONER_CHALK);
                        entries.accept(HEALING_SALVE);
                        entries.accept(BATTLEMAGE_STAFF);
                        entries.accept(HOMINUM_BLADE);
                        entries.accept(ETHER_GLAIVE);
                        SPECIES_SCROLLS.values().forEach(entries::accept);
                    })
                    .build()
    );

    /** Linhas de descricao mostradas na dica do item. O Diario de Baker monta a propria. */
    private static Item.Properties described(Item.Properties props, String name) {
        java.util.List<Component> lines = new java.util.ArrayList<>();
        String key = "item.the_summoner." + name;
        lines.add(Component.translatable(key + ".desc"));
        if (name.startsWith("scroll_")) {
            lines.add(Component.translatable(key + ".trait"));
            lines.add(Component.translatable("item.the_summoner.scroll.hint"));
        } else {
            lines.add(Component.translatable(key + ".hint"));
        }
        return props.component(net.minecraft.core.component.DataComponents.LORE,
                new net.minecraft.world.item.component.ItemLore(lines));
    }

    private static Item armor(String name, net.minecraft.world.item.equipment.ArmorMaterial material, ArmorType type) {
        return registerItem(name, props -> new Item(props.humanoidArmor(material, type)));
    }

    private static Item registerItem(String name, Function<Item.Properties, Item> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        Item.Properties properties = new Item.Properties().setId(key);
        if (!name.equals("bakers_journal")) {
            properties = described(properties, name);
        }
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties));
    }

    public static boolean isSummonerItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        return item == SUMMONING_LEATHER || item == BAKERS_JOURNAL
                || item instanceof BakersPageItem
                || item == ETHER_ANCHOR || item instanceof SpeciesScrollItem;
    }

    public static void registerItems() {
        TheSummonerMod.LOGGER.info("Itens de The Summoner registrados.");
    }
}
