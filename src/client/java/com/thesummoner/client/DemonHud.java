package com.thesummoner.client;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.registry.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Barra de mana e painel do demônio materializado selecionado. */
public final class DemonHud {

    private static int selected;

    private DemonHud() {
    }

    public static void register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "summoner_hud"), DemonHud::render);
    }

    public static List<BoundDemon> materialized() {
        List<BoundDemon> active = new ArrayList<>();
        for (BoundDemon demon : ClientSummonerCache.getBoundDemons()) {
            if (!demon.isInfused()) {
                active.add(demon);
            }
        }
        return active;
    }

    public static BoundDemon selectedDemon() {
        List<BoundDemon> active = materialized();
        if (active.isEmpty()) {
            selected = 0;
            return null;
        }
        if (selected >= active.size()) {
            selected = 0;
        }
        if (selected < 0) {
            selected = active.size() - 1;
        }
        return active.get(selected);
    }

    public static void cycle(int direction) {
        List<BoundDemon> active = materialized();
        if (active.isEmpty()) {
            return;
        }
        selected = Math.floorMod(selected + direction, active.size());
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.gui.screen() != null) {
            return;
        }
        if (ClientSummonerCache.getMaxMana() > 0) {
            drawMana(graphics);
        }
        BoundDemon demon = selectedDemon();
        if (demon != null) {
            drawDemon(graphics, demon, materialized().size());
        }
        if (DemonTargeting.isTargeting()) {
            var looked = DemonTargeting.lookedTarget(Minecraft.getInstance());
            String line = looked == null
                    ? Component.translatable("gui.the_summoner.hud.aim").getString()
                    : Component.translatable("gui.the_summoner.hud.target", looked.getName()).getString();
            graphics.text(Minecraft.getInstance().font, line, 8, demon != null ? 82 : 36, 0xFFFDE68A, true);
        }
        if (!ClientSummonerCache.getActiveMissions().isEmpty()) {
            String missionId = ClientSummonerCache.getActiveMissions().get(0);
            var mission = com.thesummoner.data.AcademyCatalog.get(missionId);
            if (mission != null) {
                graphics.text(Minecraft.getInstance().font,
                        Component.translatable("gui.the_summoner.hud.mission",
                                Component.translatable(mission.title()),
                                ClientSummonerCache.progressOf(missionId), mission.goal()).getString(),
                        8, demon != null ? 94 : 48, 0xFFDDD6FE, true);
            }
        }
    }

    private static void drawMana(GuiGraphicsExtractor graphics) {
        int x = 8;
        int y = 8;
        int width = 120;
        int mana = ClientSummonerCache.getMana();
        int max = Math.max(1, ClientSummonerCache.getMaxMana());
        int filled = Math.round(width * (mana / (float) max));
        graphics.fill(x - 1, y - 1, x + width + 1, y + 10, 0xCC0B1220);
        graphics.fill(x, y, x + width, y + 8, 0xFF1E293B);
        graphics.fill(x, y, x + filled, y + 8, 0xFF38BDF8);
        graphics.text(Minecraft.getInstance().font, Component.translatable("gui.the_summoner.hud.mana", mana, max).getString(), x, y + 11, 0xFFE0F2FE, true);
        if (ClientSummonerCache.isManaShield()) {
            graphics.text(Minecraft.getInstance().font, Component.translatable("gui.the_summoner.hud.shield").getString(), x + 78, y + 11, 0xFF93C5FD, true);
        }
        int cooldownY = 24;
        for (BoundDemon bound : ClientSummonerCache.getBoundDemons()) {
            if (bound.isOnResummonCooldown()) {
                int seconds = (bound.getResummonCooldown() + 19) / 20;
                graphics.text(Minecraft.getInstance().font, Component.translatable("gui.the_summoner.hud.ether_wait", bound.getName(), seconds).getString(), x, cooldownY, 0xFFC4B5FD, true);
                cooldownY += 10;
            }
        }
    }

    private static void drawDemon(GuiGraphicsExtractor graphics, BoundDemon demon, int total) {
        int x = 8;
        int y = 36;
        graphics.fill(x, y, x + 168, y + 42, 0xCC10141C);
        graphics.fill(x, y, x + 2, y + 42, 0xFF7C3AED);
        ItemStack icon = iconFor(demon.getSpecies());
        if (!icon.isEmpty()) {
            graphics.item(icon, x + 6, y + 12);
        }
        var font = Minecraft.getInstance().font;
        graphics.text(font, demon.getName(), x + 28, y + 4, 0xFFF8FAFC, true);
        var roles = com.thesummoner.demon.DemonExploration.rolesOf(demon.getSpecies());
        String role = roles.isEmpty() ? "Classe " + demon.getDemonClass()
                : Component.translatable(com.thesummoner.demon.DemonExploration.roleKey(roles.get(0))).getString();
        graphics.text(font, font.plainSubstrByWidth("Nv." + demon.getLevel() + " " + role, 100), x + 28, y + 15, 0xFFCBD5E1, true);
        int barX = x + 28;
        int barY = y + 28;
        int barW = 96;
        float ratio = demon.getMaxHealth() <= 0 ? 0 : demon.getHealth() / demon.getMaxHealth();
        graphics.fill(barX, barY, barX + barW, barY + 6, 0xFF3F1D1D);
        graphics.fill(barX, barY, barX + Math.round(barW * Math.max(0F, Math.min(1F, ratio))), barY + 6, 0xFFEF4444);
        graphics.text(font, String.format("%.0f/%.0f", demon.getHealth(), demon.getMaxHealth()), barX + barW + 4, barY - 1, 0xFFFECACA, true);
        if (total > 1) {
            graphics.text(font, "Z/X " + (selected + 1) + "/" + total, x + 118, y + 4, 0xFF94A3B8, true);
        }
    }

    public static ItemStack iconFor(String species) {
        var item = ModItems.SPECIES_SCROLLS.get(species);
        if (item == null && com.thesummoner.demon.DemonSpecies.has(species, com.thesummoner.demon.DemonSpecies.Trait.MITE)) {
            item = ModItems.SPECIES_SCROLLS.get("the_summoner:lesser_mite");
        }
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }
}
