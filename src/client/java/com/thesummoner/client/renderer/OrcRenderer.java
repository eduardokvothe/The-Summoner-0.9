package com.thesummoner.client.renderer;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.client.model.DemonModel;
import com.thesummoner.client.model.OrcArcherModel;
import com.thesummoner.client.model.OrcShamanModel;
import com.thesummoner.client.model.OrcWarriorModel;
import com.thesummoner.entity.OrcEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class OrcRenderer extends MobRenderer<OrcEntity, DemonRenderState, DemonModel> {

    private final Identifier texture;
    private final Identifier albinoTexture;

    public OrcRenderer(EntityRendererProvider.Context context, OrcEntity.Kind kind) {
        super(context, createModel(kind), 0.6F);
        String base = "textures/entity/orc_" + kind.name().toLowerCase(java.util.Locale.ROOT);
        this.texture = Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, base + ".png");
        this.albinoTexture = Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, base + "_albino.png");
    }

    private static DemonModel createModel(OrcEntity.Kind kind) {
        return switch (kind) {
            case WARRIOR -> new OrcWarriorModel(OrcWarriorModel.createBodyLayer().bakeRoot());
            case ARCHER -> new OrcArcherModel(OrcArcherModel.createBodyLayer().bakeRoot());
            case SHAMAN -> new OrcShamanModel(OrcShamanModel.createBodyLayer().bakeRoot());
        };
    }

    @Override
    public DemonRenderState createRenderState() {
        return new DemonRenderState();
    }

    @Override
    public void extractRenderState(OrcEntity entity, DemonRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.aggressive = entity.isAggressive();
        state.attack = entity.getAttackProgress();
        state.riding = entity.isPassenger();
        state.albino = entity.isAlbino();
        state.level = entity.getOrcLevel();
    }

    @Override
    public Identifier getTextureLocation(DemonRenderState state) {
        return state.albino ? this.albinoTexture : this.texture;
    }
}
