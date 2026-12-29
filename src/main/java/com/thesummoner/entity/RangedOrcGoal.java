package com.thesummoner.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Arqueiro atira flechas; Xama lanca fogo e cura o proprio demonio. */
final class RangedOrcGoal extends Goal {
    private final OrcEntity orc;
    private int cooldown = 20;

    RangedOrcGoal(OrcEntity orc) {
        this.orc = orc;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = orc.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        orc.setAggressive(true);
    }

    @Override
    public void stop() {
        orc.setAggressive(false);
        orc.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = orc.getTarget();
        if (target == null || !(orc.level() instanceof ServerLevel level)) {
            return;
        }
        orc.getLookControl().setLookAt(target, 30.0F, 30.0F);
        boolean sees = orc.hasLineOfSight(target);
        if (sees && orc.distanceToSqr(target) <= 196.0D) {
            orc.getNavigation().stop();
        } else {
            orc.getNavigation().moveTo(target, 1.1D);
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (!sees || orc.distanceToSqr(target) > 400.0D) {
            return;
        }
        orc.swingWeapon(level);
        if (orc.getKind() == OrcEntity.Kind.ARCHER) {
            shootArrow(level, target);
            cooldown = 40;
        } else {
            castSpell(level, target);
            cooldown = 60;
        }
    }

    private void shootArrow(ServerLevel level, LivingEntity target) {
        Arrow arrow = new Arrow(level, orc, new ItemStack(Items.ARROW), null);
        double dx = target.getX() - orc.getX();
        double dz = target.getZ() - orc.getZ();
        double dy = target.getY(0.33D) - arrow.getY() + Math.sqrt(dx * dx + dz * dz) * 0.2D;
        arrow.shoot(dx, dy, dz, 1.6F, 6.0F);
        level.addFreshEntity(arrow);
        level.playSound(null, orc.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.HOSTILE, 1.0F, 0.8F);
    }

    private void castSpell(ServerLevel level, LivingEntity target) {
        DemonEntity demon = orc.getDemon();
        if (demon != null && demon.getHealth() < demon.getMaxHealth() * 0.6F) {
            demon.heal(8.0F);
            level.sendParticles(ParticleTypes.WITCH, demon.getX(), demon.getY() + 0.5D, demon.getZ(), 20, 0.3D, 0.3D, 0.3D, 0.1D);
            return;
        }
        Vec3 dir = new Vec3(target.getX() - orc.getX(), target.getY(0.5D) - orc.getEyeY(), target.getZ() - orc.getZ()).normalize();
        SmallFireball fireball = new SmallFireball(level, orc, dir);
        fireball.setPos(orc.getX() + dir.x * 0.8D, orc.getEyeY(), orc.getZ() + dir.z * 0.8D);
        level.addFreshEntity(fireball);
        level.playSound(null, orc.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.8F, 0.7F);
    }
}
