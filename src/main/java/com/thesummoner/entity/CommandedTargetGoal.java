package com.thesummoner.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Entity;
import java.util.EnumSet;

final class CommandedTargetGoal extends Goal {
    private final DemonEntity demon;

    CommandedTargetGoal(DemonEntity demon) {
        this.demon = demon;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (demon.commandedTargetUUID == null || demon.isFrenzied()) {
            return false;
        }
        if (!(demon.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        Entity found = serverLevel.getEntity(demon.commandedTargetUUID);
        if (!(found instanceof LivingEntity living) || !living.isAlive() || living == demon) {
            demon.commandedTargetUUID = null;
            return false;
        }
        demon.setTarget(living);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }
}
