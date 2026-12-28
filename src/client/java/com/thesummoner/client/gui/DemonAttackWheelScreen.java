package com.thesummoner.client.gui;

import com.thesummoner.TheSummonerClient;
import com.thesummoner.client.DemonHud;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.network.DemonAttackPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Segure V, aponte o ataque desbloqueado do demônio selecionado e solte. */
public class DemonAttackWheelScreen extends Screen {

    private int selected = -1;
    private List<DemonSpeciesRegistry.DemonAttack> attacks = List.of();
    private String bondId = "";

    public DemonAttackWheelScreen() {
        super(Component.literal("Ataques"));
    }

    @Override
    protected void init() {
        BoundDemon demon = DemonHud.selectedDemon();
        if (demon == null) {
            this.attacks = List.of();
            return;
        }
        this.bondId = demon.getBondId();
        DemonSpeciesRegistry.DemonEntry entry = DemonSpeciesRegistry.getById(demon.getSpecies());
        if (entry == null) {
            this.attacks = List.of();
            return;
        }
        this.attacks = entry.attacks().stream()
                .filter(attack -> !attack.typeLabel().toLowerCase().contains("passivo"))
                .filter(attack -> demon.getLevel() >= attack.unlockLevel())
                .toList();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int cx = this.width / 2;
        int cy = this.height / 2;
        BoundDemon demon = DemonHud.selectedDemon();
        String title = demon == null ? "Nenhum demônio materializado" : demon.getName();
        graphics.text(this.font, title, cx - this.font.width(title) / 2, cy - 48, 0xFFF8FAFC, true);

        if (this.attacks.isEmpty()) {
            graphics.text(this.font, "Nenhum ataque desbloqueado", cx - 70, cy, 0xFFCBD5E1, true);
            return;
        }

        int count = this.attacks.size();
        this.selected = -1;
        for (int i = 0; i < count; i++) {
            int x = cx - (count * 54) + i * 108;
            boolean active = Math.abs(graphics.mouseX() - (x + 50)) < 50 && Math.abs(graphics.mouseY() - cy) < 28;
            if (active) {
                this.selected = i;
            }
            DemonSpeciesRegistry.DemonAttack attack = this.attacks.get(i);
            graphics.fill(x, cy - 22, x + 100, cy + 22, active ? 0xEE4C1D95 : 0xAA14101C);
            graphics.text(this.font, attack.name(), x + 6, cy - 12, 0xFFFFFFFF, true);
            graphics.text(this.font, "6 de mana", x + 6, cy + 3, 0xFFCBD5E1, true);
        }
        graphics.text(this.font, "Solte V para ordenar", cx - 52, cy + 36, 0xFFFFFFFF, true);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (TheSummonerClient.ATTACK_KEY.matches(event)) {
            if (this.selected >= 0 && !this.bondId.isBlank()) {
                ClientPlayNetworking.send(new DemonAttackPayload(this.bondId, this.selected));
            }
            this.onClose();
            return true;
        }
        return super.keyReleased(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
