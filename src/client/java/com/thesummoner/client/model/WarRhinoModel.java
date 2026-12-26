package com.thesummoner.client.model;

import com.thesummoner.client.renderer.DemonRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class WarRhinoModel extends DemonModel {

    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart head;
    private final ModelPart ear_r;
    private final ModelPart ear_l;
    private final ModelPart horn;
    private final ModelPart horn2;
    private final ModelPart leg_fr;
    private final ModelPart leg_fl;
    private final ModelPart leg_br;
    private final ModelPart leg_bl;

    public WarRhinoModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.tail = this.body.getChild("tail");
        this.head = root.getChild("head");
        this.ear_r = this.head.getChild("ear_r");
        this.ear_l = this.head.getChild("ear_l");
        this.horn = this.head.getChild("horn");
        this.horn2 = this.head.getChild("horn2");
        this.leg_fr = root.getChild("leg_fr");
        this.leg_fl = root.getChild("leg_fl");
        this.leg_br = root.getChild("leg_br");
        this.leg_bl = root.getChild("leg_bl");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();

        PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10.000F, -7.000F, -14.000F, 20.000F, 18.000F, 30.000F)
                .texOffs(128, 48).addBox(-11.000F, -9.000F, -13.000F, 22.000F, 6.000F, 11.000F)
                .texOffs(0, 66).addBox(-10.000F, -8.000F, -2.000F, 20.000F, 1.000F, 12.000F)
                .texOffs(148, 0).addBox(-11.000F, -7.000F, -1.000F, 1.000F, 10.000F, 10.000F)
                .texOffs(170, 0).addBox(10.000F, -7.000F, -1.000F, 1.000F, 10.000F, 10.000F)
                .texOffs(184, 66).addBox(-5.000F, -9.000F, 1.000F, 10.000F, 1.000F, 7.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(64, 66).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 11.000F, 2.000F)
                .texOffs(230, 66).addBox(-2.000F, 11.000F, -1.000F, 4.000F, 4.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, -3.000F, 16.000F, 0.500F, 0.000F, 0.000F));
        PartDefinition head = mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-7.000F, -5.000F, -9.000F, 14.000F, 14.000F, 10.000F)
                .texOffs(192, 0).addBox(-5.000F, -1.000F, -17.000F, 10.000F, 9.000F, 9.000F)
                .texOffs(26, 79).addBox(-7.000F, 1.000F, -9.000F, 14.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, -13.000F, 0.120F, 0.000F, 0.000F));
        PartDefinition ear_r = head.addOrReplaceChild("ear_r", CubeListBuilder.create()
                .texOffs(244, 66).addBox(-2.000F, -5.000F, -1.000F, 3.000F, 5.000F, 2.000F),
                PartPose.offsetAndRotation(-6.000F, -5.000F, -2.000F, 0.000F, 0.000F, -0.350F));
        PartDefinition ear_l = head.addOrReplaceChild("ear_l", CubeListBuilder.create()
                .texOffs(0, 79).addBox(-1.000F, -5.000F, -1.000F, 3.000F, 5.000F, 2.000F),
                PartPose.offsetAndRotation(6.000F, -5.000F, -2.000F, 0.000F, 0.000F, 0.350F));
        PartDefinition horn = head.addOrReplaceChild("horn", CubeListBuilder.create()
                .texOffs(72, 66).addBox(-2.000F, -7.000F, -2.000F, 4.000F, 7.000F, 4.000F)
                .texOffs(218, 66).addBox(-1.000F, -12.000F, -2.000F, 3.000F, 5.000F, 3.000F)
                .texOffs(18, 79).addBox(-1.000F, -16.000F, -2.000F, 2.000F, 4.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, -14.000F, 0.350F, 0.000F, 0.000F));
        PartDefinition horn2 = head.addOrReplaceChild("horn2", CubeListBuilder.create()
                .texOffs(10, 79).addBox(-1.000F, -5.000F, -1.000F, 2.000F, 5.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, -10.000F, 0.250F, 0.000F, 0.000F));
        PartDefinition leg_fr = mesh.getRoot().addOrReplaceChild("leg_fr", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-4.000F, 0.000F, -4.000F, 8.000F, 10.000F, 8.000F)
                .texOffs(88, 66).addBox(-3.000F, 10.000F, -3.000F, 6.000F, 5.000F, 6.000F),
                PartPose.offsetAndRotation(-6.000F, 9.000F, -9.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition leg_fl = mesh.getRoot().addOrReplaceChild("leg_fl", CubeListBuilder.create()
                .texOffs(32, 48).addBox(-4.000F, 0.000F, -4.000F, 8.000F, 10.000F, 8.000F)
                .texOffs(112, 66).addBox(-3.000F, 10.000F, -3.000F, 6.000F, 5.000F, 6.000F),
                PartPose.offsetAndRotation(6.000F, 9.000F, -9.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition leg_br = mesh.getRoot().addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(64, 48).addBox(-4.000F, 0.000F, -4.000F, 8.000F, 10.000F, 8.000F)
                .texOffs(136, 66).addBox(-3.000F, 10.000F, -3.000F, 6.000F, 5.000F, 6.000F),
                PartPose.offsetAndRotation(-6.000F, 9.000F, 11.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition leg_bl = mesh.getRoot().addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(96, 48).addBox(-4.000F, 0.000F, -4.000F, 8.000F, 10.000F, 8.000F)
                .texOffs(160, 66).addBox(-3.000F, 10.000F, -3.000F, 6.000F, 5.000F, 6.000F),
                PartPose.offsetAndRotation(6.000F, 9.000F, 11.000F, 0.000F, 0.000F, 0.000F));

        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public void setupAnim(DemonRenderState state) {
        super.setupAnim(state);
        float move = Math.min(1.0F, state.walkAnimationSpeed);
        float swing = Mth.cos(state.walkAnimationPos * 0.55F) * move;
        look(head, state, 0.4F);
        leg_fr.xRot += swing * 0.8F; leg_bl.xRot += swing * 0.8F;
        leg_fl.xRot -= swing * 0.8F; leg_br.xRot -= swing * 0.8F;
        tail.zRot += Mth.sin(state.ageInTicks * 0.09F) * 0.2F;
        ear_r.zRot += Mth.sin(state.ageInTicks * 0.05F) * 0.08F;
        ear_l.zRot -= Mth.sin(state.ageInTicks * 0.05F) * 0.08F;
        if (state.aggressive) {
            head.xRot += 0.45F;
        }
    }
}
