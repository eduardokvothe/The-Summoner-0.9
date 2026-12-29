package com.thesummoner.world;

import com.thesummoner.entity.HominumGuardEntity;
import com.thesummoner.loot.ScrollRarity;
import com.thesummoner.loot.VocansMap;
import com.thesummoner.registry.ModEntities;
import com.thesummoner.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

import static com.thesummoner.world.VillageAnnexPlacer.ELDER_TAG;

/** Moradores e baus dos anexos da vila. */
final class AnnexResidents {
    private AnnexResidents() {
    }

    static boolean chestHasMap(ServerLevel level, BlockPos chestPos) {
        if (!(level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest)) {
            return false;
        }
        for (int i = 0; i < chest.getContainerSize(); i++) {
            if (chest.getItem(i).is(Items.FILLED_MAP)) {
                return true;
            }
        }
        return false;
    }

    static void fillElderChest(ServerLevel level, BlockPos pos, boolean wantMap) {
        if (!(level.getBlockEntity(pos) instanceof ChestBlockEntity chest)) {
            return;
        }
        chest.setItem(0, new ItemStack(Items.BOOK, 3));
        chest.setItem(1, new ItemStack(Items.PAPER, 6));
        chest.setItem(2, new ItemStack(Items.INK_SAC, 2));
        chest.setItem(3, new ItemStack(Items.FEATHER, 2));
        if (level.getRandom().nextFloat() < 0.35F) {
            chest.setItem(4, new ItemStack(ModItems.SUMMONING_LEATHER));
        }
        if (level.getRandom().nextFloat() < 0.20F) {
            chest.setItem(5, new ItemStack(ModItems.BAKERS_JOURNAL));
        } else if (level.getRandom().nextFloat() < 0.25F) {
            chest.setItem(5, new ItemStack(ScrollRarity.randomVillageScroll(level.getRandom())));
        }
        if (level.getRandom().nextFloat() < 0.30F) {
            Item[] pages = {
                    ModItems.BAKERS_PAGE_FURNACE, ModItems.BAKERS_PAGE_HASTE, ModItems.BAKERS_PAGE_MEND,
                    ModItems.BAKERS_PAGE_LEAP, ModItems.BAKERS_PAGE_WARD
            };
            chest.setItem(6, new ItemStack(pages[level.getRandom().nextInt(pages.length)]));
        }
        if (level.getRandom().nextFloat() < 0.12F) {
            chest.setItem(7, new ItemStack(ModItems.TATTOO_INK));
        }
        if (wantMap) {
            ItemStack map = VocansMap.create(level, pos);
            if (!map.isEmpty()) {
                chest.setItem(8, map);
            }
        }
        chest.setChanged();
    }

    static void fillGarrisonChest(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof ChestBlockEntity chest)) {
            return;
        }
        chest.setItem(0, new ItemStack(Items.IRON_SWORD));
        chest.setItem(1, new ItemStack(Items.SHIELD));
        chest.setItem(2, new ItemStack(Items.BREAD, 4));
        chest.setItem(3, new ItemStack(Items.ARROW, 12));
        chest.setItem(4, new ItemStack(Items.LEATHER_CHESTPLATE));
        chest.setChanged();
    }

    static void spawnElder(ServerLevel level, BlockPos pos) {
        spawnElder(level, pos, pos);
    }

    static void spawnElder(ServerLevel level, BlockPos pos, BlockPos biomePos) {
        Villager elder = net.minecraft.world.entity.EntityTypes.VILLAGER.create(level, net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
        if (elder == null) {
            return;
        }
        var professions = level.registryAccess().lookupOrThrow(Registries.VILLAGER_PROFESSION);
        var types = level.registryAccess().lookupOrThrow(Registries.VILLAGER_TYPE);
        elder.setVillagerData(new VillagerData(
                types.getOrThrow(VillagerType.byBiome(level.getBiome(biomePos))),
                professions.getOrThrow(VillagerProfession.LIBRARIAN),
                5
        ));
        elder.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        elder.setCustomName(Component.translatable("entity.the_summoner.village_elder"));
        elder.setCustomNameVisible(true);
        elder.setPersistenceRequired();
        elder.addTag(ELDER_TAG);
        elder.setPermanentlyInvulnerable(true);
        level.addFreshEntity(elder);
    }

    static void spawnGuard(ServerLevel level, BlockPos pos) {
        HominumGuardEntity guard = ModEntities.HOMINUM_GUARD.create(level, net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
        if (guard == null) {
            return;
        }
        guard.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        guard.setCustomName(Component.translatable("entity.the_summoner.hominum_guard"));
        guard.setCustomNameVisible(true);
        guard.setPersistenceRequired();
        level.addFreshEntity(guard);
    }
}
