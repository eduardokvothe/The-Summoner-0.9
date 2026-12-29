package com.thesummoner.demon;

import com.thesummoner.entity.SummonableDemon;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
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

/** Ataques corpo a corpo e investidas. */
abstract class MeleeCast extends CastCore {
    MeleeCast(ServerLevel level, Mob demon, SummonableDemon summon, @Nullable ServerPlayer owner,
            @Nullable LivingEntity target, Ability ability, float damage) {
        super(level, demon, summon, owner, target, ability, damage);
    }

    void impact(LivingEntity foe) {
        for (int i = 0; i < ability.hits; i++) {
            int index = i;
            Runnable blow = () -> {
                if (!valid() || !foe.isAlive()) {
                    return;
                }
                face(foe.position());
                Vec3 at = center(foe);
                if (ability.claws) {
                    DemonEffects.claws(level, ability.main, center(demon).lerp(at, 0.6D), at.subtract(center(demon)));
                } else {
                    DemonEffects.slash(level, ability.main, demon.position().add(0, demon.getBbHeight() * 0.6, 0)
                            .lerp(at, 0.4D).add(0, index * 0.2, 0), at.subtract(center(demon)), 0.9D, index % 2 == 0 ? 0.4D : -0.4D);
                }
                DemonEffects.dot(level, ParticleTypes.SWEEP_ATTACK, at);
                if (index > 0) {
                    DemonEffects.sound(level, at, SoundEvents.PLAYER_ATTACK_STRONG, 0.7F, 1.1F + index * 0.15F);
                }
                hit(foe);
                if (ability.splash && index == 0) {
                    DemonEffects.wave(level, ability.accent == ParticleTypes.SONIC_BOOM ? ability.main : ability.accent,
                            foe.position().add(0, 0.2, 0), ability.radius);
                    for (LivingEntity other : foes(at, ability.radius)) {
                        if (other != foe) {
                            hit(other, 0.6F);
                        }
                    }
                }
            };
            if (i == 0) {
                blow.run();
            } else {
                DemonEffects.later(i * 5, blow);
            }
        }
    }

    void whiff() {
        DemonEffects.slash(level, ability.main, muzzle(), aim, 1.1D, 0.4D);
        DemonEffects.burst(level, ability.accent, muzzle().add(aim), ability.accent == ParticleTypes.SONIC_BOOM ? 1 : 10, 0.3D, 0.05D);
        move(demon, flat().scale(0.5D).add(0, 0.2, 0));
    }

    void strike() {
        if (target == null) {
            whiff();
            return;
        }
        if (center(demon).distanceTo(center(target)) > reach() + 1.5D) {
            lunge(false);
            return;
        }
        impact(target);
    }

    void lunge(boolean dive) {
        if (target == null || !target.isAlive() || demon.distanceTo(target) > ability.range + 6) {
            whiff();
            return;
        }
        DemonEffects.trail(level, ability.main, demon, 14);
        DemonEffects.animate(age -> {
            if (!valid() || !target.isAlive()) {
                return false;
            }
            face(target.position());
            Vec3 delta = target.position().subtract(demon.position());
            double dist = delta.length();
            if (dist <= reach() + 0.6D || age >= 20) {
                if (dist <= reach() + 2.5D) {
                    move(demon, demon.getDeltaMovement().scale(0.2D));
                    impact(target);
                    if (dive) {
                        DemonEffects.wave(level, ability.main, demon.position().add(0, 0.2, 0), 2.5D);
                    }
                }
                return false;
            }
            double speed = Math.min(1.1D, dist * 0.35D + 0.25D);
            Vec3 velocity = delta.normalize().scale(speed);
            if (!dive && age == 0) {
                velocity = velocity.add(0, 0.35, 0);
            } else if (!dive && demon.onGround()) {
                velocity = velocity.add(0, 0.1, 0);
            }
            move(demon, velocity);
            demon.resetFallDistance();
            return true;
        });
    }

    double floorBelow() {
        net.minecraft.core.BlockPos.MutableBlockPos pos = demon.blockPosition().mutable();
        for (int i = 0; i < 12 && pos.getY() > level.getMinY(); i++) {
            var below = level.getBlockState(pos.below());
            if (!below.getCollisionShape(level, pos.below()).isEmpty() || !below.getFluidState().isEmpty()) {
                break;
            }
            pos.move(0, -1, 0);
        }
        return pos.getY();
    }

    void charge(boolean swoop) {
        // Mira no ponto atual do alvo, para acompanhar quem se desloca no começo da investida.
        Vec3 toward = target != null && target.isAlive() ? target.position().subtract(demon.position()) : aim;
        toward = new Vec3(toward.x, 0.0D, toward.z);
        Vec3 dir = toward.lengthSqr() < 1.0E-4D ? flat() : toward.normalize();
        double length = Math.min(ability.range, target != null ? demon.distanceTo(target) + 3.0D : ability.range * 0.6D);
        Set<LivingEntity> struck = new HashSet<>();
        DemonEffects.trail(level, ability.accent, demon, 16);
        DemonEffects.animate(age -> {
            if (!valid()) {
                return false;
            }
            double travelled = age * 0.9D;
            if (travelled >= length || (age > 3 && demon.horizontalCollision)) {
                move(demon, demon.getDeltaMovement().scale(0.3D));
                return false;
            }
            face(demon.position().add(dir));
            double y = demon.getDeltaMovement().y;
            if (swoop) {
                y = Math.max(-0.6D, Math.min(0.4D, (floorBelow() + 1.2D - demon.getY()) * 0.3D));
            }
            move(demon, new Vec3(dir.x * 0.9D, y, dir.z * 0.9D));
            demon.resetFallDistance();
            DemonEffects.burst(level, ability.main, center(demon), 6, demon.getBbWidth() * 0.5D + 0.2D, 0.02D);
            if (ability.zoneOnGround && age % 2 == 0) {
                embers(new Vec3(demon.getX(), floorBelow() + 0.1D, demon.getZ()));
            }
            for (LivingEntity foe : foes(center(demon), (swoop ? 2.8D : 2.0D) + demon.getBbWidth() * 0.5D)) {
                if (struck.add(foe)) {
                    hit(foe);
                    if (ability.hits > 1) {
                        DemonEffects.later(6, () -> {
                            if (valid()) {
                                hit(foe, 0.7F);
                            }
                        });
                    }
                }
            }
            return true;
        });
    }

    void embers(Vec3 floor) {
        DemonEffects.repeat(60, 5, age -> {
            DemonEffects.burst(level, ParticleTypes.FLAME, floor, 3, 0.6D, 0.01D);
            if (age % 15 == 0 && valid()) {
                for (LivingEntity foe : foes(floor.add(0, 0.8, 0), 1.8D)) {
                    foe.igniteForSeconds(3);
                }
            }
        });
    }

    void blink() {
        Vec3 start = demon.position();
        Vec3 destination;
        if (target != null && demon.distanceTo(target) <= ability.range + 8) {
            Vec3 behind = new Vec3(target.getLookAngle().x, 0, target.getLookAngle().z);
            behind = behind.lengthSqr() < 1.0E-4D ? flat() : behind.normalize().reverse();
            destination = target.position().add(behind.scale(reach()));
        } else {
            destination = start.add(flat().scale(8.0D));
        }
        Vec3 safe = findSafe(destination);
        if (safe == null) {
            lunge(false);
            return;
        }
        DemonEffects.sphere(level, ability.main, center(demon), 0.9D, 30);
        DemonEffects.line(level, ability.accent == ParticleTypes.REVERSE_PORTAL ? ability.main : ability.accent,
                center(demon), safe.add(0, demon.getBbHeight() * 0.5, 0), 0.6D);
        demon.teleportTo(safe.x, safe.y, safe.z);
        demon.getNavigation().stop();
        DemonEffects.sphere(level, ability.accent, center(demon), 1.0D, 30);
        if (target != null) {
            DemonEffects.later(4, () -> {
                if (valid() && target.isAlive() && demon.distanceTo(target) <= reach() + 2.5D) {
                    impact(target);
                }
            });
        }
    }

    @Nullable
    Vec3 findSafe(Vec3 wanted) {
        double[][] offsets = {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}};
        for (double[] o : offsets) {
            for (int dy = 0; dy <= 2; dy++) {
                Vec3 at = wanted.add(o[0], dy, o[1]);
                AABB box = demon.getBoundingBox().move(at.subtract(demon.position()));
                if (level.noCollision(demon, box)) {
                    return at;
                }
            }
        }
        return null;
    }
}
