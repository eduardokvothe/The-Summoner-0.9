package com.thesummoner.client.model;

import com.thesummoner.client.renderer.DemonRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Modelos próprios dos vinte demônios do catálogo: cubos, articulações e animação
 * com mandíbulas, garras, asas articuladas e texturas pintadas por espécie.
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
            case "barkling" -> CatalogBeastLayers.barkling(mesh, root);
            case "arach" -> CatalogBeastLayers.arach(mesh, root);
            case "kamaitachi" -> CatalogBeastLayers.kamaitachi(mesh, root);
            case "raiju" -> CatalogBeastLayers.raiju(mesh, root);
            case "felid" -> CatalogBeastLayers.felid(mesh, root);
            case "anubid" -> CatalogBeastLayers.anubid(mesh, root);
            case "lycan" -> CatalogBeastLayers.lycan(mesh, root);
            case "caladrius" -> CatalogBeastLayers.caladrius(mesh, root);
            case "gryphowl" -> CatalogFlyerLayers.gryphowl(mesh, root);
            case "chamrosh" -> CatalogFlyerLayers.chamrosh(mesh, root);
            case "shrike" -> CatalogFlyerLayers.shrike(mesh, root);
            case "vesp" -> CatalogFlyerLayers.vesp(mesh, root);
            case "strix" -> CatalogFlyerLayers.strix(mesh, root);
            case "hydra" -> CatalogFlyerLayers.hydra(mesh, root);
            case "sobek" -> CatalogFlyerLayers.sobek(mesh, root);
            case "nanaue" -> CatalogFlyerLayers.nanaue(mesh, root);
            case "oni" -> CatalogGiantLayers.oni(mesh, root);
            case "hippogriff" -> CatalogGiantLayers.hippogriff(mesh, root);
            case "sleipnir" -> CatalogGiantLayers.sleipnir(mesh, root);
            case "ahool" -> CatalogGiantLayers.ahool(mesh, root);
            case "wraith" -> CatalogGiantLayers.wraith(mesh, root);
            case "manticore" -> CatalogGiantLayers.manticore(mesh, root);
            case "barghest" -> CatalogGiantLayers.barghest(mesh, root);
            case "zaratan", "peryton", "alicorn", "polarion", "halcyon", "nandi", "catoblepas",
                    "wendigo", "minotaur", "ifrit", "dragon", "mara" -> CatalogLateLayers.create(species, mesh, root);
            default -> CatalogBeastLayers.felid(mesh, root);
        };
    }


    @Override
    public void setupAnim(DemonRenderState state) {
        super.setupAnim(state);
        float age = state.ageInTicks;
        look(head, state, 0.7F);
        float walk = Mth.cos(state.walkAnimationPos * 0.8F) * Math.min(1.0F, state.walkAnimationSpeed);
        tail.yRot += Mth.sin(age * 0.12F) * 0.25F;

        switch (species) {
            case "caladrius", "gryphowl", "chamrosh", "shrike", "vesp", "strix", "hippogriff", "ahool", "manticore",
                    "peryton", "alicorn", "polarion", "halcyon", "dragon" -> {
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
                    extraL.yRot = -1.35F;
                    extraR.yRot = 1.35F;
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
            case "anubid", "lycan", "sobek", "nanaue", "oni", "wraith", "wendigo", "minotaur", "ifrit" -> {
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

        animateAttack(state);
    }

    private void animateAttack(DemonRenderState state) {
        float s = strike(state);
        float c = casting(state);
        if (s == 0.0F && c == 0.0F) {
            return;
        }
        switch (species) {
            // Voadores: bicada/ferroada com as garras para a frente, asas abertas ao conjurar.
            case "caladrius", "gryphowl", "chamrosh", "shrike", "vesp", "strix", "hippogriff", "ahool", "manticore",
                    "peryton", "alicorn", "polarion", "halcyon", "dragon" -> {
                lunge(state, 6.0F);
                head.xRot += s * 0.7F - c * 0.5F;
                limbA.xRot -= s * 1.4F;
                limbB.xRot -= s * 1.4F;
                extraL.zRot -= c * 1.0F;
                extraR.zRot += c * 1.0F;
                tail.xRot += s * 0.7F;
            }
            case "arach" -> {
                lunge(state, 5.0F);
                body.xRot -= c * 0.3F;
                limbA.xRot -= s * 1.0F + c * 0.8F;
                limbB.xRot -= s * 1.0F + c * 0.8F;
                head.xRot += s * 0.4F;
                tail.xRot += s * 0.6F + c * 0.9F;
            }
            case "hydra" -> {
                lunge(state, 4.0F);
                head.xRot += s * 0.8F - c * 0.5F;
                extraA.xRot += AttackPose.strike(state.attack * 0.85F) * 0.8F - c * 0.4F;
                extraB.xRot += AttackPose.strike(state.attack * 0.7F) * 0.8F - c * 0.4F;
            }
            // Bipedes: golpe com um braco e depois o outro; os dois erguidos ao conjurar.
            case "anubid", "lycan", "sobek", "nanaue", "oni", "wraith", "wendigo", "minotaur", "ifrit" -> {
                lunge(state, 4.0F);
                limbA.xRot -= s * 2.2F + c * 2.4F;
                limbB.xRot -= s * 0.8F + c * 2.4F;
                body.yRot += s * 0.35F;
                head.xRot += s * 0.3F - c * 0.4F;
            }
            default -> {
                lunge(state, 6.0F);
                head.xRot += s * 0.5F - c * 0.6F;
                body.xRot -= c * 0.2F;
                limbA.xRot -= s * 1.3F;
                limbB.xRot -= s * 1.0F;
                tail.xRot += c * 0.6F;
            }
        }
    }
}
