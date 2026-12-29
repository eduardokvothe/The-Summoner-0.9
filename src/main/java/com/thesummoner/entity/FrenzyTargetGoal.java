package com.thesummoner.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import java.util.EnumSet;

final class FrenzyTargetGoal extends Goal {
    private final DemonEntity demon;
    @Nullable
    private LivingEntity chosen;

    FrenzyTargetGoal(DemonEntity demon) {
        this.demon = demon;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (!demon.isFrenzied() || !(demon.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        LivingEntity nearest = null;
        double best = 18.0D * 18.0D;
        for (LivingEntity other : serverLevel.getEntitiesOfClass(LivingEntity.class, demon.getBoundingBox().inflate(18.0D))) {
            if (other == demon || !other.isAlive() || other.isSpectator()) {
                continue;
            }
            if (other instanceof net.minecraft.world.entity.npc.villager.Villager
                    || other instanceof ScholarEntity
                    || other instanceof HominumGuardEntity) {
                continue;
            }
            if (other instanceof SummonableDemon ally && ally.getOwnerUUID() != null) {
                continue;
            }
            if (!(other instanceof net.minecraft.world.entity.player.Player)
                    && !(other instanceof net.minecraft.world.entity.monster.Monster)
                    && !(other instanceof OrcEntity)
                    && !(other instanceof GoblinEntity)
                    && !(other instanceof WarRhinoEntity)
                    && !(other instanceof SummonableDemon)) {
                continue;
            }
            double dist = demon.distanceToSqr(other);
            if (dist < best) {
                best = dist;
                nearest = other;
            }
        }
        this.chosen = nearest;
        return nearest != null;
    }

    @Override
    public void start() {
        demon.setTarget(this.chosen);
    }
}
