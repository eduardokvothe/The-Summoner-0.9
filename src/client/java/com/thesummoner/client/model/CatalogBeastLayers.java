package com.thesummoner.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Geometria de parte dos demonios do catalogo. A animacao fica em CatalogDemonModel. */
final class CatalogBeastLayers {

    static LayerDefinition barkling(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.000F, -4.000F, -7.000F, 8.000F, 7.000F, 8.000F)
                        .texOffs(66, 0).addBox(-3.000F, -3.000F, 1.000F, 6.000F, 5.000F, 6.000F)
                        .texOffs(32, 0).addBox(-3.000F, 2.000F, -6.000F, 6.000F, 1.000F, 11.000F),
                PartPose.offsetAndRotation(0.000F, 16.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-3.000F, -3.000F, -5.000F, 6.000F, 5.000F, 5.000F)
                        .texOffs(62, 15).addBox(-2.000F, -1.000F, -9.000F, 4.000F, 2.000F, 4.000F)
                        .texOffs(94, 22).addBox(-2.000F, 1.000F, -8.000F, 4.000F, 1.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, -1.000F, -7.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n2 = n1.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(108, 22).addBox(-1.000F, -2.000F, -1.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(2.000F, -3.000F, -2.000F, -0.200F, 0.000F, 0.500F));
        n2.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(124, 22).addBox(-0.500F, -2.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -1.500F, 0.000F, -0.200F, 0.000F, 0.400F));
        PartDefinition n3 = n1.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(116, 22).addBox(-1.000F, -2.000F, -1.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(-2.000F, -3.000F, -2.000F, -0.200F, 0.000F, -0.500F));
        n3.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(0, 28).addBox(-0.500F, -2.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -1.500F, 0.000F, -0.200F, 0.000F, -0.400F));
        n0.addOrReplaceChild("extra_l", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_r", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n4 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(112, 0).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, 7.000F, -0.200F, 0.000F, 0.000F));
        PartDefinition n5 = n4.addOrReplaceChild("p13", CubeListBuilder.create()
                        .texOffs(78, 15).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, 0.180F, 0.000F, 0.000F));
        PartDefinition n6 = n5.addOrReplaceChild("p14", CubeListBuilder.create()
                        .texOffs(66, 22).addBox(-0.500F, -0.500F, 0.000F, 1.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, 0.180F, 0.000F, 0.000F));
        n6.addOrReplaceChild("p15", CubeListBuilder.create()
                        .texOffs(0, 15).addBox(-0.500F, -2.000F, -1.000F, 1.000F, 4.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p1", CubeListBuilder.create()
                        .texOffs(90, 15).addBox(-0.500F, -4.000F, -1.000F, 1.000F, 4.000F, 2.000F)
                        .texOffs(4, 28).addBox(-0.500F, -5.000F, 0.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -4.000F, -5.000F, -0.450F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(8, 15).addBox(-0.500F, -5.000F, -1.000F, 1.000F, 5.000F, 2.000F)
                        .texOffs(8, 28).addBox(-0.500F, -6.000F, 0.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -4.000F, -2.000F, -0.450F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(96, 15).addBox(-0.500F, -4.000F, -1.000F, 1.000F, 4.000F, 2.000F)
                        .texOffs(12, 28).addBox(-0.500F, -5.000F, 0.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -4.000F, 1.000F, -0.450F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(76, 22).addBox(-0.500F, -3.000F, -1.000F, 1.000F, 3.000F, 2.000F)
                        .texOffs(16, 28).addBox(-0.500F, -4.000F, 0.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -4.000F, 4.000F, -0.450F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(82, 22).addBox(-0.500F, -3.000F, -1.000F, 1.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(3.000F, -3.000F, -3.000F, -0.400F, 0.000F, 0.550F));
        n0.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(88, 22).addBox(-0.500F, -3.000F, -1.000F, 1.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(-3.000F, -3.000F, -3.000F, -0.400F, 0.000F, -0.550F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(14, 15).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(102, 15).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(110, 15).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(3.500F, 17.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(26, 15).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(0, 22).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(8, 22).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(-3.500F, 17.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(38, 15).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(22, 22).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(30, 22).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(3.500F, 17.000F, 5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(50, 15).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(44, 22).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(52, 22).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(-3.500F, 17.000F, 5.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition arach(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-3.000F, -2.000F, -5.000F, 6.000F, 4.000F, 7.000F)
                        .texOffs(48, 19).addBox(-4.000F, -3.000F, -4.000F, 8.000F, 1.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 16.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-3.000F, -2.000F, -4.000F, 6.000F, 4.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(74, 19).addBox(-1.000F, 0.000F, -1.000F, 2.000F, 3.000F, 2.000F)
                        .texOffs(98, 27).addBox(-0.500F, 3.000F, -1.000F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(1.500F, 2.000F, -4.000F, -0.350F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(82, 19).addBox(-1.000F, 0.000F, -1.000F, 2.000F, 3.000F, 2.000F)
                        .texOffs(102, 27).addBox(-0.500F, 3.000F, -1.000F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-1.500F, 2.000F, -4.000F, -0.350F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(90, 19).addBox(-0.500F, -0.500F, -4.000F, 1.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(3.000F, 1.000F, -3.000F, 0.300F, -0.350F, 0.000F));
        n1.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(100, 19).addBox(-0.500F, -0.500F, -4.000F, 1.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(-3.000F, 1.000F, -3.000F, 0.300F, 0.350F, 0.000F));
        PartDefinition n2 = n0.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(110, 19).addBox(0.000F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(3.000F, 0.000F, -1.000F, 0.000F, 0.120F, -0.450F));
        n2.addOrReplaceChild("p12", CubeListBuilder.create()
                        .texOffs(66, 0).addBox(-1.000F, 0.000F, -1.000F, 2.000F, 9.000F, 2.000F)
                        .texOffs(106, 27).addBox(-0.500F, 9.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(7.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.300F));
        PartDefinition n3 = n0.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(0, 27).addBox(-7.000F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(-3.000F, 0.000F, -1.000F, 0.000F, -0.120F, 0.450F));
        n3.addOrReplaceChild("p13", CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-1.000F, 0.000F, -1.000F, 2.000F, 9.000F, 2.000F)
                        .texOffs(110, 27).addBox(-0.500F, 9.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-7.000F, 0.000F, 0.000F, 0.000F, 0.000F, -0.300F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n4 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(18, 27).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 12.000F, -0.300F, 0.000F, 0.000F));
        n4.addOrReplaceChild("p14", CubeListBuilder.create()
                        .texOffs(114, 27).addBox(-0.500F, -0.500F, 0.000F, 1.000F, 1.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 1.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p1", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.000F, -5.000F, 0.000F, 10.000F, 9.000F, 10.000F)
                        .texOffs(20, 19).addBox(-4.000F, -6.000F, 2.000F, 8.000F, 1.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, -1.000F, 2.000F, 0.180F, 0.000F, 0.000F));
        PartDefinition n5 = root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(26, 27).addBox(0.000F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(3.000F, 16.000F, -3.000F, 0.000F, 0.550F, -0.450F));
        n5.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-1.000F, 0.000F, -1.000F, 2.000F, 9.000F, 2.000F)
                        .texOffs(120, 27).addBox(-0.500F, 9.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(7.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.300F));
        PartDefinition n6 = root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(44, 27).addBox(-7.000F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(-3.000F, 16.000F, -3.000F, 0.000F, -0.550F, 0.450F));
        n6.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-1.000F, 0.000F, -1.000F, 2.000F, 9.000F, 2.000F)
                        .texOffs(124, 27).addBox(-0.500F, 9.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-7.000F, 0.000F, 0.000F, 0.000F, 0.000F, -0.300F));
        PartDefinition n7 = root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(62, 27).addBox(0.000F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(3.000F, 16.000F, 1.000F, 0.000F, -0.600F, -0.450F));
        n7.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(98, 0).addBox(-1.000F, 0.000F, -1.000F, 2.000F, 9.000F, 2.000F)
                        .texOffs(0, 31).addBox(-0.500F, 9.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(7.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.300F));
        PartDefinition n8 = root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(80, 27).addBox(-7.000F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(-3.000F, 16.000F, 1.000F, 0.000F, 0.600F, 0.450F));
        n8.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(106, 0).addBox(-1.000F, 0.000F, -1.000F, 2.000F, 9.000F, 2.000F)
                        .texOffs(4, 31).addBox(-0.500F, 9.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-7.000F, 0.000F, 0.000F, 0.000F, 0.000F, -0.300F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition kamaitachi(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-3.000F, -3.000F, -7.000F, 6.000F, 5.000F, 6.000F)
                        .texOffs(56, 0).addBox(-2.000F, -2.500F, -1.000F, 4.000F, 4.000F, 6.000F)
                        .texOffs(76, 0).addBox(-3.000F, -3.000F, 5.000F, 6.000F, 5.000F, 4.000F)
                        .texOffs(0, 0).addBox(-2.000F, 1.000F, -7.000F, 4.000F, 1.000F, 12.000F),
                PartPose.offsetAndRotation(0.000F, 17.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(96, 0).addBox(-2.500F, -3.000F, -4.000F, 5.000F, 4.000F, 4.000F)
                        .texOffs(12, 21).addBox(-1.500F, -1.000F, -7.000F, 3.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, -7.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(98, 21).addBox(-1.000F, -3.000F, -0.500F, 2.000F, 3.000F, 1.000F)
                        .texOffs(74, 28).addBox(-0.500F, -4.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(2.000F, -3.000F, -1.000F, 0.000F, 0.000F, 0.300F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(104, 21).addBox(-1.000F, -3.000F, -0.500F, 2.000F, 3.000F, 1.000F)
                        .texOffs(78, 28).addBox(-0.500F, -4.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(-2.000F, -3.000F, -1.000F, 0.000F, 0.000F, -0.300F));
        n1.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(30, 28).addBox(0.000F, 0.000F, 0.000F, 2.000F, 0.000F, 3.000F),
                PartPose.offsetAndRotation(2.500F, 0.000F, -4.000F, 0.000F, -0.300F, 0.000F));
        n1.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(40, 28).addBox(-2.000F, 0.000F, 0.000F, 2.000F, 0.000F, 3.000F),
                PartPose.offsetAndRotation(-2.500F, 0.000F, -4.000F, 0.000F, 0.300F, 0.000F));
        n0.addOrReplaceChild("extra_l", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_r", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n2 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(0, 13).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, 9.000F, -0.550F, 0.000F, 0.000F));
        PartDefinition n3 = n2.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(64, 13).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, 0.300F, 0.000F, 0.000F));
        PartDefinition n4 = n3.addOrReplaceChild("p12", CubeListBuilder.create()
                        .texOffs(24, 21).addBox(-0.500F, -0.500F, 0.000F, 1.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, 0.300F, 0.000F, 0.000F));
        n4.addOrReplaceChild("p13", CubeListBuilder.create()
                        .texOffs(78, 13).addBox(-0.500F, -3.000F, -1.000F, 1.000F, 5.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.000F, 0.500F, 0.000F, 0.000F));
        PartDefinition n5 = root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(16, 13).addBox(-1.500F, -2.000F, -1.500F, 3.000F, 5.000F, 3.000F)
                        .texOffs(34, 21).addBox(-1.000F, 2.000F, -1.000F, 2.000F, 3.000F, 2.000F)
                        .texOffs(110, 21).addBox(-1.000F, 4.000F, -2.000F, 2.000F, 1.000F, 3.000F),
                PartPose.offsetAndRotation(3.000F, 19.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        n5.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(84, 13).addBox(-0.500F, -1.000F, -5.000F, 1.000F, 2.000F, 5.000F)
                        .texOffs(42, 21).addBox(-0.500F, -2.000F, -7.000F, 1.000F, 2.000F, 3.000F)
                        .texOffs(50, 28).addBox(-0.500F, -3.000F, -8.000F, 1.000F, 1.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 3.000F, -1.000F, 0.120F, 0.000F, 0.000F));
        PartDefinition n6 = root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(28, 13).addBox(-1.500F, -2.000F, -1.500F, 3.000F, 5.000F, 3.000F)
                        .texOffs(50, 21).addBox(-1.000F, 2.000F, -1.000F, 2.000F, 3.000F, 2.000F)
                        .texOffs(0, 28).addBox(-1.000F, 4.000F, -2.000F, 2.000F, 1.000F, 3.000F),
                PartPose.offsetAndRotation(-3.000F, 19.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        n6.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(96, 13).addBox(-0.500F, -1.000F, -5.000F, 1.000F, 2.000F, 5.000F)
                        .texOffs(58, 21).addBox(-0.500F, -2.000F, -7.000F, 1.000F, 2.000F, 3.000F)
                        .texOffs(56, 28).addBox(-0.500F, -3.000F, -8.000F, 1.000F, 1.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 3.000F, -1.000F, 0.120F, 0.000F, 0.000F));
        PartDefinition n7 = root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(40, 13).addBox(-1.500F, -2.000F, -1.500F, 3.000F, 5.000F, 3.000F)
                        .texOffs(66, 21).addBox(-1.000F, 2.000F, -1.000F, 2.000F, 3.000F, 2.000F)
                        .texOffs(10, 28).addBox(-1.000F, 4.000F, -2.000F, 2.000F, 1.000F, 3.000F),
                PartPose.offsetAndRotation(3.000F, 19.000F, 6.000F, 0.000F, 0.000F, 0.000F));
        n7.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(108, 13).addBox(-0.500F, -1.000F, -5.000F, 1.000F, 2.000F, 5.000F)
                        .texOffs(74, 21).addBox(-0.500F, -2.000F, -7.000F, 1.000F, 2.000F, 3.000F)
                        .texOffs(62, 28).addBox(-0.500F, -3.000F, -8.000F, 1.000F, 1.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 3.000F, -1.000F, 0.120F, 0.000F, 0.000F));
        PartDefinition n8 = root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(52, 13).addBox(-1.500F, -2.000F, -1.500F, 3.000F, 5.000F, 3.000F)
                        .texOffs(82, 21).addBox(-1.000F, 2.000F, -1.000F, 2.000F, 3.000F, 2.000F)
                        .texOffs(20, 28).addBox(-1.000F, 4.000F, -2.000F, 2.000F, 1.000F, 3.000F),
                PartPose.offsetAndRotation(-3.000F, 19.000F, 6.000F, 0.000F, 0.000F, 0.000F));
        n8.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(0, 21).addBox(-0.500F, -1.000F, -5.000F, 1.000F, 2.000F, 5.000F)
                        .texOffs(90, 21).addBox(-0.500F, -2.000F, -7.000F, 1.000F, 2.000F, 3.000F)
                        .texOffs(68, 28).addBox(-0.500F, -3.000F, -8.000F, 1.000F, 1.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 3.000F, -1.000F, 0.120F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition raiju(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.500F, -3.500F, -6.000F, 7.000F, 7.000F, 7.000F)
                        .texOffs(28, 0).addBox(-3.000F, -3.000F, 1.000F, 6.000F, 5.000F, 5.000F)
                        .texOffs(50, 0).addBox(-2.000F, 2.000F, -5.000F, 4.000F, 1.000F, 9.000F),
                PartPose.offsetAndRotation(0.000F, 16.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(76, 0).addBox(-3.000F, -3.000F, -5.000F, 6.000F, 5.000F, 5.000F)
                        .texOffs(44, 22).addBox(-1.500F, -0.500F, -8.000F, 3.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, -6.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(56, 22).addBox(-1.000F, -4.000F, -0.500F, 2.000F, 4.000F, 1.000F)
                        .texOffs(110, 22).addBox(-0.500F, -6.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(2.500F, -3.000F, -2.000F, -0.300F, 0.000F, 0.450F));
        n1.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(62, 22).addBox(-1.000F, -4.000F, -0.500F, 2.000F, 4.000F, 1.000F)
                        .texOffs(114, 22).addBox(-0.500F, -6.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-2.500F, -3.000F, -2.000F, -0.300F, 0.000F, -0.450F));
        n0.addOrReplaceChild("extra_l", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_r", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n2 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(0, 14).addBox(-2.000F, -2.000F, 0.000F, 4.000F, 4.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, 6.000F, -0.750F, 0.000F, 0.000F));
        PartDefinition n3 = n2.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(98, 0).addBox(-2.500F, -2.500F, 0.000F, 5.000F, 5.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, 0.120F, 0.000F, 0.000F));
        PartDefinition n4 = n3.addOrReplaceChild("p12", CubeListBuilder.create()
                        .texOffs(16, 14).addBox(-2.000F, -2.000F, 0.000F, 4.000F, 4.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, 0.120F, 0.000F, 0.000F));
        PartDefinition n5 = n4.addOrReplaceChild("p13", CubeListBuilder.create()
                        .texOffs(68, 22).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 2.500F, 0.120F, 0.000F, 0.000F));
        n5.addOrReplaceChild("p14", CubeListBuilder.create()
                        .texOffs(86, 22).addBox(-0.500F, -0.500F, 0.000F, 1.000F, 1.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 2.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p1", CubeListBuilder.create()
                        .texOffs(94, 22).addBox(-0.500F, -3.000F, 0.000F, 1.000F, 3.000F, 1.000F)
                        .texOffs(118, 22).addBox(-0.500F, -5.000F, 1.000F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(1.000F, -3.500F, -4.000F, -0.550F, 0.000F, 0.350F));
        n0.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(98, 22).addBox(-0.500F, -3.000F, 0.000F, 1.000F, 3.000F, 1.000F)
                        .texOffs(122, 22).addBox(-0.500F, -5.000F, 1.000F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-1.000F, -3.500F, -4.000F, -0.550F, 0.000F, -0.350F));
        n0.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(78, 22).addBox(-0.500F, -4.000F, 0.000F, 1.000F, 4.000F, 1.000F)
                        .texOffs(0, 28).addBox(-0.500F, -6.000F, 1.000F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(1.000F, -3.500F, -1.000F, -0.550F, 0.000F, 0.350F));
        n0.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(82, 22).addBox(-0.500F, -4.000F, 0.000F, 1.000F, 4.000F, 1.000F)
                        .texOffs(4, 28).addBox(-0.500F, -6.000F, 1.000F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-1.000F, -3.500F, -1.000F, -0.550F, 0.000F, -0.350F));
        n0.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(102, 22).addBox(-0.500F, -3.000F, 0.000F, 1.000F, 3.000F, 1.000F)
                        .texOffs(8, 28).addBox(-0.500F, -5.000F, 1.000F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(1.000F, -3.500F, 2.000F, -0.550F, 0.000F, 0.350F));
        n0.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(106, 22).addBox(-0.500F, -3.000F, 0.000F, 1.000F, 3.000F, 1.000F)
                        .texOffs(12, 28).addBox(-0.500F, -5.000F, 1.000F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-1.000F, -3.500F, 2.000F, -0.550F, 0.000F, -0.350F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(30, 14).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(78, 14).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(86, 14).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(3.000F, 17.000F, -4.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(42, 14).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(100, 14).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(108, 14).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(-3.000F, 17.000F, -4.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(54, 14).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(0, 22).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(8, 22).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(3.000F, 17.000F, 4.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(66, 14).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(22, 22).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(30, 22).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(-3.000F, 17.000F, 4.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition felid(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.500F, -4.000F, -8.000F, 9.000F, 8.000F, 8.000F)
                        .texOffs(100, 0).addBox(-3.500F, -3.500F, 0.000F, 7.000F, 6.000F, 5.000F)
                        .texOffs(34, 0).addBox(-4.000F, -4.000F, 5.000F, 8.000F, 7.000F, 5.000F)
                        .texOffs(36, 27).addBox(-2.000F, -5.000F, -7.000F, 4.000F, 1.000F, 6.000F)
                        .texOffs(64, 16).addBox(-3.000F, 3.000F, -7.000F, 6.000F, 1.000F, 7.000F),
                PartPose.offsetAndRotation(0.000F, 13.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-3.500F, -3.000F, -5.000F, 7.000F, 6.000F, 5.000F)
                        .texOffs(66, 35).addBox(-2.000F, 0.000F, -7.000F, 4.000F, 3.000F, 2.000F)
                        .texOffs(18, 35).addBox(-4.500F, 0.000F, -3.000F, 9.000F, 3.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, -3.000F, -8.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(88, 35).addBox(-1.500F, -3.000F, -0.500F, 3.000F, 3.000F, 1.000F)
                        .texOffs(112, 35).addBox(-0.500F, -4.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(2.500F, -3.000F, -2.000F, 0.000F, 0.000F, 0.300F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(96, 35).addBox(-1.500F, -3.000F, -0.500F, 3.000F, 3.000F, 1.000F)
                        .texOffs(116, 35).addBox(-0.500F, -4.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(-2.500F, -3.000F, -2.000F, 0.000F, 0.000F, -0.300F));
        n1.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(104, 35).addBox(-0.500F, 0.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(1.500F, 3.000F, -6.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(108, 35).addBox(-0.500F, 0.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-1.500F, 3.000F, -6.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_l", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_r", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n2 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(90, 16).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, -3.000F, 9.000F, -0.350F, 0.000F, 0.000F));
        PartDefinition n3 = n2.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(56, 27).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 5.500F, 0.320F, 0.000F, 0.000F));
        PartDefinition n4 = n3.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(42, 35).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, 0.320F, 0.000F, 0.000F));
        PartDefinition n5 = n4.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(78, 35).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, 0.320F, 0.000F, 0.000F));
        n5.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(54, 35).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 2.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 7.000F, 5.000F)
                        .texOffs(106, 16).addBox(-1.500F, 5.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(70, 27).addBox(-2.000F, 9.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(4.000F, 13.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(80, 0).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 7.000F, 5.000F)
                        .texOffs(0, 27).addBox(-1.500F, 5.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(88, 27).addBox(-2.000F, 9.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(-4.000F, 13.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(24, 16).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 6.000F, 5.000F)
                        .texOffs(12, 27).addBox(-1.500F, 4.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(106, 27).addBox(-2.000F, 8.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(3.500F, 14.000F, 7.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(44, 16).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 6.000F, 5.000F)
                        .texOffs(24, 27).addBox(-1.500F, 4.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(0, 35).addBox(-2.000F, 8.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(-3.500F, 14.000F, 7.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition anubid(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.000F, 0.000F, -3.000F, 10.000F, 6.000F, 6.000F)
                        .texOffs(92, 12).addBox(-3.000F, 6.000F, -2.000F, 6.000F, 4.000F, 4.000F)
                        .texOffs(40, 22).addBox(-4.000F, 9.000F, -2.500F, 8.000F, 2.000F, 5.000F)
                        .texOffs(66, 22).addBox(-2.000F, 11.000F, -3.000F, 4.000F, 6.000F, 1.000F)
                        .texOffs(16, 12).addBox(-5.000F, -1.000F, -3.500F, 10.000F, 2.000F, 7.000F),
                PartPose.offsetAndRotation(0.000F, 3.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-3.000F, -6.000F, -3.000F, 6.000F, 6.000F, 5.000F)
                        .texOffs(50, 12).addBox(-1.500F, -3.000F, -9.000F, 3.000F, 3.000F, 6.000F)
                        .texOffs(76, 22).addBox(-4.000F, -7.000F, -2.000F, 8.000F, 2.000F, 5.000F)
                        .texOffs(86, 0).addBox(-4.500F, -5.000F, 0.000F, 2.000F, 8.000F, 3.000F)
                        .texOffs(96, 0).addBox(2.500F, -5.000F, 0.000F, 2.000F, 8.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, -1.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(96, 30).addBox(-1.500F, -3.000F, -0.500F, 3.000F, 3.000F, 1.000F)
                        .texOffs(120, 30).addBox(-1.000F, -5.000F, -0.500F, 2.000F, 2.000F, 1.000F)
                        .texOffs(6, 37).addBox(-0.500F, -6.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(2.000F, -7.000F, 0.000F, 0.000F, 0.000F, 0.180F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(104, 30).addBox(-1.500F, -3.000F, -0.500F, 3.000F, 3.000F, 1.000F)
                        .texOffs(0, 37).addBox(-1.000F, -5.000F, -0.500F, 2.000F, 2.000F, 1.000F)
                        .texOffs(10, 37).addBox(-0.500F, -6.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(-2.000F, -7.000F, 0.000F, 0.000F, 0.000F, -0.180F));
        n0.addOrReplaceChild("extra_l", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_r", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n2 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(40, 30).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 9.000F, 3.000F, -0.900F, 0.000F, 0.000F));
        PartDefinition n3 = n2.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(52, 30).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, 0.300F, 0.000F, 0.000F));
        n3.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(112, 30).addBox(-0.500F, -0.500F, 0.000F, 1.000F, 1.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, 0.300F, 0.000F, 0.000F));
        PartDefinition n4 = root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-2.000F, -2.000F, -2.000F, 4.000F, 8.000F, 4.000F)
                        .texOffs(64, 30).addBox(-2.000F, 3.000F, -2.000F, 4.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(6.500F, 5.000F, 0.000F, 0.000F, 0.000F, -0.100F));
        n4.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(68, 12).addBox(-1.500F, 0.000F, -1.500F, 3.000F, 6.000F, 3.000F)
                        .texOffs(102, 22).addBox(-2.000F, 6.000F, -2.000F, 4.000F, 3.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 6.000F, 0.000F, -0.250F, 0.000F, 0.000F));
        PartDefinition n5 = root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-2.000F, -2.000F, -2.000F, 4.000F, 8.000F, 4.000F)
                        .texOffs(80, 30).addBox(-2.000F, 3.000F, -2.000F, 4.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(-6.500F, 5.000F, 0.000F, 0.000F, 0.000F, 0.100F));
        n5.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(80, 12).addBox(-1.500F, 0.000F, -1.500F, 3.000F, 6.000F, 3.000F)
                        .texOffs(0, 30).addBox(-2.000F, 6.000F, -2.000F, 4.000F, 3.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 6.000F, 0.000F, -0.250F, 0.000F, 0.000F));
        PartDefinition n6 = root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(106, 0).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 6.000F, 4.000F),
                PartPose.offsetAndRotation(2.500F, 14.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n6.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(16, 30).addBox(-1.500F, 0.000F, -0.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(0, 22).addBox(-2.000F, 4.000F, -3.000F, 4.000F, 2.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 4.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n7 = root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(0, 12).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 6.000F, 4.000F),
                PartPose.offsetAndRotation(-2.500F, 14.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n7.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(28, 30).addBox(-1.500F, 0.000F, -0.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(20, 22).addBox(-2.000F, 4.000F, -3.000F, 4.000F, 2.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 4.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition lycan(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.000F, -2.000F, -4.000F, 12.000F, 8.000F, 8.000F)
                        .texOffs(80, 0).addBox(-4.000F, 6.000F, -3.000F, 8.000F, 6.000F, 6.000F)
                        .texOffs(0, 28).addBox(-5.000F, -4.000F, -1.000F, 10.000F, 3.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 6.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-3.500F, -6.000F, -5.000F, 7.000F, 6.000F, 6.000F)
                        .texOffs(52, 37).addBox(-2.000F, -3.000F, -10.000F, 4.000F, 2.000F, 5.000F)
                        .texOffs(0, 45).addBox(-2.000F, 0.000F, -9.000F, 4.000F, 1.000F, 4.000F)
                        .texOffs(70, 37).addBox(-5.000F, -2.000F, -3.000F, 10.000F, 4.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, -3.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(16, 45).addBox(-1.500F, -4.000F, -0.500F, 3.000F, 4.000F, 1.000F)
                        .texOffs(48, 45).addBox(-0.500F, -5.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(2.500F, -6.000F, -1.000F, 0.000F, 0.000F, 0.250F));
        n1.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(24, 45).addBox(-1.500F, -4.000F, -0.500F, 3.000F, 4.000F, 1.000F)
                        .texOffs(52, 45).addBox(-0.500F, -5.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(-2.500F, -6.000F, -1.000F, 0.000F, 0.000F, -0.250F));
        n0.addOrReplaceChild("extra_l", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_r", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n2 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(96, 37).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 9.000F, 3.000F, -0.800F, 0.000F, 0.000F));
        PartDefinition n3 = n2.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(32, 28).addBox(-2.000F, -2.000F, 0.000F, 4.000F, 4.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, 0.150F, 0.000F, 0.000F));
        n3.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(110, 37).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, 0.150F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p1", CubeListBuilder.create()
                        .texOffs(32, 45).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(4.000F, -3.000F, 2.000F, -0.500F, 0.000F, 0.400F));
        n0.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(40, 45).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(-4.000F, -3.000F, 2.000F, -0.500F, 0.000F, -0.400F));
        PartDefinition n4 = root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-2.500F, -2.000F, -2.500F, 5.000F, 8.000F, 5.000F),
                PartPose.offsetAndRotation(8.000F, 8.000F, 0.000F, 0.000F, 0.000F, -0.100F));
        n4.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(66, 16).addBox(-2.000F, 0.000F, -2.000F, 4.000F, 6.000F, 4.000F)
                        .texOffs(98, 28).addBox(-2.500F, 6.000F, -2.500F, 5.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 6.000F, 0.000F, -0.250F, 0.000F, 0.000F));
        PartDefinition n5 = root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-2.500F, -2.000F, -2.500F, 5.000F, 8.000F, 5.000F),
                PartPose.offsetAndRotation(-8.000F, 8.000F, 0.000F, 0.000F, 0.000F, 0.100F));
        n5.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(82, 16).addBox(-2.000F, 0.000F, -2.000F, 4.000F, 6.000F, 4.000F)
                        .texOffs(0, 37).addBox(-2.500F, 6.000F, -2.500F, 5.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 6.000F, 0.000F, -0.250F, 0.000F, 0.000F));
        PartDefinition n6 = root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(26, 16).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 7.000F, 5.000F),
                PartPose.offsetAndRotation(3.000F, 13.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n6.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(20, 37).addBox(-2.000F, 0.000F, -1.000F, 4.000F, 4.000F, 4.000F)
                        .texOffs(50, 28).addBox(-2.500F, 4.000F, -3.500F, 5.000F, 2.000F, 7.000F),
                PartPose.offsetAndRotation(0.000F, 5.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n7 = root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(46, 16).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 7.000F, 5.000F),
                PartPose.offsetAndRotation(-3.000F, 13.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n7.addOrReplaceChild("p12", CubeListBuilder.create()
                        .texOffs(36, 37).addBox(-2.000F, 0.000F, -1.000F, 4.000F, 4.000F, 4.000F)
                        .texOffs(74, 28).addBox(-2.500F, 4.000F, -3.500F, 5.000F, 2.000F, 7.000F),
                PartPose.offsetAndRotation(0.000F, 5.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition caladrius(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.500F, -3.000F, -5.000F, 7.000F, 7.000F, 9.000F)
                        .texOffs(64, 27).addBox(-2.500F, -2.000F, 4.000F, 5.000F, 4.000F, 3.000F)
                        .texOffs(80, 16).addBox(-2.500F, 1.000F, -6.000F, 5.000F, 4.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 14.000F, 0.000F, -0.300F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-1.500F, -7.000F, -2.000F, 3.000F, 8.000F, 3.000F)
                        .texOffs(60, 16).addBox(-2.500F, -10.000F, -4.000F, 5.000F, 4.000F, 5.000F)
                        .texOffs(80, 27).addBox(-1.000F, -8.000F, -8.000F, 2.000F, 2.000F, 4.000F)
                        .texOffs(48, 41).addBox(-0.500F, -6.000F, -8.000F, 1.000F, 1.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, -5.000F, 0.300F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(52, 35).addBox(-0.500F, -4.000F, 0.000F, 1.000F, 4.000F, 1.000F)
                        .texOffs(112, 35).addBox(-0.500F, -6.000F, 1.000F, 1.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(0.500F, -10.000F, 0.000F, -0.600F, 0.000F, 0.350F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(56, 35).addBox(-0.500F, -4.000F, 0.000F, 1.000F, 4.000F, 1.000F)
                        .texOffs(118, 35).addBox(-0.500F, -6.000F, 1.000F, 1.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(-0.500F, -10.000F, 0.000F, -0.600F, 0.000F, -0.350F));
        PartDefinition n2 = n0.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(60, 35).addBox(0.000F, -1.000F, -2.000F, 8.000F, 2.000F, 3.000F)
                        .texOffs(0, 27).addBox(0.000F, 0.000F, -1.000F, 8.000F, 0.000F, 8.000F),
                PartPose.offsetAndRotation(3.000F, -2.000F, -2.000F, 0.000F, 0.000F, 0.000F));
        n2.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(54, 41).addBox(0.000F, -1.000F, -2.000F, 8.000F, 1.000F, 2.000F)
                        .texOffs(92, 27).addBox(0.000F, 0.000F, -1.000F, 8.000F, 0.000F, 6.000F),
                PartPose.offsetAndRotation(8.000F, 0.000F, 0.000F, 0.000F, -0.220F, 0.120F));
        PartDefinition n3 = n0.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(82, 35).addBox(-8.000F, -1.000F, -2.000F, 8.000F, 2.000F, 3.000F)
                        .texOffs(32, 27).addBox(-8.000F, 0.000F, -1.000F, 8.000F, 0.000F, 8.000F),
                PartPose.offsetAndRotation(-3.000F, -2.000F, -2.000F, 0.000F, 0.000F, 0.000F));
        n3.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(74, 41).addBox(-8.000F, -1.000F, -2.000F, 8.000F, 1.000F, 2.000F)
                        .texOffs(0, 35).addBox(-8.000F, 0.000F, -1.000F, 8.000F, 0.000F, 6.000F),
                PartPose.offsetAndRotation(-8.000F, 0.000F, 0.000F, 0.000F, 0.220F, -0.120F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n4 = n0.addOrReplaceChild("tail", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 6.000F, 0.350F, 0.000F, 0.000F));
        n4.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(12, 16).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 0.000F, 10.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, -0.280F, 0.000F));
        n4.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 0.000F, 12.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, -0.140F, 0.000F));
        n4.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 0.000F, 14.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n4.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(92, 0).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 0.000F, 12.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.140F, 0.000F));
        n4.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(36, 16).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 0.000F, 10.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.280F, 0.000F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(28, 35).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 3.000F, 3.000F)
                        .texOffs(104, 35).addBox(-0.500F, 2.000F, -0.500F, 1.000F, 4.000F, 1.000F)
                        .texOffs(0, 41).addBox(-1.500F, 6.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(8, 41).addBox(0.500F, 6.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(16, 41).addBox(-0.500F, 6.000F, 0.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(94, 41).addBox(-1.500F, 6.000F, -4.000F, 1.000F, 1.000F, 1.000F)
                        .texOffs(98, 41).addBox(0.500F, 6.000F, -4.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(2.000F, 17.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(40, 35).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 3.000F, 3.000F)
                        .texOffs(108, 35).addBox(-0.500F, 2.000F, -0.500F, 1.000F, 4.000F, 1.000F)
                        .texOffs(24, 41).addBox(-1.500F, 6.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(32, 41).addBox(0.500F, 6.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(40, 41).addBox(-0.500F, 6.000F, 0.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(102, 41).addBox(-1.500F, 6.000F, -4.000F, 1.000F, 1.000F, 1.000F)
                        .texOffs(106, 41).addBox(0.500F, 6.000F, -4.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(-2.000F, 17.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private CatalogBeastLayers() {
    }
}
