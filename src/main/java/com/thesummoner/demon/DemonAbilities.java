package com.thesummoner.demon;

import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.entity.GoblinEntity;
import com.thesummoner.entity.HominumGuardEntity;
import com.thesummoner.entity.OrcEntity;
import com.thesummoner.entity.DemonEntity;
import com.thesummoner.entity.ScholarEntity;
import com.thesummoner.entity.SummonableDemon;
import com.thesummoner.entity.SummonerBossEntity;
import com.thesummoner.entity.SummonerNpcEntity;
import com.thesummoner.entity.WarRhinoEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;


import static com.thesummoner.demon.AbilityBook.*;
import static com.thesummoner.demon.DemonEffects.dust;

/** Porta de entrada dos ataques: escolher alvo, alcance e disparar. Tabela em AbilityBook, execucao em Cast. */
public final class DemonAbilities {

    private DemonAbilities() {
    }

    public static boolean isOffensive(String species, DemonSpeciesRegistry.DemonAttack attack) {
        DemonSpeciesRegistry.DemonEntry entry = DemonSpeciesRegistry.getById(species);
        return entry != null && find(entry.id(), entry, attack).offensive();
    }

    public static double rangeOf(String species, DemonSpeciesRegistry.DemonAttack attack) {
        DemonSpeciesRegistry.DemonEntry entry = DemonSpeciesRegistry.getById(species);
        if (entry == null) {
            return 0.0D;
        }
        Ability ability = find(entry.id(), entry, attack);
        return switch (ability.kind) {
            case STRIKE -> 4.0D;
            case NOVA, ZONE -> ability.radius;
            case BREATH -> ability.range * 0.85D;
            default -> ability.range;
        };
    }

    public static void cast(ServerLevel level, Mob demon, @Nullable LivingEntity target, DemonSpeciesRegistry.DemonAttack attack, float scale) {
        if (!(demon instanceof SummonableDemon summon) || !demon.isAlive()) {
            return;
        }
        DemonSpeciesRegistry.DemonEntry entry = DemonSpeciesRegistry.getById(summon.getSpeciesId());
        if (entry == null) {
            return;
        }
        Ability ability = find(entry.id(), entry, attack);
        ServerPlayer owner = summon.getServerOwner();
        if (owner != null && owner.level() != level) {
            owner = null;
        }
        if (target != null && (!target.isAlive() || target.level() != level || target == demon || target == owner)) {
            target = null;
        }
        int combatLevel = Math.max(1, summon.getCombatLevel());
        float damage = (3.0F + entry.demonClass() * 1.5F + combatLevel * 0.35F) * ability.power * scale;
        Cast cast = new Cast(level, demon, summon, owner, target, ability, damage);
        cast.run();
        boolean physical = switch (ability.kind) {
            case STRIKE, LUNGE, DIVE, CHARGE, SWOOP -> true;
            default -> false;
        };
        com.thesummoner.entity.AttackAnimation.broadcast(demon,
                physical ? com.thesummoner.entity.AttackAnimation.MELEE_EVENT : com.thesummoner.entity.AttackAnimation.CAST_EVENT);
    }

    /** Inimigo mais adequado quando o demônio não tem alvo. */
    @Nullable
    public static LivingEntity acquire(ServerLevel level, Mob demon, @Nullable ServerPlayer owner) {
        if (!(demon instanceof SummonableDemon summon)) {
            return null;
        }
        Entity eye = owner != null ? owner : demon;
        Vec3 look = eye.getLookAngle();
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, eye.getBoundingBox().inflate(24.0D))) {
            if (!isFoe(demon, summon, owner, null, other)) {
                continue;
            }
            Vec3 toward = other.position().subtract(eye.position());
            double distance = toward.length();
            double facing = distance < 0.01D ? 1.0D : look.dot(toward.scale(1.0D / distance));
            if (facing < 0.6D && demon.distanceToSqr(other) > 36.0D) {
                continue;
            }
            double score = distance + (1.0D - facing) * 40.0D;
            if (score < bestScore) {
                bestScore = score;
                best = other;
            }
        }
        return best;
    }

    static boolean isFoe(Mob demon, SummonableDemon summon, @Nullable ServerPlayer owner, @Nullable LivingEntity target, LivingEntity other) {
        if (other == demon || !other.isAlive() || other.isSpectator() || other == owner) {
            return false;
        }
        if (other instanceof AbstractVillager || other instanceof ScholarEntity || other instanceof SummonerNpcEntity
                || other instanceof HominumGuardEntity) {
            return false;
        }
        if (summon.getOwnerUUID() != null) {
            if (other instanceof Player) {
                return false;
            }
            if (other instanceof SummonableDemon ally && ally.getOwnerUUID() != null) {
                return false;
            }
            if (other instanceof OwnableEntity pet && pet.getOwner() instanceof Player) {
                return false;
            }
            return other == target || other == demon.getTarget() || other instanceof Enemy || other instanceof OrcEntity
                    || other instanceof GoblinEntity || other instanceof WarRhinoEntity || other instanceof SummonerBossEntity
                    || (other instanceof SummonableDemon wild && wild.getOwnerUUID() == null
                    && other instanceof Mob mob && mob.getTarget() != null);
        }
        if (other == target || other == demon.getTarget()) {
            return true;
        }
        if (other instanceof Player player) {
            return !player.isCreative();
        }
        if (other instanceof SummonableDemon rival && rival.getOwnerUUID() != null) {
            return true;
        }
        return false;
    }

    public static boolean canAutoCast(DemonEntity demon) {
        return !demon.isVehicle();
    }

    /** Rastro visual dos golpes comuns, com as cores da habilidade principal da espécie. */
    public static void meleeFlourish(ServerLevel level, LivingEntity demon, LivingEntity target) {
        if (!(demon instanceof SummonableDemon summon)) {
            return;
        }
        String species = summon.getSpeciesId();
        Ability ability = ABILITIES.get(species.substring(species.indexOf(':') + 1) + "#0");
        if (ability == null) {
            return;
        }
        Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        Vec3 from = demon.position().add(0.0D, demon.getBbHeight() * 0.5D, 0.0D);
        DemonEffects.slash(level, ability.offensive() ? ability.main : dust(0xF8FAFC, 1.0F), from.lerp(to, 0.5D),
                to.subtract(from), 0.6D, 0.3D);
        DemonEffects.burst(level, ability.offensive() ? ability.main : ParticleTypes.CRIT, to, 5, 0.25D, 0.03D);
    }
}
