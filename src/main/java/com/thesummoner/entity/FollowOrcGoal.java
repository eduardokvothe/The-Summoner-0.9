package com.thesummoner.entity;

import net.minecraft.world.entity.ai.goal.Goal;
import java.util.EnumSet;

final class FollowOrcGoal extends Goal {
    private final DemonEntity demon;

    FollowOrcGoal(DemonEntity demon) {
        this.demon = demon;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        OrcEntity orc = demon.getOrcMaster();
        return orc != null && demon.getTarget() == null && demon.distanceToSqr(orc) > 12.0D;
    }

    @Override
    public void tick() {
        OrcEntity orc = demon.getOrcMaster();
        if (orc == null) return;
        if (demon.distanceToSqr(orc) > 400.0D) {
            demon.teleportTo(orc.getX() + 1.0D, orc.getY(), orc.getZ() + 1.0D);
            demon.getNavigation().stop();
        } else {
            demon.getNavigation().moveTo(orc, 1.1D);
        }
    }
}
