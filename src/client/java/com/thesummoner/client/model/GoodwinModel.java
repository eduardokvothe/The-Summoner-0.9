package com.thesummoner.client.model;

import com.thesummoner.client.renderer.DemonRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class GoodwinModel extends DemonModel {

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart arm_r;
    private final ModelPart arm_l;
    private final ModelPart leg_r;
    private final ModelPart leg_l;

    public GoodwinModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.arm_r = root.getChild("arm_r");
        this.arm_l = root.getChild("arm_l");
        this.leg_r = root.getChild("leg_r");
        this.leg_l = root.getChild("leg_l");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();

        PartDefinition head = mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.000F, -8.000F, -4.000F, 8.000F, 8.000F, 8.000F)
                .texOffs(0, 16).addBox(-4.000F, -9.000F, -4.000F, 8.000F, 1.000F, 8.000F)
                .texOffs(26, 25).addBox(-1.000F, -4.000F, -5.000F, 2.000F, 2.000F, 1.000F)
                .texOffs(16, 25).addBox(-2.000F, -1.000F, -5.000F, 4.000F, 3.000F, 1.000F)
                .texOffs(32, 25).addBox(-3.000F, -5.000F, -5.000F, 2.000F, 1.000F, 1.000F)
                .texOffs(38, 25).addBox(1.000F, -5.000F, -5.000F, 2.000F, 1.000F, 1.000F)
                .texOffs(44, 25).addBox(-1.000F, -5.000F, -5.000F, 2.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.000F, 0.000F, -2.000F, 8.000F, 12.000F, 4.000F)
                .texOffs(54, 16).addBox(-4.000F, 12.000F, 2.000F, 8.000F, 7.000F, 1.000F)
                .texOffs(32, 16).addBox(-5.000F, 3.000F, -3.000F, 10.000F, 8.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition arm_r = mesh.getRoot().addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-3.000F, -2.000F, -2.000F, 4.000F, 9.000F, 4.000F)
                .texOffs(104, 16).addBox(-3.000F, 7.000F, -2.000F, 4.000F, 3.000F, 4.000F),
                PartPose.offsetAndRotation(-5.000F, 2.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition arm_l = mesh.getRoot().addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-1.000F, -2.000F, -2.000F, 4.000F, 9.000F, 4.000F)
                .texOffs(0, 25).addBox(-1.000F, 7.000F, -2.000F, 4.000F, 3.000F, 4.000F),
                PartPose.offsetAndRotation(5.000F, 2.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition leg_r = mesh.getRoot().addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-2.000F, 0.000F, -2.000F, 4.000F, 8.000F, 4.000F)
                .texOffs(72, 16).addBox(-2.000F, 8.000F, -2.000F, 4.000F, 4.000F, 4.000F),
                PartPose.offsetAndRotation(-2.000F, 12.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition leg_l = mesh.getRoot().addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-2.000F, 0.000F, -2.000F, 4.000F, 8.000F, 4.000F)
                .texOffs(88, 16).addBox(-2.000F, 8.000F, -2.000F, 4.000F, 4.000F, 4.000F),
                PartPose.offsetAndRotation(2.000F, 12.000F, 0.000F, 0.000F, 0.000F, 0.000F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(DemonRenderState state) {
        super.setupAnim(state);
        look(head, state, 1.0F);
        float breath = Mth.sin(state.ageInTicks * 0.06F);
        arm_r.zRot += 0.05F + breath * 0.02F;
        arm_l.zRot -= 0.05F + breath * 0.02F;
    }
}
