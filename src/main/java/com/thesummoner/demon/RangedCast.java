package com.thesummoner.demon;

import com.thesummoner.entity.SummonableDemon;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

import static com.thesummoner.demon.DemonEffects.dust;
import static com.thesummoner.demon.AbilityBook.*;
import static com.thesummoner.demon.DemonAbilities.*;

/** Projeteis, sopros e ataques de area. */
abstract class RangedCast extends MeleeCast {
    RangedCast(ServerLevel level, Mob demon, SummonableDemon summon, @Nullable ServerPlayer owner,
            @Nullable LivingEntity target, Ability ability, float damage) {
        super(level, demon, summon, owner, target, ability, damage);
    }

    void bolts(boolean fan) {
        Vec3 origin = muzzle().add(aim.scale(demon.getBbWidth() * 0.5D + 0.2D));
        for (int i = 0; i < ability.count; i++) {
            int index = i;
            if (fan) {
                double spread = ability.count == 1 ? 0 : (i / (double) (ability.count - 1) - 0.5D) * 1.1D;
                bolt(origin, rotate(aim, spread), !ability.homing ? null : target);
            } else if (i == 0) {
                bolt(origin, aim, target);
            } else {
                DemonEffects.later(i * 4, () -> {
                    if (!valid()) {
                        return;
                    }
                    Vec3 from = muzzle();
                    Vec3 dir = target != null && target.isAlive() ? center(target).subtract(from).normalize() : aim;
                    if (ability.homing) {
                        dir = rotate(dir, index % 2 == 0 ? 0.7D : -0.7D).add(0, 0.35, 0).normalize();
                    }
                    bolt(from, dir, target);
                });
            }
        }
    }

    void bolt(Vec3 start, Vec3 direction, @Nullable LivingEntity seek) {
        Vec3[] pos = {start};
        Vec3[] vel = {direction.normalize().scale(ability.homing ? 0.7D : 1.1D)};
        Set<LivingEntity> pierced = new HashSet<>();
        double[] travelled = {0};
        DemonEffects.animate(age -> {
            if (!valid()) {
                return false;
            }
            if (seek != null && seek.isAlive() && (ability.homing || age < 6)) {
                Vec3 wanted = center(seek).subtract(pos[0]).normalize().scale(vel[0].length());
                vel[0] = vel[0].lerp(wanted, ability.homing ? 0.22D : 0.3D);
            }
            Vec3 next = pos[0].add(vel[0]);
            if (DemonEffects.blocked(level, pos[0], next, demon)) {
                DemonEffects.burst(level, ability.main, pos[0], 12, 0.25D, 0.06D);
                return false;
            }
            if (ability.accent == ParticleTypes.SWEEP_ATTACK) {
                DemonEffects.slash(level, ability.main, next, vel[0], 0.7D, 0.15D);
                if (age % 3 == 0) {
                    DemonEffects.dot(level, ParticleTypes.SWEEP_ATTACK, next);
                }
            } else {
                DemonEffects.line(level, ability.main, pos[0], next, 0.25D);
                DemonEffects.burst(level, ability.accent, next, 2, 0.08D, 0.01D);
            }
            pos[0] = next;
            travelled[0] += vel[0].length();
            for (LivingEntity foe : foes(next, 1.4D)) {
                if (pierced.add(foe)) {
                    hit(foe);
                    if (!ability.pierce) {
                        return false;
                    }
                }
            }
            return travelled[0] < ability.range + 6;
        });
    }

    void breath() {
        Vec3 origin = muzzle();
        DemonEffects.cone(level, ability.main, origin, aim, ability.range, 14);
        DemonEffects.cone(level, ability.accent, origin, aim, ability.range * 0.8D, 10);
        DemonEffects.later(4, () -> {
            if (!valid()) {
                return;
            }
            for (LivingEntity foe : foes(origin, ability.range + 1)) {
                Vec3 to = center(foe).subtract(origin);
                if (to.lengthSqr() < 4.0D || to.normalize().dot(aim) > 0.8D) {
                    hit(foe);
                }
            }
        });
    }

    void beam() {
        Vec3 from = muzzle();
        Vec3 to = target != null && demon.distanceTo(target) <= ability.range + 8
                ? center(target) : from.add(aim.scale(ability.range));
        if (ability.lightning) {
            DemonEffects.lightning(level, ability.main, from, to);
            DemonEffects.later(3, () -> DemonEffects.lightning(level, ability.accent, from, to));
            DemonEffects.sphere(level, ParticleTypes.ELECTRIC_SPARK, to, 0.8D, 20);
        } else {
            DemonEffects.line(level, ability.main, from, to, 0.2D);
        }
        if (target != null && to.distanceToSqr(center(target)) < 0.01D) {
            hit(target);
            if (!ability.lightning) {
                DemonEffects.repeat(60, 6, age -> {
                    if (target.isAlive()) {
                        DemonEffects.burst(level, ability.accent, center(target), 6, 0.35D, 0.0D);
                    }
                });
            }
        } else {
            for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1.0D),
                    other -> isFoe(demon, summon, owner, target, other))) {
                Vec3 c = center(foe);
                Vec3 seg = to.subtract(from);
                double t = Math.max(0, Math.min(1, c.subtract(from).dot(seg) / Math.max(1.0E-4D, seg.lengthSqr())));
                if (from.add(seg.scale(t)).distanceToSqr(c) < 1.5D) {
                    hit(foe);
                    break;
                }
            }
        }
    }

    void nova(Vec3 at, double radius) {
        Vec3 floor = new Vec3(at.x, demon.getY() + 0.4D, at.z);
        DemonEffects.wave(level, ability.main, floor, radius);
        DemonEffects.wave(level, ability.accent, floor.add(0, 0.6, 0), radius * 0.7D);
        if (ability.splash) {
            DemonEffects.sphere(level, ability.accent, at, radius * 0.5D, 80);
            DemonEffects.burst(level, ParticleTypes.EXPLOSION, at, 4, radius * 0.3D, 0.0D);
            if (owner != null) {
                owner.clearFire();
            }
        }
        for (LivingEntity foe : foes(at, radius + 0.5D)) {
            hit(foe);
        }
    }

    void zone(Vec3 at, double radius) {
        DemonEffects.repeat(100, 4, age -> {
            if (!valid()) {
                return;
            }
            for (int i = 0; i < 12; i++) {
                double angle = level.getRandom().nextDouble() * Math.PI * 2;
                double r = Math.sqrt(level.getRandom().nextDouble()) * radius;
                Vec3 p = at.add(Math.cos(angle) * r, 0.3 + level.getRandom().nextDouble() * 1.4, Math.sin(angle) * r);
                DemonEffects.dot(level, i % 3 == 0 ? ability.accent : ability.main, p);
            }
            if (age % 20 == 0) {
                for (LivingEntity foe : foes(at.add(0, 1, 0), radius)) {
                    hit(foe);
                }
            }
        });
    }
}
