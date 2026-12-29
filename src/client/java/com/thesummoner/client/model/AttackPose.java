package com.thesummoner.client.model;

import net.minecraft.util.Mth;

/** Curvas das animacoes de ataque. A entrada vai de 1 (comecou) a 0 (parado). */
final class AttackPose {

    private AttackPose() {
    }

    /** Golpe: recua um pouco (negativo), dispara para a frente (ate 1) e volta. */
    static float strike(float remaining) {
        if (remaining <= 0.0F) {
            return 0.0F;
        }
        float t = 1.0F - remaining;
        if (t < 0.3F) {
            return -0.4F * Mth.sin(t / 0.3F * (float) Math.PI);
        }
        return Mth.sin((t - 0.3F) / 0.7F * (float) Math.PI);
    }

    /** Conjuracao: sobe e desce suavemente. */
    static float swell(float remaining) {
        return remaining <= 0.0F ? 0.0F : Mth.sin((1.0F - remaining) * (float) Math.PI);
    }
}
