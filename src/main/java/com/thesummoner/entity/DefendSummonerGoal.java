package com.thesummoner.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;
import java.util.EnumSet;

final class DefendSummonerGoal extends Goal {
    private final DemonEntity demon;
    @Nullable
    private LivingEntity target;

    public DefendSummonerGoal(DemonEntity demon) {
        this.demon = demon;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (demon.isFrenzied() || demon.commandedTargetUUID != null) return false;
        ServerPlayer owner = demon.getServerOwner();
        if (owner == null || demon.isStaying()) return false;

        LivingEntity attacker = owner.getLastHurtByMob();
        if (attacker != null && attacker.isAlive() && attacker != demon && !demon.isAlly(attacker)) {
            this.target = attacker;
            return true;
        }
        LivingEntity victim = owner.getLastHurtMob();
        if (victim != null && victim.isAlive() && victim != demon && !demon.isAlly(victim)) {
            this.target = victim;
            return true;
        }
        return false;
    }

    @Override
    public void start() {
        demon.setTarget(this.target);
        super.start();
    }
}
