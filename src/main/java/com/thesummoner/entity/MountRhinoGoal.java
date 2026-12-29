package com.thesummoner.entity;

import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/** Qualquer Orc pode montar um rinoceronte livre: na hora da luta ou de vez em quando. */
final class MountRhinoGoal extends Goal {
    private final OrcEntity orc;
    @Nullable
    private WarRhinoEntity rhino;
    private int ticks;

    MountRhinoGoal(OrcEntity orc) {
        this.orc = orc;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (orc.isPassenger() || (orc.getTarget() == null && orc.getRandom().nextInt(300) != 0)) {
            return false;
        }
        WarRhinoEntity nearest = null;
        for (WarRhinoEntity candidate : orc.level().getEntitiesOfClass(WarRhinoEntity.class,
                orc.getBoundingBox().inflate(16.0D), r -> r.isAlive() && r.getPassengers().isEmpty())) {
            if (nearest == null || orc.distanceToSqr(candidate) < orc.distanceToSqr(nearest)) {
                nearest = candidate;
            }
        }
        this.rhino = nearest;
        return nearest != null;
    }

    @Override
    public boolean canContinueToUse() {
        return !orc.isPassenger() && rhino != null && rhino.isAlive() && rhino.getPassengers().isEmpty() && ticks < 100;
    }

    @Override
    public void start() {
        this.ticks = 0;
    }

    @Override
    public void stop() {
        this.rhino = null;
    }

    @Override
    public void tick() {
        if (rhino == null) return;
        ticks++;
        orc.getNavigation().moveTo(rhino, 1.2D);
        if (orc.distanceToSqr(rhino) < 6.0D) {
            orc.startRiding(rhino);
        }
    }
}
