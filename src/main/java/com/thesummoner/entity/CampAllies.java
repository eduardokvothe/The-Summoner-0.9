package com.thesummoner.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** Orcs, goblins e rinocerontes lutam do mesmo lado. */
public final class CampAllies {

    private CampAllies() {
    }

    public static boolean isMember(Entity entity) {
        return entity instanceof OrcEntity || entity instanceof GoblinEntity || entity instanceof WarRhinoEntity
                || entity instanceof SalamanderEntity demon && demon.isOrcBound();
    }

    public static void raiseAlarm(ServerLevel level, Mob victim, Entity attacker) {
        if (!(attacker instanceof LivingEntity enemy) || isMember(attacker)) {
            return;
        }
        for (Mob ally : level.getEntitiesOfClass(Mob.class, victim.getBoundingBox().inflate(20.0D),
                mob -> mob != victim && (mob instanceof OrcEntity || mob instanceof GoblinEntity || mob instanceof WarRhinoEntity))) {
            if (ally.getTarget() == null) {
                ally.setLastHurtByMob(enemy);
            }
        }
    }
}
