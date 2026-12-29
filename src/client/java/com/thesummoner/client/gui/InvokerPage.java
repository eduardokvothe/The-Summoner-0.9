package com.thesummoner.client.gui;

import com.thesummoner.client.ClientSummonerCache;
import com.thesummoner.data.BoundDemon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

import static com.thesummoner.client.gui.GrimoireStyle.*;

/** Aba do invocador no Grimório. */
final class InvokerPage {

    private InvokerPage() {
    }

    static void render(Minecraft mc, Font font, GuiGraphicsExtractor guiGraphics, int left, int contentTop) {
        int boxX1 = left + 14;
        int boxY1 = contentTop + 8;
        int boxX2 = left + 106;
        int boxY2 = contentTop + 126;

        guiGraphics.fill(boxX1, boxY1, boxX2, boxY2, 0xFFD6C08A);
        drawBoxBorder(guiGraphics, boxX1, boxY1, boxX2 - boxX1, boxY2 - boxY1, 0xFF5C3B1E);

        Player player = mc != null ? mc.player : null;
        if (player != null) {
            EntityPortraitWidget.extractEntityInInventoryFollowsMouse(
                    guiGraphics, boxX1, boxY1, boxX2, boxY2, 45.0F, 0.0625F, mc.player);
            int armorValue = player.getArmorValue();
            int hp = (int) Math.ceil(player.getHealth());
            int maxHp = (int) Math.ceil(player.getMaxHealth());
            guiGraphics.text(font, "§c❤ " + hp + "/" + maxHp + "  §9🛡 " + armorValue, boxX1 + 2, boxY2 + 6, 0xFFFFFFFF, false);

            EquipmentSlot[] armorSlots = {
                    EquipmentSlot.HEAD,
                    EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS,
                    EquipmentSlot.FEET
            };
            for (int i = 0; i < armorSlots.length; i++) {
                ItemStack stack = player.getItemBySlot(armorSlots[i]);
                int sx = boxX1 + 2 + (i * 22);
                int sy = boxY2 + 18;
                guiGraphics.fill(sx, sy, sx + 18, sy + 18, 0xFFE8D7A8);
                drawBoxBorder(guiGraphics, sx, sy, 18, 18, 0xFF8B6914);
                if (!stack.isEmpty()) {
                    guiGraphics.item(stack, sx + 1, sy + 1);
                }
            }
        }

        int infoX = left + 116;
        int y = contentTop + 10;

        String playerName = player != null ? player.getName().getString() : "Invocador";
        int fulfilment = ClientSummonerCache.getFulfilmentLevel();
        String rank = academyRankLabel();

        guiGraphics.text(font, playerName + " — " + rank, infoX, y, 0xFF3F2A14, true);
        y += 15;

        int usedCap = ClientSummonerCache.getUsedFulfilment();
        int freeCap = ClientSummonerCache.getRemainingFulfilment();
        guiGraphics.text(
                font,
                "Plenitude: " + fulfilment + "  (" + usedCap + "/" + fulfilment + "  livre " + freeCap + ")",
                infoX,
                y,
                0xFF5C3B1E,
                false
        );
        y += 11;
        drawProgressBar(font, guiGraphics, infoX, y, 160, 8, ClientSummonerCache.getXpPoints(), 100, 0xFF9333EA, "XP Arcano: " + ClientSummonerCache.getXpPoints() + "/100");
        y += 15;

        int mana = ClientSummonerCache.getMana();
        int maxMana = ClientSummonerCache.getMaxMana();
        int siphonBonus = ClientSummonerCache.getInfusedLesserMiteCount();
        String siphonLabel = siphonBonus > 0 ? (" §3(+" + siphonBonus + " Mana/s Sifão)") : "";
        guiGraphics.text(
                font,
                "Mana: " + mana + " / " + maxMana + siphonLabel,
                infoX,
                y,
                0xFF1E3A5F,
                false
        );
        y += 11;
        drawProgressBar(font, guiGraphics, infoX, y, 160, 8, mana, Math.max(1, maxMana), 0xFF0284C7, maxMana > 0 ? (mana * 100 / maxMana) + "%" : "Sem vínculo");
        y += 16;

        guiGraphics.fill(infoX, y, left + PANEL_WIDTH - 16, y + 1, 0x885C3B1E);
        y += 5;

        List<BoundDemon> demons = ClientSummonerCache.getBoundDemons();
        if (!demons.isEmpty()) {
            guiGraphics.text(
                    font,
                    "Conjurações: " + demons.size() + "/6",
                    infoX,
                    y,
                    0xFF5C3B1E,
                    false
            );
            y += 11;
            int shown = Math.min(2, demons.size());
            for (int i = 0; i < shown; i++) {
                BoundDemon d = demons.get(i);
                String st = d.isInfused() ? "§bInfuso" : "§aAtivo";
                guiGraphics.text(
                        font,
                        "• " + d.getName() + " (C" + d.getDemonClass() + " Nv." + d.getLevel() + ") " + st,
                        infoX,
                        y,
                        0xFF3F2A14,
                        false
                );
                y += 10;
            }
            if (demons.size() > 2) {
                guiGraphics.text(
                        font,
                        "§7  ... e mais " + (demons.size() - 2) + " na aba Conjurações.",
                        infoX,
                        y,
                        0xFF9CA3AF,
                        false
                );
                y += 10;
            }
        } else {
            guiGraphics.text(font, "Demônios vinculados: nenhum (0/6)", infoX, y, 0xFF7F1D1D, false);
            y += 11;
            guiGraphics.text(font, Component.translatable("gui.the_summoner.grimoire.use_scroll"), infoX, y, 0xFF6B4F2A, false);
            y += 12;
        }

        y += 4;
        guiGraphics.text(font, "Diário de Baker: Wyrdlight (5)  Escudo (15)", infoX, y, 0xFF7C4A12, false);
        drawCircleStat(font, guiGraphics, left + PANEL_WIDTH - 52, contentTop + 18, "PL", String.valueOf(fulfilment));
        drawCircleStat(font, guiGraphics, left + PANEL_WIDTH - 52, contentTop + 52, "MN", mana + "/" + maxMana);
        drawCircleStat(font, guiGraphics, left + PANEL_WIDTH - 52, contentTop + 86, "PV", player != null ? String.valueOf((int) Math.ceil(player.getHealth())) : "-");
    }
}
