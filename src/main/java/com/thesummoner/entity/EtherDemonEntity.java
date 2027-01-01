package com.thesummoner.entity;

import com.thesummoner.demon.DemonSpecies;
import com.thesummoner.demon.DemonBond;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class EtherDemonEntity extends DemonEntity {

    private boolean phoenixReborn;

    public EtherDemonEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        if (DemonSpecies.has(getSpeciesId(), DemonSpecies.Trait.GROUND_MOUNT)) {
            var step = this.getAttribute(Attributes.STEP_HEIGHT);
            if (step != null) {
                step.setBaseValue(1.1D);
            }
        }
        if (isFlyer()) {
            // Donzela e Fogo-Fatuo pairam; os outros voadores pousam quando ficam parados.
            boolean hovers = kind() == DemonSpecies.DAMSEL || kind() == DemonSpecies.WILL_O_THE_WISP;
            this.moveControl = new FlyingMoveControl(this, 20, hovers);
        }
    }

    private boolean isFlyer() {
        return kind().has(DemonSpecies.Trait.FLYER);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return isFlyer() ? new FlyingPathNavigation(this, level) : super.createNavigation(level);
    }

    @Override
    protected Goal createStrollGoal() {
        return isFlyer() ? new WaterAvoidingRandomFlyingGoal(this, 1.0D) : super.createStrollGoal();
    }

    public static AttributeSupplier.Builder createAttributes(int demonClass) {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 12.0D + demonClass * 8.0D)
                .add(Attributes.MOVEMENT_SPEED, demonClass >= 10 ? 0.25D : 0.33D)
                .add(Attributes.FLYING_SPEED, 0.45D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D + demonClass * 1.5D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.STEP_HEIGHT, 0.6D);
    }

    @Override
    public String getSpeciesId() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).toString();
    }

    private DemonSpecies kind() {
        return java.util.Objects.requireNonNull(DemonSpecies.of(getSpeciesId()), getSpeciesId());
    }

    @Override
    public boolean fireImmune() {
        return kind() == DemonSpecies.PHOENIX || kind() == DemonSpecies.WYVERN || kind() == DemonSpecies.DRAKE
                || kind() == DemonSpecies.DRAGON || kind() == DemonSpecies.IFRIT;
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        // O dono só é conhecido no servidor, que só deixa o próprio dono montar.
        if (this.getFirstPassenger() instanceof Player rider && DemonBond.isRideable(getSpeciesId())
                && (this.level().isClientSide() ? rider.isLocalPlayer() : isOwnedBy(rider))) {
            return rider;
        }
        return super.getControllingPassenger();
    }

    private boolean isTravelMount() {
        return kind().has(DemonSpecies.Trait.TRAVEL_MOUNT);
    }

    @Override
    protected void tickRidden(Player rider, Vec3 input) {
        super.tickRidden(rider, input);
        this.setYRot(rider.getYRot());
        this.setXRot(rider.getXRot() * 0.5F);
        this.setRot(this.getYRot(), this.getXRot());
        this.yBodyRot = this.yHeadRot = this.getYRot();
        if (this.onGround() && rider.isJumping()) {
            this.jumpFromGround();
        }
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        return new Vec3(player.xxa * 0.5F, 0.0D, player.zza <= 0.0F ? player.zza * 0.25F : player.zza);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        if (isTravelMount()) {
            return kind() == DemonSpecies.SLEIPNIR ? 0.36F : 0.31F;
        }
        if (kind().has(DemonSpecies.Trait.SWIMMER) && this.isInWater()) {
            return 0.5F;
        }
        return 0.26F;
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isVehicle() && this.getControllingPassenger() instanceof Player rider && DemonBond.isFlyingMount(getSpeciesId())) {
            travelFlying(rider);
            return;
        }
        if (this.isVehicle() && DemonBond.isFlyingMount(getSpeciesId())) {
            this.setNoGravity(false);
        }
        super.travel(input);
        if (this.isVehicle() && kind().has(DemonSpecies.Trait.SWIMMER) && this.isInWater()) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, Math.max(motion.y, 0.05D), motion.z);
        }
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, net.minecraft.world.damagesource.DamageSource source) {
        if (this.isVehicle() && isTravelMount()) {
            return super.causeFallDamage(distance - 4.0D, multiplier * 0.5F, source);
        }
        return super.causeFallDamage(distance, multiplier, source);
    }

    private void travelFlying(Player rider) {
        this.setNoGravity(true);
        this.setYRot(rider.getYRot());
        this.yRotO = this.getYRot();
        this.setXRot(rider.getXRot() * 0.5F);
        this.setRot(this.getYRot(), this.getXRot());
        this.setYBodyRot(this.getYRot());
        this.setYHeadRot(this.getYRot());

        Vec3 look = rider.getLookAngle();
        Vec3 motion = Vec3.ZERO;
        if (rider.zza > 0.0F) {
            motion = look.scale(isTravelMount() ? 0.82D : 0.62D);
        } else if (rider.zza < 0.0F) {
            motion = look.scale(-0.28D);
        }
        if (rider.xxa != 0.0F) {
            Vec3 side = new Vec3(-look.z, 0.0D, look.x).normalize().scale(rider.xxa * 0.28D);
            motion = motion.add(side);
        }
        if (rider.isJumping()) {
            motion = motion.add(0.0D, 0.32D, 0.0D);
        }
        if (motion.lengthSqr() < 0.0001D) {
            motion = this.getDeltaMovement().scale(0.72D);
        }
        this.setDeltaMovement(motion);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.resetFallDistance();
    }

    @Override
    protected boolean hasFlameParticles() {
        return kind() == DemonSpecies.WILL_O_THE_WISP || kind() == DemonSpecies.PHOENIX;
    }

    @Override
    public void tick() {
        super.tick();
        DemonSpecies kind = kind();
        // Lebre-Galhada e Kappa andam aos saltos.
        if ((kind == DemonSpecies.JACKALOPE || kind == DemonSpecies.KAPPA) && !this.level().isClientSide()
                && this.onGround() && !this.isInWater() && this.tickCount % 12 == 0
                && this.getDeltaMovement().horizontalDistanceSqr() > 0.002D) {
            this.getJumpControl().jump();
        }
        // Voadores e a Coatl (que plana) nao se machucam ao cair.
        if (isFlyer() || kind == DemonSpecies.COATL) {
            this.resetFallDistance();
            if (!this.onGround() && this.getDeltaMovement().y < -0.06D) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(1.0D, 0.55D, 1.0D));
            }
        }
    }

    public boolean tryPhoenixRebirth(float incoming) {
        if (phoenixReborn || kind() != DemonSpecies.PHOENIX || getOwnerUUID() == null) {
            return false;
        }
        if (this.getHealth() - incoming > 0.0F) {
            return false;
        }
        phoenixReborn = true;
        this.setHealth(getCombatLevel() >= 5 ? this.getMaxHealth() : Math.max(8.0F, this.getMaxHealth() * 0.45F));
        this.clearFire();
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 at = this.position().add(0.0D, 0.6D, 0.0D);
            com.thesummoner.demon.DemonEffects.wave(serverLevel, net.minecraft.core.particles.ParticleTypes.FLAME, at, 3.0D);
            com.thesummoner.demon.DemonEffects.spiral(serverLevel, com.thesummoner.demon.DemonEffects.dust(0xFACC15, 1.5F),
                    this, 0.8D, 2.2D, 24);
            com.thesummoner.demon.DemonEffects.sound(serverLevel, at, net.minecraft.sounds.SoundEvents.BLAZE_SHOOT, 1.0F, 0.7F);
        }
        return true;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            com.thesummoner.demon.DemonAbilities.meleeFlourish(level, this, living);
            switch (kind()) {
                case MANTICORE -> living.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
                case WRAITH -> living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0));
                case SCARAB_MITE, ARACH, VESP -> {
                    living.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
                    living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1));
                }
                case DAMSEL, LAVELLAN, COATL, WYVERN, SHRIKE, SOBEK, NANAUE -> living.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                case WILL_O_THE_WISP -> living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                case GORGON -> {
                    living.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
                    living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1));
                }
                case CANID -> living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
                case JACKALOPE, BAKU, GOLEM, GRYPHON, ONI, HYDRA, SLEIPNIR, HIPPOGRIFF -> {
                    Vec3 push = living.position().subtract(this.position()).normalize().scale(0.85D);
                    living.push(push.x, 0.32D, push.z);
                }
                default -> {
                }
            }
        }
        return hit;
    }
}
