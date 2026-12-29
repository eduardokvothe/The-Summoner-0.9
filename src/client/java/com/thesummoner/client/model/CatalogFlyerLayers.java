package com.thesummoner.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Geometria de parte dos demonios do catalogo. A animacao fica em CatalogDemonModel. */
final class CatalogFlyerLayers {

    static LayerDefinition gryphowl(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.500F, -3.500F, -6.000F, 7.000F, 7.000F, 7.000F)
                        .texOffs(58, 0).addBox(-3.000F, -3.000F, 1.000F, 6.000F, 5.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 15.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-4.500F, -6.000F, -5.000F, 9.000F, 8.000F, 6.000F)
                        .texOffs(40, 29).addBox(-1.000F, -2.000F, -6.500F, 2.000F, 2.000F, 2.000F)
                        .texOffs(36, 34).addBox(-0.500F, 0.000F, -6.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -3.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(48, 29).addBox(-1.500F, -3.000F, -0.500F, 3.000F, 3.000F, 1.000F)
                        .texOffs(40, 34).addBox(-0.500F, -4.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(3.500F, -6.000F, -2.000F, 0.000F, 0.000F, 0.450F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(56, 29).addBox(-1.500F, -3.000F, -0.500F, 3.000F, 3.000F, 1.000F)
                        .texOffs(44, 34).addBox(-0.500F, -4.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(-3.500F, -6.000F, -2.000F, 0.000F, 0.000F, -0.450F));
        PartDefinition n2 = n0.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(92, 23).addBox(0.000F, -1.000F, -2.000F, 8.000F, 2.000F, 3.000F)
                        .texOffs(82, 0).addBox(0.000F, 0.000F, -1.000F, 8.000F, 0.000F, 9.000F),
                PartPose.offsetAndRotation(3.500F, -3.000F, -2.000F, 0.000F, 0.000F, 0.000F));
        n2.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(0, 34).addBox(0.000F, -1.000F, -2.000F, 7.000F, 1.000F, 2.000F)
                        .texOffs(34, 14).addBox(0.000F, 0.000F, -1.000F, 7.000F, 0.000F, 7.000F),
                PartPose.offsetAndRotation(8.000F, 0.000F, 0.000F, 0.000F, -0.220F, 0.120F));
        PartDefinition n3 = n0.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(0, 29).addBox(-8.000F, -1.000F, -2.000F, 8.000F, 2.000F, 3.000F)
                        .texOffs(0, 14).addBox(-8.000F, 0.000F, -1.000F, 8.000F, 0.000F, 9.000F),
                PartPose.offsetAndRotation(-3.500F, -3.000F, -2.000F, 0.000F, 0.000F, 0.000F));
        n3.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(18, 34).addBox(-7.000F, -1.000F, -2.000F, 7.000F, 1.000F, 2.000F)
                        .texOffs(62, 14).addBox(-7.000F, 0.000F, -1.000F, 7.000F, 0.000F, 7.000F),
                PartPose.offsetAndRotation(-8.000F, 0.000F, 0.000F, 0.000F, 0.220F, -0.120F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n4 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(114, 14).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, 7.000F, -0.300F, 0.000F, 0.000F));
        PartDefinition n5 = n4.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(0, 23).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, -0.300F, 0.000F, 0.000F));
        PartDefinition n6 = n5.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(22, 29).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, -0.300F, 0.000F, 0.000F));
        n6.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(12, 23).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 2.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(24, 23).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 3.000F, 3.000F)
                        .texOffs(32, 29).addBox(-0.500F, 2.000F, -0.500F, 1.000F, 4.000F, 1.000F)
                        .texOffs(64, 29).addBox(-1.500F, 6.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(72, 29).addBox(0.500F, 6.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(80, 29).addBox(-0.500F, 6.000F, 0.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(48, 34).addBox(-1.500F, 6.000F, -4.000F, 1.000F, 1.000F, 1.000F)
                        .texOffs(52, 34).addBox(0.500F, 6.000F, -4.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(2.500F, 17.000F, -4.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(36, 23).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 3.000F, 3.000F)
                        .texOffs(36, 29).addBox(-0.500F, 2.000F, -0.500F, 1.000F, 4.000F, 1.000F)
                        .texOffs(88, 29).addBox(-1.500F, 6.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(96, 29).addBox(0.500F, 6.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(104, 29).addBox(-0.500F, 6.000F, 0.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(56, 34).addBox(-1.500F, 6.000F, -4.000F, 1.000F, 1.000F, 1.000F)
                        .texOffs(60, 34).addBox(0.500F, 6.000F, -4.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(-2.500F, 17.000F, -4.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(90, 14).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(48, 23).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(56, 23).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(2.500F, 17.000F, 5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(102, 14).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(70, 23).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(78, 23).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(-2.500F, 17.000F, 5.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition chamrosh(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.000F, -4.000F, -6.000F, 8.000F, 8.000F, 7.000F)
                        .texOffs(30, 0).addBox(-3.000F, -3.000F, 1.000F, 6.000F, 6.000F, 7.000F),
                PartPose.offsetAndRotation(0.000F, 14.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-2.500F, -6.000F, -3.000F, 5.000F, 8.000F, 5.000F)
                        .texOffs(76, 0).addBox(-2.500F, -10.000F, -5.000F, 5.000F, 5.000F, 6.000F)
                        .texOffs(100, 34).addBox(-1.500F, -8.000F, -9.000F, 3.000F, 2.000F, 4.000F)
                        .texOffs(64, 41).addBox(-1.000F, -6.000F, -9.000F, 2.000F, 2.000F, 2.000F)
                        .texOffs(72, 41).addBox(-3.000F, -9.000F, -4.000F, 6.000F, 1.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, -6.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(114, 34).addBox(-1.000F, -4.000F, -0.500F, 2.000F, 4.000F, 1.000F)
                        .texOffs(0, 46).addBox(-0.500F, -5.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(2.000F, -10.000F, 0.000F, 0.000F, 0.000F, 0.350F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(120, 34).addBox(-1.000F, -4.000F, -0.500F, 2.000F, 4.000F, 1.000F)
                        .texOffs(4, 46).addBox(-0.500F, -5.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(-2.000F, -10.000F, 0.000F, 0.000F, 0.000F, -0.350F));
        PartDefinition n2 = n0.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(0, 41).addBox(0.000F, -1.000F, -2.000F, 8.000F, 2.000F, 3.000F)
                        .texOffs(0, 15).addBox(0.000F, 0.000F, -1.000F, 8.000F, 0.000F, 10.000F),
                PartPose.offsetAndRotation(4.000F, -3.000F, -1.000F, 0.000F, 0.000F, 0.000F));
        n2.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(88, 41).addBox(0.000F, -1.000F, -2.000F, 8.000F, 1.000F, 2.000F)
                        .texOffs(16, 25).addBox(0.000F, 0.000F, -1.000F, 8.000F, 0.000F, 8.000F),
                PartPose.offsetAndRotation(8.000F, 0.000F, 0.000F, 0.000F, -0.220F, 0.120F));
        PartDefinition n3 = n0.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(22, 41).addBox(-8.000F, -1.000F, -2.000F, 8.000F, 2.000F, 3.000F)
                        .texOffs(36, 15).addBox(-8.000F, 0.000F, -1.000F, 8.000F, 0.000F, 10.000F),
                PartPose.offsetAndRotation(-4.000F, -3.000F, -1.000F, 0.000F, 0.000F, 0.000F));
        n3.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(108, 41).addBox(-8.000F, -1.000F, -2.000F, 8.000F, 1.000F, 2.000F)
                        .texOffs(48, 25).addBox(-8.000F, 0.000F, -1.000F, 8.000F, 0.000F, 8.000F),
                PartPose.offsetAndRotation(-8.000F, 0.000F, 0.000F, 0.000F, 0.220F, -0.120F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n4 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(0, 34).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, 8.000F, -0.900F, 0.000F, 0.000F));
        PartDefinition n5 = n4.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(14, 34).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, -0.250F, 0.000F, 0.000F));
        PartDefinition n6 = n5.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(44, 41).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, -0.250F, 0.000F, 0.000F));
        n6.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(54, 41).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 2.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(72, 15).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 5.000F, 4.000F)
                        .texOffs(80, 25).addBox(-1.500F, 3.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(28, 34).addBox(-2.000F, 7.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(3.000F, 15.000F, -4.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(88, 15).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 5.000F, 4.000F)
                        .texOffs(92, 25).addBox(-1.500F, 3.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(46, 34).addBox(-2.000F, 7.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(-3.000F, 15.000F, -4.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(104, 15).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 5.000F, 4.000F)
                        .texOffs(104, 25).addBox(-1.500F, 3.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(64, 34).addBox(-2.000F, 7.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(2.500F, 15.000F, 6.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(0, 25).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 5.000F, 4.000F)
                        .texOffs(116, 25).addBox(-1.500F, 3.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(82, 34).addBox(-2.000F, 7.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(-2.500F, 15.000F, 6.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition shrike(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.000F, -3.000F, -5.000F, 6.000F, 6.000F, 8.000F)
                        .texOffs(108, 0).addBox(-2.000F, -2.000F, 3.000F, 4.000F, 4.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 14.000F, 0.000F, -0.250F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(88, 0).addBox(-2.500F, -4.000F, -4.000F, 5.000F, 5.000F, 5.000F)
                        .texOffs(58, 28).addBox(-2.500F, -3.000F, -4.200F, 5.000F, 2.000F, 1.000F)
                        .texOffs(76, 14).addBox(-1.000F, -2.000F, -8.000F, 2.000F, 2.000F, 4.000F)
                        .texOffs(4, 28).addBox(-0.500F, 0.000F, -9.000F, 1.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, -5.000F, 0.250F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(54, 22).addBox(-0.500F, -3.000F, 0.000F, 1.000F, 3.000F, 2.000F)
                        .texOffs(60, 22).addBox(-0.500F, -4.000F, 2.000F, 1.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, -4.000F, -1.000F, -0.400F, 0.000F, 0.000F));
        PartDefinition n2 = n0.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(68, 22).addBox(0.000F, -1.000F, -2.000F, 11.000F, 2.000F, 3.000F)
                        .texOffs(0, 14).addBox(0.000F, 0.000F, -1.000F, 11.000F, 0.000F, 8.000F),
                PartPose.offsetAndRotation(3.000F, -2.000F, -2.000F, 0.000F, 0.000F, 0.000F));
        n2.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(70, 28).addBox(0.000F, -1.000F, -2.000F, 9.000F, 1.000F, 2.000F)
                        .texOffs(88, 14).addBox(0.000F, 0.000F, -1.000F, 9.000F, 0.000F, 6.000F),
                PartPose.offsetAndRotation(11.000F, 0.000F, 0.000F, 0.000F, -0.220F, 0.120F));
        PartDefinition n3 = n0.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(96, 22).addBox(-11.000F, -1.000F, -2.000F, 11.000F, 2.000F, 3.000F)
                        .texOffs(38, 14).addBox(-11.000F, 0.000F, -1.000F, 11.000F, 0.000F, 8.000F),
                PartPose.offsetAndRotation(-3.000F, -2.000F, -2.000F, 0.000F, 0.000F, 0.000F));
        n3.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(92, 28).addBox(-9.000F, -1.000F, -2.000F, 9.000F, 1.000F, 2.000F)
                        .texOffs(0, 22).addBox(-9.000F, 0.000F, -1.000F, 9.000F, 0.000F, 6.000F),
                PartPose.offsetAndRotation(-11.000F, 0.000F, 0.000F, 0.000F, 0.220F, -0.120F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n4 = n0.addOrReplaceChild("tail", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 6.000F, 0.100F, 0.000F, 0.000F));
        n4.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 0.000F, 13.000F),
                PartPose.offsetAndRotation(1.000F, 0.000F, 0.000F, 0.000F, 0.160F, 0.000F));
        n4.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(58, 0).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 0.000F, 13.000F),
                PartPose.offsetAndRotation(-1.000F, 0.000F, 0.000F, 0.000F, -0.160F, 0.000F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(30, 22).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 3.000F, 3.000F)
                        .texOffs(124, 22).addBox(-0.500F, 2.000F, -0.500F, 1.000F, 4.000F, 1.000F)
                        .texOffs(10, 28).addBox(-1.500F, 6.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(18, 28).addBox(0.500F, 6.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(26, 28).addBox(-0.500F, 6.000F, 0.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(114, 28).addBox(-1.500F, 6.000F, -4.000F, 1.000F, 1.000F, 1.000F)
                        .texOffs(118, 28).addBox(0.500F, 6.000F, -4.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(2.000F, 17.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(42, 22).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 3.000F, 3.000F)
                        .texOffs(0, 28).addBox(-0.500F, 2.000F, -0.500F, 1.000F, 4.000F, 1.000F)
                        .texOffs(34, 28).addBox(-1.500F, 6.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(42, 28).addBox(0.500F, 6.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(50, 28).addBox(-0.500F, 6.000F, 0.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(122, 28).addBox(-1.500F, 6.000F, -4.000F, 1.000F, 1.000F, 1.000F)
                        .texOffs(0, 33).addBox(0.500F, 6.000F, -4.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(-2.000F, 17.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition vesp(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.500F, -3.000F, -4.000F, 5.000F, 5.000F, 5.000F)
                        .texOffs(102, 10).addBox(-1.000F, -1.000F, 1.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 15.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(38, 0).addBox(-2.500F, -2.000F, -4.000F, 5.000F, 4.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -1.000F, -4.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(100, 0).addBox(-0.500F, -4.000F, -0.500F, 1.000F, 4.000F, 1.000F)
                        .texOffs(110, 10).addBox(-0.500F, -4.000F, -3.000F, 1.000F, 1.000F, 3.000F),
                PartPose.offsetAndRotation(1.000F, -2.000F, -3.000F, 0.000F, 0.000F, 0.350F));
        n1.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(104, 0).addBox(-0.500F, -4.000F, -0.500F, 1.000F, 4.000F, 1.000F)
                        .texOffs(118, 10).addBox(-0.500F, -4.000F, -3.000F, 1.000F, 1.000F, 3.000F),
                PartPose.offsetAndRotation(-1.000F, -2.000F, -3.000F, 0.000F, 0.000F, -0.350F));
        n1.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(8, 15).addBox(-0.500F, 0.000F, -1.000F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(1.500F, 2.000F, -4.000F, 0.000F, 0.000F, 0.400F));
        n1.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(12, 15).addBox(-0.500F, 0.000F, -1.000F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-1.500F, 2.000F, -4.000F, 0.000F, 0.000F, -0.400F));
        PartDefinition n2 = n0.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(0, 10).addBox(0.000F, 0.000F, -1.000F, 10.000F, 0.000F, 5.000F),
                PartPose.offsetAndRotation(2.000F, -3.000F, -1.000F, 0.000F, 0.000F, -0.350F));
        n2.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(16, 15).addBox(0.000F, 0.000F, 0.000F, 7.000F, 0.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.000F, 0.000F, -0.350F, 0.000F));
        PartDefinition n3 = n0.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(30, 10).addBox(-10.000F, 0.000F, -1.000F, 10.000F, 0.000F, 5.000F),
                PartPose.offsetAndRotation(-2.000F, -3.000F, -1.000F, 0.000F, 0.000F, 0.350F));
        n3.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(36, 15).addBox(-7.000F, 0.000F, 0.000F, 7.000F, 0.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.000F, 0.000F, 0.350F, 0.000F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(60, 10).addBox(-0.500F, -0.500F, 0.000F, 1.000F, 1.000F, 4.000F)
                        .texOffs(80, 15).addBox(-0.500F, -0.500F, 4.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, 3.000F, 10.000F, -0.500F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p1", CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-3.000F, -3.000F, 0.000F, 6.000F, 6.000F, 2.000F)
                        .texOffs(20, 0).addBox(-3.500F, -3.500F, 2.000F, 7.000F, 7.000F, 2.000F)
                        .texOffs(72, 0).addBox(-3.000F, -3.000F, 4.000F, 6.000F, 6.000F, 2.000F)
                        .texOffs(88, 0).addBox(-2.000F, -2.000F, 6.000F, 4.000F, 4.000F, 2.000F)
                        .texOffs(0, 15).addBox(-1.000F, -1.000F, 8.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 2.000F, -0.400F, 0.000F, 0.000F));
        PartDefinition n4 = root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(70, 10).addBox(-0.500F, 0.000F, -0.500F, 1.000F, 4.000F, 1.000F),
                PartPose.offsetAndRotation(2.000F, 16.000F, -2.000F, 0.000F, 0.000F, -0.450F));
        n4.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(74, 10).addBox(-0.500F, 0.000F, -0.500F, 1.000F, 4.000F, 1.000F)
                        .texOffs(56, 15).addBox(-0.500F, 4.000F, -1.500F, 1.000F, 1.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 3.500F, 0.000F, 0.000F, 0.000F, 0.600F));
        PartDefinition n5 = root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(78, 10).addBox(-0.500F, 0.000F, -0.500F, 1.000F, 4.000F, 1.000F),
                PartPose.offsetAndRotation(-2.000F, 16.000F, -2.000F, 0.000F, 0.000F, 0.450F));
        n5.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(82, 10).addBox(-0.500F, 0.000F, -0.500F, 1.000F, 4.000F, 1.000F)
                        .texOffs(62, 15).addBox(-0.500F, 4.000F, -1.500F, 1.000F, 1.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 3.500F, 0.000F, 0.000F, 0.000F, -0.600F));
        PartDefinition n6 = root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(86, 10).addBox(-0.500F, 0.000F, -0.500F, 1.000F, 4.000F, 1.000F),
                PartPose.offsetAndRotation(2.000F, 16.000F, 1.000F, 0.000F, 0.000F, -0.450F));
        n6.addOrReplaceChild("p12", CubeListBuilder.create()
                        .texOffs(90, 10).addBox(-0.500F, 0.000F, -0.500F, 1.000F, 4.000F, 1.000F)
                        .texOffs(68, 15).addBox(-0.500F, 4.000F, -1.500F, 1.000F, 1.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 3.500F, 0.000F, 0.000F, 0.000F, 0.600F));
        PartDefinition n7 = root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(94, 10).addBox(-0.500F, 0.000F, -0.500F, 1.000F, 4.000F, 1.000F),
                PartPose.offsetAndRotation(-2.000F, 16.000F, 1.000F, 0.000F, 0.000F, 0.450F));
        n7.addOrReplaceChild("p13", CubeListBuilder.create()
                        .texOffs(98, 10).addBox(-0.500F, 0.000F, -0.500F, 1.000F, 4.000F, 1.000F)
                        .texOffs(74, 15).addBox(-0.500F, 4.000F, -1.500F, 1.000F, 1.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 3.500F, 0.000F, 0.000F, 0.000F, -0.600F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition strix(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.000F, -3.500F, -6.000F, 8.000F, 7.000F, 8.000F)
                        .texOffs(60, 0).addBox(-3.000F, -3.000F, 2.000F, 6.000F, 5.000F, 6.000F)
                        .texOffs(84, 0).addBox(-1.000F, -4.500F, -5.000F, 2.000F, 1.000F, 10.000F),
                PartPose.offsetAndRotation(0.000F, 15.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-4.000F, -5.000F, -5.000F, 8.000F, 7.000F, 6.000F)
                        .texOffs(86, 40).addBox(-1.000F, -2.000F, -7.000F, 2.000F, 2.000F, 2.000F)
                        .texOffs(40, 46).addBox(-0.500F, 0.000F, -7.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -3.000F, -6.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(22, 40).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 3.000F, 2.000F)
                        .texOffs(94, 40).addBox(-0.500F, -6.000F, 0.000F, 1.000F, 3.000F, 1.000F)
                        .texOffs(102, 40).addBox(-0.500F, -7.000F, 1.000F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(3.500F, -5.000F, -2.000F, -0.200F, 0.000F, 0.500F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(30, 40).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 3.000F, 2.000F)
                        .texOffs(98, 40).addBox(-0.500F, -6.000F, 0.000F, 1.000F, 3.000F, 1.000F)
                        .texOffs(106, 40).addBox(-0.500F, -7.000F, 1.000F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-3.500F, -5.000F, -2.000F, -0.200F, 0.000F, -0.500F));
        PartDefinition n2 = n0.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(38, 40).addBox(0.000F, -1.000F, -2.000F, 9.000F, 2.000F, 3.000F)
                        .texOffs(0, 15).addBox(0.000F, 0.000F, -1.000F, 9.000F, 0.000F, 10.000F),
                PartPose.offsetAndRotation(4.000F, -3.000F, -2.000F, 0.000F, 0.000F, 0.000F));
        n2.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(0, 46).addBox(0.000F, -1.000F, -2.000F, 8.000F, 1.000F, 2.000F)
                        .texOffs(0, 25).addBox(0.000F, 0.000F, -1.000F, 8.000F, 0.000F, 8.000F),
                PartPose.offsetAndRotation(9.000F, 0.000F, 0.000F, 0.000F, -0.220F, 0.120F));
        PartDefinition n3 = n0.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(62, 40).addBox(-9.000F, -1.000F, -2.000F, 9.000F, 2.000F, 3.000F)
                        .texOffs(38, 15).addBox(-9.000F, 0.000F, -1.000F, 9.000F, 0.000F, 10.000F),
                PartPose.offsetAndRotation(-4.000F, -3.000F, -2.000F, 0.000F, 0.000F, 0.000F));
        n3.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(20, 46).addBox(-8.000F, -1.000F, -2.000F, 8.000F, 1.000F, 2.000F)
                        .texOffs(32, 25).addBox(-8.000F, 0.000F, -1.000F, 8.000F, 0.000F, 8.000F),
                PartPose.offsetAndRotation(-9.000F, 0.000F, 0.000F, 0.000F, 0.220F, -0.120F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n4 = n0.addOrReplaceChild("tail", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, -1.000F, 7.000F, 0.100F, 0.000F, 0.000F));
        n4.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(24, 33).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 0.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, -0.400F, 0.000F));
        n4.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(64, 25).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 0.000F, 8.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, -0.200F, 0.000F));
        n4.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(76, 15).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 0.000F, 10.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n4.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(84, 25).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 0.000F, 8.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.200F, 0.000F));
        n4.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(40, 33).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 0.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.400F, 0.000F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(104, 25).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(56, 33).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(64, 33).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(3.000F, 17.000F, -4.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(116, 25).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(78, 33).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(86, 33).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(-3.000F, 17.000F, -4.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(0, 33).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(100, 33).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(108, 33).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(3.000F, 17.000F, 5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(12, 33).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 4.000F, 3.000F)
                        .texOffs(0, 40).addBox(-1.000F, 2.000F, -0.500F, 2.000F, 4.000F, 2.000F)
                        .texOffs(8, 40).addBox(-1.500F, 5.000F, -2.500F, 3.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(-3.000F, 17.000F, 5.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition hydra(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.000F, -4.000F, -8.000F, 12.000F, 9.000F, 15.000F)
                        .texOffs(28, 24).addBox(-4.000F, 4.000F, -6.000F, 8.000F, 1.000F, 11.000F),
                PartPose.offsetAndRotation(0.000F, 13.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(54, 0).addBox(-2.000F, -8.000F, -2.000F, 4.000F, 10.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, -3.000F, -8.000F, 0.350F, 0.000F, 0.000F));
        PartDefinition n2 = n1.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(108, 0).addBox(-1.500F, -9.000F, -1.500F, 3.000F, 10.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -7.000F, 0.000F, -0.100F, 0.000F, 0.000F));
        PartDefinition n3 = n2.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(66, 24).addBox(-2.500F, -4.000F, -5.000F, 5.000F, 5.000F, 7.000F)
                        .texOffs(66, 60).addBox(-2.000F, -2.000F, -9.000F, 4.000F, 2.000F, 4.000F)
                        .texOffs(0, 68).addBox(-1.500F, 1.000F, -8.000F, 3.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -9.000F, -1.000F, 0.300F, 0.000F, 0.000F));
        PartDefinition n4 = n3.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(66, 68).addBox(-1.000F, -2.000F, -1.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(2.000F, -4.000F, 0.000F, -0.600F, 0.000F, 0.400F));
        n4.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(114, 68).addBox(-0.500F, -2.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -1.500F, 0.000F, -0.600F, 0.000F, 0.320F));
        PartDefinition n5 = n3.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(74, 68).addBox(-1.000F, -2.000F, -1.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(-2.000F, -4.000F, 0.000F, -0.600F, 0.000F, -0.400F));
        n5.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(118, 68).addBox(-0.500F, -2.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -1.500F, 0.000F, -0.600F, 0.000F, -0.320F));
        n0.addOrReplaceChild("extra_l", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_r", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n6 = n0.addOrReplaceChild("extra_a", CubeListBuilder.create()
                        .texOffs(72, 0).addBox(-2.000F, -8.000F, -2.000F, 4.000F, 10.000F, 5.000F),
                PartPose.offsetAndRotation(-4.500F, -2.000F, -7.000F, 0.100F, 0.500F, -0.500F));
        PartDefinition n7 = n6.addOrReplaceChild("p17", CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-1.500F, -9.000F, -1.500F, 3.000F, 10.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -7.000F, 0.000F, -0.100F, 0.000F, 0.000F));
        PartDefinition n8 = n7.addOrReplaceChild("p16", CubeListBuilder.create()
                        .texOffs(90, 24).addBox(-2.500F, -4.000F, -5.000F, 5.000F, 5.000F, 7.000F)
                        .texOffs(82, 60).addBox(-2.000F, -2.000F, -9.000F, 4.000F, 2.000F, 4.000F)
                        .texOffs(14, 68).addBox(-1.500F, 1.000F, -8.000F, 3.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -9.000F, -1.000F, 0.300F, 0.000F, 0.500F));
        PartDefinition n9 = n8.addOrReplaceChild("p13", CubeListBuilder.create()
                        .texOffs(82, 68).addBox(-1.000F, -2.000F, -1.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(2.000F, -4.000F, 0.000F, -0.600F, 0.000F, 0.400F));
        n9.addOrReplaceChild("p12", CubeListBuilder.create()
                        .texOffs(122, 68).addBox(-0.500F, -2.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -1.500F, 0.000F, -0.600F, 0.000F, 0.320F));
        PartDefinition n10 = n8.addOrReplaceChild("p15", CubeListBuilder.create()
                        .texOffs(90, 68).addBox(-1.000F, -2.000F, -1.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(-2.000F, -4.000F, 0.000F, -0.600F, 0.000F, -0.400F));
        n10.addOrReplaceChild("p14", CubeListBuilder.create()
                        .texOffs(0, 73).addBox(-0.500F, -2.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -1.500F, 0.000F, -0.600F, 0.000F, -0.320F));
        PartDefinition n11 = n0.addOrReplaceChild("extra_b", CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-2.000F, -8.000F, -2.000F, 4.000F, 10.000F, 5.000F),
                PartPose.offsetAndRotation(4.500F, -2.000F, -7.000F, 0.100F, -0.500F, 0.500F));
        PartDefinition n12 = n11.addOrReplaceChild("p23", CubeListBuilder.create()
                        .texOffs(14, 24).addBox(-1.500F, -9.000F, -1.500F, 3.000F, 10.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -7.000F, 0.000F, -0.100F, 0.000F, 0.000F));
        PartDefinition n13 = n12.addOrReplaceChild("p22", CubeListBuilder.create()
                        .texOffs(0, 38).addBox(-2.500F, -4.000F, -5.000F, 5.000F, 5.000F, 7.000F)
                        .texOffs(98, 60).addBox(-2.000F, -2.000F, -9.000F, 4.000F, 2.000F, 4.000F)
                        .texOffs(28, 68).addBox(-1.500F, 1.000F, -8.000F, 3.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -9.000F, -1.000F, 0.300F, 0.000F, -0.500F));
        PartDefinition n14 = n13.addOrReplaceChild("p19", CubeListBuilder.create()
                        .texOffs(98, 68).addBox(-1.000F, -2.000F, -1.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(2.000F, -4.000F, 0.000F, -0.600F, 0.000F, 0.400F));
        n14.addOrReplaceChild("p18", CubeListBuilder.create()
                        .texOffs(4, 73).addBox(-0.500F, -2.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -1.500F, 0.000F, -0.600F, 0.000F, 0.320F));
        PartDefinition n15 = n13.addOrReplaceChild("p21", CubeListBuilder.create()
                        .texOffs(106, 68).addBox(-1.000F, -2.000F, -1.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(-2.000F, -4.000F, 0.000F, -0.600F, 0.000F, -0.400F));
        n15.addOrReplaceChild("p20", CubeListBuilder.create()
                        .texOffs(8, 73).addBox(-0.500F, -2.000F, -0.500F, 1.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -1.500F, 0.000F, -0.600F, 0.000F, -0.320F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n16 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(24, 38).addBox(-3.000F, -3.000F, 0.000F, 6.000F, 6.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, -1.000F, 7.000F, -0.350F, 0.000F, 0.000F));
        PartDefinition n17 = n16.addOrReplaceChild("p24", CubeListBuilder.create()
                        .texOffs(48, 38).addBox(-2.000F, -2.000F, 0.000F, 4.000F, 4.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 5.500F, 0.140F, 0.000F, 0.000F));
        PartDefinition n18 = n17.addOrReplaceChild("p25", CubeListBuilder.create()
                        .texOffs(84, 50).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 5.500F, 0.140F, 0.000F, 0.000F));
        n18.addOrReplaceChild("p26", CubeListBuilder.create()
                        .texOffs(114, 60).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, 0.140F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p1", CubeListBuilder.create()
                        .texOffs(42, 68).addBox(-0.500F, -3.000F, -1.000F, 1.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, -4.000F, -3.000F, -0.400F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(48, 68).addBox(-0.500F, -3.000F, -1.000F, 1.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, -4.000F, 0.000F, -0.400F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(54, 68).addBox(-0.500F, -3.000F, -1.000F, 1.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, -4.000F, 3.000F, -0.400F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(60, 68).addBox(-0.500F, -3.000F, -1.000F, 1.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, -4.000F, 5.000F, -0.400F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(68, 38).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 5.000F, 5.000F)
                        .texOffs(20, 50).addBox(-2.000F, 3.000F, -1.500F, 4.000F, 5.000F, 4.000F)
                        .texOffs(100, 50).addBox(-2.500F, 7.000F, -3.500F, 5.000F, 2.000F, 6.000F),
                PartPose.offsetAndRotation(5.500F, 15.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(88, 38).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 5.000F, 5.000F)
                        .texOffs(36, 50).addBox(-2.000F, 3.000F, -1.500F, 4.000F, 5.000F, 4.000F)
                        .texOffs(0, 60).addBox(-2.500F, 7.000F, -3.500F, 5.000F, 2.000F, 6.000F),
                PartPose.offsetAndRotation(-5.500F, 15.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(108, 38).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 5.000F, 5.000F)
                        .texOffs(52, 50).addBox(-2.000F, 3.000F, -1.500F, 4.000F, 5.000F, 4.000F)
                        .texOffs(22, 60).addBox(-2.500F, 7.000F, -3.500F, 5.000F, 2.000F, 6.000F),
                PartPose.offsetAndRotation(5.500F, 15.000F, 5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 5.000F, 5.000F)
                        .texOffs(68, 50).addBox(-2.000F, 3.000F, -1.500F, 4.000F, 5.000F, 4.000F)
                        .texOffs(44, 60).addBox(-2.500F, 7.000F, -3.500F, 5.000F, 2.000F, 6.000F),
                PartPose.offsetAndRotation(-5.500F, 15.000F, 5.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition sobek(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.000F, -2.000F, -3.000F, 10.000F, 8.000F, 7.000F)
                        .texOffs(98, 0).addBox(-4.000F, 6.000F, -3.000F, 8.000F, 5.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 7.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 15).addBox(-3.500F, -5.000F, -4.000F, 7.000F, 5.000F, 6.000F)
                        .texOffs(66, 15).addBox(-2.500F, -3.000F, -12.000F, 5.000F, 2.000F, 8.000F)
                        .texOffs(16, 26).addBox(-2.000F, -1.000F, -11.000F, 4.000F, 2.000F, 7.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, -1.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(62, 36).addBox(-1.000F, -2.000F, -1.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(2.000F, -5.000F, -3.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(70, 36).addBox(-1.000F, -2.000F, -1.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(-2.000F, -5.000F, -3.000F, 0.000F, 0.000F, 0.000F));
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
                        .texOffs(74, 0).addBox(-3.000F, -3.000F, 0.000F, 6.000F, 6.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 9.000F, 3.000F, -0.550F, 0.000F, 0.000F));
        PartDefinition n3 = n2.addOrReplaceChild("p13", CubeListBuilder.create()
                        .texOffs(92, 15).addBox(-2.000F, -2.000F, 0.000F, 4.000F, 4.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 5.500F, 0.200F, 0.000F, 0.000F));
        PartDefinition n4 = n3.addOrReplaceChild("p14", CubeListBuilder.create()
                        .texOffs(86, 26).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 5.500F, 0.200F, 0.000F, 0.000F));
        n4.addOrReplaceChild("p15", CubeListBuilder.create()
                        .texOffs(52, 36).addBox(-0.500F, -0.500F, 0.000F, 1.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, 0.200F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p1", CubeListBuilder.create()
                        .texOffs(78, 36).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(2.000F, -1.000F, 4.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(86, 36).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(-2.000F, -1.000F, 4.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(94, 36).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(2.000F, 2.000F, 4.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(102, 36).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(-2.000F, 2.000F, 4.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(110, 36).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(2.000F, 5.000F, 4.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(118, 36).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(-2.000F, 5.000F, 4.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(0, 44).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(2.000F, 8.000F, 4.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(8, 44).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 2.000F),
                PartPose.offsetAndRotation(-2.000F, 8.000F, 4.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n5 = root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(34, 0).addBox(-2.500F, -2.000F, -2.500F, 5.000F, 8.000F, 5.000F),
                PartPose.offsetAndRotation(7.000F, 7.000F, 0.000F, 0.000F, 0.000F, -0.100F));
        n5.addOrReplaceChild("p16", CubeListBuilder.create()
                        .texOffs(112, 15).addBox(-2.000F, 0.000F, -2.000F, 4.000F, 6.000F, 4.000F)
                        .texOffs(102, 26).addBox(-2.500F, 6.000F, -2.500F, 5.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 6.000F, 0.000F, -0.250F, 0.000F, 0.000F));
        PartDefinition n6 = root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(54, 0).addBox(-2.500F, -2.000F, -2.500F, 5.000F, 8.000F, 5.000F),
                PartPose.offsetAndRotation(-7.000F, 7.000F, 0.000F, 0.000F, 0.000F, 0.100F));
        n6.addOrReplaceChild("p17", CubeListBuilder.create()
                        .texOffs(0, 26).addBox(-2.000F, 0.000F, -2.000F, 4.000F, 6.000F, 4.000F)
                        .texOffs(0, 36).addBox(-2.500F, 6.000F, -2.500F, 5.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 6.000F, 0.000F, -0.250F, 0.000F, 0.000F));
        PartDefinition n7 = root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(26, 15).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 6.000F, 5.000F),
                PartPose.offsetAndRotation(3.000F, 14.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n7.addOrReplaceChild("p18", CubeListBuilder.create()
                        .texOffs(20, 36).addBox(-2.000F, 0.000F, -1.000F, 4.000F, 4.000F, 4.000F)
                        .texOffs(38, 26).addBox(-2.500F, 4.000F, -3.500F, 5.000F, 2.000F, 7.000F),
                PartPose.offsetAndRotation(0.000F, 4.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n8 = root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(46, 15).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 6.000F, 5.000F),
                PartPose.offsetAndRotation(-3.000F, 14.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n8.addOrReplaceChild("p19", CubeListBuilder.create()
                        .texOffs(36, 36).addBox(-2.000F, 0.000F, -1.000F, 4.000F, 4.000F, 4.000F)
                        .texOffs(62, 26).addBox(-2.500F, 4.000F, -3.500F, 5.000F, 2.000F, 7.000F),
                PartPose.offsetAndRotation(0.000F, 4.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition nanaue(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.000F, -1.000F, -4.000F, 14.000F, 9.000F, 8.000F)
                        .texOffs(48, 17).addBox(-4.000F, 8.000F, -3.000F, 8.000F, 5.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 5.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(44, 0).addBox(-4.000F, -5.000F, -7.000F, 8.000F, 6.000F, 8.000F)
                        .texOffs(94, 39).addBox(-3.000F, -4.000F, -10.000F, 6.000F, 3.000F, 3.000F)
                        .texOffs(24, 39).addBox(-3.000F, 1.000F, -6.000F, 6.000F, 2.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, -1.000F, -2.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(0, 48).addBox(0.000F, 0.000F, -1.000F, 2.000F, 1.000F, 3.000F),
                PartPose.offsetAndRotation(4.000F, -3.000F, -1.000F, 0.000F, 0.000F, 0.400F));
        n1.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(10, 48).addBox(-2.000F, 0.000F, -1.000F, 2.000F, 1.000F, 3.000F),
                PartPose.offsetAndRotation(-4.000F, -3.000F, -1.000F, 0.000F, 0.000F, -0.400F));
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
                        .texOffs(0, 30).addBox(-2.000F, -2.000F, 0.000F, 4.000F, 4.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 10.000F, 3.000F, -0.450F, 0.000F, 0.000F));
        PartDefinition n3 = n2.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(80, 39).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, 0.000F, 0.000F, 0.000F));
        n3.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(0, 17).addBox(-0.500F, -5.000F, 0.000F, 1.000F, 10.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p1", CubeListBuilder.create()
                        .texOffs(76, 17).addBox(-0.500F, -6.000F, -3.000F, 1.000F, 6.000F, 5.000F)
                        .texOffs(112, 39).addBox(-0.500F, -9.000F, 0.000F, 1.000F, 3.000F, 3.000F)
                        .texOffs(20, 48).addBox(-0.500F, -10.000F, 2.000F, 1.000F, 1.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, -1.000F, 3.000F, -0.250F, 0.000F, 0.000F));
        PartDefinition n4 = root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(76, 0).addBox(-3.000F, -2.000F, -3.000F, 6.000F, 8.000F, 6.000F),
                PartPose.offsetAndRotation(9.000F, 7.000F, 0.000F, 0.000F, 0.000F, -0.100F));
        n4.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(8, 17).addBox(-2.500F, 0.000F, -2.500F, 5.000F, 7.000F, 5.000F)
                        .texOffs(18, 30).addBox(-3.000F, 7.000F, -3.000F, 6.000F, 3.000F, 6.000F)
                        .texOffs(42, 30).addBox(-0.500F, 0.000F, 2.000F, 1.000F, 6.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 6.000F, 0.000F, -0.250F, 0.000F, 0.000F));
        PartDefinition n5 = root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(100, 0).addBox(-3.000F, -2.000F, -3.000F, 6.000F, 8.000F, 6.000F),
                PartPose.offsetAndRotation(-9.000F, 7.000F, 0.000F, 0.000F, 0.000F, 0.100F));
        n5.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(28, 17).addBox(-2.500F, 0.000F, -2.500F, 5.000F, 7.000F, 5.000F)
                        .texOffs(50, 30).addBox(-3.000F, 7.000F, -3.000F, 6.000F, 3.000F, 6.000F)
                        .texOffs(74, 30).addBox(-0.500F, 0.000F, 2.000F, 1.000F, 6.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 6.000F, 0.000F, -0.250F, 0.000F, 0.000F));
        PartDefinition n6 = root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(88, 17).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 5.000F, 5.000F),
                PartPose.offsetAndRotation(3.000F, 15.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n6.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(48, 39).addBox(-2.000F, 0.000F, -1.000F, 4.000F, 4.000F, 4.000F)
                        .texOffs(82, 30).addBox(-2.500F, 4.000F, -3.500F, 5.000F, 2.000F, 7.000F),
                PartPose.offsetAndRotation(0.000F, 3.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n7 = root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(108, 17).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 5.000F, 5.000F),
                PartPose.offsetAndRotation(-3.000F, 15.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n7.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(64, 39).addBox(-2.000F, 0.000F, -1.000F, 4.000F, 4.000F, 4.000F)
                        .texOffs(0, 39).addBox(-2.500F, 4.000F, -3.500F, 5.000F, 2.000F, 7.000F),
                PartPose.offsetAndRotation(0.000F, 3.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private CatalogFlyerLayers() {
    }
}
