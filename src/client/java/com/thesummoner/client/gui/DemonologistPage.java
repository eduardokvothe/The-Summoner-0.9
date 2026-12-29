package com.thesummoner.client.gui;

import com.thesummoner.client.ClientSummonerCache;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.data.DemonSpeciesRegistry.DemonEntry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.List;

import static com.thesummoner.client.gui.GrimoireStyle.*;

/** Aba do Demonólogo no Grimório. */
final class DemonologistPage {

    private DemonologistPage() {
    }

    static void render(Font font, DemonPortraits portraits, GuiGraphicsExtractor guiGraphics, int left, int contentTop, int mouseX, int mouseY, int selectedDexIndex) {
        List<DemonEntry> entries = DemonSpeciesRegistry.getAll();
        int discoveredCount = 0;
        for (DemonEntry e : entries) {
            if (ClientSummonerCache.isDiscovered(e.id())) {
                discoveredCount++;
            }
        }

        guiGraphics.text(
                font,
                Component.translatable("gui.the_summoner.grimoire.dex_count", discoveredCount, entries.size()),
                left + 14,
                contentTop + 3,
                0xFFE9D5FF,
                false
        );

        int gridX = left + 12;
        int gridY = contentTop + 12;
        int cardW = 22;
        int cardH = 26;
        int gap = 2;

        for (int i = 0; i < entries.size(); i++) {
            DemonEntry entry = entries.get(i);
            boolean discovered = ClientSummonerCache.isDiscovered(entry.id());
            boolean selected = (i == selectedDexIndex);

            int col = i % 8;
            int row = i / 8;
            int cx = gridX + col * (cardW + gap);
            int cy = gridY + row * (cardH + gap);
            boolean hovered = mouseX >= cx && mouseX < cx + cardW && mouseY >= cy && mouseY < cy + cardH;

            guiGraphics.fill(cx + 1, cy + 1, cx + cardW - 1, cy + cardH - 1,
                    selected ? 0xFF281D3D : (hovered ? 0xFF1F1730 : 0xFF14101C));
            drawBoxBorder(guiGraphics, cx, cy, cardW, cardH,
                    selected ? 0xFFFBBF24 : (hovered ? 0xFFA855F7 : (discovered ? 0xFF7C3AED : 0xFF374151)));

            if (discovered) {
                portraits.render(guiGraphics, entry.id(), cx + 1, cy + 1, cx + cardW - 1, cy + 17);
            } else {
                guiGraphics.centeredText(font, Component.literal("§8?"), cx + cardW / 2, cy + 6, 0xFF4B5563);
            }

            String label = discovered ? ("#" + String.format("%02d", entry.number())) : "???";
            guiGraphics.centeredText(
                    font,
                    Component.literal(discovered ? "§f" + label : "§8" + label),
                    cx + cardW / 2,
                    cy + 17,
                    discovered ? 0xFFFFFFFF : 0xFF4B5563
            );
        }


        int detailX = left + 206;
        int detailY = contentTop + 12;
        int detailW = 120;
        int detailH = 142;

        guiGraphics.fill(detailX, detailY, detailX + detailW, detailY + detailH, 0xFF161122);
        drawBoxBorder(guiGraphics, detailX, detailY, detailW, detailH, 0x88D97706);

        DemonEntry selected = entries.get(Math.max(0, Math.min(entries.size() - 1, selectedDexIndex)));
        boolean isUnlocked = ClientSummonerCache.isDiscovered(selected.id());

        int portraitX = detailX + 8;
        int portraitY = detailY + 8;
        guiGraphics.fill(portraitX, portraitY, portraitX + 44, portraitY + 44, 0xFF0C0912);
        drawBoxBorder(guiGraphics, portraitX, portraitY, 44, 44, isUnlocked ? 0xFFF59E0B : 0xFF1F2937);

        if (isUnlocked) {
            portraits.render(guiGraphics, selected.id(), portraitX + 1, portraitY + 1, portraitX + 43, portraitY + 43);
        } else {
            guiGraphics.centeredText(font, Component.literal("§8?"), portraitX + 22, portraitY + 18, 0xFF4B5563);
        }

        if (isUnlocked) {
            guiGraphics.text(font, "§6#" + String.format("%02d", selected.number()), portraitX + 48, portraitY + 4, 0xFFFBBF24, false);
            guiGraphics.text(font, truncate(Component.translatable(DemonSpeciesRegistry.translationKey(selected.id())).getString(), 11),
                    portraitX + 48, portraitY + 15, 0xFFFDE68A, false);
            guiGraphics.text(font, Component.translatable("gui.the_summoner.grimoire.class", selected.demonClass()),
                    portraitX + 48, portraitY + 27, 0xFFD6C08A, false);

            int textY = portraitY + 49;
            guiGraphics.text(font, "§bElem.: §f" + truncate(selected.element(), 12), detailX + 6, textY, 0xFFBAE6FD, false);
            textY += 11;

            List<String> lines = wrapText(selected.description(), 20);
            for (int l = 0; l < Math.min(3, lines.size()); l++) {
                guiGraphics.text(font, "§7" + lines.get(l), detailX + 6, textY, 0xFFD1D5DB, false);
                textY += 9;
            }

            textY += 2;
            if (!selected.attacks().isEmpty()) {
                guiGraphics.text(font, "§e✦ " + truncate(selected.attacks().get(0).name(), 18), detailX + 6, textY, 0xFFFEF08A, false);
                textY += 10;
            }
            var roles = com.thesummoner.demon.DemonExploration.rolesOf(selected.id());
            StringBuilder roleNames = new StringBuilder();
            for (var role : roles) {
                if (!roleNames.isEmpty()) roleNames.append(", ");
                roleNames.append(Component.translatable(com.thesummoner.demon.DemonExploration.roleKey(role)).getString());
            }
            if (roles.isEmpty()) {
                roleNames.append(Component.translatable("role.the_summoner.combat").getString());
            }
            List<String> roleLines = wrapText(roleNames.toString(), 20);
            for (int l = 0; l < Math.min(2, roleLines.size()) && textY < detailY + detailH - 8; l++) {
                guiGraphics.text(font, "§a" + roleLines.get(l), detailX + 6, textY, 0xFF6EE7B7, false);
                textY += 9;
            }
        } else {
            guiGraphics.text(font, "§8#" + String.format("%02d", selected.number()), portraitX + 48, portraitY + 4, 0xFF6B7280, false);
            guiGraphics.text(font, "§8???", portraitX + 48, portraitY + 16, 0xFF4B5563, true);
            guiGraphics.text(font, Component.translatable("gui.the_summoner.grimoire.class_unknown"), portraitX + 48, portraitY + 28, 0xFF4B5563, false);

            int textY = portraitY + 52;
            guiGraphics.text(font, Component.translatable("gui.the_summoner.grimoire.hidden"), detailX + 8, textY, 0xFF6B7280, false);
            textY += 14;
            guiGraphics.text(font, Component.translatable("gui.the_summoner.grimoire.hidden_hint"), detailX + 8, textY, 0xFF6B4F2A, false);
        }
    }
}
