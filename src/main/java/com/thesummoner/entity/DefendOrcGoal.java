package com.thesummoner.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;
import java.util.EnumSet;

final class DefendOrcGoal extends Goal {
    private final DemonEntity demon;
    @Nullable
    private LivingEntity target;

    DefendOrcGoal(DemonEntity demon) {
        this.demon = demon;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        OrcEntity orc = demon.getOrcMaster();
        if (orc == null) return false;
        LivingEntity enemy = orc.getTarget() != null ? orc.getTarget() : orc.getLastHurtByMob();
        if (enemy == null || !enemy.isAlive() || enemy == demon || enemy == orc) return false;
        this.target = enemy;
        return true;
    }

    @Override
    public void start() {
        demon.setTarget(this.target);
        super.start();
    }
}
