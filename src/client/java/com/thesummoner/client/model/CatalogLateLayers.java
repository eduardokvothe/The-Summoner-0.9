package com.thesummoner.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Geometria dos demonios acrescentados depois do catalogo. */
final class CatalogLateLayers {

    private CatalogLateLayers() {
    }

    static LayerDefinition create(String species, MeshDefinition mesh, PartDefinition root) {
        return switch (species) {
            case "zaratan" -> zaratan(mesh, root);
            case "peryton" -> peryton(mesh, root);
            case "alicorn" -> alicorn(mesh, root);
            case "polarion" -> bird(mesh, root, true);
            case "halcyon" -> bird(mesh, root, false);
            case "nandi" -> nandi(mesh, root);
            case "catoblepas" -> catoblepas(mesh, root);
            case "wendigo" -> wendigo(mesh, root);
            case "minotaur" -> minotaur(mesh, root);
            case "ifrit" -> ifrit(mesh, root);
            case "dragon" -> dragon(mesh, root);
            case "mara" -> mara(mesh, root);
            default -> mara(mesh, root);
        };
    }

    private static void extras(PartDefinition body) {
        body.addOrReplaceChild("extra_a", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("extra_b", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("extra_c", CubeListBuilder.create(), PartPose.ZERO);
    }

    private static void wings(PartDefinition body, float y, float z) {
        PartDefinition left = body.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(0, 40).addBox(0.0F, -1.0F, -2.0F, 12.0F, 1.0F, 8.0F)
                        .texOffs(40, 40).addBox(10.0F, -0.5F, -1.0F, 6.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(3.0F, y, z, 0.0F, 0.0F, -0.2F));
        left.addOrReplaceChild("tip_l", CubeListBuilder.create()
                        .texOffs(64, 40).addBox(0.0F, -0.4F, -1.0F, 5.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(15.0F, 0.0F, 1.0F, 0.0F, 0.2F, 0.15F));
        PartDefinition right = body.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-12.0F, -1.0F, -2.0F, 12.0F, 1.0F, 8.0F)
                        .texOffs(40, 50).addBox(-16.0F, -0.5F, -1.0F, 6.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(-3.0F, y, z, 0.0F, 0.0F, 0.2F));
        right.addOrReplaceChild("tip_r", CubeListBuilder.create()
                        .texOffs(64, 50).addBox(-5.0F, -0.4F, -1.0F, 5.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(-15.0F, 0.0F, 1.0F, 0.0F, -0.2F, -0.15F));
    }

    private static void noWings(PartDefinition body) {
        body.addOrReplaceChild("extra_l", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("extra_r", CubeListBuilder.create(), PartPose.ZERO);
    }

    private static void legs(PartDefinition root, float y, float x, float z) {
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(80, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(x, y, -z));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(92, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(-x, y, -z));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(104, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(x, y, z));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(116, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(-x, y, z));
    }

    private static LayerDefinition zaratan(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8.0F, -3.0F, -9.0F, 16.0F, 6.0F, 18.0F)
                        .texOffs(0, 24).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 4.0F, 14.0F)
                        .texOffs(56, 24).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 2.0F, 10.0F)
                        .texOffs(68, 0).addBox(-6.0F, 2.0F, -7.0F, 12.0F, 2.0F, 14.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(96, 24).addBox(-2.5F, -2.0F, -6.0F, 5.0F, 4.0F, 6.0F)
                        .texOffs(96, 34).addBox(-1.5F, -0.5F, -8.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, -9.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                        .texOffs(108, 34).addBox(-1.5F, 0.0F, -3.0F, 3.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 1.5F, -5.0F));
        noWings(body);
        extras(body);
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(80, 36).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F),
                PartPose.offset(0.0F, 1.0F, 9.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(80, 16).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 3.0F, 6.0F),
                PartPose.offset(7.0F, 19.0F, -5.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(100, 16).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 3.0F, 6.0F),
                PartPose.offset(-7.0F, 19.0F, -5.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(80, 42).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 3.0F, 6.0F),
                PartPose.offset(7.0F, 19.0F, 5.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(100, 42).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 3.0F, 6.0F),
                PartPose.offset(-7.0F, 19.0F, 5.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static LayerDefinition peryton(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -3.0F, -7.0F, 7.0F, 7.0F, 12.0F)
                        .texOffs(38, 0).addBox(-3.0F, -2.0F, 4.0F, 6.0F, 5.0F, 4.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(58, 0).addBox(-2.5F, -6.0F, -3.0F, 5.0F, 6.0F, 5.0F)
                        .texOffs(78, 0).addBox(-1.5F, -3.0F, -6.0F, 3.0F, 3.0F, 3.0F),
                PartPose.offset(0.0F, -2.0F, -6.0F));
        antler(head, 2.0F, true);
        antler(head, -2.0F, false);
        wings(body, -2.0F, -1.0F);
        extras(body);
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 8.0F, 0.4F, 0.0F, 0.0F));
        legs(root, 16.0F, 2.2F, 4.0F);
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static void antler(PartDefinition head, float x, boolean left) {
        PartDefinition base = head.addOrReplaceChild(left ? "antler_l" : "antler_r", CubeListBuilder.create()
                        .texOffs(100, 0).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(x, -6.0F, -1.0F, -0.3F, 0.0F, left ? 0.35F : -0.35F));
        base.addOrReplaceChild(left ? "tine_l" : "tine_r", CubeListBuilder.create()
                        .texOffs(104, 0).addBox(-0.4F, -3.0F, -0.4F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.4F, 0.0F, left ? 0.5F : -0.5F));
    }

    private static LayerDefinition alicorn(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 14.0F)
                        .texOffs(44, 0).addBox(-3.0F, 3.0F, -6.0F, 6.0F, 2.0F, 10.0F),
                PartPose.offset(0.0F, 11.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(76, 0).addBox(-2.5F, -7.0F, -3.0F, 5.0F, 7.0F, 5.0F)
                        .texOffs(96, 0).addBox(-1.5F, -3.0F, -7.0F, 3.0F, 3.0F, 4.0F)
                        .texOffs(110, 0).addBox(-0.5F, -10.0F, -5.0F, 1.0F, 6.0F, 1.0F),
                PartPose.offset(0.0F, -2.0F, -7.0F));
        head.addOrReplaceChild("mane", CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-1.0F, -6.0F, 1.0F, 2.0F, 6.0F, 3.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        wings(body, -3.0F, 0.0F);
        extras(body);
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(12, 24).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 6.0F, 0.5F, 0.0F, 0.0F));
        legs(root, 15.0F, 2.5F, 4.5F);
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static LayerDefinition bird(MeshDefinition mesh, PartDefinition root, boolean ice) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 8.0F)
                        .texOffs(28, 0).addBox(-2.5F, 2.0F, -3.0F, 5.0F, 2.0F, 6.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(50, 0).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                        .texOffs(66, 0).addBox(-1.0F, -2.0F, -5.0F, 2.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, -2.0F, -3.0F));
        head.addOrReplaceChild("crest", CubeListBuilder.create()
                        .texOffs(76, 0).addBox(-0.5F, -4.0F, -1.0F, 1.0F, 4.0F, 3.0F)
                        .texOffs(84, 0).addBox(-1.5F, -3.0F, 0.0F, 3.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, ice ? -0.2F : -0.45F, 0.0F, 0.0F));
        wings(body, -1.0F, 0.0F);
        extras(body);
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(92, 0).addBox(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 7.0F)
                        .texOffs(92, 8).addBox(-1.0F, -0.5F, 6.0F, 2.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 0.25F, 0.0F, 0.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(104, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(1.5F, 18.0F, 0.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(112, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(-1.5F, 18.0F, 0.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(104, 8).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 1.0F, 3.0F),
                PartPose.offset(1.5F, 22.0F, 0.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(112, 8).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 1.0F, 3.0F),
                PartPose.offset(-1.5F, 22.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static LayerDefinition nandi(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -4.0F, -8.0F, 10.0F, 9.0F, 14.0F)
                        .texOffs(48, 0).addBox(-4.0F, -2.0F, 5.0F, 8.0F, 6.0F, 4.0F),
                PartPose.offset(0.0F, 13.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(72, 0).addBox(-3.5F, -4.0F, -5.0F, 7.0F, 6.0F, 6.0F)
                        .texOffs(98, 0).addBox(-2.0F, -1.0F, -8.0F, 4.0F, 3.0F, 3.0F)
                        .texOffs(112, 0).addBox(-2.5F, 1.0F, -7.5F, 1.0F, 3.0F, 1.0F)
                        .texOffs(116, 0).addBox(1.5F, 1.0F, -7.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -2.0F, -8.0F));
        head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(0, 24).addBox(0.0F, -2.0F, -0.5F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(3.0F, -4.0F, -2.0F));
        head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(6, 24).addBox(-2.0F, -2.0F, -0.5F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(-3.0F, -4.0F, -2.0F));
        noWings(body);
        extras(body);
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(12, 24).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, 9.0F));
        legs(root, 17.0F, 3.0F, 4.5F);
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static LayerDefinition catoblepas(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 13.0F)
                        .texOffs(46, 0).addBox(-4.0F, 3.0F, -5.0F, 8.0F, 2.0F, 10.0F),
                PartPose.offset(0.0F, 13.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-3.5F, -3.0F, -6.0F, 7.0F, 6.0F, 6.0F)
                        .texOffs(0, 22).addBox(-2.0F, 0.0F, -9.0F, 4.0F, 3.0F, 3.0F)
                        .texOffs(14, 22).addBox(-4.5F, -5.0F, -2.0F, 2.0F, 4.0F, 2.0F)
                        .texOffs(22, 22).addBox(2.5F, -5.0F, -2.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, -7.0F, 0.35F, 0.0F, 0.0F));
        head.addOrReplaceChild("horn", CubeListBuilder.create()
                        .texOffs(30, 22).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -3.0F, -3.0F));
        noWings(body);
        extras(body);
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(34, 22).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 6.0F, 0.3F, 0.0F, 0.0F));
        legs(root, 16.0F, 3.0F, 4.0F);
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static LayerDefinition wendigo(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -2.0F, -2.0F, 6.0F, 10.0F, 4.0F)
                        .texOffs(20, 0).addBox(-3.5F, 6.0F, -2.5F, 7.0F, 3.0F, 5.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(44, 0).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 5.0F)
                        .texOffs(66, 0).addBox(-1.5F, -2.0F, -5.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, -2.0F, 0.0F));
        antler(head, 2.2F, true);
        antler(head, -2.2F, false);
        noWings(body);
        extras(body);
        body.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.ZERO);
        arm(root, "limb_a", 4.5F, true);
        arm(root, "limb_b", -4.5F, false);
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(76, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offset(2.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(88, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offset(-2.0F, 14.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static void arm(PartDefinition root, String name, float x, boolean left) {
        PartDefinition arm = root.addOrReplaceChild(name, CubeListBuilder.create()
                        .texOffs(left ? 100 : 112, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offsetAndRotation(x, 8.0F, 0.0F, 0.0F, 0.0F, left ? -0.08F : 0.08F));
        arm.addOrReplaceChild(name + "_claw", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F)
                        .texOffs(12, 16).addBox(-2.0F, 6.0F, -3.0F, 4.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 7.0F, 0.0F));
    }

    private static LayerDefinition minotaur(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -2.0F, -2.5F, 8.0F, 11.0F, 5.0F)
                        .texOffs(26, 0).addBox(-4.5F, 7.0F, -3.0F, 9.0F, 3.0F, 6.0F),
                PartPose.offset(0.0F, 4.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-3.5F, -6.0F, -4.0F, 7.0F, 6.0F, 6.0F)
                        .texOffs(82, 0).addBox(-2.0F, -2.0F, -7.0F, 4.0F, 3.0F, 3.0F)
                        .texOffs(96, 0).addBox(-6.0F, -7.0F, -1.0F, 3.0F, 2.0F, 2.0F)
                        .texOffs(106, 0).addBox(3.0F, -7.0F, -1.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, -2.0F, -1.0F));
        head.addOrReplaceChild("ring", CubeListBuilder.create()
                        .texOffs(116, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, -7.0F));
        noWings(body);
        extras(body);
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 6.0F, 1.0F),
                PartPose.offset(0.0F, 8.0F, 2.5F));
        arm(root, "limb_a", 5.5F, true);
        arm(root, "limb_b", -5.5F, false);
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(8, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offset(2.2F, 15.0F, 0.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(24, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offset(-2.2F, 15.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static LayerDefinition ifrit(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -2.0F, -2.0F, 7.0F, 11.0F, 4.0F)
                        .texOffs(22, 0).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 4.0F, 5.0F),
                PartPose.offset(0.0F, 5.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F)
                        .texOffs(72, 0).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 3.0F, 2.0F)
                        .texOffs(80, 0).addBox(-2.5F, -8.0F, 0.0F, 1.0F, 3.0F, 1.0F)
                        .texOffs(84, 0).addBox(1.5F, -8.0F, 0.0F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -2.0F, 0.0F));
        head.addOrReplaceChild("flame", CubeListBuilder.create()
                        .texOffs(88, 0).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                PartPose.offset(0.0F, -8.0F, 0.0F));
        noWings(body);
        extras(body);
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(100, 0).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 2.0F, 0.4F, 0.0F, 0.0F));
        arm(root, "limb_a", 5.0F, true);
        arm(root, "limb_b", -5.0F, false);
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(0, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(2.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(12, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-2.0F, 16.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static LayerDefinition dragon(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -4.0F, -8.0F, 10.0F, 8.0F, 16.0F)
                        .texOffs(52, 0).addBox(-3.0F, -6.0F, -4.0F, 6.0F, 2.0F, 10.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-3.0F, -3.0F, -7.0F, 6.0F, 5.0F, 7.0F)
                        .texOffs(0, 26).addBox(-2.0F, -1.0F, -11.0F, 4.0F, 3.0F, 4.0F)
                        .texOffs(16, 26).addBox(-3.5F, -6.0F, -2.0F, 2.0F, 4.0F, 2.0F)
                        .texOffs(24, 26).addBox(1.5F, -6.0F, -2.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(0.0F, -2.0F, -8.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                        .texOffs(32, 26).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 2.0F, -6.0F));
        wings(body, -3.0F, 0.0F);
        extras(body);
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(48, 26).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 8.0F));
        tail.addOrReplaceChild("tail2", CubeListBuilder.create()
                        .texOffs(72, 26).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 7.0F)
                        .texOffs(90, 26).addBox(-0.5F, -2.0F, 6.0F, 1.0F, 4.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 7.0F));
        legs(root, 16.0F, 3.0F, 4.5F);
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static LayerDefinition mara(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -3.0F, -7.0F, 6.0F, 6.0F, 12.0F)
                        .texOffs(36, 0).addBox(-2.5F, 2.0F, -5.0F, 5.0F, 2.0F, 9.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-2.0F, -3.0F, -5.0F, 4.0F, 4.0F, 5.0F)
                        .texOffs(82, 0).addBox(-1.5F, -1.0F, -8.0F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, -1.0F, -7.0F));
        head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(94, 0).addBox(0.0F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, -3.0F, -2.0F, 0.0F, 0.0F, 0.3F));
        head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(98, 0).addBox(-1.0F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, -3.0F, -2.0F, 0.0F, 0.0F, -0.3F));
        noWings(body);
        extras(body);
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(102, 0).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 5.0F, 0.4F, 0.0F, 0.0F));
        legs(root, 17.0F, 2.0F, 4.0F);
        return LayerDefinition.create(mesh, 128, 64);
    }
}
