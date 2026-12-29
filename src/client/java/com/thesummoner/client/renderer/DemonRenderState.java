package com.thesummoner.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class DemonRenderState extends LivingEntityRenderState {
    public boolean flying;
    public boolean aggressive;
    public float attack;
    /** Conjuracao/sopro, de 1 a 0. */
    public float cast;
    public boolean riding;
    public boolean albino;
    public int level;
}
