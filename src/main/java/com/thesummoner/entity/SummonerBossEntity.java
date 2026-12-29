package com.thesummoner.entity;

import com.thesummoner.academy.BountyBoard;
import com.thesummoner.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Chefes de Hominum e do Éter: Senhor da Guerra Orc e Guardião do Éter. */
public class SummonerBossEntity extends PathfinderMob {

    private boolean enraged;

    public SummonerBossEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes(boolean ether) {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, ether ? 120.0D : 90.0D)
                .add(Attributes.MOVEMENT_SPEED, ether ? 0.30D : 0.27D)
                .add(Attributes.ATTACK_DAMAGE, ether ? 10.0D : 9.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ARMOR, ether ? 8.0D : 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D);
    }

    public boolean isEtherWarden() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath().equals("ether_warden");
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && !enraged && this.getHealth() < this.getMaxHealth() * 0.5F) {
            enraged = true;
            var damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
            var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (damage != null) {
                damage.setBaseValue(damage.getBaseValue() + 3.0D);
            }
            if (speed != null) {
                speed.setBaseValue(speed.getBaseValue() + 0.05D);
            }
            this.setCustomName(net.minecraft.network.chat.Component.translatable(
                    isEtherWarden() ? "entity.the_summoner.ether_warden_enraged" : "entity.the_summoner.orc_warlord_enraged"));
            this.setCustomNameVisible(true);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.ANGRY_VILLAGER,
                        this.getX(), this.getY() + 1.4D, this.getZ(), 16, 0.4D, 0.4D, 0.4D, 0.02D);
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        this.spawnAtLocation(level, new ItemStack(ModItems.ORC_TOKEN, isEtherWarden() ? 2 : 4));
        this.spawnAtLocation(level, new ItemStack(isEtherWarden() ? ModItems.ETHER_SHARD : ModItems.MANA_CRYSTAL, 3));
        if (isEtherWarden()) {
            this.spawnAtLocation(level, new ItemStack(ModItems.ETHER_GLAIVE));
        } else {
            this.spawnAtLocation(level, new ItemStack(ModItems.HOMINUM_BLADE));
        }
        LivingEntity killer = source.getEntity() instanceof LivingEntity living ? living : null;
        if (killer instanceof Player player && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            BountyBoard.onBossKill(serverPlayer, isEtherWarden() ? "ether_warden" : "orc_warlord");
            com.thesummoner.advancement.SummonerAdvancements.grant(serverPlayer,
                    isEtherWarden() ? "ether_warden" : "orc_warlord");
            if (this.entityTags().contains("the_summoner_khan")) {
                this.spawnAtLocation(level, new ItemStack(ModItems.ETHER_SHARD, 3));
                com.thesummoner.advancement.SummonerAdvancements.grant(serverPlayer, "orc_pyramid");
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceSquared) {
        return false;
    }
}
