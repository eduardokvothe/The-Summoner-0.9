package com.thesummoner.client.gui;

import com.thesummoner.client.ClientSummonerCache;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.demon.DemonExploration;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.data.DemonSpeciesRegistry.DemonAttack;
import com.thesummoner.data.DemonSpeciesRegistry.DemonEntry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.List;

import static com.thesummoner.client.gui.GrimoireStyle.*;

/** Aba das conjurações no Grimório. */
final class SummonsPage {

    private SummonsPage() {
    }

    static int render(Font font, DemonPortraits portraits, GuiGraphicsExtractor guiGraphics, int left, int contentTop, int selectedSummonIndex) {
        List<BoundDemon> demons = ClientSummonerCache.getBoundDemons();
        if (demons.isEmpty()) {
            guiGraphics.centeredText(
                    font,
                    Component.translatable("gui.the_summoner.grimoire.no_summons"),
                    left + PANEL_WIDTH / 2,
                    contentTop + 56,
                    0xFFFDE047
            );
            guiGraphics.centeredText(
                    font,
                    Component.translatable("gui.the_summoner.grimoire.use_scroll"),
                    left + PANEL_WIDTH / 2,
                    contentTop + 72,
                    0xFF9CA3AF
            );
            return selectedSummonIndex;
        }

        int count = demons.size();
        if (selectedSummonIndex < 0 || selectedSummonIndex >= count) {
            selectedSummonIndex = 0;
        }
        BoundDemon demon = demons.get(selectedSummonIndex);

        int boxX1 = left + 14;
        int boxY1 = contentTop + 8;
        int boxX2 = left + 106;
        int boxY2 = contentTop + 126;

        boolean isMite = com.thesummoner.demon.DemonSpecies.LESSER_MITE.is(demon.getSpecies());
        guiGraphics.fill(boxX1, boxY1, boxX2, boxY2, isMite ? 0xFF101D29 : 0xFF1F131B);
        drawBoxBorder(guiGraphics, boxX1, boxY1, boxX2 - boxX1, boxY2 - boxY1, isMite ? 0xAA38BDF8 : 0xAAF97316);

        DemonEntry entry = DemonSpeciesRegistry.getById(demon.getSpecies());
        if (entry != null) {
            portraits.render(guiGraphics, entry.id(), boxX1 + 4, boxY1 + 4, boxX2 - 4, boxY2 - 16);
        }
        guiGraphics.fill(boxX1 + 1, boxY2 - 14, boxX2 - 1, boxY2 - 1, 0xCC000000);
        guiGraphics.centeredText(font, Component.translatable(
                com.thesummoner.demon.VesselKind.translationKey(demon.getVessel())), (boxX1 + boxX2) / 2, boxY2 - 11, 0xFFC7D2FE);

        int dLevel = demon.getLevel();
        int dClass = demon.getDemonClass();
        guiGraphics.text(font, (isMite ? "§b" : "§6") + demon.getName(), boxX1 + 2, boxY2 + 6, 0xFFFBBF24, true);
        guiGraphics.text(font, Component.translatable("gui.the_summoner.grimoire.level_class", dLevel, dClass), boxX1 + 2, boxY2 + 18, 0xFF3F2A14, false);
        var form = com.thesummoner.demon.DemonMetamorphosis.next(demon.getSpecies());
        if (form != null) {
            guiGraphics.text(font, Component.translatable("gui.the_summoner.form.hint", form.level()), boxX1 + 2, boxY2 + 28, 0xFF6B4F2A, false);
        }

        int infoX = left + 116;
        int y = contentTop + 9;

        String speciesTitle = entry != null
                ? Component.translatable(DemonSpeciesRegistry.translationKey(entry.id())).getString()
                : demon.getSpecies();
        guiGraphics.text(
                font,
                Component.translatable("gui.the_summoner.grimoire.species_line", speciesTitle,
                        selectedSummonIndex + 1, count),
                infoX,
                y,
                0xFF3F2A14,
                false
        );
        y += 12;

        String stateBadge = Component.translatable(demon.isInfused()
                ? "gui.the_summoner.grimoire.state_infused"
                : "gui.the_summoner.grimoire.state_out").getString();
        guiGraphics.text(font, Component.translatable("gui.the_summoner.grimoire.state", stateBadge), infoX, y, 0xFF5C3B1E, false);
        y += 11;

        int curHp = (int) Math.ceil(demon.getHealth());
        int maxHp = (int) Math.ceil(demon.getMaxHealth());
        drawProgressBar(font, guiGraphics, infoX, y, 206, 8, curHp, Math.max(1, maxHp), 0xFFDC2626,
                Component.translatable("gui.the_summoner.grimoire.hp", curHp, maxHp).getString());
        y += 11;

        int dXp = demon.getXp();
        drawProgressBar(font, guiGraphics, infoX, y, 206, 8, dXp, 100, 0xFFD97706,
                Component.translatable("gui.the_summoner.grimoire.xp", dLevel, dXp).getString());
        y += 13;

        var roles = DemonExploration.rolesOf(demon.getSpecies());
        guiGraphics.text(font, Component.translatable("gui.the_summoner.grimoire.skills"), infoX, y, 0xFF7C4A12, false);
        y += 10;

        if (entry != null) {
            boolean compact = !roles.isEmpty() && entry.attacks().size() > 1;
            for (int i = 0; i < Math.min(3, entry.attacks().size()); i++) {
                DemonAttack atk = entry.attacks().get(i);
                boolean unlocked = dLevel >= atk.unlockLevel();
                if (compact) {
                    guiGraphics.fill(infoX, y, left + PANEL_WIDTH - 16, y + 10, unlocked ? 0xFF1D1829 : 0xFF120F18);
                    String label = unlocked ? "§a✦ " + atk.name() : "§8" + atk.name() + " (Nv." + atk.unlockLevel() + ")";
                    guiGraphics.text(font, font.plainSubstrByWidth(label, 200), infoX + 4, y + 1, 0xFFFFFFFF, false);
                    y += 11;
                    continue;
                }
                guiGraphics.fill(infoX, y, left + PANEL_WIDTH - 16, y + 20, unlocked ? 0xFF1D1829 : 0xFF120F18);
                drawBoxBorder(guiGraphics, infoX, y, PANEL_WIDTH - 132, 20, unlocked ? 0x66F59E0B : 0x336B7280);
                if (unlocked) {
                    guiGraphics.text(font, font.plainSubstrByWidth("§a✦ " + atk.name() + " §8[" + atk.typeLabel() + "]", 200), infoX + 4, y + 2, 0xFFFFFFFF, false);
                    guiGraphics.text(font, font.plainSubstrByWidth("§7" + atk.description(), 200), infoX + 4, y + 10, 0xFF9CA3AF, false);
                } else {
                    guiGraphics.text(font, font.plainSubstrByWidth("§8" + atk.name() + " §7(Desbloqueia no Nv." + atk.unlockLevel() + ")", 200), infoX + 4, y + 6, 0xFF6B7280, false);
                }
                y += 22;
            }
        }

        if (!roles.isEmpty()) {
            y += 2;
            StringBuilder names = new StringBuilder();
            for (var role : roles) {
                if (!names.isEmpty()) names.append(", ");
                names.append(Component.translatable(DemonExploration.roleKey(role)).getString());
            }
            String header = Component.translatable("gui.the_summoner.grimoire.explore", names.toString()).getString();
            if (font.width(header) > 208) {
                header = font.plainSubstrByWidth(names.toString(), 208);
            }
            guiGraphics.text(font, header, infoX, y, 0xFF166534, false);
            y += 10;
            for (var role : roles) {
                String desc = Component.translatable(DemonExploration.roleKey(role) + ".desc").getString();
                for (String line : wrapText(desc, roles.size() > 1 ? 40 : 38)) {
                    if (y > contentTop + 151) {
                        break;
                    }
                    guiGraphics.text(font, font.plainSubstrByWidth(line, 208), infoX, y, 0xFF5C3B1E, false);
                    y += 9;
                }
            }
        }
        return selectedSummonIndex;
    }
}
