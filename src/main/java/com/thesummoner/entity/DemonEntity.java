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

import java.util.UUID;

public class DemonEntity extends PathfinderMob implements SummonableDemon {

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
    UUID commandedTargetUUID;
    private boolean staying = false;
    int flameCooldown = 0;
    // Vinculo com um Orc (nulo = demonio selvagem ou do jogador).
    @Nullable
    private UUID orcMasterUUID;
    private int fadeTicks = 0;
    private int frenzyTicks = 0;
    private int combatLevel = 0;

    public DemonEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new DemonAbilityGoal(this));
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

    boolean isWild() {
        return this.ownerUUID == null && this.orcMasterUUID == null && this.frenzyTicks <= 0;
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
        if (this.level().isClientSide()) {
            this.attackAnimation.tick();
        }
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
        AttackAnimation.broadcast(this, AttackAnimation.MELEE_EVENT);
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
            if (attacker instanceof OrcEntity || attacker instanceof DemonEntity other && other.isOrcBound()) {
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

    boolean isAlly(LivingEntity other) {
        return other instanceof SummonableDemon demon && this.ownerUUID != null
                && this.ownerUUID.equals(demon.getOwnerUUID());
    }

}
