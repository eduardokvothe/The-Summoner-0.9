package com.thesummoner.client.model;

import com.thesummoner.client.renderer.DemonRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class GoblinModel extends DemonModel {

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart ear_r;
    private final ModelPart ear_l;
    private final ModelPart arm_r;
    private final ModelPart spear;
    private final ModelPart arm_l;
    private final ModelPart leg_r;
    private final ModelPart leg_l;

    public GoblinModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.ear_r = this.head.getChild("ear_r");
        this.ear_l = this.head.getChild("ear_l");
        this.arm_r = root.getChild("arm_r");
        this.spear = this.arm_r.getChild("spear");
        this.arm_l = root.getChild("arm_l");
        this.leg_r = root.getChild("leg_r");
        this.leg_l = root.getChild("leg_l");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();

        PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-3.000F, 0.000F, -2.000F, 6.000F, 6.000F, 4.000F)
                .texOffs(70, 0).addBox(-3.000F, 5.000F, -3.000F, 6.000F, 2.000F, 5.000F)
                .texOffs(28, 21).addBox(-2.000F, 7.000F, -3.000F, 4.000F, 3.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, 12.000F, 0.000F, 0.180F, 0.000F, 0.000F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(4, 0).addBox(-4.000F, -7.000F, -4.000F, 8.000F, 7.000F, 7.000F)
                .texOffs(108, 0).addBox(-1.000F, -4.000F, -7.000F, 2.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, -0.180F, 0.000F, 0.000F));
        PartDefinition ear_r = head.addOrReplaceChild("ear_r", CubeListBuilder.create()
                .texOffs(38, 21).addBox(-6.000F, -1.000F, 0.000F, 6.000F, 3.000F, 1.000F),
                PartPose.offsetAndRotation(-4.000F, -4.000F, -1.000F, 0.000F, 0.300F, 0.250F));
        PartDefinition ear_l = head.addOrReplaceChild("ear_l", CubeListBuilder.create()
                .texOffs(52, 21).addBox(0.000F, -1.000F, 0.000F, 6.000F, 3.000F, 1.000F),
                PartPose.offsetAndRotation(4.000F, -4.000F, -1.000F, 0.000F, -0.300F, -0.250F));
        PartDefinition arm_r = mesh.getRoot().addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-1.000F, -1.000F, -1.000F, 2.000F, 9.000F, 2.000F),
                PartPose.offsetAndRotation(-4.000F, 13.000F, 0.000F, 0.000F, 0.000F, 0.120F));
        PartDefinition spear = arm_r.addOrReplaceChild("spear", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.000F, -13.000F, -1.000F, 1.000F, 20.000F, 1.000F)
                .texOffs(118, 0).addBox(-1.000F, -17.000F, -1.000F, 1.000F, 4.000F, 1.000F)
                .texOffs(66, 21).addBox(-2.000F, -15.000F, -1.000F, 3.000F, 2.000F, 1.000F)
                .texOffs(74, 21).addBox(-1.000F, -13.000F, -1.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, 7.000F, 0.000F, 1.350F, 0.000F, 0.000F));
        PartDefinition arm_l = mesh.getRoot().addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(42, 0).addBox(-1.000F, -1.000F, -1.000F, 2.000F, 9.000F, 2.000F),
                PartPose.offsetAndRotation(4.000F, 13.000F, 0.000F, 0.000F, 0.000F, -0.120F));
        PartDefinition leg_r = mesh.getRoot().addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-1.000F, 0.000F, -1.000F, 2.000F, 5.000F, 2.000F)
                .texOffs(0, 21).addBox(-2.000F, 5.000F, -3.000F, 3.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(-2.000F, 18.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition leg_l = mesh.getRoot().addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-1.000F, 0.000F, -1.000F, 2.000F, 5.000F, 2.000F)
                .texOffs(14, 21).addBox(-1.000F, 5.000F, -3.000F, 3.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(2.000F, 18.000F, 0.000F, 0.000F, 0.000F, 0.000F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(DemonRenderState state) {
        super.setupAnim(state);
        float move = Math.min(1.0F, state.walkAnimationSpeed);
        float swing = Mth.cos(state.walkAnimationPos * 0.9F) * move;
        look(head, state, 0.8F);
        leg_r.xRot += swing * 1.1F; leg_l.xRot -= swing * 1.1F;
        arm_l.xRot += swing * 0.8F; arm_r.xRot -= swing * 0.4F;
        ear_r.zRot += Mth.sin(state.ageInTicks * 0.11F) * 0.06F;
        ear_l.zRot -= Mth.sin(state.ageInTicks * 0.11F) * 0.06F;
        if (state.attack > 0.0F) {
            arm_r.xRot = -2.0F * state.attack - 0.2F;
        } else if (state.aggressive) {
            arm_r.xRot = -0.9F;
        }
    }
}
