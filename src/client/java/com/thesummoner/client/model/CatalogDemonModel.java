package com.thesummoner.client.model;

import com.thesummoner.client.renderer.DemonRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Modelos próprios dos vinte demônios do catálogo: cubos, articulações e animação
 * no mesmo estilo dos quinze primeiros.
 */
public class CatalogDemonModel extends DemonModel {

    private final String species;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart limbA;
    private final ModelPart limbB;
    private final ModelPart limbC;
    private final ModelPart limbD;
    private final ModelPart extraL;
    private final ModelPart extraR;
    private final ModelPart tail;
    private final ModelPart extraA;
    private final ModelPart extraB;
    private final ModelPart extraC;

    public CatalogDemonModel(ModelPart root, String species) {
        super(root);
        this.species = species;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.limbA = root.getChild("limb_a");
        this.limbB = root.getChild("limb_b");
        this.limbC = root.getChild("limb_c");
        this.limbD = root.getChild("limb_d");
        this.extraL = this.body.getChild("extra_l");
        this.extraR = this.body.getChild("extra_r");
        this.tail = this.body.getChild("tail");
        this.extraA = this.body.getChild("extra_a");
        this.extraB = this.body.getChild("extra_b");
        this.extraC = this.body.getChild("extra_c");
    }

    public static LayerDefinition createBodyLayer(String species) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        return switch (species) {
            case "barkling" -> barkling(mesh, root);
            case "arach" -> arach(mesh, root);
            case "kamaitachi" -> kamaitachi(mesh, root);
            case "raiju" -> raiju(mesh, root);
            case "felid" -> felid(mesh, root);
            case "anubid" -> anubid(mesh, root);
            case "lycan" -> lycan(mesh, root);
            case "caladrius" -> caladrius(mesh, root);
            case "gryphowl" -> gryphowl(mesh, root);
            case "chamrosh" -> chamrosh(mesh, root);
            case "shrike" -> shrike(mesh, root);
            case "vesp" -> vesp(mesh, root);
            case "strix" -> strix(mesh, root);
            case "hydra" -> hydra(mesh, root);
            case "sobek" -> sobek(mesh, root);
            case "nanaue" -> nanaue(mesh, root);
            case "oni" -> oni(mesh, root);
            case "hippogriff" -> hippogriff(mesh, root);
            case "sleipnir" -> sleipnir(mesh, root);
            case "ahool" -> ahool(mesh, root);
            case "wraith" -> wraith(mesh, root);
            case "gremlin" -> gremlin(mesh, root);
            case "manticore" -> manticore(mesh, root);
            case "barghest" -> barghest(mesh, root);
            default -> felid(mesh, root);
        };
    }

    private static void dummy(PartDefinition parent, String name) {
        parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
    }

    /** Quadrúpede reptiliano de couro marrom com lâminas nas costas. */
    private static LayerDefinition barkling(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -3.0F, -6.0F, 7.0F, 5.0F, 12.0F)
                        .texOffs(38, 0).addBox(-0.5F, -6.0F, -5.0F, 1.0F, 4.0F, 3.0F)
                        .texOffs(46, 0).addBox(-0.5F, -6.5F, -1.0F, 1.0F, 4.0F, 3.0F)
                        .texOffs(54, 0).addBox(-0.5F, -6.0F, 3.0F, 1.0F, 4.0F, 3.0F),
                PartPose.offset(0.0F, 18.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(62, 0).addBox(-2.5F, -2.0F, -5.0F, 5.0F, 4.0F, 5.0F)
                        .texOffs(82, 0).addBox(-1.5F, 0.0F, -7.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, -1.0F, -6.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(92, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offset(3.0F, 19.0F, -4.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(100, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offset(-3.0F, 19.0F, -4.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(108, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offset(3.0F, 19.0F, 4.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(116, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offset(-3.0F, 19.0F, 4.0F));
        dummy(body, "extra_l"); dummy(body, "extra_r"); dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(38, 7).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 6.0F, -0.35F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Aranha gigante de carapaça escura. */
    private static LayerDefinition arach(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 6.0F, 8.0F)
                        .texOffs(32, 0).addBox(-5.0F, -4.0F, 3.0F, 10.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(68, 0).addBox(-3.0F, -2.0F, -5.0F, 6.0F, 5.0F, 5.0F)
                        .texOffs(90, 0).addBox(-3.5F, 1.0F, -7.0F, 2.0F, 2.0F, 2.0F)
                        .texOffs(98, 0).addBox(1.5F, 1.0F, -7.0F, 2.0F, 2.0F, 2.0F)
                        .texOffs(106, 0).addBox(-1.0F, -1.0F, -6.5F, 2.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, -5.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(90, 4).addBox(0.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, 17.0F, -3.0F, 0.0F, 0.45F, 0.45F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(90, 8).addBox(-10.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, 17.0F, -3.0F, 0.0F, -0.45F, -0.45F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(68, 12).addBox(0.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, 17.0F, 2.0F, 0.0F, -0.45F, 0.45F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(92, 12).addBox(-10.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, 17.0F, 2.0F, 0.0F, 0.45F, -0.45F));
        body.addOrReplaceChild("extra_l", CubeListBuilder.create().texOffs(68, 10).addBox(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, 1.0F, -1.0F, 0.0F, 0.15F, 0.35F));
        body.addOrReplaceChild("extra_r", CubeListBuilder.create().texOffs(0, 14).addBox(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, 1.0F, -1.0F, 0.0F, -0.15F, -0.35F));
        dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(114, 0).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 11.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Doninha com lâminas ósseas no lugar das patas. */
    private static LayerDefinition kamaitachi(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.5F, -2.5F, -7.0F, 5.0F, 5.0F, 14.0F),
                PartPose.offset(0.0F, 18.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(38, 0).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 5.0F)
                        .texOffs(56, 0).addBox(-1.5F, 0.0F, -7.0F, 3.0F, 2.0F, 2.0F)
                        .texOffs(66, 0).addBox(-2.5F, -4.0F, -2.0F, 2.0F, 2.0F, 1.0F)
                        .texOffs(72, 0).addBox(0.5F, -4.0F, -2.0F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, -1.0F, -7.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(78, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                        .texOffs(86, 0).addBox(-0.5F, 3.0F, -4.0F, 1.0F, 2.0F, 4.0F),
                PartPose.offset(2.2F, 20.0F, -4.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(96, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                        .texOffs(104, 0).addBox(-0.5F, 3.0F, -4.0F, 1.0F, 2.0F, 4.0F),
                PartPose.offset(-2.2F, 20.0F, -4.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(114, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                        .texOffs(66, 3).addBox(-0.5F, 3.0F, -4.0F, 1.0F, 2.0F, 4.0F),
                PartPose.offset(2.2F, 20.0F, 4.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(56, 4).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                        .texOffs(76, 6).addBox(-0.5F, 3.0F, -4.0F, 1.0F, 2.0F, 4.0F),
                PartPose.offset(-2.2F, 20.0F, 4.0F));
        dummy(body, "extra_l"); dummy(body, "extra_r"); dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(86, 6).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 7.0F, -0.4F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Mustelídeo azul-elétrico com cauda felpuda. */
    private static LayerDefinition raiju(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 10.0F)
                        .texOffs(32, 0).addBox(-2.0F, -4.5F, -4.0F, 4.0F, 2.0F, 8.0F),
                PartPose.offset(0.0F, 17.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-2.5F, -2.5F, -4.0F, 5.0F, 5.0F, 5.0F)
                        .texOffs(76, 0).addBox(-1.5F, 0.0F, -6.0F, 3.0F, 2.0F, 2.0F)
                        .texOffs(86, 0).addBox(-3.0F, -4.5F, -1.0F, 2.0F, 3.0F, 1.0F)
                        .texOffs(92, 0).addBox(1.0F, -4.5F, -1.0F, 2.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -1.0F, -5.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(98, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offset(2.4F, 18.0F, -3.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(106, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offset(-2.4F, 18.0F, -3.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(114, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offset(2.4F, 18.0F, 3.5F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(76, 4).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offset(-2.4F, 18.0F, 3.5F));
        dummy(body, "extra_l"); dummy(body, "extra_r"); dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(84, 8).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 5.0F, -0.55F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Pantera demoníaca musculosa. */
    private static LayerDefinition felid(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 7.0F, 10.0F)
                        .texOffs(36, 0).addBox(-3.5F, -3.5F, 2.0F, 7.0F, 6.0F, 8.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(66, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 6.0F)
                        .texOffs(90, 0).addBox(-2.0F, 0.0F, -8.0F, 4.0F, 3.0F, 3.0F)
                        .texOffs(104, 0).addBox(-3.5F, -5.0F, -1.0F, 2.0F, 3.0F, 1.0F)
                        .texOffs(110, 0).addBox(1.5F, -5.0F, -1.0F, 2.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -2.0F, -8.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(116, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                        .texOffs(90, 6).addBox(-1.5F, 8.0F, -3.0F, 3.0F, 2.0F, 4.0F),
                PartPose.offset(3.2F, 14.0F, -5.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(104, 4).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                        .texOffs(66, 12).addBox(-1.5F, 8.0F, -3.0F, 3.0F, 2.0F, 4.0F),
                PartPose.offset(-3.2F, 14.0F, -5.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(116, 11).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                        .texOffs(80, 12).addBox(-1.5F, 8.0F, -2.0F, 3.0F, 2.0F, 4.0F),
                PartPose.offset(3.0F, 14.0F, 6.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(36, 14).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                        .texOffs(48, 14).addBox(-1.5F, 8.0F, -2.0F, 3.0F, 2.0F, 4.0F),
                PartPose.offset(-3.0F, 14.0F, 6.0F));
        dummy(body, "extra_l"); dummy(body, "extra_r"); dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 17).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 10.0F, -0.5F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Humanoide de cabeça de chacal. */
    private static LayerDefinition anubid(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 10.0F, 5.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(26, 0).addBox(-3.0F, -7.0F, -4.0F, 6.0F, 7.0F, 6.0F)
                        .texOffs(50, 0).addBox(-2.0F, -4.0F, -8.0F, 4.0F, 3.0F, 4.0F)
                        .texOffs(66, 0).addBox(-3.5F, -10.0F, -1.0F, 2.0F, 4.0F, 1.0F)
                        .texOffs(72, 0).addBox(1.5F, -10.0F, -1.0F, 2.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(78, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(5.5F, 7.0F, 0.0F, -0.1F, 0.0F, -0.12F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(90, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(-5.5F, 7.0F, 0.0F, -0.1F, 0.0F, 0.12F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(102, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                        .texOffs(50, 7).addBox(-2.0F, 8.0F, -3.5F, 4.0F, 2.0F, 5.0F),
                PartPose.offset(2.2F, 14.0F, 0.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(114, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                        .texOffs(102, 11).addBox(-2.0F, 8.0F, -3.5F, 4.0F, 2.0F, 5.0F),
                PartPose.offset(-2.2F, 14.0F, 0.0F));
        dummy(body, "extra_l"); dummy(body, "extra_r"); dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(26, 13).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 2.5F, -0.6F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Humanoide lupino de pelagem cinza. */
    private static LayerDefinition lycan(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, 0.0F, -3.0F, 9.0F, 11.0F, 6.0F)
                        .texOffs(30, 0).addBox(-3.0F, -1.0F, 2.0F, 6.0F, 6.0F, 3.0F),
                PartPose.offset(0.0F, 5.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-3.5F, -7.0F, -4.0F, 7.0F, 7.0F, 7.0F)
                        .texOffs(76, 0).addBox(-2.0F, -4.0F, -8.0F, 4.0F, 4.0F, 4.0F)
                        .texOffs(92, 0).addBox(-4.0F, -10.0F, -1.0F, 3.0F, 4.0F, 1.0F)
                        .texOffs(100, 0).addBox(1.0F, -10.0F, -1.0F, 3.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(108, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                PartPose.offsetAndRotation(6.5F, 6.0F, 0.0F, -0.15F, 0.0F, -0.1F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(92, 5).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                PartPose.offsetAndRotation(-6.5F, 6.0F, 0.0F, -0.15F, 0.0F, 0.1F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(76, 8).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                        .texOffs(30, 14).addBox(-2.5F, 8.0F, -4.0F, 5.0F, 3.0F, 6.0F),
                PartPose.offset(2.5F, 13.0F, 0.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(52, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                        .texOffs(0, 17).addBox(-2.5F, 8.0F, -4.0F, 5.0F, 3.0F, 6.0F),
                PartPose.offset(-2.5F, 13.0F, 0.0F));
        dummy(body, "extra_l"); dummy(body, "extra_r"); dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(68, 20).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 3.0F, -0.7F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Ave branca de penas longas. */
    private static LayerDefinition caladrius(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -3.5F, -5.0F, 7.0F, 7.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, -0.35F, 0.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(34, 0).addBox(-2.0F, -6.0F, -3.0F, 4.0F, 7.0F, 4.0F)
                        .texOffs(50, 0).addBox(-2.5F, -9.0F, -4.0F, 5.0F, 4.0F, 5.0F)
                        .texOffs(70, 0).addBox(-1.0F, -7.0F, -7.0F, 2.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, -5.0F, 0.35F, 0.0F, 0.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(80, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F)
                        .texOffs(84, 0).addBox(-1.5F, 7.0F, -3.0F, 3.0F, 1.0F, 4.0F),
                PartPose.offset(2.0F, 16.0F, 1.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(98, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F)
                        .texOffs(102, 0).addBox(-1.5F, 7.0F, -3.0F, 3.0F, 1.0F, 4.0F),
                PartPose.offset(-2.0F, 16.0F, 1.0F));
        dummy(root, "limb_c"); dummy(root, "limb_d");
        body.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(70, 8).addBox(0.0F, 0.0F, -3.0F, 12.0F, 0.0F, 10.0F)
                        .texOffs(34, 11).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F),
                PartPose.offset(3.0F, -2.0F, -2.0F));
        body.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(0, 17).addBox(-12.0F, 0.0F, -3.0F, 12.0F, 0.0F, 10.0F)
                        .texOffs(44, 18).addBox(-12.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F),
                PartPose.offset(-3.0F, -2.0F, -2.0F));
        dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(72, 18).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 0.0F, 14.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 5.0F, 0.2F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Coruja-felino de voo silencioso. */
    private static LayerDefinition gryphowl(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 8.0F, 12.0F),
                PartPose.offset(0.0F, 13.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-4.0F, -5.0F, -5.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(72, 0).addBox(-1.5F, -1.0F, -8.0F, 3.0F, 3.0F, 3.0F)
                        .texOffs(84, 0).addBox(-5.0F, -7.0F, -2.0F, 3.0F, 3.0F, 1.0F)
                        .texOffs(92, 0).addBox(2.0F, -7.0F, -2.0F, 3.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -3.0F, -6.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(100, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                        .texOffs(72, 6).addBox(-2.0F, 8.0F, -3.5F, 4.0F, 2.0F, 5.0F),
                PartPose.offset(3.0F, 14.0F, -3.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(112, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                        .texOffs(90, 11).addBox(-2.0F, 8.0F, -3.5F, 4.0F, 2.0F, 5.0F),
                PartPose.offset(-3.0F, 14.0F, -3.0F));
        dummy(root, "limb_c"); dummy(root, "limb_d");
        body.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(40, 18).addBox(0.0F, 0.0F, -4.0F, 14.0F, 0.0F, 12.0F)
                        .texOffs(92, 18).addBox(0.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F),
                PartPose.offset(4.0F, -3.0F, -2.0F));
        body.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(0, 30).addBox(-14.0F, 0.0F, -4.0F, 14.0F, 0.0F, 12.0F)
                        .texOffs(0, 20).addBox(-14.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F),
                PartPose.offset(-4.0F, -3.0F, -2.0F));
        dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(92, 22).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 6.0F, -0.4F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Mini-grifo de cabeça de falcão e corpo de cão. */
    private static LayerDefinition chamrosh(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -3.5F, -6.0F, 7.0F, 7.0F, 8.0F)
                        .texOffs(30, 0).addBox(-3.0F, -3.0F, 2.0F, 6.0F, 6.0F, 7.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-2.5F, -4.0F, -4.0F, 5.0F, 6.0F, 5.0F)
                        .texOffs(76, 0).addBox(-1.5F, -2.0F, -8.0F, 3.0F, 3.0F, 4.0F),
                PartPose.offset(0.0F, -2.0F, -6.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(90, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F)
                        .texOffs(102, 0).addBox(-2.0F, 7.0F, -3.5F, 4.0F, 2.0F, 5.0F),
                PartPose.offset(2.8F, 15.0F, -4.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(76, 7).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F)
                        .texOffs(102, 7).addBox(-2.0F, 7.0F, -3.5F, 4.0F, 2.0F, 5.0F),
                PartPose.offset(-2.8F, 15.0F, -4.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(88, 10).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offset(2.5F, 15.0F, 5.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(56, 11).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offset(-2.5F, 15.0F, 5.0F));
        body.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(0, 15).addBox(0.0F, 0.0F, -3.0F, 12.0F, 0.0F, 10.0F)
                        .texOffs(100, 14).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F),
                PartPose.offset(3.0F, -3.0F, -2.0F));
        body.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(68, 20).addBox(-12.0F, 0.0F, -3.0F, 12.0F, 0.0F, 10.0F)
                        .texOffs(0, 25).addBox(-12.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F),
                PartPose.offset(-3.0F, -3.0F, -2.0F));
        dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(44, 21).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 9.0F, -0.45F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Ave predadora negra de asas longas. */
    private static LayerDefinition shrike(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -3.0F, -6.0F, 6.0F, 6.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, -0.25F, 0.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-2.5F, -3.0F, -4.0F, 5.0F, 5.0F, 5.0F)
                        .texOffs(56, 0).addBox(-1.5F, -1.0F, -8.0F, 3.0F, 2.0F, 4.0F)
                        .texOffs(70, 0).addBox(-1.0F, 1.0F, -8.0F, 2.0F, 1.0F, 3.0F)
                        .texOffs(80, 0).addBox(-0.5F, -5.0F, -1.0F, 1.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, -6.0F, 0.25F, 0.0F, 0.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(88, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F)
                        .texOffs(96, 0).addBox(-1.5F, 7.0F, -3.0F, 3.0F, 1.0F, 4.0F),
                PartPose.offset(2.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(110, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F)
                        .texOffs(70, 5).addBox(-1.5F, 7.0F, -3.0F, 3.0F, 1.0F, 4.0F),
                PartPose.offset(-2.0F, 16.0F, 0.0F));
        dummy(root, "limb_c"); dummy(root, "limb_d");
        body.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(36, 10).addBox(0.0F, 0.0F, -5.0F, 18.0F, 0.0F, 12.0F)
                        .texOffs(0, 22).addBox(0.0F, -1.0F, -1.0F, 18.0F, 2.0F, 2.0F),
                PartPose.offset(3.0F, -2.0F, -2.0F));
        body.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(40, 22).addBox(-18.0F, 0.0F, -5.0F, 18.0F, 0.0F, 12.0F)
                        .texOffs(0, 26).addBox(-18.0F, -1.0F, -1.0F, 18.0F, 2.0F, 2.0F),
                PartPose.offset(-3.0F, -2.0F, -2.0F));
        dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(96, 9).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 0.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 6.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Abelha-vespa do tamanho de um pombo. */
    private static LayerDefinition vesp(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.5F, -2.5F, -3.0F, 5.0F, 5.0F, 7.0F)
                        .texOffs(24, 0).addBox(-2.0F, -2.0F, 4.0F, 4.0F, 4.0F, 4.0F)
                        .texOffs(40, 0).addBox(-2.5F, -2.5F, -1.0F, 5.0F, 5.0F, 2.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(40, 7).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 4.0F)
                        .texOffs(54, 0).addBox(-3.0F, -4.0F, -2.0F, 1.0F, 3.0F, 1.0F)
                        .texOffs(58, 0).addBox(2.0F, -4.0F, -2.0F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, -3.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(56, 4).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offset(1.8F, 18.0F, -1.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(60, 4).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offset(-1.8F, 18.0F, -1.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(24, 8).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offset(1.8F, 18.0F, 2.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(28, 8).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offset(-1.8F, 18.0F, 2.0F));
        body.addOrReplaceChild("extra_l", CubeListBuilder.create().texOffs(0, 13).addBox(0.0F, 0.0F, -2.0F, 8.0F, 0.0F, 6.0F),
                PartPose.offsetAndRotation(2.5F, -1.0F, 0.0F, 0.0F, 0.0F, -0.3F));
        body.addOrReplaceChild("extra_r", CubeListBuilder.create().texOffs(28, 15).addBox(-8.0F, 0.0F, -2.0F, 8.0F, 0.0F, 6.0F),
                PartPose.offsetAndRotation(-2.5F, -1.0F, 0.0F, 0.0F, 0.0F, 0.3F));
        dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 19).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 1.0F, 8.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    /** Coruja quadrúpede de pontas vermelhas. */
    private static LayerDefinition strix(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 8.0F, 12.0F)
                        .texOffs(40, 0).addBox(-3.0F, -5.0F, -4.0F, 6.0F, 1.0F, 8.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(68, 0).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 7.0F, 7.0F)
                        .texOffs(98, 0).addBox(-1.5F, -1.0F, -8.0F, 3.0F, 3.0F, 3.0F)
                        .texOffs(110, 0).addBox(-5.0F, -6.0F, -2.0F, 3.0F, 3.0F, 1.0F)
                        .texOffs(118, 0).addBox(2.0F, -6.0F, -2.0F, 3.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -3.0F, -6.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(110, 4).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offset(3.0F, 17.0F, -4.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(98, 6).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offset(-3.0F, 17.0F, -4.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(40, 9).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offset(3.0F, 17.0F, 4.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(52, 9).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offset(-3.0F, 17.0F, 4.0F));
        body.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(64, 16).addBox(0.0F, 0.0F, -4.0F, 14.0F, 0.0F, 12.0F)
                        .texOffs(0, 20).addBox(0.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F),
                PartPose.offset(4.0F, -3.0F, -2.0F));
        body.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-14.0F, 0.0F, -4.0F, 14.0F, 0.0F, 12.0F)
                        .texOffs(32, 20).addBox(-14.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F),
                PartPose.offset(-4.0F, -3.0F, -2.0F));
        dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(52, 28).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 0.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 6.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Lagarto montável de três cabeças. */
    private static LayerDefinition hydra(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.0F, -5.0F, -8.0F, 12.0F, 9.0F, 16.0F),
                PartPose.offset(0.0F, 13.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-2.0F, -10.0F, -3.0F, 4.0F, 10.0F, 4.0F)
                        .texOffs(72, 0).addBox(-2.5F, -13.0F, -7.0F, 5.0F, 4.0F, 6.0F)
                        .texOffs(94, 0).addBox(-1.5F, -11.0F, -10.0F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, -3.0F, -7.0F));
        body.addOrReplaceChild("extra_a", CubeListBuilder.create()
                        .texOffs(106, 0).addBox(-2.0F, -9.0F, -2.0F, 3.0F, 9.0F, 3.0F)
                        .texOffs(72, 10).addBox(-2.5F, -12.0F, -6.0F, 4.0F, 4.0F, 5.0F),
                PartPose.offset(-5.0F, -3.0F, -6.0F));
        body.addOrReplaceChild("extra_b", CubeListBuilder.create()
                        .texOffs(94, 5).addBox(-1.0F, -9.0F, -2.0F, 3.0F, 9.0F, 3.0F)
                        .texOffs(106, 12).addBox(-1.5F, -12.0F, -6.0F, 4.0F, 4.0F, 5.0F),
                PartPose.offset(5.0F, -3.0F, -6.0F));
        dummy(body, "extra_c");
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(56, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F), PartPose.offset(4.5F, 17.0F, -5.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(90, 17).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F), PartPose.offset(-4.5F, 17.0F, -5.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(72, 19).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F), PartPose.offset(4.5F, 17.0F, 5.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(106, 21).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F), PartPose.offset(-4.5F, 17.0F, 5.0F));
        dummy(body, "extra_l"); dummy(body, "extra_r");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 25).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 8.0F, -0.35F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Crocodilo bípede. */
    private static LayerDefinition sobek(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 10.0F, 6.0F)
                        .texOffs(28, 0).addBox(-3.0F, -1.0F, 2.0F, 6.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-3.0F, -5.0F, -4.0F, 6.0F, 6.0F, 6.0F)
                        .texOffs(72, 0).addBox(-2.5F, -3.0F, -12.0F, 5.0F, 3.0F, 8.0F)
                        .texOffs(98, 0).addBox(-2.5F, 0.0F, -12.0F, 5.0F, 2.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(28, 8).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(5.5F, 7.0F, 0.0F, -0.2F, 0.0F, -0.1F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(98, 10).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(-5.5F, 7.0F, 0.0F, -0.2F, 0.0F, 0.1F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(110, 10).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                        .texOffs(72, 11).addBox(-2.5F, 8.0F, -4.0F, 5.0F, 2.0F, 6.0F),
                PartPose.offset(2.3F, 14.0F, 0.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(40, 12).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                        .texOffs(0, 16).addBox(-2.5F, 8.0F, -4.0F, 5.0F, 2.0F, 6.0F),
                PartPose.offset(-2.3F, 14.0F, 0.0F));
        dummy(body, "extra_l"); dummy(body, "extra_r"); dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(56, 19).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 3.0F, -0.5F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Híbrido de tubarão e macaco. */
    private static LayerDefinition nanaue(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, 0.0F, -3.0F, 9.0F, 11.0F, 6.0F)
                        .texOffs(30, 0).addBox(-0.5F, -4.0F, 1.0F, 1.0F, 5.0F, 6.0F),
                PartPose.offset(0.0F, 5.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(44, 0).addBox(-4.0F, -6.0F, -5.0F, 8.0F, 7.0F, 7.0F)
                        .texOffs(74, 0).addBox(-3.5F, -3.0F, -10.0F, 7.0F, 5.0F, 5.0F)
                        .texOffs(98, 0).addBox(-3.0F, 0.0F, -9.5F, 1.0F, 3.0F, 1.0F)
                        .texOffs(102, 0).addBox(2.0F, 0.0F, -9.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(106, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F),
                PartPose.offsetAndRotation(6.5F, 6.0F, 0.0F, -0.2F, 0.0F, -0.15F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(74, 10).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F),
                PartPose.offsetAndRotation(-6.5F, 6.0F, 0.0F, -0.2F, 0.0F, 0.15F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(90, 10).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                        .texOffs(30, 14).addBox(-2.5F, 8.0F, -4.0F, 5.0F, 3.0F, 6.0F),
                PartPose.offset(2.5F, 13.0F, 0.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(52, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                        .texOffs(106, 14).addBox(-2.5F, 8.0F, -4.0F, 5.0F, 3.0F, 6.0F),
                PartPose.offset(-2.5F, 13.0F, 0.0F));
        dummy(body, "extra_l"); dummy(body, "extra_r"); dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(0, 17).addBox(-1.5F, -8.0F, 0.0F, 3.0F, 10.0F, 8.0F)
                        .texOffs(90, 22).addBox(-0.5F, -10.0F, 6.0F, 1.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 3.0F, 0.4F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Humanoide vermelho colossal de chifres. */
    private static LayerDefinition oni(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.0F, 0.0F, -4.0F, 12.0F, 14.0F, 8.0F),
                PartPose.offset(0.0F, 2.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-4.5F, -8.0F, -5.0F, 9.0F, 8.0F, 8.0F)
                        .texOffs(74, 0).addBox(-3.0F, -4.0F, -7.0F, 6.0F, 4.0F, 2.0F)
                        .texOffs(90, 0).addBox(-5.5F, -12.0F, -2.0F, 3.0F, 5.0F, 3.0F)
                        .texOffs(102, 0).addBox(2.5F, -12.0F, -2.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(74, 8).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 14.0F, 5.0F),
                PartPose.offsetAndRotation(8.5F, 4.0F, 0.0F, -0.1F, 0.0F, -0.08F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(94, 8).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 14.0F, 5.0F),
                PartPose.offsetAndRotation(-8.5F, 4.0F, 0.0F, -0.1F, 0.0F, 0.08F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(40, 16).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                        .texOffs(0, 22).addBox(-3.0F, 8.0F, -4.5F, 6.0F, 2.0F, 7.0F),
                PartPose.offset(3.5F, 14.0F, 0.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(60, 27).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                        .texOffs(80, 27).addBox(-3.0F, 8.0F, -4.5F, 6.0F, 2.0F, 7.0F),
                PartPose.offset(-3.5F, 14.0F, 0.0F));
        dummy(body, "extra_l"); dummy(body, "extra_r"); dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        dummy(body, "tail");
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Águia na frente, cavalo atrás, asas. */
    private static LayerDefinition hippogriff(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -5.0F, -9.0F, 10.0F, 10.0F, 10.0F)
                        .texOffs(40, 0).addBox(-4.5F, -4.5F, 1.0F, 9.0F, 9.0F, 12.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-3.0F, -6.0F, -4.0F, 6.0F, 8.0F, 6.0F)
                        .texOffs(106, 0).addBox(-2.0F, -4.0F, -9.0F, 4.0F, 4.0F, 5.0F)
                        .texOffs(106, 9).addBox(-1.0F, 0.0F, -8.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, -4.0F, -9.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create()
                        .texOffs(106, 13).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                        .texOffs(82, 14).addBox(-2.5F, 8.0F, -4.0F, 5.0F, 2.0F, 6.0F),
                PartPose.offset(4.0F, 14.0F, -6.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create()
                        .texOffs(0, 20).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                        .texOffs(16, 20).addBox(-2.5F, 8.0F, -4.0F, 5.0F, 2.0F, 6.0F),
                PartPose.offset(-4.0F, 14.0F, -6.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create()
                        .texOffs(38, 21).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F)
                        .texOffs(54, 21).addBox(-2.5F, 10.0F, -3.0F, 5.0F, 2.0F, 5.0F),
                PartPose.offset(3.5F, 12.0F, 8.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create()
                        .texOffs(74, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F)
                        .texOffs(90, 25).addBox(-2.5F, 10.0F, -3.0F, 5.0F, 2.0F, 5.0F),
                PartPose.offset(-3.5F, 12.0F, 8.0F));
        body.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(0, 35).addBox(0.0F, 0.0F, -4.0F, 16.0F, 0.0F, 12.0F)
                        .texOffs(90, 32).addBox(0.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F),
                PartPose.offset(5.0F, -5.0F, -4.0F));
        body.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(56, 36).addBox(-16.0F, 0.0F, -4.0F, 16.0F, 0.0F, 12.0F)
                        .texOffs(0, 47).addBox(-16.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F),
                PartPose.offset(-5.0F, -5.0F, -4.0F));
        dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(36, 48).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 13.0F, -0.5F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** Cavalo de seis patas. */
    private static LayerDefinition sleipnir(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -5.0F, -10.0F, 10.0F, 10.0F, 20.0F)
                        .texOffs(60, 0).addBox(-1.5F, -7.0F, -8.0F, 3.0F, 2.0F, 12.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-3.0F, -10.0F, -4.0F, 6.0F, 10.0F, 6.0F)
                        .texOffs(60, 14).addBox(-2.5F, -8.0F, -10.0F, 5.0F, 5.0F, 6.0F)
                        .texOffs(114, 0).addBox(-3.5F, -13.0F, -2.0F, 2.0F, 4.0F, 1.0F)
                        .texOffs(120, 0).addBox(1.5F, -13.0F, -2.0F, 2.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, -3.0F, -10.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(114, 5).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F), PartPose.offset(3.5F, 13.0F, -7.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(82, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F), PartPose.offset(-3.5F, 13.0F, -7.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(94, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F), PartPose.offset(3.5F, 13.0F, 7.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(106, 19).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F), PartPose.offset(-3.5F, 13.0F, 7.0F));
        dummy(body, "extra_l"); dummy(body, "extra_r");
        body.addOrReplaceChild("extra_a", CubeListBuilder.create().texOffs(60, 25).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F),
                PartPose.offset(3.5F, 5.0F, 0.0F));
        body.addOrReplaceChild("extra_b", CubeListBuilder.create().texOffs(0, 30).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F),
                PartPose.offset(-3.5F, 5.0F, 0.0F));
        dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(12, 30).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 10.0F, -0.6F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Morcego gigante de musculatura de gorila. */
    private static LayerDefinition ahool(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.0F, -5.0F, -5.0F, 12.0F, 12.0F, 10.0F)
                        .texOffs(44, 0).addBox(-5.0F, -3.0F, 5.0F, 10.0F, 9.0F, 6.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(76, 0).addBox(-4.5F, -6.0F, -6.0F, 9.0F, 8.0F, 8.0F)
                        .texOffs(44, 15).addBox(-3.0F, -3.0F, -10.0F, 6.0F, 5.0F, 4.0F)
                        .texOffs(110, 0).addBox(-3.5F, 0.0F, -9.5F, 2.0F, 4.0F, 1.0F)
                        .texOffs(116, 0).addBox(1.5F, 0.0F, -9.5F, 2.0F, 4.0F, 1.0F)
                        .texOffs(110, 5).addBox(-7.0F, -8.0F, 0.0F, 3.0F, 6.0F, 1.0F)
                        .texOffs(118, 5).addBox(4.0F, -8.0F, 0.0F, 3.0F, 6.0F, 1.0F),
                PartPose.offset(0.0F, -3.0F, -5.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(110, 12).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F),
                PartPose.offset(4.0F, 14.0F, -2.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(64, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F),
                PartPose.offset(-4.0F, 14.0F, -2.0F));
        dummy(root, "limb_c"); dummy(root, "limb_d");
        body.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(0, 30).addBox(0.0F, 0.0F, -6.0F, 20.0F, 0.0F, 16.0F)
                        .texOffs(0, 24).addBox(0.0F, -1.5F, -1.5F, 20.0F, 3.0F, 3.0F),
                PartPose.offset(6.0F, -2.0F, 0.0F));
        body.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(0, 46).addBox(-20.0F, 0.0F, -6.0F, 20.0F, 0.0F, 16.0F)
                        .texOffs(80, 26).addBox(-20.0F, -1.5F, -1.5F, 20.0F, 3.0F, 3.0F),
                PartPose.offset(-6.0F, -2.0F, 0.0F));
        dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(80, 16).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 11.0F, 0.5F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** Espectro alto de manto rasgado das Terras Mortas. */
    private static LayerDefinition wraith(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, 0.0F, -2.0F, 7.0F, 12.0F, 4.0F)
                        .texOffs(22, 0).addBox(-4.5F, 2.0F, -2.5F, 9.0F, 10.0F, 5.0F),
                PartPose.offset(0.0F, 4.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(50, 0).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F)
                        .texOffs(74, 0).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 2.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(102, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(4.5F, 5.0F, 0.0F, -0.2F, 0.0F, -0.15F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(110, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(-4.5F, 5.0F, 0.0F, -0.2F, 0.0F, 0.15F));
        dummy(root, "limb_c"); dummy(root, "limb_d");
        dummy(body, "extra_l"); dummy(body, "extra_r"); dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(74, 9).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 2.0F, 0.25F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Gremlin pequeno e curvado dos Campos de Caça. */
    private static LayerDefinition gremlin(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 7.0F, 4.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(20, 0).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 5.0F, 5.0F)
                        .texOffs(42, 0).addBox(-4.0F, -7.0F, -1.0F, 2.0F, 3.0F, 1.0F)
                        .texOffs(48, 0).addBox(2.0F, -7.0F, -1.0F, 2.0F, 3.0F, 1.0F)
                        .texOffs(54, 0).addBox(-1.5F, -2.0F, -5.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(42, 4).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offset(3.5F, 13.0F, 0.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(50, 4).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offset(-3.5F, 13.0F, 0.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(20, 10).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(1.6F, 19.0F, 0.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(28, 10).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(-1.6F, 19.0F, 0.0F));
        dummy(body, "extra_l"); dummy(body, "extra_r"); dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 11).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 2.0F, -0.4F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    /** Mantícora: leão, asas e cauda de escorpião. */
    private static LayerDefinition manticore(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, -4.0F, -8.0F, 9.0F, 8.0F, 14.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(46, 0).addBox(-3.5F, -4.0F, -6.0F, 7.0F, 7.0F, 6.0F)
                        .texOffs(72, 0).addBox(-2.0F, -1.0F, -9.0F, 4.0F, 3.0F, 3.0F)
                        .texOffs(86, 0).addBox(-4.0F, -6.0F, -2.0F, 2.0F, 3.0F, 1.0F)
                        .texOffs(92, 0).addBox(2.0F, -6.0F, -2.0F, 2.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -2.0F, -8.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(98, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(3.2F, 16.0F, -5.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(110, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-3.2F, 16.0F, -5.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(86, 4).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(3.0F, 16.0F, 4.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(72, 6).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-3.0F, 16.0F, 4.0F));
        body.addOrReplaceChild("extra_l", CubeListBuilder.create()
                        .texOffs(46, 17).addBox(0.0F, 0.0F, -4.0F, 14.0F, 0.0F, 10.0F)
                        .texOffs(94, 15).addBox(0.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F),
                PartPose.offset(4.0F, -3.0F, -2.0F));
        body.addOrReplaceChild("extra_r", CubeListBuilder.create()
                        .texOffs(0, 27).addBox(-14.0F, 0.0F, -4.0F, 14.0F, 0.0F, 10.0F)
                        .texOffs(94, 19).addBox(-14.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F),
                PartPose.offset(-4.0F, -3.0F, -2.0F));
        dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(94, 23).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 10.0F)
                        .texOffs(48, 27).addBox(-1.5F, -3.0F, 9.0F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 6.0F, -0.7F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Barghest: cão negro de chifres das Terras Mortas. */
    private static LayerDefinition barghest(MeshDefinition mesh, PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 14.0F)
                        .texOffs(44, 0).addBox(-3.0F, -5.5F, -6.0F, 6.0F, 2.0F, 10.0F),
                PartPose.offset(0.0F, 13.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(76, 0).addBox(-3.5F, -4.0F, -6.0F, 7.0F, 7.0F, 6.0F)
                        .texOffs(102, 0).addBox(-2.0F, -1.0F, -10.0F, 4.0F, 3.0F, 4.0F)
                        .texOffs(118, 0).addBox(-4.0F, -7.0F, -2.0F, 2.0F, 4.0F, 2.0F)
                        .texOffs(118, 6).addBox(2.0F, -7.0F, -2.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(0.0F, -2.0F, -8.0F));
        root.addOrReplaceChild("limb_a", CubeListBuilder.create().texOffs(102, 7).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(3.0F, 16.0F, -5.0F));
        root.addOrReplaceChild("limb_b", CubeListBuilder.create().texOffs(44, 12).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-3.0F, 16.0F, -5.0F));
        root.addOrReplaceChild("limb_c", CubeListBuilder.create().texOffs(56, 12).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(3.0F, 16.0F, 4.0F));
        root.addOrReplaceChild("limb_d", CubeListBuilder.create().texOffs(114, 12).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-3.0F, 16.0F, 4.0F));
        dummy(body, "extra_l"); dummy(body, "extra_r"); dummy(body, "extra_a"); dummy(body, "extra_b"); dummy(body, "extra_c");
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(68, 13).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 6.0F, -0.45F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(DemonRenderState state) {
        super.setupAnim(state);
        float age = state.ageInTicks;
        look(head, state, 0.7F);
        float walk = Mth.cos(state.walkAnimationPos * 0.8F) * Math.min(1.0F, state.walkAnimationSpeed);
        tail.yRot += Mth.sin(age * 0.12F) * 0.25F;

        switch (species) {
            case "caladrius", "gryphowl", "chamrosh", "shrike", "vesp", "strix", "hippogriff", "ahool", "manticore" -> {
                if (state.flying) {
                    float beat = Mth.sin(age * 0.45F) * 0.8F;
                    extraL.zRot = -beat;
                    extraR.zRot = beat;
                    limbA.xRot += 0.8F;
                    limbB.xRot += 0.8F;
                    body.y += Mth.sin(age * 0.3F) * 0.8F;
                } else {
                    extraL.xRot = -1.2F;
                    extraR.xRot = -1.2F;
                    extraL.yRot = -1.1F;
                    extraR.yRot = 1.1F;
                    limbA.xRot += walk;
                    limbB.xRot -= walk;
                    limbC.xRot -= walk;
                    limbD.xRot += walk;
                }
            }
            case "arach" -> {
                extraL.zRot += Mth.sin(age * 0.3F) * 0.15F;
                extraR.zRot -= Mth.sin(age * 0.3F) * 0.15F;
                limbA.yRot += walk * 0.4F;
                limbB.yRot -= walk * 0.4F;
                limbC.yRot -= walk * 0.4F;
                limbD.yRot += walk * 0.4F;
            }
            case "hydra" -> {
                extraA.xRot += Mth.sin(age * 0.15F) * 0.15F;
                extraB.xRot += Mth.cos(age * 0.17F) * 0.15F;
                head.xRot += Mth.sin(age * 0.12F) * 0.08F;
                limbA.xRot += walk;
                limbD.xRot += walk;
                limbB.xRot -= walk;
                limbC.xRot -= walk;
                sitIfRiding(state, limbC, limbD);
            }
            case "sleipnir" -> {
                extraA.xRot += walk * 0.9F;
                extraB.xRot -= walk * 0.9F;
                limbA.xRot += walk;
                limbD.xRot += walk;
                limbB.xRot -= walk;
                limbC.xRot -= walk;
                sitIfRiding(state, limbC, limbD);
            }
            case "anubid", "lycan", "sobek", "nanaue", "oni", "wraith", "gremlin" -> {
                limbA.xRot -= walk * 0.5F;
                limbB.xRot += walk * 0.5F;
                limbC.xRot += walk * 0.9F;
                limbD.xRot -= walk * 0.9F;
                sitIfRiding(state, limbC, limbD);
            }
            default -> {
                limbA.xRot += walk;
                limbD.xRot += walk;
                limbB.xRot -= walk;
                limbC.xRot -= walk;
                sitIfRiding(state, limbC, limbD);
            }
        }
    }
}
