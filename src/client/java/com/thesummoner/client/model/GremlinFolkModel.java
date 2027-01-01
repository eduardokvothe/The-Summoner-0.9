package com.thesummoner.client.model;

import com.thesummoner.client.renderer.DemonRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Gremlin como povo: orelhas de morcego, focinho e lanca curta. */
public class GremlinFolkModel extends DemonModel {

    private final ModelPart head;
    private final ModelPart earL;
    private final ModelPart earR;
    private final ModelPart armL;
    private final ModelPart armR;
    private final ModelPart legL;
    private final ModelPart legR;

    public GremlinFolkModel(ModelPart root) {
        super(root);
        ModelPart body = root.getChild("body");
        this.head = body.getChild("head");
        this.earL = this.head.getChild("ear_l");
        this.earR = this.head.getChild("ear_r");
        this.armL = root.getChild("arm_l");
        this.armR = root.getChild("arm_r");
        this.legL = root.getChild("leg_l");
        this.legR = root.getChild("leg_r");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 7.0F, 4.0F)
                        .texOffs(48, 0).addBox(-3.5F, 5.0F, -2.5F, 7.0F, 3.0F, 5.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -6.0F, -3.0F, 8.0F, 6.0F, 6.0F)
                        .texOffs(16, 12).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("ear_l", CubeListBuilder.create()
                        .texOffs(72, 0).addBox(0.0F, -2.0F, 0.0F, 7.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, -4.0F, 0.0F, 0.0F, -0.3F, -0.25F));
        head.addOrReplaceChild("ear_r", CubeListBuilder.create()
                        .texOffs(72, 6).addBox(-7.0F, -2.0F, 0.0F, 7.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, -4.0F, 0.0F, 0.0F, 0.3F, 0.25F));
        PartDefinition armR = mesh.getRoot().addOrReplaceChild("arm_r", CubeListBuilder.create()
                        .texOffs(88, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-4.5F, 13.0F, 0.0F));
        armR.addOrReplaceChild("spear", CubeListBuilder.create()
                        .texOffs(100, 0).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 12.0F, 1.0F)
                        .texOffs(104, 0).addBox(-1.0F, -10.0F, -0.5F, 2.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 1.2F, 0.0F, 0.0F));
        mesh.getRoot().addOrReplaceChild("arm_l", CubeListBuilder.create()
                        .texOffs(108, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(4.5F, 13.0F, 0.0F));
        mesh.getRoot().addOrReplaceChild("leg_r", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(-2.0F, 19.0F, 0.0F));
        mesh.getRoot().addOrReplaceChild("leg_l", CubeListBuilder.create()
                        .texOffs(12, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(2.0F, 19.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(DemonRenderState state) {
        super.setupAnim(state);
        float move = Math.min(1.0F, state.walkAnimationSpeed);
        float swing = Mth.cos(state.walkAnimationPos * 0.9F) * move;
        look(head, state, 0.8F);
        legR.xRot += swing;
        legL.xRot -= swing;
        armL.xRot += swing * 0.7F;
        armR.xRot -= swing * 0.4F;
        earL.zRot -= Mth.sin(state.ageInTicks * 0.12F) * 0.08F;
        earR.zRot += Mth.sin(state.ageInTicks * 0.12F) * 0.08F;
        if (state.attack > 0.0F) {
            armR.xRot = -1.8F * state.attack;
        }
    }
}
