package com.thesummoner.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

final class DemonAbilityGoal extends Goal {
    private final DemonEntity demon;

    public DemonAbilityGoal(DemonEntity demon) {
        this.demon = demon;
    }

    private com.thesummoner.data.DemonSpeciesRegistry.DemonAttack pick(LivingEntity target) {
        String species = demon.getSpeciesId();
        var entry = com.thesummoner.data.DemonSpeciesRegistry.getById(species);
        if (entry == null) {
            return null;
        }
        java.util.List<com.thesummoner.data.DemonSpeciesRegistry.DemonAttack> options = new java.util.ArrayList<>();
        double distance = demon.distanceTo(target);
        for (var attack : entry.attacks()) {
            if (attack.typeLabel().toLowerCase().contains("passivo") || demon.getCombatLevel() < attack.unlockLevel()) {
                continue;
            }
            if (!com.thesummoner.demon.DemonAbilities.isOffensive(species, attack)) {
                // Apoio só acontece quando há um invocador por perto.
                if (demon.isTamed()) {
                    options.add(attack);
                }
                continue;
            }
            if (distance <= com.thesummoner.demon.DemonAbilities.rangeOf(species, attack)) {
                options.add(attack);
            }
        }
        return options.isEmpty() ? null : options.get(demon.getRandom().nextInt(options.size()));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = demon.getTarget();
        if (target == null || !target.isAlive() || demon.flameCooldown > 0
                || !com.thesummoner.demon.DemonAbilities.canAutoCast(demon)) {
            return false;
        }
        if (demon.getRandom().nextInt(10) != 0) {
            return false;
        }
        return demon.distanceToSqr(target) <= 400.0D && demon.hasLineOfSight(target);
    }

    @Override
    public void start() {
        LivingEntity target = demon.getTarget();
        if (target == null || !(demon.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        var attack = pick(target);
        if (attack == null) {
            demon.flameCooldown = 20;
            return;
        }
        boolean tamed = demon.isTamed();
        if (tamed && !com.thesummoner.demon.DemonCombat.trySpendDemonMana(demon, 2)) {
            demon.flameCooldown = 60;
            return;
        }
        com.thesummoner.demon.DemonAbilities.cast(serverLevel, demon, target, attack, tamed ? 0.75F : 0.5F);
        demon.flameCooldown = tamed ? 100 + demon.getRandom().nextInt(60) : 160 + demon.getRandom().nextInt(100);
    }
}
