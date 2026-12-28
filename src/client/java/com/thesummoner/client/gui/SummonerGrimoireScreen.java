package com.thesummoner.client.gui;

import com.thesummoner.client.ClientSummonerCache;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.data.DemonSpeciesRegistry.DemonAttack;
import com.thesummoner.data.DemonSpeciesRegistry.DemonEntry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.input.KeyEvent;
import com.thesummoner.TheSummonerClient;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SummonerGrimoireScreen extends Screen {

    private static final int PANEL_WIDTH = 340;
    private static final int PANEL_HEIGHT = 216;

    private int activeTab = 0;
    private int selectedSummonIndex = 0;
    private int selectedDexIndex = 0;
    private final Map<String, Entity> portraits = new HashMap<>();
    private int nextPortraitId = -2;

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
            renderCharacterTab(guiGraphics, left, contentTop);
        } else if (activeTab == 1) {
            renderSummonsTab(guiGraphics, left, contentTop);
        } else if (activeTab == 2) {
            renderDemonologistTab(guiGraphics, left, contentTop, mouseX, mouseY);
        } else {
            renderVocansTab(guiGraphics, left, contentTop);
        }
    }

    private void renderCharacterTab(GuiGraphicsExtractor guiGraphics, int left, int contentTop) {
        int boxX1 = left + 14;
        int boxY1 = contentTop + 8;
        int boxX2 = left + 106;
        int boxY2 = contentTop + 126;

        guiGraphics.fill(boxX1, boxY1, boxX2, boxY2, 0xFFD6C08A);
        drawBoxBorder(guiGraphics, boxX1, boxY1, boxX2 - boxX1, boxY2 - boxY1, 0xFF5C3B1E);

        Player player = this.minecraft != null ? this.minecraft.player : null;
        if (player != null) {
            EntityPortraitWidget.extractEntityInInventoryFollowsMouse(
                    guiGraphics, boxX1, boxY1, boxX2, boxY2, 45.0F, 0.0625F, this.minecraft.player);
            int armorValue = player.getArmorValue();
            int hp = (int) Math.ceil(player.getHealth());
            int maxHp = (int) Math.ceil(player.getMaxHealth());
            guiGraphics.text(this.font, "§c❤ " + hp + "/" + maxHp + "  §9🛡 " + armorValue, boxX1 + 2, boxY2 + 6, 0xFFFFFFFF, false);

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

        guiGraphics.text(this.font, playerName + " — " + rank, infoX, y, 0xFF3F2A14, true);
        y += 15;

        int usedCap = ClientSummonerCache.getUsedFulfilment();
        int freeCap = ClientSummonerCache.getRemainingFulfilment();
        guiGraphics.text(
                this.font,
                "Plenitude: " + fulfilment + "  (" + usedCap + "/" + fulfilment + "  livre " + freeCap + ")",
                infoX,
                y,
                0xFF5C3B1E,
                false
        );
        y += 11;
        drawProgressBar(guiGraphics, infoX, y, 160, 8, ClientSummonerCache.getXpPoints(), 100, 0xFF9333EA, "XP Arcano: " + ClientSummonerCache.getXpPoints() + "/100");
        y += 15;

        int mana = ClientSummonerCache.getMana();
        int maxMana = ClientSummonerCache.getMaxMana();
        int siphonBonus = ClientSummonerCache.getInfusedLesserMiteCount();
        String siphonLabel = siphonBonus > 0 ? (" §3(+" + siphonBonus + " Mana/s Sifão)") : "";
        guiGraphics.text(
                this.font,
                "Mana: " + mana + " / " + maxMana + siphonLabel,
                infoX,
                y,
                0xFF1E3A5F,
                false
        );
        y += 11;
        drawProgressBar(guiGraphics, infoX, y, 160, 8, mana, Math.max(1, maxMana), 0xFF0284C7, maxMana > 0 ? (mana * 100 / maxMana) + "%" : "Sem vínculo");
        y += 16;

        guiGraphics.fill(infoX, y, left + PANEL_WIDTH - 16, y + 1, 0x885C3B1E);
        y += 5;

        List<BoundDemon> demons = ClientSummonerCache.getBoundDemons();
        if (!demons.isEmpty()) {
            guiGraphics.text(
                    this.font,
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
                        this.font,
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
                        this.font,
                        "§7  ... e mais " + (demons.size() - 2) + " na aba Conjurações.",
                        infoX,
                        y,
                        0xFF9CA3AF,
                        false
                );
                y += 10;
            }
        } else {
            guiGraphics.text(this.font, "Demônios vinculados: nenhum (0/6)", infoX, y, 0xFF7F1D1D, false);
            y += 11;
            guiGraphics.text(this.font, Component.translatable("gui.the_summoner.grimoire.use_scroll"), infoX, y, 0xFF6B4F2A, false);
            y += 12;
        }

        y += 4;
        guiGraphics.text(this.font, "Diário de Baker: Wyrdlight (5)  Escudo (15)", infoX, y, 0xFF7C4A12, false);
        drawCircleStat(guiGraphics, left + PANEL_WIDTH - 52, contentTop + 18, "PL", String.valueOf(fulfilment));
        drawCircleStat(guiGraphics, left + PANEL_WIDTH - 52, contentTop + 52, "MN", mana + "/" + maxMana);
        drawCircleStat(guiGraphics, left + PANEL_WIDTH - 52, contentTop + 86, "PV", player != null ? String.valueOf((int) Math.ceil(player.getHealth())) : "-");
    }

    private void renderSummonsTab(GuiGraphicsExtractor guiGraphics, int left, int contentTop) {
        List<BoundDemon> demons = ClientSummonerCache.getBoundDemons();
        if (demons.isEmpty()) {
            guiGraphics.centeredText(
                    this.font,
                    Component.translatable("gui.the_summoner.grimoire.no_summons"),
                    left + PANEL_WIDTH / 2,
                    contentTop + 56,
                    0xFFFDE047
            );
            guiGraphics.centeredText(
                    this.font,
                    Component.translatable("gui.the_summoner.grimoire.use_scroll"),
                    left + PANEL_WIDTH / 2,
                    contentTop + 72,
                    0xFF9CA3AF
            );
            return;
        }

        int count = demons.size();
        if (this.selectedSummonIndex < 0 || this.selectedSummonIndex >= count) {
            this.selectedSummonIndex = 0;
        }
        BoundDemon demon = demons.get(this.selectedSummonIndex);

        int boxX1 = left + 14;
        int boxY1 = contentTop + 8;
        int boxX2 = left + 106;
        int boxY2 = contentTop + 126;

        boolean isMite = "the_summoner:lesser_mite".equals(demon.getSpecies());
        guiGraphics.fill(boxX1, boxY1, boxX2, boxY2, isMite ? 0xFF101D29 : 0xFF1F131B);
        drawBoxBorder(guiGraphics, boxX1, boxY1, boxX2 - boxX1, boxY2 - boxY1, isMite ? 0xAA38BDF8 : 0xAAF97316);

        DemonEntry entry = DemonSpeciesRegistry.getById(demon.getSpecies());
        if (entry != null) {
            renderDemonPortrait(guiGraphics, entry.id(), boxX1 + 4, boxY1 + 4, boxX2 - 4, boxY2 - 4, 0, 0);
        }

        int dLevel = demon.getLevel();
        int dClass = demon.getDemonClass();
        guiGraphics.text(this.font, (isMite ? "§b" : "§6") + demon.getName(), boxX1 + 2, boxY2 + 6, 0xFFFBBF24, true);
        guiGraphics.text(this.font, Component.translatable("gui.the_summoner.grimoire.level_class", dLevel, dClass), boxX1 + 2, boxY2 + 18, 0xFF3F2A14, false);

        int infoX = left + 116;
        int y = contentTop + 9;

        String speciesTitle = entry != null
                ? Component.translatable(DemonSpeciesRegistry.translationKey(entry.id())).getString()
                : demon.getSpecies();
        guiGraphics.text(
                this.font,
                Component.translatable("gui.the_summoner.grimoire.species_line", speciesTitle,
                        this.selectedSummonIndex + 1, count),
                infoX,
                y,
                0xFF3F2A14,
                false
        );
        y += 12;

        String stateBadge = Component.translatable(demon.isInfused()
                ? "gui.the_summoner.grimoire.state_infused"
                : "gui.the_summoner.grimoire.state_out").getString();
        guiGraphics.text(this.font, Component.translatable("gui.the_summoner.grimoire.state", stateBadge), infoX, y, 0xFF5C3B1E, false);
        y += 11;

        int curHp = (int) Math.ceil(demon.getHealth());
        int maxHp = (int) Math.ceil(demon.getMaxHealth());
        drawProgressBar(guiGraphics, infoX, y, 206, 8, curHp, Math.max(1, maxHp), 0xFFDC2626,
                Component.translatable("gui.the_summoner.grimoire.hp", curHp, maxHp).getString());
        y += 11;

        int dXp = demon.getXp();
        drawProgressBar(guiGraphics, infoX, y, 206, 8, dXp, 100, 0xFFD97706,
                Component.translatable("gui.the_summoner.grimoire.xp", dLevel, dXp).getString());
        y += 13;

        guiGraphics.text(this.font, Component.translatable("gui.the_summoner.grimoire.skills"), infoX, y, 0xFF7C4A12, false);
        y += 11;

        if (entry != null) {
            int maxShown = Math.min(3, entry.attacks().size());
            for (int i = 0; i < maxShown; i++) {
                DemonAttack atk = entry.attacks().get(i);
                boolean unlocked = dLevel >= atk.unlockLevel();
                guiGraphics.fill(infoX, y, left + PANEL_WIDTH - 16, y + 20, unlocked ? 0xFF1D1829 : 0xFF120F18);
                drawBoxBorder(guiGraphics, infoX, y, PANEL_WIDTH - 132, 20, unlocked ? 0x66F59E0B : 0x336B7280);

                if (unlocked) {
                    guiGraphics.text(this.font, "§a✦ " + atk.name() + " §8[" + atk.typeLabel() + "]", infoX + 4, y + 2, 0xFFFFFFFF, false);
                    guiGraphics.text(this.font, "§7" + truncate(atk.description(), 42), infoX + 4, y + 10, 0xFF9CA3AF, false);
                } else {
                    guiGraphics.text(this.font, "§8🔒 " + atk.name() + " §7(Desbloqueia no Nv." + atk.unlockLevel() + ")", infoX + 4, y + 6, 0xFF6B7280, false);
                }
                y += 22;
            }
        }
    }

    private void renderDemonologistTab(GuiGraphicsExtractor guiGraphics, int left, int contentTop, int mouseX, int mouseY) {
        List<DemonEntry> entries = DemonSpeciesRegistry.getAll();
        int discoveredCount = 0;
        for (DemonEntry e : entries) {
            if (ClientSummonerCache.isDiscovered(e.id())) {
                discoveredCount++;
            }
        }

        guiGraphics.text(
                this.font,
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
                renderDemonPortrait(guiGraphics, entry.id(), cx + 1, cy + 1, cx + cardW - 1, cy + 17, mouseX, mouseY);
            } else {
                guiGraphics.centeredText(this.font, Component.literal("§8?"), cx + cardW / 2, cy + 6, 0xFF4B5563);
            }

            String label = discovered ? ("#" + String.format("%02d", entry.number())) : "???";
            guiGraphics.centeredText(
                    this.font,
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
            renderDemonPortrait(guiGraphics, selected.id(), portraitX + 1, portraitY + 1, portraitX + 43, portraitY + 43, mouseX, mouseY);
        } else {
            guiGraphics.centeredText(this.font, Component.literal("§8?"), portraitX + 22, portraitY + 18, 0xFF4B5563);
        }

        if (isUnlocked) {
            guiGraphics.text(this.font, "§6#" + String.format("%02d", selected.number()), portraitX + 48, portraitY + 4, 0xFFFBBF24, false);
            guiGraphics.text(this.font, truncate(Component.translatable(DemonSpeciesRegistry.translationKey(selected.id())).getString(), 11),
                    portraitX + 48, portraitY + 15, 0xFF3F2A14, true);
            guiGraphics.text(this.font, Component.translatable("gui.the_summoner.grimoire.class", selected.demonClass()),
                    portraitX + 48, portraitY + 27, 0xFF5C3B1E, false);

            int textY = portraitY + 50;
            guiGraphics.text(this.font, "§bElem.: §f" + selected.element(), detailX + 8, textY, 0xFFBAE6FD, false);
            textY += 12;

            List<String> lines = wrapText(selected.description(), 20);
            for (int l = 0; l < Math.min(4, lines.size()); l++) {
                guiGraphics.text(this.font, "§7" + lines.get(l), detailX + 8, textY, 0xFFD1D5DB, false);
                textY += 10;
            }

            textY += 4;
            guiGraphics.text(this.font, "§eHabilidade Principal:", detailX + 8, textY, 0xFFFEF08A, false);
            textY += 10;
            if (!selected.attacks().isEmpty()) {
                guiGraphics.text(this.font, "§a• " + truncate(selected.attacks().get(0).name(), 18), detailX + 8, textY, 0xFF6EE7B7, false);
            }
        } else {
            guiGraphics.text(this.font, "§8#" + String.format("%02d", selected.number()), portraitX + 48, portraitY + 4, 0xFF6B7280, false);
            guiGraphics.text(this.font, "§8???", portraitX + 48, portraitY + 16, 0xFF4B5563, true);
            guiGraphics.text(this.font, Component.translatable("gui.the_summoner.grimoire.class_unknown"), portraitX + 48, portraitY + 28, 0xFF4B5563, false);

            int textY = portraitY + 52;
            guiGraphics.text(this.font, Component.translatable("gui.the_summoner.grimoire.hidden"), detailX + 8, textY, 0xFF6B7280, false);
            textY += 14;
            guiGraphics.text(this.font, Component.translatable("gui.the_summoner.grimoire.hidden_hint"), detailX + 8, textY, 0xFF6B4F2A, false);
        }
    }

    private void renderDemonPortrait(GuiGraphicsExtractor guiGraphics, String speciesId,
                                     int x1, int y1, int x2, int y2, int mouseX, int mouseY) {
        Entity entity = portraitEntity(speciesId);
        if (entity == null) {
            return;
        }
        float scale = Math.max(8.0F, (y2 - y1) * 0.42F);
        if (entity.getBbHeight() > 1.6F || entity.getBbWidth() > 1.4F) {
            scale *= 0.7F;
        }
        EntityPortraitWidget.extractEntityInInventoryFollowsMouse(
                guiGraphics, x1, y1, x2, y2, scale, 0.0625F, entity);
    }

    private Entity portraitEntity(String speciesId) {
        Entity cached = portraits.get(speciesId);
        if (cached != null) {
            return cached;
        }
        if (this.minecraft == null || this.minecraft.level == null) {
            return null;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(speciesId));
        if (type == null) {
            return null;
        }
        Entity created = type.create(this.minecraft.level, EntitySpawnReason.COMMAND);
        if (created != null) {
            // O retrato 3D pede o ID da entidade; sem isso o Grimório fecha o jogo.
            created.setId(this.nextPortraitId--);
            created.setPos(0.0D, 0.0D, 0.0D);
            portraits.put(speciesId, created);
        }
        return created;
    }

    private void drawProgressBar(GuiGraphicsExtractor g, int x, int y, int width, int height, int value, int max, int fillColor, String label) {
        g.fill(x, y, x + width, y + height, 0xFFC4A46A);
        float ratio = max > 0 ? Math.max(0.0F, Math.min(1.0F, (float) value / (float) max)) : 0.0F;
        int filledW = (int) ((width - 2) * ratio);
        if (filledW > 0) {
            g.fill(x + 1, y + 1, x + 1 + filledW, y + height - 1, fillColor);
        }
        drawBoxBorder(g, x, y, width, height, 0x55FFFFFF);
        g.text(this.font, label, x + 4, y, 0xFF3F2A14, true);
    }

    private void drawParchment(GuiGraphicsExtractor g, int left, int top, int w, int h) {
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

    private void drawCircleStat(GuiGraphicsExtractor g, int cx, int cy, String label, String value) {
        g.fill(cx - 14, cy - 14, cx + 14, cy + 14, 0xFF5C3B1E);
        g.fill(cx - 12, cy - 12, cx + 12, cy + 12, 0xFFE8D7A8);
        g.centeredText(this.font, label, cx, cy - 8, 0xFF6B4F2A);
        g.centeredText(this.font, value, cx, cy + 2, 0xFF3F2A14);
    }

    private void drawBoxBorder(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    private static String academyRankLabel() {
        int rank = ClientSummonerCache.getAcademyRank();
        return Component.translatable(com.thesummoner.data.AcademyCatalog.rankName(rank)).getString();
    }

    private void renderVocansTab(GuiGraphicsExtractor guiGraphics, int left, int contentTop) {
        int x = left + 16;
        int y = contentTop + 10;
        guiGraphics.text(this.font, Component.translatable("gui.the_summoner.academy"), x, y, 0xFF5C3B1E, true);
        y += 14;
        guiGraphics.text(this.font, Component.translatable("gui.the_summoner.academy.rank_line",
                academyRankLabel(), ClientSummonerCache.getAcademyArenaWins()), x, y, 0xFF3F2A14, true);
        y += 12;
        guiGraphics.text(this.font, Component.translatable("gui.the_summoner.grimoire.missions_done",
                ClientSummonerCache.getCompletedMissionCount(), ClientSummonerCache.getAcademyArenaWins()), x, y, 0xFF5C3B1E, true);
        y += 14;
        guiGraphics.text(this.font, Component.translatable("gui.the_summoner.grimoire.vocans_help"), x, y, 0xFF6B4F2A, true);
        y += 16;
        if (ClientSummonerCache.getActiveMissions().isEmpty()) {
            guiGraphics.text(this.font, Component.translatable("gui.the_summoner.grimoire.no_active"), x, y, 0xFF6B4F2A, true);
            return;
        }
        guiGraphics.text(this.font, Component.translatable("gui.the_summoner.grimoire.active_missions"), x, y, 0xFF7C4A12, true);
        y += 12;
        for (String id : ClientSummonerCache.getActiveMissions()) {
            var mission = com.thesummoner.data.AcademyCatalog.get(id);
            if (mission == null) {
                continue;
            }
            guiGraphics.text(this.font, "• " + Component.translatable(mission.title()).getString() + " ("
                    + ClientSummonerCache.progressOf(id) + "/" + mission.goal() + ")", x, y, 0xFF3F2A14, true);
            y += 11;
            guiGraphics.text(this.font, "  " + Component.translatable(mission.brief()).getString(), x, y, 0xFF6B4F2A, true);
            y += 12;
        }
    }

    private static String truncate(String text, int maxLen) {
        if (text.length() <= maxLen) return text;
        return text.substring(0, Math.max(0, maxLen - 2)) + "..";
    }

    private static List<String> wrapText(String text, int maxCharsPerLine) {
        java.util.ArrayList<String> lines = new java.util.ArrayList<>();
        String[] words = text.split(" ");
        StringBuilder current = new StringBuilder();
        for (String w : words) {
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
