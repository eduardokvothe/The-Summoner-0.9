package com.thesummoner.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Montaria pesada dos Orcs. Montado, quem guia e o Orc; a investida de chifre e do rinoceronte. */
public class WarRhinoEntity extends PathfinderMob {

    private int chargeCooldown = 0;

    public WarRhinoEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.4D, true));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (this.chargeCooldown > 0) {
            this.chargeCooldown--;
            return;
        }
        if (this.getFirstPassenger() instanceof OrcEntity rider) {
            LivingEntity target = rider.getTarget();
            if (target != null && target.isAlive() && this.getBoundingBox().inflate(0.7D).intersects(target.getBoundingBox())) {
                target.hurtServer(level, this.damageSources().mobAttack(this), 9.0F);
                Vec3 push = target.position().subtract(this.position()).normalize().scale(1.2D);
                target.push(push.x, 0.4D, push.z);
                this.chargeCooldown = 30;
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker != null && CampAllies.isMember(attacker)) {
            return false;
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && attacker != null) {
            CampAllies.raiseAlarm(level, this, attacker);
        }
        return hurt;
    }

    public boolean removeWhenFarAway(double distanceSquared) {
        return false;
    }
}
