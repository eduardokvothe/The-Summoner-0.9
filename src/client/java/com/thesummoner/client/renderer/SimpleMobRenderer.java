package com.thesummoner.client.renderer;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.client.model.DemonModel;
import com.thesummoner.entity.GoblinEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** Goblin, rinoceronte e professores: um modelo e uma textura com o mesmo nome. */
public class SimpleMobRenderer<T extends Mob> extends MobRenderer<T, DemonRenderState, DemonModel> {

    private final Identifier texture;

    public SimpleMobRenderer(EntityRendererProvider.Context context, DemonModel model, String name, float shadow) {
        super(context, model, shadow);
        this.texture = Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "textures/entity/" + name + ".png");
    }

    @Override
    public DemonRenderState createRenderState() {
        return new DemonRenderState();
    }

    @Override
    public void extractRenderState(T entity, DemonRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.aggressive = entity.isAggressive();
        state.attack = entity instanceof GoblinEntity goblin ? goblin.getAttackProgress()
                : entity instanceof com.thesummoner.entity.GremlinEntity gremlin ? gremlin.getAttackProgress() : 0.0F;
    }

    @Override
    public Identifier getTextureLocation(DemonRenderState state) {
        return this.texture;
    }
}
