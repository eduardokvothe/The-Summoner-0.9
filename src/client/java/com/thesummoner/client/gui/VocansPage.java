package com.thesummoner.client.gui;

import com.thesummoner.client.ClientSummonerCache;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import static com.thesummoner.client.gui.GrimoireStyle.*;

/** Aba da Academia Vocans no Grimório. */
final class VocansPage {

    private VocansPage() {
    }

    static void render(Font font, GuiGraphicsExtractor guiGraphics, int left, int contentTop) {
        int x = left + 16;
        int y = contentTop + 10;
        guiGraphics.text(font, Component.translatable("gui.the_summoner.academy"), x, y, 0xFF5C3B1E, true);
        y += 14;
        guiGraphics.text(font, Component.translatable("gui.the_summoner.academy.rank_line",
                academyRankLabel(), ClientSummonerCache.getAcademyArenaWins()), x, y, 0xFF3F2A14, true);
        y += 12;
        guiGraphics.text(font, Component.translatable("gui.the_summoner.grimoire.missions_done",
                ClientSummonerCache.getCompletedMissionCount(), ClientSummonerCache.getAcademyArenaWins()), x, y, 0xFF5C3B1E, true);
        y += 12;
        guiGraphics.text(font, Component.translatable(ClientSummonerCache.isTournamentChampion()
                ? "gui.the_summoner.tournament.champion"
                : "gui.the_summoner.tournament.progress", ClientSummonerCache.getTournamentWins()), x, y, 0xFF5C3B1E, true);
        y += 14;
        guiGraphics.text(font, Component.translatable("gui.the_summoner.grimoire.vocans_help"), x, y, 0xFF6B4F2A, true);
        y += 16;
        if (ClientSummonerCache.getActiveMissions().isEmpty()) {
            guiGraphics.text(font, Component.translatable("gui.the_summoner.grimoire.no_active"), x, y, 0xFF6B4F2A, true);
            return;
        }
        guiGraphics.text(font, Component.translatable("gui.the_summoner.grimoire.active_missions"), x, y, 0xFF7C4A12, true);
        y += 12;
        for (String id : ClientSummonerCache.getActiveMissions()) {
            var mission = com.thesummoner.data.AcademyCatalog.get(id);
            if (mission == null) {
                continue;
            }
            guiGraphics.text(font, "• " + Component.translatable(mission.title()).getString() + " ("
                    + ClientSummonerCache.progressOf(id) + "/" + mission.goal() + ")", x, y, 0xFF3F2A14, true);
            y += 11;
            guiGraphics.text(font, "  " + Component.translatable(mission.brief()).getString(), x, y, 0xFF6B4F2A, true);
            y += 12;
        }
    }
}
