package com.thesummoner.client.gui;

import com.thesummoner.client.ClientSummonerCache;
import com.thesummoner.data.AcademyCatalog;
import com.thesummoner.data.AcademyCatalog.Mission;
import com.thesummoner.network.AcademyActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Livro de posto e missões aberto ao falar com um professor de Vocans. */
public class AcademyScreen extends Screen {

    private static final int PANEL_W = 320;
    private static final int PANEL_H = 210;

    private final String professor;

    public AcademyScreen(String professor) {
        super(Component.translatable("gui.the_summoner.academy"));
        this.professor = professor;
    }

    @Override
    protected void init() {
        super.init();
        int left = (this.width - PANEL_W) / 2;
        int top = (this.height - PANEL_H) / 2;

        this.addRenderableWidget(Button.builder(Component.literal("§cX"), btn -> this.onClose())
                .bounds(left + PANEL_W - 22, top + 6, 16, 14).build());

        if ("provost_scipio".equals(professor)) {
            this.addRenderableWidget(Button.builder(Component.translatable("gui.the_summoner.academy.promote"), btn ->
                    send("promote", "")).bounds(left + 16, top + PANEL_H - 28, 110, 18).build());
            this.addRenderableWidget(Button.builder(Component.translatable("gui.the_summoner.academy.tournament"), btn -> {
                send("tournament", "");
                this.onClose();
            }).bounds(left + 132, top + PANEL_H - 28, 110, 18).build());
        }
        if ("sir_caulder".equals(professor)) {
            this.addRenderableWidget(Button.builder(Component.translatable("gui.the_summoner.academy.arena"), btn -> {
                send("arena", "");
                this.onClose();
            }).bounds(left + 16, top + PANEL_H - 28, 110, 18).build());
        }
        if ("major_goodwin".equals(professor)) {
            this.addRenderableWidget(Button.builder(Component.translatable("gui.the_summoner.academy.study"), btn ->
                    send("study", "")).bounds(left + 16, top + PANEL_H - 28, 140, 18).build());
        }

        List<Mission> missions = visible();
        int y = top + 78;
        for (Mission mission : missions) {
            final String id = mission.id();
            boolean active = ClientSummonerCache.isMissionActive(id);
            boolean done = ClientSummonerCache.hasCompleted(id) && !mission.repeatable();
            Component label = Component.translatable(done ? "gui.the_summoner.academy.done"
                    : (active ? "gui.the_summoner.academy.turnin" : "gui.the_summoner.academy.accept"));
            this.addRenderableWidget(Button.builder(label, btn -> {
                if (done) {
                    return;
                }
                send(active ? "turnin" : "accept", id);
            }).bounds(left + PANEL_W - 78, y, 60, 16).build());
            y += 28;
            if (y > top + PANEL_H - 50) {
                break;
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int left = (this.width - PANEL_W) / 2;
        int top = (this.height - PANEL_H) / 2;
        graphics.fill(0, 0, this.width, this.height, 0x9908060C);
        graphics.fill(left - 4, top - 4, left + PANEL_W + 4, top + PANEL_H + 4, 0xFF3F2A14);
        graphics.fill(left, top, left + PANEL_W, top + PANEL_H, 0xFFE6D3A3);

        graphics.text(this.font, Component.translatable(AcademyCatalog.professorName(professor)), left + 12, top + 8, 0xFF5C3B1E, true);
        graphics.text(this.font, Component.translatable(AcademyCatalog.professorRole(professor)), left + 12, top + 20, 0xFF6B4F2A, true);
        graphics.text(this.font, Component.translatable("gui.the_summoner.academy.rank_line",
                        Component.translatable(AcademyCatalog.rankName(ClientSummonerCache.getAcademyRank())),
                        ClientSummonerCache.getAcademyArenaWins()),
                left + 12, top + 34, 0xFF3F2A14, true);

        if ("provost_scipio".equals(professor)) {
            Component next = Component.translatable(AcademyCatalog.rankName(Math.min(AcademyCatalog.RANK_MASTER, ClientSummonerCache.getAcademyRank() + 1)));
            graphics.text(this.font, Component.translatable("gui.the_summoner.academy.next_rank", next), left + 12, top + 48, 0xFF7C4A12, true);
            graphics.text(this.font, Component.translatable("gui.the_summoner.academy.scipio_path"), left + 12, top + 60, 0xFF6B4F2A, true);
        } else {
            graphics.text(this.font, Component.translatable("gui.the_summoner.academy.mission_help"), left + 12, top + 50, 0xFF6B4F2A, true);
        }

        List<Mission> missions = visible();
        int y = top + 76;
        if (missions.isEmpty()) {
            graphics.text(this.font, Component.translatable("gui.the_summoner.academy.no_missions"), left + 16, y + 8, 0xFF6B4F2A, true);
        }
        for (Mission mission : missions) {
            int progress = ClientSummonerCache.progressOf(mission.id());
            boolean active = ClientSummonerCache.isMissionActive(mission.id());
            boolean done = ClientSummonerCache.hasCompleted(mission.id()) && !mission.repeatable();
            graphics.fill(left + 12, y - 2, left + PANEL_W - 84, y + 22, active ? 0x66C4A46A : 0x33C4A46A);
            graphics.text(this.font, Component.translatable(mission.title()), left + 16, y, done ? 0xFF166534 : (active ? 0xFF7C4A12 : 0xFF3F2A14), true);
            graphics.text(this.font, progress + "/" + mission.goal() + "  " + Component.translatable(mission.brief()).getString(), left + 16, y + 11, 0xFF5C4030, true);
            y += 28;
            if (y > top + PANEL_H - 50) {
                break;
            }
        }

        super.extractRenderState(graphics);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private List<Mission> visible() {
        List<Mission> visible = new ArrayList<>();
        for (Mission mission : AcademyCatalog.forProfessor(professor)) {
            if (mission.repeatable()) {
                if (ClientSummonerCache.getAcademyRank() >= AcademyCatalog.RANK_APPRENTICE) {
                    visible.add(mission);
                }
                continue;
            }
            if (!ClientSummonerCache.hasCompleted(mission.id()) || ClientSummonerCache.isMissionActive(mission.id())) {
                visible.add(mission);
            }
        }
        return visible;
    }

    private void send(String action, String missionId) {
        ClientPlayNetworking.send(new AcademyActionPayload(professor, action, missionId));
    }
}
