package com.thesummoner.entity;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.UUID;

public class SalamanderEntity extends PathfinderMob implements SummonableDemon {

    @Nullable
    private UUID ownerUUID;
    @Nullable
    private UUID formerOwnerUUID;
    @Nullable
    private UUID commandedTargetUUID;
    private boolean staying = false;
    private int flameCooldown = 0;
    // Vinculo com um Orc (nulo = demonio selvagem ou do jogador).
    @Nullable
    private UUID orcMasterUUID;
    private int fadeTicks = 0;
    private int frenzyTicks = 0;
    private int combatLevel = 0;

    public SalamanderEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SalamanderFlameGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.35D, false));
        this.goalSelector.addGoal(3, new FollowSummonerGoal(this, 1.25D, 4.0F, 18.0F));
        this.goalSelector.addGoal(4, createStrollGoal());
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.goalSelector.addGoal(3, new FollowOrcGoal(this));

        this.targetSelector.addGoal(1, new CommandedTargetGoal(this));
        this.targetSelector.addGoal(1, new FrenzyTargetGoal(this));
        this.targetSelector.addGoal(2, new DefendSummonerGoal(this));
        this.targetSelector.addGoal(2, new DefendOrcGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(4, new EtherHuntGoal(this));
    }

    private boolean isWild() {
        return this.ownerUUID == null && this.orcMasterUUID == null && this.frenzyTicks <= 0;
    }

    private static class EtherHuntGoal extends Goal {
        private final SalamanderEntity demon;
        @Nullable
        private LivingEntity prey;

        EtherHuntGoal(SalamanderEntity demon) {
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

    protected Goal createStrollGoal() {
        return new WaterAvoidingRandomStrollGoal(this, 1.0D);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    public String getSpeciesId() {
        return "the_summoner:salamander";
    }

    @Override
    public void setOwner(@Nullable Player player) {
        this.ownerUUID = player != null ? player.getUUID() : null;
        if (player != null) {
            this.frenzyTicks = 0;
            this.formerOwnerUUID = null;
            this.clearHome();
        }
    }

    @Override
    public void commandTarget(@Nullable LivingEntity target) {
        this.commandedTargetUUID = target != null ? target.getUUID() : null;
        this.setTarget(target);
        this.setStaying(false);
    }

    @Override
    public boolean isFrenzied() {
        return this.frenzyTicks > 0;
    }

    @Override
    public void beginFrenzy(int ticks) {
        this.formerOwnerUUID = this.ownerUUID != null ? this.ownerUUID : this.formerOwnerUUID;
        this.ownerUUID = null;
        this.orcMasterUUID = null;
        this.commandedTargetUUID = null;
        this.staying = false;
        this.frenzyTicks = Math.max(1, ticks);
        this.setTarget(null);
        this.ejectPassengers();
    }

    @Override
    @Nullable
    public UUID getFormerOwnerUUID() {
        return this.formerOwnerUUID;
    }

    @Override
    @Nullable
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    @Override
    public boolean isTamed() {
        return this.ownerUUID != null;
    }

    @Override
    public boolean isOwnedBy(Player player) {
        return this.ownerUUID != null && this.ownerUUID.equals(player.getUUID());
    }

    @Override
    @Nullable
    public ServerPlayer getServerOwner() {
        if (this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
            return serverLevel.getServer().getPlayerList().getPlayer(this.ownerUUID);
        }
        return null;
    }

    @Override
    public boolean isStaying() {
        return this.staying;
    }

    @Override
    public void setStaying(boolean staying) {
        this.staying = staying;
    }

    public void bindToOrc(UUID orcUUID) {
        this.orcMasterUUID = orcUUID;
        this.clearHome();
    }

    @Override
    public int getCombatLevel() {
        return Math.max(1, combatLevel);
    }

    public void applyCombatLevel(int level) {
        this.combatLevel = Math.max(1, Math.min(com.thesummoner.combat.ThreatScale.MAX_LEVEL, level));
        float maxHp = com.thesummoner.combat.ThreatScale.demonHealth(getSpeciesId(), this.combatLevel);
        var health = this.getAttribute(Attributes.MAX_HEALTH);
        var damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (health != null) {
            health.setBaseValue(maxHp);
        }
        if (damage != null) {
            int demonClass = 2;
            var entry = com.thesummoner.data.DemonSpeciesRegistry.getById(getSpeciesId());
            if (entry != null) {
                demonClass = entry.demonClass();
            }
            damage.setBaseValue(2.0D + demonClass * 1.5D + (this.combatLevel - 1) * 0.35D);
        }
        this.setHealth(this.getMaxHealth());
        if (this.ownerUUID == null) {
            var entry = com.thesummoner.data.DemonSpeciesRegistry.getById(getSpeciesId());
            String speciesName = entry != null ? entry.name() : getSpeciesId();
            this.setCustomName(Component.translatable("entity.the_summoner.leveled",
                    Component.translatable(com.thesummoner.data.DemonSpeciesRegistry.translationKey(getSpeciesId())),
                    this.combatLevel));
            this.setCustomNameVisible(true);
        }
    }

    public boolean isOrcBound() {
        return this.orcMasterUUID != null;
    }

    /** O Orc morreu: o demônio entra em frenesi e depois volta ao Éter. */
    public void releaseFromOrc() {
        beginFrenzy(240);
    }

    @Nullable
    public OrcEntity getOrcMaster() {
        if (this.orcMasterUUID != null && this.level() instanceof ServerLevel serverLevel
                && serverLevel.getEntity(this.orcMasterUUID) instanceof OrcEntity orc) {
            return orc;
        }
        return null;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("FadeTicks", this.fadeTicks);
        output.putInt("FrenzyTicks", this.frenzyTicks);
        output.putInt("CombatLevel", this.combatLevel);
        if (this.orcMasterUUID != null) {
            output.store("OrcMaster", UUIDUtil.CODEC, this.orcMasterUUID);
        }
        if (this.formerOwnerUUID != null) {
            output.store("FormerOwner", UUIDUtil.CODEC, this.formerOwnerUUID);
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.fadeTicks = input.getIntOr("FadeTicks", 0);
        this.frenzyTicks = input.getIntOr("FrenzyTicks", 0);
        int savedLevel = input.getIntOr("CombatLevel", 0);
        if (savedLevel > 0) {
            this.combatLevel = savedLevel;
        }
        this.orcMasterUUID = input.read("OrcMaster", UUIDUtil.CODEC).orElse(null);
        this.formerOwnerUUID = input.read("FormerOwner", UUIDUtil.CODEC).orElse(null);
    }

    protected boolean hasFlameParticles() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.combatLevel <= 0 && this.ownerUUID == null
                && this.level() instanceof ServerLevel wildLevel) {
            applyCombatLevel(com.thesummoner.combat.ThreatScale.rollLevel(wildLevel, this.blockPosition(), this.random));
        }
        if (this.frenzyTicks > 0 && this.ownerUUID == null && this.level() instanceof ServerLevel frenzyLevel) {
            if (this.tickCount % 10 == 0) {
                frenzyLevel.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getY() + 0.6D, this.getZ(), 1, 0.2D, 0.2D, 0.2D, 0.0D);
            }
            if (--this.frenzyTicks == 0) {
                frenzyLevel.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 0.5D, this.getZ(), 40, 0.4D, 0.4D, 0.4D, 0.2D);
                com.thesummoner.demon.DemonFrenzy.finish(this);
                this.discard();
                return;
            }
        } else if (this.fadeTicks > 0 && this.ownerUUID == null && this.level() instanceof ServerLevel fading) {
            if (--this.fadeTicks == 0) {
                fading.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 0.5D, this.getZ(), 40, 0.4D, 0.4D, 0.4D, 0.2D);
                this.discard();
                return;
            }
        }
        if (this.flameCooldown > 0) {
            this.flameCooldown--;
        }
        if (hasFlameParticles() && !this.level().isClientSide() && this.tickCount % 15 == 0 && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.SMALL_FLAME,
                    this.getX(),
                    this.getY() + 0.35D,
                    this.getZ(),
                    1,
                    0.12D,
                    0.08D,
                    0.12D,
                    0.005D
            );
        }
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    // O vinculo fica salvo no perfil do Invocador; o corpo materializado nao vai para o save.
    @Override
    public boolean shouldBeSaved() {
        return !this.isTamed() && super.shouldBeSaved();
    }

    public boolean removeWhenFarAway(double distanceSquared) {
        return !this.isTamed() && !this.isOrcBound();
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && !(this instanceof EtherDemonEntity) && target instanceof LivingEntity living) {
            com.thesummoner.demon.DemonAbilities.meleeFlourish(level, this, living);
        }
        return hit;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof Player player && isOwnedBy(player)) {
            return false;
        }
        if (this.isFrenzied() && source.getEntity() == this) {
            return false;
        }
        if (this.ownerUUID != null && source.getEntity() instanceof SummonableDemon ally
                && this.ownerUUID.equals(ally.getOwnerUUID())) {
            return false;
        }
        if (this.orcMasterUUID != null) {
            Entity attacker = source.getEntity();
            if (attacker instanceof OrcEntity || attacker instanceof SalamanderEntity other && other.isOrcBound()) {
                return false;
            }
            // Ferir o demonio enfurece o Orc ligado a ele.
            OrcEntity master = getOrcMaster();
            if (master != null && attacker instanceof LivingEntity living) {
                master.setLastHurtByMob(living);
            }
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.ownerUUID == null && this.orcMasterUUID == null && source.getEntity() instanceof LivingEntity attacker
                && attacker != this) {
            com.thesummoner.world.DemonHabitats.alertPack(level, this, attacker);
        }
        return hurt;
    }

    private boolean isAlly(LivingEntity other) {
        return other instanceof SummonableDemon demon && this.ownerUUID != null
                && this.ownerUUID.equals(demon.getOwnerUUID());
    }

    private static class SalamanderFlameGoal extends Goal {
        private final SalamanderEntity salamander;

        public SalamanderFlameGoal(SalamanderEntity salamander) {
            this.salamander = salamander;
        }

        private com.thesummoner.data.DemonSpeciesRegistry.DemonAttack pick(LivingEntity target) {
            String species = salamander.getSpeciesId();
            var entry = com.thesummoner.data.DemonSpeciesRegistry.getById(species);
            if (entry == null) {
                return null;
            }
            java.util.List<com.thesummoner.data.DemonSpeciesRegistry.DemonAttack> options = new java.util.ArrayList<>();
            double distance = salamander.distanceTo(target);
            for (var attack : entry.attacks()) {
                if (attack.typeLabel().toLowerCase().contains("passivo") || salamander.getCombatLevel() < attack.unlockLevel()) {
                    continue;
                }
                if (!com.thesummoner.demon.DemonAbilities.isOffensive(species, attack)) {
                    // Apoio só acontece quando há um invocador por perto.
                    if (salamander.isTamed()) {
                        options.add(attack);
                    }
                    continue;
                }
                if (distance <= com.thesummoner.demon.DemonAbilities.rangeOf(species, attack)) {
                    options.add(attack);
                }
            }
            return options.isEmpty() ? null : options.get(salamander.random.nextInt(options.size()));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = salamander.getTarget();
            if (target == null || !target.isAlive() || salamander.flameCooldown > 0
                    || !com.thesummoner.demon.DemonAbilities.canAutoCast(salamander)) {
                return false;
            }
            if (salamander.random.nextInt(10) != 0) {
                return false;
            }
            return salamander.distanceToSqr(target) <= 400.0D && salamander.hasLineOfSight(target);
        }

        @Override
        public void start() {
            LivingEntity target = salamander.getTarget();
            if (target == null || !(salamander.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            var attack = pick(target);
            if (attack == null) {
                salamander.flameCooldown = 20;
                return;
            }
            boolean tamed = salamander.isTamed();
            if (tamed && !com.thesummoner.demon.DemonCombat.trySpendDemonMana(salamander, 2)) {
                salamander.flameCooldown = 60;
                return;
            }
            com.thesummoner.demon.DemonAbilities.cast(serverLevel, salamander, target, attack, tamed ? 0.75F : 0.5F);
            salamander.flameCooldown = tamed ? 100 + salamander.random.nextInt(60) : 160 + salamander.random.nextInt(100);
        }
    }

    private static class FollowSummonerGoal extends Goal {
        private final SalamanderEntity salamander;
        private final double speedModifier;
        private final float stopDistance;
        private final float teleportDistance;

        public FollowSummonerGoal(SalamanderEntity salamander, double speed, float stopDist, float teleportDist) {
            this.salamander = salamander;
            this.speedModifier = speed;
            this.stopDistance = stopDist;
            this.teleportDistance = teleportDist;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!salamander.isTamed() || salamander.isStaying() || salamander.getTarget() != null) {
                return false;
            }
            ServerPlayer owner = salamander.getServerOwner();
            return owner != null && owner.level() == salamander.level()
                    && salamander.distanceToSqr(owner) > (stopDistance * stopDistance);
        }

        @Override
        public void tick() {
            ServerPlayer owner = salamander.getServerOwner();
            if (owner == null) return;

            double distSq = salamander.distanceToSqr(owner);
            if (distSq > (teleportDistance * teleportDistance)) {
                salamander.teleportTo(owner.getX() + 1.0D, owner.getY(), owner.getZ() + 1.0D);
                salamander.getNavigation().stop();
            } else {
                salamander.getNavigation().moveTo(owner, speedModifier);
            }
        }
    }

    private static class FollowOrcGoal extends Goal {
        private final SalamanderEntity demon;

        FollowOrcGoal(SalamanderEntity demon) {
            this.demon = demon;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            OrcEntity orc = demon.getOrcMaster();
            return orc != null && demon.getTarget() == null && demon.distanceToSqr(orc) > 12.0D;
        }

        @Override
        public void tick() {
            OrcEntity orc = demon.getOrcMaster();
            if (orc == null) return;
            if (demon.distanceToSqr(orc) > 400.0D) {
                demon.teleportTo(orc.getX() + 1.0D, orc.getY(), orc.getZ() + 1.0D);
                demon.getNavigation().stop();
            } else {
                demon.getNavigation().moveTo(orc, 1.1D);
            }
        }
    }

    private static class DefendOrcGoal extends Goal {
        private final SalamanderEntity demon;
        @Nullable
        private LivingEntity target;

        DefendOrcGoal(SalamanderEntity demon) {
            this.demon = demon;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            OrcEntity orc = demon.getOrcMaster();
            if (orc == null) return false;
            LivingEntity enemy = orc.getTarget() != null ? orc.getTarget() : orc.getLastHurtByMob();
            if (enemy == null || !enemy.isAlive() || enemy == demon || enemy == orc) return false;
            this.target = enemy;
            return true;
        }

        @Override
        public void start() {
            demon.setTarget(this.target);
            super.start();
        }
    }

    private static class CommandedTargetGoal extends Goal {
        private final SalamanderEntity salamander;

        CommandedTargetGoal(SalamanderEntity salamander) {
            this.salamander = salamander;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (salamander.commandedTargetUUID == null || salamander.isFrenzied()) {
                return false;
            }
            if (!(salamander.level() instanceof ServerLevel serverLevel)) {
                return false;
            }
            Entity found = serverLevel.getEntity(salamander.commandedTargetUUID);
            if (!(found instanceof LivingEntity living) || !living.isAlive() || living == salamander) {
                salamander.commandedTargetUUID = null;
                return false;
            }
            salamander.setTarget(living);
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }
    }

    private static class FrenzyTargetGoal extends Goal {
        private final SalamanderEntity salamander;
        @Nullable
        private LivingEntity chosen;

        FrenzyTargetGoal(SalamanderEntity salamander) {
            this.salamander = salamander;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (!salamander.isFrenzied() || !(salamander.level() instanceof ServerLevel serverLevel)) {
                return false;
            }
            LivingEntity nearest = null;
            double best = 18.0D * 18.0D;
            for (LivingEntity other : serverLevel.getEntitiesOfClass(LivingEntity.class, salamander.getBoundingBox().inflate(18.0D))) {
                if (other == salamander || !other.isAlive() || other.isSpectator()) {
                    continue;
                }
                if (other instanceof net.minecraft.world.entity.npc.villager.Villager
                        || other instanceof ScholarEntity
                        || other instanceof HominumGuardEntity) {
                    continue;
                }
                if (other instanceof SummonableDemon ally && ally.getOwnerUUID() != null) {
                    continue;
                }
                if (!(other instanceof net.minecraft.world.entity.player.Player)
                        && !(other instanceof net.minecraft.world.entity.monster.Monster)
                        && !(other instanceof OrcEntity)
                        && !(other instanceof GoblinEntity)
                        && !(other instanceof WarRhinoEntity)
                        && !(other instanceof SummonableDemon)) {
                    continue;
                }
                double dist = salamander.distanceToSqr(other);
                if (dist < best) {
                    best = dist;
                    nearest = other;
                }
            }
            this.chosen = nearest;
            return nearest != null;
        }

        @Override
        public void start() {
            salamander.setTarget(this.chosen);
        }
    }

    private static class DefendSummonerGoal extends Goal {
        private final SalamanderEntity salamander;
        @Nullable
        private LivingEntity target;

        public DefendSummonerGoal(SalamanderEntity salamander) {
            this.salamander = salamander;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (salamander.isFrenzied() || salamander.commandedTargetUUID != null) return false;
            ServerPlayer owner = salamander.getServerOwner();
            if (owner == null || salamander.isStaying()) return false;

            LivingEntity attacker = owner.getLastHurtByMob();
            if (attacker != null && attacker.isAlive() && attacker != salamander && !salamander.isAlly(attacker)) {
                this.target = attacker;
                return true;
            }
            LivingEntity victim = owner.getLastHurtMob();
            if (victim != null && victim.isAlive() && victim != salamander && !salamander.isAlly(victim)) {
                this.target = victim;
                return true;
            }
            return false;
        }

        @Override
        public void start() {
            salamander.setTarget(this.target);
            super.start();
        }
    }
}
