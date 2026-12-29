package com.thesummoner.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import java.util.EnumSet;

final class EtherHuntGoal extends Goal {
    private final DemonEntity demon;
    @Nullable
    private LivingEntity prey;

    EtherHuntGoal(DemonEntity demon) {
        this.demon = demon;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (demon.isWild() && demon.level() instanceof ServerLevel level
                && level.dimension() == com.thesummoner.world.EtherTravel.ETHER
                && com.thesummoner.world.DemonHabitats.isPredator(demon.getSpeciesId())) {
            Player player = level.getNearestPlayer(demon, 12.0D);
            if (player != null && !player.isCreative() && !player.isSpectator() && demon.hasLineOfSight(player)) {
                this.prey = player;
                return true;
            }
        }
        return false;
    }

    @Override
    public void start() {
        demon.setTarget(this.prey);
    }

    @Override
    public boolean canContinueToUse() {
        return demon.isWild() && this.prey != null && this.prey.isAlive() && this.prey == demon.getTarget()
                && !this.prey.isSpectator() && !(this.prey instanceof Player p && p.isCreative())
                && demon.distanceToSqr(this.prey) < 32.0D * 32.0D;
    }

    @Override
    public void stop() {
        if (this.prey != null && demon.getTarget() == this.prey && demon.isWild()) {
            demon.setTarget(null);
        }
        this.prey = null;
    }
}
