package com.thesummoner.demon;

import com.thesummoner.entity.SummonableDemon;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.thesummoner.demon.DemonEffects.dust;
import static com.thesummoner.demon.AbilityBook.*;
import static com.thesummoner.demon.DemonAbilities.*;

/** Execucao de um ataque. */
final class Cast extends RangedCast {
    Cast(ServerLevel level, Mob demon, SummonableDemon summon, @Nullable ServerPlayer owner,
            @Nullable LivingEntity target, Ability ability, float damage) {
        super(level, demon, summon, owner, target, ability, damage);
    }

    void run() {
        if (ability.offensive()) {
            face(target != null ? target.position() : demon.position().add(aim));
        }
        DemonEffects.sound(level, demon.position(), ability.sound, 0.9F, ability.pitch);
        support();
        switch (ability.kind) {
            case STRIKE -> strike();
            case LUNGE -> lunge(false);
            case DIVE -> {
                move(demon, new Vec3(0.0D, 0.9D, 0.0D));
                DemonEffects.burst(level, ability.accent, center(demon), 12, 0.4D, 0.05D);
                DemonEffects.later(8, () -> {
                    if (valid()) {
                        lunge(true);
                    }
                });
            }
            case CHARGE -> charge(false);
            case SWOOP -> charge(true);
            case BOLT -> bolts(false);
            case FAN -> bolts(true);
            case BREATH -> breath();
            case BEAM -> beam();
            case NOVA -> nova(center(demon), ability.radius);
            case ZONE -> zone(demon.position(), ability.radius);
            case BLINK -> blink();
            case BUFF -> buff();
        }
    }

    void buff() {
        LivingEntity who = ability.owner.isEmpty() && ability.heal <= 0 && !ability.cleanse && !ability.veil && ability.aura.isEmpty()
                ? demon : beneficiary();
        if (who != demon) {
            DemonEffects.line(level, ability.main, center(demon), center(who), 0.35D);
        }
        DemonEffects.spiral(level, ability.main, who, who.getBbWidth() + 0.3D, who.getBbHeight() + 0.4D, 24);
        DemonEffects.burst(level, ability.accent, center(who), 14, 0.5D, 0.03D);
        for (Effect e : ability.owner) {
            apply(who, e);
        }
        if (ability.heal > 0) {
            who.heal(ability.heal + summon.getCombatLevel() * 0.2F);
            DemonEffects.repeat(24, 3, age -> DemonEffects.burst(level, dust(0xFFFFFF, 1.0F),
                    who.position().add(0, who.getBbHeight() + 1.0, 0), 6, 0.6D, 0.0D));
        }
        if (ability.cleanse) {
            for (LivingEntity e : who == demon ? List.of(who) : List.of(who, demon)) {
                e.removeEffect(MobEffects.POISON);
                e.removeEffect(MobEffects.WEAKNESS);
                e.removeEffect(MobEffects.BLINDNESS);
            }
            DemonEffects.animate(age -> {
                double t = age / 12.0D;
                DemonEffects.dot(level, ParticleTypes.SMOKE, center(who).lerp(muzzle(), t));
                return age < 12 && valid();
            });
        }
        if (ability.veil) {
            DemonEffects.burst(level, ParticleTypes.CLOUD, center(who), 20, 0.6D, 0.02D);
            DemonEffects.repeat(160, 10, age -> {
                if (!who.isAlive()) {
                    return;
                }
                DemonEffects.burst(level, ability.main, center(who), 3, 0.5D, 0.0D);
                for (Mob mob : level.getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate(24.0D))) {
                    if (mob.getTarget() == who && mob.distanceToSqr(who) > 9.0D) {
                        mob.setTarget(null);
                    }
                }
            });
        }
        if (!ability.self.isEmpty() && who != demon) {
            DemonEffects.spiral(level, ability.accent, demon, demon.getBbWidth() + 0.2D, demon.getBbHeight(), 16);
        }
    }
}
