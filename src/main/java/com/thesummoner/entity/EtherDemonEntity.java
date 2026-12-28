package com.thesummoner.entity;

import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.demon.DemonBond;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class EtherDemonEntity extends SalamanderEntity {

    private boolean phoenixReborn;

    public EtherDemonEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        if (isFlyer()) {
            // Donzela e Fogo-Fatuo pairam; os outros voadores pousam quando ficam parados.
            boolean hovers = kind().equals("damsel") || kind().equals("will_o_the_wisp");
            this.moveControl = new FlyingMoveControl(this, 20, hovers);
        }
    }

    private boolean isFlyer() {
        return switch (kind()) {
            case "scarab_mite", "damsel", "pyrausta", "will_o_the_wisp", "gryphon", "wyvern", "phoenix",
                    "caladrius", "gryphowl", "chamrosh", "shrike", "vesp", "strix", "hippogriff", "ahool", "drake" -> true;
            default -> false;
        };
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
                .add(Attributes.MOVEMENT_SPEED, demonClass >= 5 ? 0.25D : 0.33D)
                .add(Attributes.FLYING_SPEED, 0.45D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D + demonClass * 1.5D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    public String getSpeciesId() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).toString();
    }

    private String kind() {
        return getSpeciesId().substring(getSpeciesId().indexOf(':') + 1);
    }

    @Override
    public boolean fireImmune() {
        return kind().equals("phoenix") || kind().equals("wyvern") || kind().equals("drake");
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        if (this.getFirstPassenger() instanceof Player rider && isOwnedBy(rider) && DemonBond.isRideable(getSpeciesId())) {
            return rider;
        }
        return super.getControllingPassenger();
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        return new Vec3(player.xxa * 0.5F, 0.0D, player.zza);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * (DemonBond.isFlyingMount(getSpeciesId()) ? 1.35F : 1.15F);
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
            motion = look.scale(0.62D);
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
        return kind().equals("will_o_the_wisp") || kind().equals("phoenix");
    }

    @Override
    public void tick() {
        super.tick();
        String kind = kind();
        // Lebre-Galhada e Kappa andam aos saltos.
        if ((kind.equals("jackalope") || kind.equals("kappa")) && !this.level().isClientSide()
                && this.onGround() && !this.isInWater() && this.tickCount % 12 == 0
                && this.getDeltaMovement().horizontalDistanceSqr() > 0.002D) {
            this.getJumpControl().jump();
        }
        // Voadores e a Coatl (que plana) nao se machucam ao cair.
        if (isFlyer() || kind.equals("coatl")) {
            this.resetFallDistance();
            if (!this.onGround() && this.getDeltaMovement().y < -0.06D) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(1.0D, 0.55D, 1.0D));
            }
        }
        if (this.tickCount % 40 != 0 || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        ServerPlayer owner = getServerOwner();
        if (owner == null || owner.level() != serverLevel || this.distanceToSqr(owner) > 144.0D) {
            return;
        }
        switch (kind) {
            case "will_o_the_wisp" -> owner.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, false, false));
            case "caladrius" -> {
                if (owner.getHealth() < owner.getMaxHealth()) {
                    owner.heal(1.0F);
                }
            }
            case "lesser_mite" -> {
            }
            case "kappa" -> owner.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 100, 0, false, false));
            case "jackalope" -> owner.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 100, 0, false, false));
            case "enfield", "vulpid" -> owner.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 0, false, false));
            case "baku" -> {
                owner.removeEffect(MobEffects.POISON);
                owner.removeEffect(MobEffects.WEAKNESS);
                owner.removeEffect(MobEffects.BLINDNESS);
            }
            case "pyrausta", "canid" -> {
                for (Monster hostile : serverLevel.getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(14.0D))) {
                    hostile.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false));
                }
            }
            default -> {
            }
        }
    }

    public boolean tryPhoenixRebirth(float incoming) {
        if (phoenixReborn || !kind().equals("phoenix") || getOwnerUUID() == null) {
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
                case "manticore" -> living.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
                case "wraith" -> living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0));
                case "scarab_mite", "arach", "vesp" -> {
                    living.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
                    living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1));
                }
                case "damsel", "lavellan", "coatl", "wyvern", "shrike", "sobek", "nanaue" -> living.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                case "will_o_the_wisp" -> living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                case "gorgon" -> {
                    living.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
                    living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1));
                }
                case "canid" -> living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
                case "jackalope", "baku", "golem", "gryphon", "oni", "hydra", "sleipnir", "hippogriff" -> {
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
