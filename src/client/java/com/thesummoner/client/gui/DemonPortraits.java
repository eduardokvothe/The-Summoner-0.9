package com.thesummoner.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;

import java.util.HashMap;
import java.util.Map;

/** Retratos 3D das espécies exibidos no Grimório. */
final class DemonPortraits {

    private final Map<String, Entity> portraits = new HashMap<>();
    private int nextPortraitId = -2;

    void render(GuiGraphicsExtractor guiGraphics, String speciesId, int x1, int y1, int x2, int y2) {
        Entity entity = entityFor(speciesId);
        if (entity == null) {
            return;
        }
        float scale = Math.max(8.0F, (y2 - y1) * 0.42F);
        if (entity.getBbHeight() > 1.6F || entity.getBbWidth() > 1.4F) {
            scale *= 0.7F;
        }
        EntityPortraitWidget.extractEntityInInventoryFollowsMouse(guiGraphics, x1, y1, x2, y2, scale, 0.0625F, entity);
    }

    private Entity entityFor(String speciesId) {
        Entity cached = portraits.get(speciesId);
        if (cached != null) {
            return cached;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return null;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(speciesId));
        if (type == null) {
            return null;
        }
        Entity created = type.create(mc.level, EntitySpawnReason.COMMAND);
        if (created != null) {
            // O retrato 3D pede o ID da entidade; sem isso o Grimório fecha o jogo.
            created.setId(this.nextPortraitId--);
            created.setPos(0.0D, 0.0D, 0.0D);
            portraits.put(speciesId, created);
        }
        return created;
    }
}
