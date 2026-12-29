package com.thesummoner.demon;

import com.thesummoner.entity.SummonableDemon;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.thesummoner.demon.DemonEffects.dust;
import static com.thesummoner.demon.AbilityBook.*;
import static com.thesummoner.demon.DemonAbilities.*;

/** Estado e efeitos comuns de um ataque. */
abstract class CastCore {
    final ServerLevel level;
    final Mob demon;
    final SummonableDemon summon;
    @Nullable
    final ServerPlayer owner;
    @Nullable
    final LivingEntity target;
    final Ability ability;
    final float damage;
    final Vec3 aim;

    CastCore(ServerLevel level, Mob demon, SummonableDemon summon, @Nullable ServerPlayer owner,
         @Nullable LivingEntity target, Ability ability, float damage) {
        this.level = level;
        this.demon = demon;
        this.summon = summon;
        this.owner = owner;
        this.target = target;
        this.ability = ability;
        this.damage = damage;
        Vec3 dir;
        if (target != null) {
            dir = center(target).subtract(muzzle());
        } else if (owner != null) {
            dir = owner.getLookAngle();
        } else {
            dir = demon.getLookAngle();
        }
        this.aim = dir.lengthSqr() < 1.0E-4D ? new Vec3(0, 0, 1) : dir.normalize();
    }

    boolean valid() {
        return demon.isAlive() && !demon.isRemoved() && demon.level() == level;
    }

    Vec3 center(Entity entity) {
        return entity.position().add(0.0D, entity.getBbHeight() * 0.5D, 0.0D);
    }

    Vec3 muzzle() {
        return new Vec3(demon.getX(), demon.getEyeY(), demon.getZ());
    }

    Vec3 flat() {
        Vec3 flat = new Vec3(aim.x, 0.0D, aim.z);
        return flat.lengthSqr() < 1.0E-4D ? new Vec3(0, 0, 1) : flat.normalize();
    }

    LivingEntity beneficiary() {
        return owner != null ? owner : demon;
    }

    List<LivingEntity> foes(Vec3 at, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, radius * 2, radius * 2, radius * 2),
                other -> isFoe(demon, summon, owner, target, other) && center(other).distanceToSqr(at) <= radius * radius);
    }

    void face(Vec3 at) {
        Vec3 d = at.subtract(demon.position());
        float yaw = (float) (Math.toDegrees(Math.atan2(d.z, d.x)) - 90.0D);
        demon.setYRot(yaw);
        demon.setYBodyRot(yaw);
        demon.setYHeadRot(yaw);
    }

    void support() {
        for (Effect e : ability.self) {
            apply(demon, e);
        }
        if (!ability.aura.isEmpty()) {
            DemonEffects.wave(level, ability.main, demon.position().add(0, 0.6, 0), Math.min(ability.auraRadius, 12));
            for (LivingEntity foe : foes(center(demon), ability.auraRadius)) {
                for (Effect e : ability.aura) {
                    apply(foe, e);
                }
                DemonEffects.burst(level, ability.main, center(foe), 8, 0.3D, 0.0D);
            }
        }
        if (ability.kind != Kind.BUFF) {
            for (Effect e : ability.owner) {
                apply(beneficiary(), e);
            }
            if (!ability.owner.isEmpty() && owner != null) {
                DemonEffects.spiral(level, ability.accent, owner, 0.6D, 1.8D, 14);
            }
        }
    }

    void apply(LivingEntity entity, Effect e) {
        entity.addEffect(new MobEffectInstance(e.effect(), e.ticks(), e.amplifier()), demon);
    }

    void hit(LivingEntity foe) {
        hit(foe, 1.0F);
    }

    void hit(LivingEntity foe, float multiplier) {
        if (!foe.isAlive() || foe == owner) {
            return;
        }
        if (summon.getOwnerUUID() != null && foe instanceof SummonableDemon ally && ally.getOwnerUUID() != null) {
            return;
        }
        DamageSource source = switch (ability.kind) {
            case BOLT, FAN, BREATH, BEAM, ZONE -> level.damageSources().indirectMagic(demon, demon);
            default -> level.damageSources().mobAttack(demon);
        };
        foe.damageCooldownTime = 0;
        foe.hurtServer(level, source, damage * multiplier);
        if (ability.burn > 0) {
            foe.igniteForSeconds(ability.burn);
        }
        for (Effect e : ability.onHit) {
            apply(foe, e);
            if (e.effect() == MobEffects.SLOWNESS && ability.main == FROST) {
                foe.setTicksFrozen(foe.getTicksRequiredToFreeze() + 60);
            }
        }
        Vec3 away = foe.position().subtract(demon.position());
        away = new Vec3(away.x, 0.0D, away.z);
        away = away.lengthSqr() < 1.0E-4D ? flat() : away.normalize();
        if (ability.knock > 0 || ability.lift > 0) {
            move(foe, new Vec3(away.x * ability.knock * 0.6D, ability.lift, away.z * ability.knock * 0.6D));
        }
        DemonEffects.burst(level, ability.main, center(foe), 10, 0.35D, 0.04D);
        DemonEffects.burst(level, ability.accent, center(foe), ability.accent == ParticleTypes.SONIC_BOOM ? 1 : 6, 0.3D, 0.05D);
    }

    double reach() {
        return 1.6D + demon.getBbWidth() * 0.5D + (target == null ? 0 : target.getBbWidth() * 0.5D);
    }

    void move(Entity entity, Vec3 velocity) {
        if (entity == demon && demon.isVehicle()) {
            return;
        }
        entity.setDeltaMovement(velocity);
        entity.needsSync = true;
        entity.syncVelocity = true;
    }

    Vec3 rotate(Vec3 v, double angle) {
        double c = Math.cos(angle);
        double s = Math.sin(angle);
        return new Vec3(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
    }
}
