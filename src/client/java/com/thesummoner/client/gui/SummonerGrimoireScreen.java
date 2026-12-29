package com.thesummoner.client.gui;

import com.thesummoner.client.ClientSummonerCache;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.data.DemonSpeciesRegistry.DemonEntry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import com.thesummoner.TheSummonerClient;
import net.minecraft.network.chat.Component;

import java.util.List;

import static com.thesummoner.client.gui.GrimoireStyle.*;

public class SummonerGrimoireScreen extends Screen {

    private int activeTab = 0;
    private int selectedSummonIndex = 0;
    private int selectedDexIndex = 0;
    private final DemonPortraits portraits = new DemonPortraits();

    public SummonerGrimoireScreen() {
        super(Component.translatable("gui.the_summoner.grimoire"));
    }

    @Override
    protected void init() {
        super.init();
        buildCustomWidgets();
    }

    private void switchTab(int tab) {
        this.activeTab = tab;
        this.clearWidgets();
        this.buildCustomWidgets();
    }

    private void buildCustomWidgets() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        this.addRenderableWidget(
                Button.builder(
                        Component.translatable("gui.the_summoner.grimoire.tab.invoker"),
                        btn -> switchTab(0)
                ).bounds(left + 8, top + 24, 78, 18).build()
        );

        this.addRenderableWidget(
                Button.builder(
                        Component.translatable("gui.the_summoner.grimoire.tab.summons"),
                        btn -> switchTab(1)
                ).bounds(left + 88, top + 24, 84, 18).build()
        );

        this.addRenderableWidget(
                Button.builder(
                        Component.translatable("gui.the_summoner.grimoire.tab.dex"),
                        btn -> switchTab(2)
                ).bounds(left + 174, top + 24, 80, 18).build()
        );

        this.addRenderableWidget(
                Button.builder(
                        Component.translatable("gui.the_summoner.grimoire.tab.vocans"),
                        btn -> switchTab(3)
                ).bounds(left + 256, top + 24, 60, 18).build()
        );

        this.addRenderableWidget(
                Button.builder(Component.literal("§cX"), btn -> this.onClose())
                        .bounds(left + PANEL_WIDTH - 24, top + 5, 18, 16)
                        .build()
        );

        if (activeTab == 1) {
            int contentTop = top + 46;
            this.addRenderableWidget(
                    Button.builder(Component.literal("<"), btn -> {
                        int count = ClientSummonerCache.getDemonCount();
                        if (count > 0) {
                            this.selectedSummonIndex = (this.selectedSummonIndex - 1 + count) % count;
                        }
                    }).bounds(left + PANEL_WIDTH - 56, contentTop + 6, 18, 14).build()
            );

            this.addRenderableWidget(
                    Button.builder(Component.literal(">"), btn -> {
                        int count = ClientSummonerCache.getDemonCount();
                        if (count > 0) {
                            this.selectedSummonIndex = (this.selectedSummonIndex + 1) % count;
                        }
                    }).bounds(left + PANEL_WIDTH - 34, contentTop + 6, 18, 14).build()
            );
        }

        if (activeTab == 2) {
            List<DemonEntry> entries = DemonSpeciesRegistry.getAll();
            int gridX = left + 12;
            int gridY = top + 58;
            int cardW = 22;
            int cardH = 26;
            int gap = 2;

            for (int i = 0; i < entries.size(); i++) {
                final int idx = i;
                int col = i % 8;
                int row = i / 8;
                int bx = gridX + col * (cardW + gap);
                int by = gridY + row * (cardH + gap);

                this.addRenderableWidget(
                        Button.builder(Component.literal(""), btn -> {
                            this.selectedDexIndex = idx;
                        }).bounds(bx, by, cardW, cardH).build()
                );
            }
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (TheSummonerClient.OPEN_GRIMOIRE_KEY.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        int mouseX = guiGraphics.mouseX();
        int mouseY = guiGraphics.mouseY();
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        guiGraphics.fill(0, 0, this.width, this.height, 0x9908060C);
        drawParchment(guiGraphics, left, top, PANEL_WIDTH, PANEL_HEIGHT);

        guiGraphics.text(this.font, Component.translatable("gui.the_summoner.grimoire"), left + 12, top + 8, 0xFF5C3B1E, true);
        guiGraphics.text(this.font, "[F]", left + PANEL_WIDTH - 36, top + 9, 0xFF6B4F2A, false);

        int contentTop = top + 46;
        guiGraphics.fill(left + 8, contentTop, left + PANEL_WIDTH - 8, top + PANEL_HEIGHT - 8, 0x66D6C08A);
        drawBoxBorder(guiGraphics, left + 8, contentTop, PANEL_WIDTH - 16, PANEL_HEIGHT - 54, 0x885C3B1E);

        super.extractRenderState(guiGraphics);

        if (activeTab == 0) {
            InvokerPage.render(this.minecraft, this.font, guiGraphics, left, contentTop);
        } else if (activeTab == 1) {
            this.selectedSummonIndex = SummonsPage.render(this.font, portraits, guiGraphics, left, contentTop, this.selectedSummonIndex);
        } else if (activeTab == 2) {
            DemonologistPage.render(this.font, portraits, guiGraphics, left, contentTop, mouseX, mouseY, this.selectedDexIndex);
        } else {
            VocansPage.render(this.font, guiGraphics, left, contentTop);
        }
    }

}
