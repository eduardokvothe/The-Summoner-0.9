package com.thesummoner.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Geometria de parte dos demonios do catalogo. A animacao fica em CatalogDemonModel. */
final class CatalogGiantLayers {

    static LayerDefinition oni(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.000F, 0.000F, -4.000F, 14.000F, 9.000F, 8.000F)
                        .texOffs(24, 32).addBox(-5.000F, 9.000F, -3.000F, 10.000F, 5.000F, 6.000F)
                        .texOffs(56, 32).addBox(-5.500F, 12.000F, -3.500F, 11.000F, 4.000F, 7.000F)
                        .texOffs(0, 64).addBox(-2.000F, 16.000F, -3.500F, 4.000F, 3.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 17).addBox(-4.000F, -8.000F, -4.000F, 8.000F, 8.000F, 7.000F)
                        .texOffs(92, 32).addBox(-4.500F, -9.000F, -4.500F, 9.000F, 3.000F, 8.000F)
                        .texOffs(70, 17).addBox(-4.000F, -6.000F, 3.000F, 8.000F, 10.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, -1.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n2 = n1.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(88, 55).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(3.000F, -8.000F, -3.000F, 0.100F, 0.000F, 0.350F));
        n2.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(96, 55).addBox(-0.500F, -4.000F, -0.500F, 1.000F, 4.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -2.500F, 0.000F, 0.100F, 0.000F, 0.280F));
        PartDefinition n3 = n1.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(100, 55).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(-3.000F, -8.000F, -3.000F, 0.100F, 0.000F, -0.350F));
        n3.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(108, 55).addBox(-0.500F, -4.000F, -0.500F, 1.000F, 4.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -2.500F, 0.000F, 0.100F, 0.000F, -0.280F));
        n1.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(10, 64).addBox(-0.500F, -2.000F, 0.000F, 1.000F, 3.000F, 1.000F),
                PartPose.offsetAndRotation(2.500F, -2.000F, -4.500F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(14, 64).addBox(-0.500F, -2.000F, 0.000F, 1.000F, 3.000F, 1.000F),
                PartPose.offsetAndRotation(-2.500F, -2.000F, -4.500F, 0.000F, 0.000F, 0.000F));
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
        n0.addOrReplaceChild("tail", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p1", CubeListBuilder.create()
                        .texOffs(78, 44).addBox(-3.000F, -2.000F, -3.000F, 6.000F, 3.000F, 6.000F)
                        .texOffs(112, 55).addBox(-1.000F, -5.000F, -1.000F, 2.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(7.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.200F));
        n0.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(102, 44).addBox(-3.000F, -2.000F, -3.000F, 6.000F, 3.000F, 6.000F)
                        .texOffs(120, 55).addBox(-1.000F, -5.000F, -1.000F, 2.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(-7.000F, 0.000F, 0.000F, 0.000F, 0.000F, -0.200F));
        PartDefinition n4 = root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(44, 0).addBox(-3.000F, -2.000F, -3.000F, 6.000F, 10.000F, 6.000F),
                PartPose.offsetAndRotation(9.500F, 3.000F, 0.000F, 0.000F, 0.000F, -0.100F));
        n4.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(30, 17).addBox(-2.500F, 0.000F, -2.500F, 5.000F, 8.000F, 5.000F)
                        .texOffs(0, 55).addBox(-3.000F, 8.000F, -3.000F, 6.000F, 3.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 8.000F, 0.000F, -0.250F, 0.000F, 0.000F));
        PartDefinition n5 = root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(68, 0).addBox(-3.000F, -2.000F, -3.000F, 6.000F, 10.000F, 6.000F),
                PartPose.offsetAndRotation(-9.500F, 3.000F, 0.000F, 0.000F, 0.000F, 0.100F));
        PartDefinition n6 = n5.addOrReplaceChild("p12", CubeListBuilder.create()
                        .texOffs(50, 17).addBox(-2.500F, 0.000F, -2.500F, 5.000F, 8.000F, 5.000F)
                        .texOffs(24, 55).addBox(-3.000F, 8.000F, -3.000F, 6.000F, 3.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 8.000F, 0.000F, -0.250F, 0.000F, 0.000F));
        n6.addOrReplaceChild("p15", CubeListBuilder.create()
                        .texOffs(0, 44).addBox(-1.000F, -1.000F, -9.000F, 2.000F, 2.000F, 9.000F)
                        .texOffs(92, 0).addBox(-2.500F, -2.500F, -20.000F, 5.000F, 5.000F, 11.000F),
                PartPose.offsetAndRotation(0.000F, 8.000F, -1.000F, 0.250F, 0.000F, 0.000F));
        PartDefinition n7 = root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(90, 17).addBox(-3.000F, -1.000F, -3.000F, 6.000F, 6.000F, 6.000F),
                PartPose.offsetAndRotation(3.500F, 14.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n7.addOrReplaceChild("p13", CubeListBuilder.create()
                        .texOffs(48, 55).addBox(-2.500F, 0.000F, -1.500F, 5.000F, 4.000F, 5.000F)
                        .texOffs(22, 44).addBox(-3.000F, 4.000F, -4.000F, 6.000F, 2.000F, 8.000F),
                PartPose.offsetAndRotation(0.000F, 4.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n8 = root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-3.000F, -1.000F, -3.000F, 6.000F, 6.000F, 6.000F),
                PartPose.offsetAndRotation(-3.500F, 14.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n8.addOrReplaceChild("p14", CubeListBuilder.create()
                        .texOffs(68, 55).addBox(-2.500F, 0.000F, -1.500F, 5.000F, 4.000F, 5.000F)
                        .texOffs(50, 44).addBox(-3.000F, 4.000F, -4.000F, 6.000F, 2.000F, 8.000F),
                PartPose.offsetAndRotation(0.000F, 4.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition hippogriff(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.000F, -4.000F, -9.000F, 10.000F, 10.000F, 9.000F)
                        .texOffs(38, 0).addBox(-4.500F, -3.500F, 0.000F, 9.000F, 9.000F, 9.000F),
                PartPose.offsetAndRotation(0.000F, 9.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-2.500F, -8.000F, -4.000F, 5.000F, 11.000F, 6.000F)
                        .texOffs(96, 0).addBox(-3.000F, -12.000F, -7.000F, 6.000F, 5.000F, 7.000F)
                        .texOffs(32, 41).addBox(-1.500F, -10.000F, -11.000F, 3.000F, 3.000F, 4.000F)
                        .texOffs(74, 49).addBox(-1.000F, -7.000F, -11.000F, 2.000F, 2.000F, 2.000F)
                        .texOffs(82, 49).addBox(-3.500F, -11.000F, -5.000F, 7.000F, 1.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, -3.000F, -8.000F, 0.100F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(102, 49).addBox(-0.500F, -2.000F, 0.000F, 1.000F, 2.000F, 2.000F)
                        .texOffs(62, 41).addBox(-0.500F, -4.000F, 2.000F, 1.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(2.000F, -12.000F, -1.000F, -0.300F, 0.000F, 0.300F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(108, 49).addBox(-0.500F, -2.000F, 0.000F, 1.000F, 2.000F, 2.000F)
                        .texOffs(70, 41).addBox(-0.500F, -4.000F, 2.000F, 1.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(-2.000F, -12.000F, -1.000F, -0.300F, 0.000F, -0.300F));
        PartDefinition n2 = n0.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(78, 41).addBox(0.000F, -1.000F, -2.000F, 12.000F, 2.000F, 3.000F)
                        .texOffs(0, 19).addBox(0.000F, 0.000F, -1.000F, 12.000F, 0.000F, 12.000F),
                PartPose.offsetAndRotation(5.000F, -4.000F, -4.000F, 0.000F, 0.000F, 0.000F));
        n2.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(40, 54).addBox(0.000F, -1.000F, -2.000F, 10.000F, 1.000F, 2.000F)
                        .texOffs(32, 31).addBox(0.000F, 0.000F, -1.000F, 10.000F, 0.000F, 9.000F),
                PartPose.offsetAndRotation(12.000F, 0.000F, 0.000F, 0.000F, -0.220F, 0.120F));
        PartDefinition n3 = n0.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(0, 49).addBox(-12.000F, -1.000F, -2.000F, 12.000F, 2.000F, 3.000F)
                        .texOffs(48, 19).addBox(-12.000F, 0.000F, -1.000F, 12.000F, 0.000F, 12.000F),
                PartPose.offsetAndRotation(-5.000F, -4.000F, -4.000F, 0.000F, 0.000F, 0.000F));
        n3.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(64, 54).addBox(-10.000F, -1.000F, -2.000F, 10.000F, 1.000F, 2.000F)
                        .texOffs(70, 31).addBox(-10.000F, 0.000F, -1.000F, 10.000F, 0.000F, 9.000F),
                PartPose.offsetAndRotation(-12.000F, 0.000F, 0.000F, 0.000F, 0.220F, -0.120F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n4 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(30, 49).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, 9.000F, -0.900F, 0.000F, 0.000F));
        PartDefinition n5 = n4.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(0, 41).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 2.500F, -0.120F, 0.000F, 0.000F));
        PartDefinition n6 = n5.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(16, 41).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, -0.120F, 0.000F, 0.000F));
        n6.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(40, 49).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, -0.120F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(0, 31).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 6.000F, 4.000F)
                        .texOffs(108, 31).addBox(-0.500F, 2.000F, -0.500F, 1.000F, 8.000F, 1.000F)
                        .texOffs(114, 49).addBox(-1.500F, 10.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(0, 54).addBox(0.500F, 10.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(8, 54).addBox(-0.500F, 10.000F, 0.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(88, 54).addBox(-1.500F, 10.000F, -4.000F, 1.000F, 1.000F, 1.000F)
                        .texOffs(92, 54).addBox(0.500F, 10.000F, -4.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(3.500F, 13.000F, -6.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(16, 31).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 6.000F, 4.000F)
                        .texOffs(112, 31).addBox(-0.500F, 2.000F, -0.500F, 1.000F, 8.000F, 1.000F)
                        .texOffs(16, 54).addBox(-1.500F, 10.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(24, 54).addBox(0.500F, 10.000F, -3.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(32, 54).addBox(-0.500F, 10.000F, 0.000F, 1.000F, 1.000F, 3.000F)
                        .texOffs(96, 54).addBox(-1.500F, 10.000F, -4.000F, 1.000F, 1.000F, 1.000F)
                        .texOffs(100, 54).addBox(0.500F, 10.000F, -4.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(-3.500F, 13.000F, -6.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(96, 19).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 7.000F, 4.000F)
                        .texOffs(46, 41).addBox(-1.000F, 5.000F, -0.500F, 2.000F, 5.000F, 2.000F)
                        .texOffs(50, 49).addBox(-1.500F, 9.000F, -1.000F, 3.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(3.000F, 13.000F, 7.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(112, 19).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 7.000F, 4.000F)
                        .texOffs(54, 41).addBox(-1.000F, 5.000F, -0.500F, 2.000F, 5.000F, 2.000F)
                        .texOffs(62, 49).addBox(-1.500F, 9.000F, -1.000F, 3.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(-3.000F, 13.000F, 7.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition sleipnir(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.000F, -4.000F, -10.000F, 10.000F, 9.000F, 20.000F)
                        .texOffs(56, 40).addBox(-4.500F, -4.500F, -4.000F, 9.000F, 1.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 9.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, -2.000F, -9.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-2.000F, -9.000F, -2.000F, 4.000F, 12.000F, 5.000F)
                        .texOffs(78, 0).addBox(-1.000F, -11.000F, 2.000F, 2.000F, 13.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.500F, 0.000F, 0.000F));
        PartDefinition n2 = n1.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(86, 0).addBox(-2.500F, -3.000F, -4.000F, 5.000F, 5.000F, 6.000F)
                        .texOffs(100, 29).addBox(-2.000F, -1.000F, -9.000F, 4.000F, 4.000F, 5.000F)
                        .texOffs(86, 40).addBox(-1.000F, -4.000F, -4.000F, 2.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -8.000F, -5.000F, 0.250F, 0.000F, 0.000F));
        n2.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(12, 53).addBox(-1.000F, -3.000F, -0.500F, 2.000F, 3.000F, 1.000F)
                        .texOffs(24, 53).addBox(-0.500F, -4.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(1.800F, -3.000F, 1.000F, 0.000F, 0.000F, 0.200F));
        n2.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(18, 53).addBox(-1.000F, -3.000F, -0.500F, 2.000F, 3.000F, 1.000F)
                        .texOffs(28, 53).addBox(-0.500F, -4.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(-1.800F, -3.000F, 1.000F, 0.000F, 0.000F, -0.200F));
        n0.addOrReplaceChild("extra_l", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_r", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create()
                        .texOffs(108, 0).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 7.000F, 4.000F)
                        .texOffs(118, 29).addBox(-1.000F, 5.000F, -0.500F, 2.000F, 6.000F, 2.000F)
                        .texOffs(98, 40).addBox(-1.500F, 8.000F, -1.000F, 3.000F, 2.000F, 3.000F)
                        .texOffs(110, 40).addBox(-1.500F, 10.000F, -1.000F, 3.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(4.000F, 3.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create()
                        .texOffs(0, 29).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 7.000F, 4.000F)
                        .texOffs(0, 40).addBox(-1.000F, 5.000F, -0.500F, 2.000F, 6.000F, 2.000F)
                        .texOffs(0, 48).addBox(-1.500F, 8.000F, -1.000F, 3.000F, 2.000F, 3.000F)
                        .texOffs(12, 48).addBox(-1.500F, 10.000F, -1.000F, 3.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(-4.000F, 3.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n3 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(24, 48).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, -3.000F, 10.000F, -0.850F, 0.000F, 0.000F));
        PartDefinition n4 = n3.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(80, 29).addBox(-2.000F, -2.000F, 0.000F, 4.000F, 4.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 2.500F, -0.150F, 0.000F, 0.000F));
        PartDefinition n5 = n4.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(8, 40).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 5.500F, -0.150F, 0.000F, 0.000F));
        n5.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(34, 48).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, -0.150F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(16, 29).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 7.000F, 4.000F)
                        .texOffs(24, 40).addBox(-1.000F, 5.000F, -0.500F, 2.000F, 6.000F, 2.000F)
                        .texOffs(44, 48).addBox(-1.500F, 10.000F, -1.000F, 3.000F, 2.000F, 3.000F)
                        .texOffs(56, 48).addBox(-1.500F, 8.000F, -1.000F, 3.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(3.500F, 12.000F, -8.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(32, 29).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 7.000F, 4.000F)
                        .texOffs(32, 40).addBox(-1.000F, 5.000F, -0.500F, 2.000F, 6.000F, 2.000F)
                        .texOffs(68, 48).addBox(-1.500F, 10.000F, -1.000F, 3.000F, 2.000F, 3.000F)
                        .texOffs(80, 48).addBox(-1.500F, 8.000F, -1.000F, 3.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(-3.500F, 12.000F, -8.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(48, 29).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 7.000F, 4.000F)
                        .texOffs(40, 40).addBox(-1.000F, 5.000F, -0.500F, 2.000F, 6.000F, 2.000F)
                        .texOffs(92, 48).addBox(-1.500F, 10.000F, -1.000F, 3.000F, 2.000F, 3.000F)
                        .texOffs(104, 48).addBox(-1.500F, 8.000F, -1.000F, 3.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(3.500F, 12.000F, 8.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(64, 29).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 7.000F, 4.000F)
                        .texOffs(48, 40).addBox(-1.000F, 5.000F, -0.500F, 2.000F, 6.000F, 2.000F)
                        .texOffs(116, 48).addBox(-1.500F, 10.000F, -1.000F, 3.000F, 2.000F, 3.000F)
                        .texOffs(0, 53).addBox(-1.500F, 8.000F, -1.000F, 3.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(-3.500F, 12.000F, 8.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition ahool(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.000F, -6.000F, -4.000F, 12.000F, 9.000F, 8.000F)
                        .texOffs(82, 17).addBox(-4.000F, 3.000F, -3.000F, 8.000F, 5.000F, 6.000F),
                PartPose.offsetAndRotation(0.000F, 11.000F, 0.000F, 0.120F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(54, 17).addBox(-4.000F, -6.000F, -5.000F, 8.000F, 7.000F, 6.000F)
                        .texOffs(0, 42).addBox(-2.500F, -2.000F, -7.000F, 5.000F, 4.000F, 3.000F)
                        .texOffs(72, 42).addBox(-4.000F, -7.000F, -4.000F, 8.000F, 2.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, -5.000F, -3.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(16, 42).addBox(-2.000F, -6.000F, -0.500F, 4.000F, 6.000F, 1.000F)
                        .texOffs(120, 49).addBox(-0.500F, -7.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(3.500F, -6.000F, -1.000F, 0.000F, 0.000F, 0.400F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(26, 42).addBox(-2.000F, -6.000F, -0.500F, 4.000F, 6.000F, 1.000F)
                        .texOffs(124, 49).addBox(-0.500F, -7.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(-3.500F, -6.000F, -1.000F, 0.000F, 0.000F, -0.400F));
        n1.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(32, 49).addBox(-0.500F, 0.000F, 0.000F, 1.000F, 3.000F, 1.000F),
                PartPose.offsetAndRotation(1.500F, 2.000F, -7.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(36, 49).addBox(-0.500F, 0.000F, 0.000F, 1.000F, 3.000F, 1.000F),
                PartPose.offsetAndRotation(-1.500F, 2.000F, -7.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n2 = n0.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(94, 42).addBox(0.000F, -1.000F, -2.000F, 13.000F, 2.000F, 3.000F)
                        .texOffs(40, 0).addBox(0.000F, 0.000F, -1.000F, 13.000F, 0.000F, 14.000F),
                PartPose.offsetAndRotation(6.000F, -4.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n2.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(56, 49).addBox(0.000F, -1.000F, -2.000F, 11.000F, 1.000F, 2.000F)
                        .texOffs(0, 31).addBox(0.000F, 0.000F, -1.000F, 11.000F, 0.000F, 11.000F)
                        .texOffs(82, 49).addBox(-1.000F, -3.000F, -2.000F, 2.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(13.000F, 0.000F, 0.000F, 0.000F, -0.220F, 0.120F));
        PartDefinition n3 = n0.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(0, 49).addBox(-13.000F, -1.000F, -2.000F, 13.000F, 2.000F, 3.000F)
                        .texOffs(0, 17).addBox(-13.000F, 0.000F, -1.000F, 13.000F, 0.000F, 14.000F),
                PartPose.offsetAndRotation(-6.000F, -4.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n3.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(88, 49).addBox(-11.000F, -1.000F, -2.000F, 11.000F, 1.000F, 2.000F)
                        .texOffs(44, 31).addBox(-11.000F, 0.000F, -1.000F, 11.000F, 0.000F, 11.000F)
                        .texOffs(114, 49).addBox(-1.000F, -3.000F, -2.000F, 2.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-13.000F, 0.000F, 0.000F, 0.000F, 0.220F, -0.120F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("tail", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(88, 31).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 4.000F, 4.000F)
                        .texOffs(40, 49).addBox(-1.000F, 3.000F, -1.000F, 2.000F, 2.000F, 2.000F)
                        .texOffs(36, 42).addBox(-2.000F, 5.000F, -3.000F, 4.000F, 1.000F, 5.000F),
                PartPose.offsetAndRotation(3.000F, 18.000F, 1.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(104, 31).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 4.000F, 4.000F)
                        .texOffs(48, 49).addBox(-1.000F, 3.000F, -1.000F, 2.000F, 2.000F, 2.000F)
                        .texOffs(54, 42).addBox(-2.000F, 5.000F, -3.000F, 4.000F, 1.000F, 5.000F),
                PartPose.offsetAndRotation(-3.000F, 18.000F, 1.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition wraith(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-5.000F, 0.000F, -3.000F, 10.000F, 8.000F, 6.000F)
                        .texOffs(84, 0).addBox(-4.000F, 8.000F, -2.500F, 8.000F, 7.000F, 5.000F)
                        .texOffs(0, 0).addBox(-5.000F, 8.000F, 2.000F, 10.000F, 14.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, 3.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(22, 0).addBox(-4.000F, -8.000F, -3.000F, 8.000F, 8.000F, 7.000F)
                        .texOffs(0, 26).addBox(-3.000F, -10.000F, -2.000F, 6.000F, 2.000F, 6.000F)
                        .texOffs(24, 26).addBox(-2.000F, -11.000F, 2.000F, 4.000F, 2.000F, 4.000F)
                        .texOffs(0, 34).addBox(-4.000F, -8.000F, -4.000F, 8.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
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
        PartDefinition n1 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(40, 26).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 14.000F, 3.000F, -0.500F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(52, 26).addBox(-0.500F, -0.500F, 0.000F, 1.000F, 1.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, 0.300F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p1", CubeListBuilder.create()
                        .texOffs(12, 15).addBox(-2.000F, -2.000F, -3.000F, 4.000F, 4.000F, 6.000F)
                        .texOffs(64, 26).addBox(-1.000F, -5.000F, -1.000F, 2.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(5.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.350F));
        n0.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(32, 15).addBox(-2.000F, -2.000F, -3.000F, 4.000F, 4.000F, 6.000F)
                        .texOffs(72, 26).addBox(-1.000F, -5.000F, -1.000F, 2.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(-5.000F, 0.000F, 0.000F, 0.000F, 0.000F, -0.350F));
        PartDefinition n2 = root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(110, 0).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 8.000F, 3.000F),
                PartPose.offsetAndRotation(6.500F, 5.000F, 0.000F, -0.200F, 0.000F, -0.150F));
        n2.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(52, 15).addBox(-2.000F, 0.000F, -2.000F, 4.000F, 6.000F, 4.000F)
                        .texOffs(80, 26).addBox(-1.000F, 4.000F, -1.000F, 2.000F, 3.000F, 2.000F)
                        .texOffs(88, 26).addBox(-1.500F, 7.000F, -1.000F, 1.000F, 4.000F, 1.000F)
                        .texOffs(92, 26).addBox(0.500F, 7.000F, -1.000F, 1.000F, 4.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, 7.000F, 0.000F, -0.450F, 0.000F, 0.000F));
        PartDefinition n3 = root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(0, 15).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 8.000F, 3.000F),
                PartPose.offsetAndRotation(-6.500F, 5.000F, 0.000F, -0.200F, 0.000F, 0.150F));
        n3.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(68, 15).addBox(-2.000F, 0.000F, -2.000F, 4.000F, 6.000F, 4.000F)
                        .texOffs(96, 26).addBox(-1.000F, 4.000F, -1.000F, 2.000F, 3.000F, 2.000F)
                        .texOffs(104, 26).addBox(-1.500F, 7.000F, -1.000F, 1.000F, 4.000F, 1.000F)
                        .texOffs(108, 26).addBox(0.500F, 7.000F, -1.000F, 1.000F, 4.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, 7.000F, 0.000F, -0.450F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(84, 15).addBox(-2.000F, 0.000F, -1.500F, 4.000F, 6.000F, 3.000F),
                PartPose.offsetAndRotation(2.000F, 17.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(98, 15).addBox(-2.000F, 0.000F, -1.500F, 4.000F, 6.000F, 3.000F),
                PartPose.offsetAndRotation(-2.000F, 17.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition gremlin(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-3.000F, -1.000F, -2.000F, 6.000F, 7.000F, 4.000F)
                        .texOffs(48, 0).addBox(-3.500F, 4.000F, -2.500F, 7.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 14.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.000F, -6.000F, -3.000F, 8.000F, 6.000F, 6.000F)
                        .texOffs(16, 12).addBox(-1.000F, -3.000F, -7.000F, 2.000F, 2.000F, 4.000F)
                        .texOffs(60, 19).addBox(-1.000F, -2.000F, -8.000F, 2.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -1.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(104, 12).addBox(0.000F, -2.000F, 0.000F, 7.000F, 4.000F, 1.000F)
                        .texOffs(66, 19).addBox(7.000F, -2.000F, 0.000F, 3.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(4.000F, -4.000F, 0.000F, 0.000F, 0.350F, -0.280F));
        n1.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-7.000F, -2.000F, 0.000F, 7.000F, 4.000F, 1.000F)
                        .texOffs(74, 19).addBox(-10.000F, -2.000F, 0.000F, 3.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-4.000F, -4.000F, 0.000F, 0.000F, -0.350F, 0.280F));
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
                        .texOffs(16, 19).addBox(-0.500F, -0.500F, 0.000F, 1.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 5.000F, 2.000F, -0.300F, 0.000F, 0.000F));
        PartDefinition n3 = n2.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(26, 19).addBox(-0.500F, -0.500F, 0.000F, 1.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, -0.350F, 0.000F, 0.000F));
        n3.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(36, 19).addBox(-0.500F, -0.500F, 0.000F, 1.000F, 1.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, -0.350F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p1", CubeListBuilder.create()
                        .texOffs(72, 0).addBox(-2.000F, -1.000F, 0.000F, 5.000F, 5.000F, 3.000F),
                PartPose.offsetAndRotation(-1.000F, 1.000F, 2.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n4 = root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(88, 0).addBox(-1.500F, -2.000F, -1.500F, 3.000F, 4.000F, 3.000F),
                PartPose.offsetAndRotation(4.500F, 15.000F, 0.000F, 0.000F, 0.000F, -0.100F));
        n4.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(28, 12).addBox(-1.000F, 0.000F, -1.000F, 2.000F, 4.000F, 2.000F)
                        .texOffs(36, 12).addBox(-1.500F, 4.000F, -1.500F, 3.000F, 3.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 2.000F, 0.000F, -0.250F, 0.000F, 0.000F));
        PartDefinition n5 = root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(100, 0).addBox(-1.500F, -2.000F, -1.500F, 3.000F, 4.000F, 3.000F),
                PartPose.offsetAndRotation(-4.500F, 15.000F, 0.000F, 0.000F, 0.000F, 0.100F));
        PartDefinition n6 = n5.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(48, 12).addBox(-1.000F, 0.000F, -1.000F, 2.000F, 4.000F, 2.000F)
                        .texOffs(56, 12).addBox(-1.500F, 4.000F, -1.500F, 3.000F, 3.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 2.000F, 0.000F, -0.250F, 0.000F, 0.000F));
        n6.addOrReplaceChild("p12", CubeListBuilder.create()
                        .texOffs(68, 12).addBox(-0.500F, -0.500F, -5.000F, 1.000F, 1.000F, 5.000F)
                        .texOffs(82, 19).addBox(-1.500F, -0.500F, 0.000F, 3.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, 5.000F, -2.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n7 = root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(80, 12).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 3.000F, 3.000F),
                PartPose.offsetAndRotation(2.000F, 19.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n7.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(44, 19).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 2.000F, 2.000F)
                        .texOffs(112, 0).addBox(-1.500F, 2.000F, -2.500F, 3.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 1.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n8 = root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(92, 12).addBox(-1.500F, -1.000F, -1.500F, 3.000F, 3.000F, 3.000F),
                PartPose.offsetAndRotation(-2.000F, 19.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n8.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(52, 19).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 2.000F, 2.000F)
                        .texOffs(0, 12).addBox(-1.500F, 2.000F, -2.500F, 3.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 1.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition manticore(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(34, 0).addBox(-5.000F, -4.000F, -8.000F, 10.000F, 9.000F, 8.000F)
                        .texOffs(70, 0).addBox(-4.000F, -3.000F, 0.000F, 8.000F, 7.000F, 8.000F),
                PartPose.offsetAndRotation(0.000F, 12.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(102, 0).addBox(-3.500F, -5.000F, -5.000F, 7.000F, 7.000F, 5.000F)
                        .texOffs(96, 47).addBox(-2.000F, -2.000F, -7.000F, 4.000F, 3.000F, 2.000F)
                        .texOffs(0, 0).addBox(-6.000F, -8.000F, -2.000F, 12.000F, 13.000F, 5.000F)
                        .texOffs(0, 55).addBox(-5.000F, -9.000F, -1.000F, 10.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -3.000F, -8.000F, 0.000F, 0.000F, 0.000F));
        n1.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(90, 55).addBox(-1.000F, -2.000F, -0.500F, 2.000F, 2.000F, 1.000F)
                        .texOffs(34, 60).addBox(-0.500F, -3.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(3.000F, -7.000F, -3.000F, 0.000F, 0.000F, 0.300F));
        n1.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(96, 55).addBox(-1.000F, -2.000F, -0.500F, 2.000F, 2.000F, 1.000F)
                        .texOffs(38, 60).addBox(-0.500F, -3.000F, -0.500F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(-3.000F, -7.000F, -3.000F, 0.000F, 0.000F, -0.300F));
        PartDefinition n2 = n0.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(28, 55).addBox(0.000F, -1.000F, -2.000F, 9.000F, 2.000F, 3.000F)
                        .texOffs(0, 18).addBox(0.000F, 0.000F, -1.000F, 9.000F, 0.000F, 11.000F),
                PartPose.offsetAndRotation(4.000F, -4.000F, -3.000F, 0.000F, 0.000F, 0.000F));
        n2.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(102, 55).addBox(0.000F, -1.000F, -2.000F, 9.000F, 1.000F, 2.000F)
                        .texOffs(66, 29).addBox(0.000F, 0.000F, -1.000F, 9.000F, 0.000F, 8.000F)
                        .texOffs(0, 60).addBox(-1.000F, -3.000F, -2.000F, 2.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(9.000F, 0.000F, 0.000F, 0.000F, -0.220F, 0.120F));
        PartDefinition n3 = n0.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(52, 55).addBox(-9.000F, -1.000F, -2.000F, 9.000F, 2.000F, 3.000F)
                        .texOffs(40, 18).addBox(-9.000F, 0.000F, -1.000F, 9.000F, 0.000F, 11.000F),
                PartPose.offsetAndRotation(-4.000F, -4.000F, -3.000F, 0.000F, 0.000F, 0.000F));
        n3.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(6, 60).addBox(-9.000F, -1.000F, -2.000F, 9.000F, 1.000F, 2.000F)
                        .texOffs(0, 39).addBox(-9.000F, 0.000F, -1.000F, 9.000F, 0.000F, 8.000F)
                        .texOffs(28, 60).addBox(-1.000F, -3.000F, -2.000F, 2.000F, 2.000F, 1.000F),
                PartPose.offsetAndRotation(-9.000F, 0.000F, 0.000F, 0.000F, 0.220F, -0.120F));
        n0.addOrReplaceChild("extra_a", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_b", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("extra_c", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n4 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(48, 29).addBox(-2.000F, -2.000F, 0.000F, 4.000F, 4.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, -3.000F, 8.000F, 0.550F, 0.000F, 0.000F));
        PartDefinition n5 = n4.addOrReplaceChild("p5", CubeListBuilder.create()
                        .texOffs(34, 39).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, 0.550F, 0.000F, 0.000F));
        PartDefinition n6 = n5.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(50, 39).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, 0.550F, 0.000F, 0.000F));
        PartDefinition n7 = n6.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(66, 39).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, 0.550F, 0.000F, 0.000F));
        PartDefinition n8 = n7.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(82, 39).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, 0.500F, 0.000F, 0.000F));
        n8.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(80, 18).addBox(-2.500F, -2.500F, 0.000F, 5.000F, 5.000F, 5.000F)
                        .texOffs(76, 55).addBox(-1.000F, -1.000F, 5.000F, 2.000F, 2.000F, 3.000F)
                        .texOffs(86, 55).addBox(-0.500F, 0.000F, 7.000F, 1.000F, 3.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.000F, 0.550F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(100, 18).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 6.000F, 4.000F)
                        .texOffs(98, 39).addBox(-1.500F, 4.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(24, 47).addBox(-2.000F, 8.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(4.000F, 14.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(0, 29).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 6.000F, 4.000F)
                        .texOffs(110, 39).addBox(-1.500F, 4.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(42, 47).addBox(-2.000F, 8.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(-4.000F, 14.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(16, 29).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 6.000F, 4.000F)
                        .texOffs(0, 47).addBox(-1.500F, 4.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(60, 47).addBox(-2.000F, 8.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(4.000F, 14.000F, 5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(32, 29).addBox(-2.000F, -1.000F, -2.000F, 4.000F, 6.000F, 4.000F)
                        .texOffs(12, 47).addBox(-1.500F, 4.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(78, 47).addBox(-2.000F, 8.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(-4.000F, 14.000F, 5.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition barghest(MeshDefinition mesh, PartDefinition root) {
        PartDefinition n0 = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.000F, -5.000F, -8.000F, 10.000F, 10.000F, 9.000F)
                        .texOffs(38, 0).addBox(-3.500F, -3.000F, 1.000F, 7.000F, 7.000F, 8.000F),
                PartPose.offsetAndRotation(0.000F, 12.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n1 = n0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(68, 0).addBox(-3.500F, -3.000F, -6.000F, 7.000F, 6.000F, 6.000F)
                        .texOffs(86, 31).addBox(-2.500F, 0.000F, -10.000F, 5.000F, 2.000F, 4.000F)
                        .texOffs(36, 38).addBox(-2.000F, 3.000F, -9.000F, 4.000F, 1.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, -8.000F, 0.000F, 0.000F, 0.000F));
        PartDefinition n2 = n1.addOrReplaceChild("p8", CubeListBuilder.create()
                        .texOffs(104, 31).addBox(-1.000F, -4.000F, -1.000F, 2.000F, 4.000F, 2.000F),
                PartPose.offsetAndRotation(3.000F, -3.000F, -3.000F, 0.150F, 0.000F, 0.700F));
        PartDefinition n3 = n2.addOrReplaceChild("p7", CubeListBuilder.create()
                        .texOffs(52, 38).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, -3.500F, 0.000F, -0.600F, 0.000F, 0.100F));
        n3.addOrReplaceChild("p6", CubeListBuilder.create()
                        .texOffs(74, 38).addBox(-0.500F, -3.000F, -0.500F, 1.000F, 3.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -2.500F, 0.000F, -0.600F, 0.000F, 0.000F));
        PartDefinition n4 = n1.addOrReplaceChild("p11", CubeListBuilder.create()
                        .texOffs(112, 31).addBox(-1.000F, -4.000F, -1.000F, 2.000F, 4.000F, 2.000F),
                PartPose.offsetAndRotation(-3.000F, -3.000F, -3.000F, 0.150F, 0.000F, -0.700F));
        PartDefinition n5 = n4.addOrReplaceChild("p10", CubeListBuilder.create()
                        .texOffs(60, 38).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 3.000F, 2.000F),
                PartPose.offsetAndRotation(0.000F, -3.500F, 0.000F, -0.600F, 0.000F, -0.100F));
        n5.addOrReplaceChild("p9", CubeListBuilder.create()
                        .texOffs(78, 38).addBox(-0.500F, -3.000F, -0.500F, 1.000F, 3.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -2.500F, 0.000F, -0.600F, 0.000F, 0.000F));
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
        PartDefinition n6 = n0.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(108, 19).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, -2.000F, 9.000F, -0.450F, 0.000F, 0.000F));
        PartDefinition n7 = n6.addOrReplaceChild("p13", CubeListBuilder.create()
                        .texOffs(0, 31).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.500F, -0.200F, 0.000F, 0.000F));
        PartDefinition n8 = n7.addOrReplaceChild("p14", CubeListBuilder.create()
                        .texOffs(0, 38).addBox(-1.000F, -1.000F, 0.000F, 2.000F, 2.000F, 4.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 4.500F, -0.200F, 0.000F, 0.000F));
        n8.addOrReplaceChild("p15", CubeListBuilder.create()
                        .texOffs(12, 38).addBox(-1.500F, -1.500F, 0.000F, 3.000F, 3.000F, 3.000F),
                PartPose.offsetAndRotation(0.000F, 0.000F, 3.000F, 0.000F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p1", CubeListBuilder.create()
                        .texOffs(24, 38).addBox(-0.500F, -4.000F, -1.000F, 1.000F, 4.000F, 2.000F)
                        .texOffs(88, 38).addBox(-0.500F, -5.000F, 0.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -5.000F, -6.000F, -0.600F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p2", CubeListBuilder.create()
                        .texOffs(30, 38).addBox(-0.500F, -4.000F, -1.000F, 1.000F, 4.000F, 2.000F)
                        .texOffs(92, 38).addBox(-0.500F, -5.000F, 0.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -5.000F, -3.000F, -0.600F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p3", CubeListBuilder.create()
                        .texOffs(68, 38).addBox(-0.500F, -3.000F, -1.000F, 1.000F, 3.000F, 2.000F)
                        .texOffs(96, 38).addBox(-0.500F, -4.000F, 0.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -5.000F, 0.000F, -0.600F, 0.000F, 0.000F));
        n0.addOrReplaceChild("p4", CubeListBuilder.create()
                        .texOffs(82, 38).addBox(-0.500F, -2.000F, -1.000F, 1.000F, 2.000F, 2.000F)
                        .texOffs(100, 38).addBox(-0.500F, -3.000F, 0.000F, 1.000F, 1.000F, 1.000F),
                PartPose.offsetAndRotation(0.000F, -5.000F, 4.000F, -0.600F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(94, 0).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 7.000F, 5.000F)
                        .texOffs(60, 19).addBox(-1.500F, 5.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(14, 31).addBox(-2.000F, 9.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(4.000F, 13.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 7.000F, 5.000F)
                        .texOffs(72, 19).addBox(-1.500F, 5.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(32, 31).addBox(-2.000F, 9.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(-4.000F, 13.000F, -5.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(20, 19).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 7.000F, 5.000F)
                        .texOffs(84, 19).addBox(-1.500F, 5.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(50, 31).addBox(-2.000F, 9.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(3.000F, 13.000F, 6.000F, 0.000F, 0.000F, 0.000F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(40, 19).addBox(-2.500F, -1.000F, -2.500F, 5.000F, 7.000F, 5.000F)
                        .texOffs(96, 19).addBox(-1.500F, 5.000F, -1.000F, 3.000F, 5.000F, 3.000F)
                        .texOffs(68, 31).addBox(-2.000F, 9.000F, -3.000F, 4.000F, 2.000F, 5.000F),
                PartPose.offsetAndRotation(-3.000F, 13.000F, 6.000F, 0.000F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private CatalogGiantLayers() {
    }
}
