package com.thesummoner.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;
import java.util.EnumSet;

final class FollowSummonerGoal extends Goal {
    private final DemonEntity demon;
    private final double speedModifier;
    private final float stopDistance;
    private final float teleportDistance;

    public FollowSummonerGoal(DemonEntity demon, double speed, float stopDist, float teleportDist) {
        this.demon = demon;
        this.speedModifier = speed;
        this.stopDistance = stopDist;
        this.teleportDistance = teleportDist;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!demon.isTamed() || demon.isStaying() || demon.getTarget() != null) {
            return false;
        }
        ServerPlayer owner = demon.getServerOwner();
        return owner != null && owner.level() == demon.level()
                && demon.distanceToSqr(owner) > (stopDistance * stopDistance);
    }

    @Override
    public void tick() {
        ServerPlayer owner = demon.getServerOwner();
        if (owner == null) return;

        double distSq = demon.distanceToSqr(owner);
        if (distSq > (teleportDistance * teleportDistance)) {
            demon.teleportTo(owner.getX() + 1.0D, owner.getY(), owner.getZ() + 1.0D);
            demon.getNavigation().stop();
        } else {
            demon.getNavigation().moveTo(owner, speedModifier);
        }
    }
}
