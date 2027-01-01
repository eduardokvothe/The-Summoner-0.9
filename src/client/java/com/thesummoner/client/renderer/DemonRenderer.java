package com.thesummoner.client.renderer;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.client.model.CatalogDemonModel;
import com.thesummoner.client.model.BakuModel;
import com.thesummoner.client.model.CanidModel;
import com.thesummoner.client.model.CoatlModel;
import com.thesummoner.client.model.DamselModel;
import com.thesummoner.client.model.DemonModel;
import com.thesummoner.client.model.EnfieldModel;
import com.thesummoner.client.model.EtherGolemModel;
import com.thesummoner.client.model.GorgonModel;
import com.thesummoner.client.model.GryphonModel;
import com.thesummoner.client.model.JackalopeModel;
import com.thesummoner.client.model.KappaModel;
import com.thesummoner.client.model.LavellanModel;
import com.thesummoner.client.model.PhoenixModel;
import com.thesummoner.client.model.PyraustaModel;
import com.thesummoner.client.model.SalamanderModel;
import com.thesummoner.client.model.ScarabMiteModel;
import com.thesummoner.client.model.VulpidModel;
import com.thesummoner.client.model.WillOTheWispModel;
import com.thesummoner.client.model.WyvernModel;
import com.thesummoner.entity.DemonEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

import java.util.Set;

public class DemonRenderer extends MobRenderer<DemonEntity, DemonRenderState, DemonModel> {

    private static final Set<String> SPECIES = Set.of(
            "scarab_mite", "damsel", "pyrausta", "will_o_the_wisp", "lavellan", "jackalope", "kappa", "baku", "coatl",
            "enfield", "canid", "vulpid", "salamander", "golem", "gorgon", "gryphon", "wyvern", "phoenix",
            "barkling", "arach", "kamaitachi", "raiju", "felid", "anubid", "lycan", "caladrius", "gryphowl", "chamrosh",
            "shrike", "vesp", "strix", "hydra", "sobek", "nanaue", "oni", "hippogriff", "sleipnir", "ahool",
            "wraith", "manticore", "barghest", "drake",
            "zaratan", "peryton", "alicorn", "polarion", "halcyon", "nandi", "catoblepas",
            "wendigo", "minotaur", "ifrit", "dragon", "mara"
    );

    private static final Set<String> CATALOG = Set.of(
            "barkling", "arach", "kamaitachi", "raiju", "felid", "anubid", "lycan", "caladrius", "gryphowl", "chamrosh",
            "shrike", "vesp", "strix", "hydra", "sobek", "nanaue", "oni", "hippogriff", "sleipnir", "ahool",
            "wraith", "manticore", "barghest",
            "zaratan", "peryton", "alicorn", "polarion", "halcyon", "nandi", "catoblepas",
            "wendigo", "minotaur", "ifrit", "dragon", "mara"
    );

    private final Identifier texture;
    private final boolean glows;

    public DemonRenderer(EntityRendererProvider.Context context, String name) {
        super(context, createModel(name), shadowFor(name));
        this.texture = Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "textures/entity/" + name + ".png");
        this.glows = name.equals("will_o_the_wisp") || name.equals("phoenix") || name.equals("ifrit") || name.equals("halcyon");
    }

    public static boolean has(String name) {
        return SPECIES.contains(name);
    }

    private static DemonModel createModel(String name) {
        return switch (name) {
            case "scarab_mite" -> new ScarabMiteModel(ScarabMiteModel.createBodyLayer().bakeRoot());
            case "damsel" -> new DamselModel(DamselModel.createBodyLayer().bakeRoot());
            case "pyrausta" -> new PyraustaModel(PyraustaModel.createBodyLayer().bakeRoot());
            case "will_o_the_wisp" -> new WillOTheWispModel(WillOTheWispModel.createBodyLayer().bakeRoot());
            case "lavellan" -> new LavellanModel(LavellanModel.createBodyLayer().bakeRoot());
            case "jackalope" -> new JackalopeModel(JackalopeModel.createBodyLayer().bakeRoot());
            case "kappa" -> new KappaModel(KappaModel.createBodyLayer().bakeRoot());
            case "baku" -> new BakuModel(BakuModel.createBodyLayer().bakeRoot());
            case "coatl" -> new CoatlModel(CoatlModel.createBodyLayer().bakeRoot());
            case "enfield" -> new EnfieldModel(EnfieldModel.createBodyLayer().bakeRoot());
            case "canid" -> new CanidModel(CanidModel.createBodyLayer().bakeRoot());
            case "vulpid" -> new VulpidModel(VulpidModel.createBodyLayer().bakeRoot());
            case "salamander" -> new SalamanderModel(SalamanderModel.createBodyLayer().bakeRoot());
            case "golem" -> new EtherGolemModel(EtherGolemModel.createBodyLayer().bakeRoot());
            case "gorgon" -> new GorgonModel(GorgonModel.createBodyLayer().bakeRoot());
            case "gryphon" -> new GryphonModel(GryphonModel.createBodyLayer().bakeRoot());
            case "wyvern", "drake" -> new WyvernModel(WyvernModel.createBodyLayer().bakeRoot());
            case "phoenix" -> new PhoenixModel(PhoenixModel.createBodyLayer().bakeRoot());
            default -> {
                if (!CATALOG.contains(name)) {
                    throw new IllegalArgumentException("Demonio sem modelo: " + name);
                }
                yield new CatalogDemonModel(CatalogDemonModel.createBodyLayer(name).bakeRoot(), name);
            }
        };
    }

    private static float shadowFor(String name) {
        return switch (name) {
            case "scarab_mite" -> 0.25F;
            case "damsel" -> 0.3F;
            case "pyrausta" -> 0.35F;
            case "will_o_the_wisp" -> 0.15F;
            case "lavellan" -> 0.3F;
            case "jackalope" -> 0.3F;
            case "kappa" -> 0.55F;
            case "baku" -> 0.6F;
            case "coatl" -> 0.6F;
            case "enfield" -> 0.5F;
            case "canid" -> 0.65F;
            case "vulpid" -> 0.4F;
            case "salamander" -> 0.3F;
            case "golem" -> 0.8F;
            case "gorgon" -> 0.45F;
            case "gryphon" -> 1.0F;
            case "wyvern" -> 1.3F;
            case "drake" -> 1.4F;
            case "phoenix" -> 0.45F;
            case "barkling", "felid" -> 0.6F;
            case "arach" -> 0.8F;
            case "kamaitachi", "raiju", "vesp" -> 0.35F;
            case "anubid", "lycan", "sobek", "nanaue" -> 0.55F;
            case "oni", "ahool" -> 0.9F;
            case "caladrius", "gryphowl", "chamrosh", "shrike", "strix" -> 0.4F;
            case "hydra", "hippogriff", "sleipnir", "manticore" -> 1.1F;
            case "wraith", "barghest" -> 0.6F;
            case "zaratan", "dragon" -> 1.4F;
            case "nandi", "catoblepas", "minotaur" -> 0.9F;
            case "peryton", "alicorn" -> 1.0F;
            case "wendigo", "ifrit" -> 0.55F;
            case "polarion", "halcyon", "mara" -> 0.4F;
            default -> 0.3F;
        };
    }

    @Override
    public DemonRenderState createRenderState() {
        return new DemonRenderState();
    }

    @Override
    public void extractRenderState(DemonEntity entity, DemonRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.flying = !entity.onGround() && !entity.isInWater();
        state.attack = entity.attackAnimation().melee(partialTick);
        state.cast = entity.attackAnimation().cast(partialTick);
        state.aggressive = entity.isAggressive();
    }

    @Override
    protected int getBlockLightLevel(DemonEntity entity, BlockPos pos) {
        return this.glows ? 15 : super.getBlockLightLevel(entity, pos);
    }

    @Override
    public Identifier getTextureLocation(DemonRenderState state) {
        return this.texture;
    }
}
