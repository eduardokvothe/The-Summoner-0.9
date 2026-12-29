package com.thesummoner.client.gui;

import com.thesummoner.client.ClientSummonerCache;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Desenho e formatação compartilhados pelas páginas do Grimório. */
final class GrimoireStyle {

    static final int PANEL_WIDTH = 340;
    static final int PANEL_HEIGHT = 216;

    private GrimoireStyle() {
    }

    static void drawProgressBar(Font font, GuiGraphicsExtractor g, int x, int y, int width, int height,
                                int value, int max, int fillColor, String label) {
        g.fill(x, y, x + width, y + height, 0xFFC4A46A);
        float ratio = max > 0 ? Math.max(0.0F, Math.min(1.0F, (float) value / (float) max)) : 0.0F;
        int filledW = (int) ((width - 2) * ratio);
        if (filledW > 0) {
            g.fill(x + 1, y + 1, x + 1 + filledW, y + height - 1, fillColor);
        }
        drawBoxBorder(g, x, y, width, height, 0x55FFFFFF);
        g.text(font, label, x + 4, y, 0xFF3F2A14, true);
    }

    static void drawParchment(GuiGraphicsExtractor g, int left, int top, int w, int h) {
        g.fill(left - 4, top - 4, left + w + 4, top + h + 4, 0xFF3F2A14);
        g.fill(left, top, left + w, top + h, 0xFFE6D3A3);
        g.fill(left, top, left + w, top + 3, 0xFF5C3B1E);
        g.fill(left, top + h - 3, left + w, top + h, 0xFF5C3B1E);
        g.fill(left, top, left + 3, top + h, 0xFF5C3B1E);
        g.fill(left + w - 3, top, left + w, top + h, 0xFF5C3B1E);
        g.fill(left + 2, top + 2, left + 14, top + 5, 0xFFD4A017);
        g.fill(left + 2, top + 2, left + 5, top + 14, 0xFFD4A017);
        g.fill(left + w - 14, top + 2, left + w - 2, top + 5, 0xFFD4A017);
        g.fill(left + w - 5, top + 2, left + w - 2, top + 14, 0xFFD4A017);
        g.fill(left + 2, top + h - 5, left + 14, top + h - 2, 0xFFD4A017);
        g.fill(left + 2, top + h - 14, left + 5, top + h - 2, 0xFFD4A017);
        g.fill(left + w - 14, top + h - 5, left + w - 2, top + h - 2, 0xFFD4A017);
        g.fill(left + w - 5, top + h - 14, left + w - 2, top + h - 2, 0xFFD4A017);
    }

    static void drawCircleStat(Font font, GuiGraphicsExtractor g, int cx, int cy, String label, String value) {
        g.fill(cx - 14, cy - 14, cx + 14, cy + 14, 0xFF5C3B1E);
        g.fill(cx - 12, cy - 12, cx + 12, cy + 12, 0xFFE8D7A8);
        g.centeredText(font, label, cx, cy - 8, 0xFF6B4F2A);
        g.centeredText(font, value, cx, cy + 2, 0xFF3F2A14);
    }

    static void drawBoxBorder(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    static String academyRankLabel() {
        int rank = ClientSummonerCache.getAcademyRank();
        return Component.translatable(com.thesummoner.data.AcademyCatalog.rankName(rank)).getString();
    }

    static String truncate(String text, int maxLen) {
        if (text.length() <= maxLen) return text;
        return text.substring(0, Math.max(0, maxLen - 2)) + "..";
    }

    static List<String> wrapText(String text, int maxCharsPerLine) {
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String w : text.split(" ")) {
            if (current.length() + w.length() + 1 > maxCharsPerLine) {
                lines.add(current.toString());
                current = new StringBuilder(w);
            } else {
                if (!current.isEmpty()) current.append(" ");
                current.append(w);
            }
        }
        if (!current.isEmpty()) {
            lines.add(current.toString());
        }
        return lines;
    }
}
