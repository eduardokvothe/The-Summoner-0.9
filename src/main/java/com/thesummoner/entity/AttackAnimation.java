package com.thesummoner.entity;

import net.minecraft.world.entity.LivingEntity;

/**
 * Sinal de ataque do demonio. O servidor avisa com um evento de entidade;
 * o cliente conta os ticks e o renderizador le o progresso (1 = comecou, 0 = parado).
 */
public final class AttackAnimation {

    public static final byte MELEE_EVENT = 100;
    public static final byte CAST_EVENT = 101;

    private static final int MELEE_TICKS = 10;
    private static final int CAST_TICKS = 16;

    private int meleeTicks;
    private int castTicks;

    /** Chamar no servidor. */
    public static void broadcast(LivingEntity demon, byte event) {
        if (!demon.level().isClientSide()) {
            demon.level().broadcastEntityEvent(demon, event);
        }
    }

    /** Devolve true se o evento era de ataque. */
    public boolean handle(byte event) {
        if (event == MELEE_EVENT) {
            meleeTicks = MELEE_TICKS;
            return true;
        }
        if (event == CAST_EVENT) {
            castTicks = CAST_TICKS;
            return true;
        }
        return false;
    }

    public void tick() {
        if (meleeTicks > 0) {
            meleeTicks--;
        }
        if (castTicks > 0) {
            castTicks--;
        }
    }

    public float melee(float partialTick) {
        return progress(meleeTicks, MELEE_TICKS, partialTick);
    }

    public float cast(float partialTick) {
        return progress(castTicks, CAST_TICKS, partialTick);
    }

    private static float progress(int ticks, int duration, float partialTick) {
        return ticks <= 0 ? 0.0F : Math.max(0.0F, (ticks - partialTick) / duration);
    }
}
