package com.thesummoner.registry;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.block.EtherAnchorBlock;
import com.thesummoner.block.EtherPortalBlock;
import com.thesummoner.block.ManaLanternBlock;
import com.thesummoner.block.PentacleStoneBlock;
import com.thesummoner.block.SummoningLeatherBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class ModBlocks {

    public static final Identifier SUMMONING_LEATHER_ID =
            Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "summoning_leather");

    public static final ResourceKey<Block> SUMMONING_LEATHER_KEY =
            ResourceKey.create(Registries.BLOCK, SUMMONING_LEATHER_ID);

    public static final Block SUMMONING_LEATHER = Registry.register(
            BuiltInRegistries.BLOCK,
            SUMMONING_LEATHER_ID,
            new SummoningLeatherBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_BROWN)
                            .strength(0.35F)
                            .noOcclusion()
                            .setId(SUMMONING_LEATHER_KEY)
            )
    );

    public static final Block ETHER_ANCHOR = register("ether_anchor",
            new EtherAnchorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.5F)
                    .lightLevel(state -> 7)
                    .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "ether_anchor")))));

    public static final Block ETHER_PORTAL = register("ether_portal",
            new EtherPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .noCollision()
                    .noOcclusion()
                    .strength(-1.0F)
                    .lightLevel(state -> 11)
                    .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "ether_portal")))));

    public static final Block MANA_LANTERN = register("mana_lantern",
            new ManaLanternBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(1.2F)
                    .lightLevel(state -> 14)
                    .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "mana_lantern")))));

    public static final Block ETHER_CRYSTAL = register("ether_crystal",
            new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(2.4F)
                    .lightLevel(state -> 9)
                    .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "ether_crystal")))));

    public static final Block PENTACLE_STONE = register("pentacle_stone",
            new PentacleStoneBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(2.0F)
                    .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "pentacle_stone")))));

    private static Block register(String name, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, name), block);
    }

    public static void registerBlocks() {
        TheSummonerMod.LOGGER.info("Blocos de The Summoner registrados.");
    }
}
