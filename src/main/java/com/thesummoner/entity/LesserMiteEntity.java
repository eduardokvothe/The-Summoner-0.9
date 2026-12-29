package com.thesummoner.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.UUID;

public class LesserMiteEntity extends PathfinderMob implements SummonableDemon {

    private final AttackAnimation attackAnimation = new AttackAnimation();

    @Override
    public AttackAnimation attackAnimation() {
        return attackAnimation;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (!attackAnimation.handle(id)) {
            super.handleEntityEvent(id);
        }
    }


    @Nullable
    private UUID ownerUUID;
    @Nullable
    private UUID formerOwnerUUID;
    @Nullable
    private UUID commandedTargetUUID;
    private boolean staying = false;
    private int frenzyTicks = 0;
    private int combatLevel = 0;

    public LesserMiteEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        // Pequeno insetoide pacifista sem ferrão ou mandíbulas desenvolvidas
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.45D));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 8.0F, 1.35D, 1.60D, player -> !this.isTamed()));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Wolf.class, 10.0F, 1.35D, 1.60D, mob -> !this.isTamed()));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Cat.class, 10.0F, 1.35D, 1.60D, mob -> !this.isTamed()));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Ocelot.class, 10.0F, 1.35D, 1.60D, mob -> !this.isTamed()));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Fox.class, 10.0F, 1.35D, 1.60D, mob -> !this.isTamed()));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Spider.class, 10.0F, 1.35D, 1.60D, mob -> !this.isTamed()));
        this.goalSelector.addGoal(3, new FollowSummonerScoutGoal(this, 1.2D, 3.0F, 18.0F));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    public String getSpeciesId() {
        return "the_summoner:lesser_mite";
    }

    @Override
    public void setOwner(@Nullable Player player) {
        this.ownerUUID = player != null ? player.getUUID() : null;
        if (player != null) {
            this.clearHome();
            this.frenzyTicks = 0;
            this.formerOwnerUUID = null;
        }
    }

    @Override
    public void commandTarget(@Nullable net.minecraft.world.entity.LivingEntity target) {
        this.commandedTargetUUID = target != null ? target.getUUID() : null;
        this.setTarget(target);
    }

    @Override
    public boolean isFrenzied() {
        return this.frenzyTicks > 0;
    }

    @Override
    public void beginFrenzy(int ticks) {
        this.formerOwnerUUID = this.ownerUUID != null ? this.ownerUUID : this.formerOwnerUUID;
        this.ownerUUID = null;
        this.commandedTargetUUID = null;
        this.staying = false;
        this.frenzyTicks = Math.max(1, ticks);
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

    @Override
    public int getCombatLevel() {
        return Math.max(1, combatLevel);
    }

    public void applyCombatLevel(int level) {
        this.combatLevel = Math.max(1, Math.min(com.thesummoner.combat.ThreatScale.MAX_LEVEL, level));
        float maxHp = com.thesummoner.combat.ThreatScale.demonHealth(getSpeciesId(), this.combatLevel);
        var health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(maxHp);
        }
        this.setHealth(this.getMaxHealth());
        if (this.ownerUUID == null) {
            this.setCustomName(net.minecraft.network.chat.Component.translatable("entity.the_summoner.leveled",
                    net.minecraft.network.chat.Component.translatable(
                            com.thesummoner.data.DemonSpeciesRegistry.translationKey(getSpeciesId())),
                    this.combatLevel));
            this.setCustomNameVisible(true);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.attackAnimation.tick();
        }
        if (!this.level().isClientSide() && this.combatLevel <= 0 && this.ownerUUID == null
                && this.level() instanceof ServerLevel wildLevel) {
            applyCombatLevel(com.thesummoner.combat.ThreatScale.rollLevel(wildLevel, this.blockPosition(), this.random));
        }
        if (this.frenzyTicks > 0 && this.ownerUUID == null && this.level() instanceof ServerLevel frenzyLevel) {
            if (--this.frenzyTicks == 0) {
                frenzyLevel.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 0.3D, this.getZ(), 24, 0.3D, 0.3D, 0.3D, 0.15D);
                com.thesummoner.demon.DemonFrenzy.finish(this);
                this.discard();
                return;
            }
        }
        if (!this.level().isClientSide() && this.tickCount % 25 == 0 && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.ENCHANT,
                    this.getX(),
                    this.getY() + 0.2D,
                    this.getZ(),
                    1,
                    0.1D,
                    0.05D,
                    0.1D,
                    0.01D
            );
        }
    }

    // O vinculo fica salvo no perfil do Invocador; o corpo materializado nao vai para o save.
    @Override
    public boolean shouldBeSaved() {
        return !this.isTamed() && super.shouldBeSaved();
    }

    public boolean removeWhenFarAway(double distanceSquared) {
        return !this.isTamed();
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("CombatLevel", this.combatLevel);
        output.putInt("FrenzyTicks", this.frenzyTicks);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        super.readAdditionalSaveData(input);
        this.frenzyTicks = input.getIntOr("FrenzyTicks", 0);
        int saved = input.getIntOr("CombatLevel", 0);
        if (saved > 0) {
            this.combatLevel = saved;
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof Player player && isOwnedBy(player)) {
            return false;
        }
        if (this.ownerUUID != null && source.getEntity() instanceof SummonableDemon ally
                && this.ownerUUID.equals(ally.getOwnerUUID())) {
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    private static class FollowSummonerScoutGoal extends Goal {
        private final LesserMiteEntity mite;
        private final double speedModifier;
        private final float stopDistance;
        private final float teleportDistance;

        public FollowSummonerScoutGoal(LesserMiteEntity mite, double speed, float stopDist, float teleportDist) {
            this.mite = mite;
            this.speedModifier = speed;
            this.stopDistance = stopDist;
            this.teleportDistance = teleportDist;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!mite.isTamed() || mite.isStaying()) {
                return false;
            }
            ServerPlayer owner = mite.getServerOwner();
            return owner != null && owner.level() == mite.level()
                    && mite.distanceToSqr(owner) > (stopDistance * stopDistance);
        }

        @Override
        public void tick() {
            ServerPlayer owner = mite.getServerOwner();
            if (owner == null) return;

            double distSq = mite.distanceToSqr(owner);
            if (distSq > (teleportDistance * teleportDistance)) {
                mite.teleportTo(owner.getX() + 0.8D, owner.getY(), owner.getZ() + 0.8D);
                mite.getNavigation().stop();
            } else {
                mite.getNavigation().moveTo(owner, speedModifier);
            }
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity target) {
        AttackAnimation.broadcast(this, AttackAnimation.MELEE_EVENT);
        return super.doHurtTarget(level, target);
    }
}
