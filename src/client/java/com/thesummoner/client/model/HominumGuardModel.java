package com.thesummoner.client.model;

import com.thesummoner.client.renderer.DemonRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Soldado de Hominum: elmo, ombreiras, tabardo e capa. */
public class HominumGuardModel extends DemonModel {

    private final ModelPart head;
    private final ModelPart armR;
    private final ModelPart armL;
    private final ModelPart legR;
    private final ModelPart legL;
    private final ModelPart cape;

    public HominumGuardModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.armR = root.getChild("arm_r");
        this.armL = root.getChild("arm_l");
        this.legR = root.getChild("leg_r");
        this.legL = root.getChild("leg_l");
        this.cape = root.getChild("cape");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // Elmo aberto: cobre só o alto, a nuca e as laterais, deixando o rosto à mostra.
        root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(32, 0).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 3.0F, 9.0F)
                        .texOffs(68, 0).addBox(-5.0F, -6.0F, -4.5F, 1.0F, 5.0F, 9.0F)
                        .texOffs(68, 0).addBox(4.0F, -6.0F, -4.5F, 1.0F, 5.0F, 9.0F)
                        .texOffs(88, 0).addBox(-4.0F, -6.0F, 4.0F, 8.0F, 5.0F, 1.0F)
                        .texOffs(106, 0).addBox(-0.5F, -11.0F, -3.0F, 1.0F, 2.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                        .texOffs(56, 16).addBox(-3.5F, 1.0F, -2.6F, 7.0F, 10.0F, 1.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                        .texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(72, 16).addBox(-3.5F, -2.5F, -2.5F, 5.0F, 4.0F, 5.0F)
                        .texOffs(92, 16).addBox(-1.5F, 8.5F, -7.0F, 1.0F, 1.0F, 9.0F)
                        .texOffs(92, 26).addBox(-3.0F, 8.5F, -8.0F, 4.0F, 1.0F, 1.0F)
                        .texOffs(88, 32).addBox(-1.5F, 8.5F, -19.0F, 1.0F, 2.0F, 11.0F),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                        .texOffs(32, 48).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(72, 16).mirror().addBox(-1.5F, -2.5F, -2.5F, 5.0F, 4.0F, 5.0F)
                        .mirror(false)
                        .texOffs(112, 32).addBox(3.0F, 3.0F, -3.5F, 1.0F, 8.0F, 7.0F),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                        .texOffs(16, 48).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("cape", CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-4.5F, 0.0F, 0.0F, 9.0F, 14.0F, 1.0F),
                PartPose.offset(0.0F, 1.0F, 2.2F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(DemonRenderState state) {
        super.setupAnim(state);
        look(head, state, 1.0F);
        float swing = Mth.cos(state.walkAnimationPos * 0.6662F) * state.walkAnimationSpeed;
        legR.xRot = swing;
        legL.xRot = -swing;
        armR.xRot = -0.55F - swing * 0.3F;
        armL.xRot = -0.25F + swing * 0.4F;
        cape.xRot = 0.12F + Math.abs(swing) * 0.18F;
        if (state.aggressive) {
            armR.xRot = -1.45F + Mth.sin(state.ageInTicks * 0.4F) * 0.25F;
            armL.xRot = -0.8F;
            armL.yRot = -0.35F;
        }
    }
}
