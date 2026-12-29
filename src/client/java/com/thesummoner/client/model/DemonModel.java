package com.thesummoner.client.model;

import com.thesummoner.client.renderer.DemonRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

public abstract class DemonModel extends EntityModel<DemonRenderState> {

    private final ModelPart rootPart;

    protected DemonModel(ModelPart root) {
        super(root);
        this.rootPart = root;
    }

    /** Sentado na montaria: o corpo desce e as pernas vao para a frente, abertas. */
    protected void sitIfRiding(DemonRenderState state, ModelPart legL, ModelPart legR) {
        if (!state.riding) {
            return;
        }
        rootPart.y += 12.0F;
        legL.xRot = -1.35F;
        legR.xRot = -1.35F;
        legL.yRot = -0.45F;
        legR.yRot = 0.45F;
    }

    protected void look(ModelPart head, DemonRenderState state, float amount) {
        head.yRot += state.yRot * ((float) Math.PI / 180.0F) * amount;
        head.xRot += state.xRot * ((float) Math.PI / 180.0F) * amount;
    }

    /** Golpe deste quadro (ver AttackPose). Positivo = para a frente. */
    protected float strike(DemonRenderState state) {
        return AttackPose.strike(state.attack);
    }

    /** Conjuracao deste quadro, de 0 a 1. */
    protected float casting(DemonRenderState state) {
        return AttackPose.swell(state.cast);
    }

    /** O corpo inteiro avanca no golpe. Distancia em pixels do modelo. */
    protected void lunge(DemonRenderState state, float distance) {
        rootPart.z -= strike(state) * distance;
    }
}
