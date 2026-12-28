package com.thesummoner.entity;

import com.thesummoner.combat.ThreatScale;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.loot.ScrollRarity;
import com.thesummoner.registry.ModEntities;
import com.thesummoner.registry.ModItems;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/**
 * Orc neutro: so ataca quem o atacar (ou atacar o seu demonio).
 * Cada Orc nasce com um demonio proprio, ligado a ele pelo UUID.
 */
public class OrcEntity extends PathfinderMob {

    public enum Kind { WARRIOR, ARCHER, SHAMAN }

    private static final byte ATTACK_EVENT = 4;

    @Nullable
    private UUID demonUUID;
    private boolean demonSummoned = false;
    /** Especie do demonio equipado: decide qual pergaminho o Orc pode largar. */
    private String demonSpecies = "";
    /** Usado no cliente para animar o golpe. */
    private int attackTicks = 0;
    private int orcLevel = 0;
    private boolean albino = false;

    private static final EntityDataAccessor<Integer> DATA_LEVEL =
            SynchedEntityData.defineId(OrcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_ALBINO =
            SynchedEntityData.defineId(OrcEntity.class, EntityDataSerializers.BOOLEAN);

    public OrcEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_LEVEL, 1);
        builder.define(DATA_ALBINO, false);
    }

    public int getOrcLevel() {
        return Math.max(1, this.entityData.get(DATA_LEVEL));
    }

    public boolean isAlbino() {
        return this.entityData.get(DATA_ALBINO);
    }

    public void applyThreat(int level, boolean albino) {
        applyThreat(level, albino, true);
    }

    public void applyThreat(int level, boolean albino, boolean refillHealth) {
        this.orcLevel = Math.max(1, Math.min(ThreatScale.MAX_LEVEL, level));
        this.albino = albino;
        this.entityData.set(DATA_LEVEL, this.orcLevel);
        this.entityData.set(DATA_ALBINO, albino);
        var health = this.getAttribute(Attributes.MAX_HEALTH);
        var damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        var armor = this.getAttribute(Attributes.ARMOR);
        Kind kind = getKind();
        double baseHp = kind == Kind.WARRIOR ? 40.0D : kind == Kind.ARCHER ? 30.0D : 34.0D;
        double baseDmg = kind == Kind.WARRIOR ? 7.0D : 3.0D;
        if (albino) {
            baseHp *= 1.12D;
            baseDmg += 1.0D;
        }
        if (health != null) {
            health.setBaseValue(baseHp * ThreatScale.healthMultiplier(this.orcLevel));
        }
        if (damage != null) {
            damage.setBaseValue(baseDmg + ThreatScale.damageBonus(this.orcLevel));
        }
        if (armor != null) {
            armor.setBaseValue(Math.min(12.0D, this.orcLevel / 6.0D + (albino ? 1.0D : 0.0D)));
        }
        if (refillHealth) {
            this.setHealth(this.getMaxHealth());
        }
        refreshName();
    }

    private void refreshName() {
        String key = albino
                ? "entity.the_summoner.albino_" + BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath()
                : "entity.the_summoner." + BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath();
        this.setCustomName(Component.translatable("entity.the_summoner.leveled",
                Component.translatable(key), getOrcLevel()));
        this.setCustomNameVisible(true);
    }

    public Kind getKind() {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath();
        return switch (id) {
            case "orc_archer" -> Kind.ARCHER;
            case "orc_shaman" -> Kind.SHAMAN;
            default -> Kind.WARRIOR;
        };
    }

    @Nullable
    public UUID getDemonUUID() {
        return this.demonUUID;
    }

    /** O demonio ligado a este Orc, se estiver carregado. Ponto de entrada para o futuro combate entre demonios. */
    @Nullable
    public SalamanderEntity getDemon() {
        if (this.demonUUID != null && this.level() instanceof ServerLevel serverLevel
                && serverLevel.getEntity(this.demonUUID) instanceof SalamanderEntity demon) {
            return demon;
        }
        return null;
    }

    public static AttributeSupplier.Builder createAttributes(Kind kind) {
        double health = kind == Kind.WARRIOR ? 40.0D : kind == Kind.ARCHER ? 30.0D : 34.0D;
        double damage = kind == Kind.WARRIOR ? 7.0D : 3.0D;
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, health)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, damage)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        if (getKind() == Kind.WARRIOR) {
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25D, true));
        } else {
            this.goalSelector.addGoal(2, new RangedOrcGoal(this));
        }
        this.goalSelector.addGoal(1, new MountRhinoGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        // Sem alvo automatico: so reage quando atacado, e chama os Orcs proximos.
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            if (this.attackTicks > 0) {
                this.attackTicks--;
            }
            return;
        }
        if (this.orcLevel <= 0 && this.level() instanceof ServerLevel serverLevel) {
            applyThreat(ThreatScale.rollLevel(serverLevel, this.blockPosition(), this.random),
                    this.random.nextFloat() < 0.14F);
        }
        if (!this.demonSummoned && this.isAlive() && this.level() instanceof ServerLevel serverLevel) {
            summonDemon(serverLevel);
        }
    }

    private void summonDemon(ServerLevel level) {
        int wantedClass = ThreatScale.demonClassForLevel(getOrcLevel(), this.random);
        List<String> pool = speciesPool(getKind(), wantedClass);
        String species = "the_summoner:" + pool.get(this.random.nextInt(pool.size()));
        var type = ModEntities.ETHER_DEMONS.get(species);
        if (type == null) {
            return;
        }
        int demonLevel = ThreatScale.demonLevelForOrc(getOrcLevel(), this.random);
        EtherDemonEntity demon = new EtherDemonEntity(type, level);
        demon.setPos(this.getX() + 1.2D, this.getY(), this.getZ() + 0.4D);
        demon.bindToOrc(this.getUUID());
        demon.applyCombatLevel(demonLevel);
        if (level.addFreshEntity(demon)) {
            this.demonUUID = demon.getUUID();
            this.demonSummoned = true;
            this.demonSpecies = species;
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        SalamanderEntity demon = getDemon();
        // Orcs salvos antes desta versao nao tem a especie anotada.
        String species = !this.demonSpecies.isEmpty() ? this.demonSpecies : demon != null ? demon.getSpeciesId() : "";
        if (demon != null) {
            demon.releaseFromOrc();
        }
        Player summoner = killingSummoner(source);
        var entry = DemonSpeciesRegistry.getById(species);
        if (summoner == null || entry == null) {
            return;
        }
        float chance = ScrollRarity.orcDropChance(entry.demonClass());
        if (getKind() == Kind.SHAMAN) {
            chance *= 1.5F;
        }
        chance = Math.min(0.85F, chance + getOrcLevel() * 0.006F);
        if (isAlbino()) {
            chance = Math.min(0.90F, chance + 0.08F);
        }
        if (this.random.nextFloat() < chance) {
            this.spawnAtLocation(level, new ItemStack(ModItems.SPECIES_SCROLLS.get(entry.id())));
            summoner.sendSystemMessage(Component.translatable("msg.the_summoner.orc.scroll_drop",
                    Component.translatable(DemonSpeciesRegistry.translationKey(entry.id()))));
        }
    }

    /** O jogador responsavel pela morte: ele mesmo ou o dono do demonio que deu o golpe. */
    @Nullable
    private static Player killingSummoner(DamageSource source) {
        if (source.getEntity() instanceof Player player) {
            return player;
        }
        if (source.getEntity() instanceof SummonableDemon ally && ally.getOwnerUUID() != null) {
            return ally.getServerOwner();
        }
        return null;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // Orcs, goblins, rinocerontes e demonios de Orcs nao se ferem por acidente.
        Entity attacker = source.getEntity();
        if (attacker != null && CampAllies.isMember(attacker)) {
            return false;
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && attacker != null) {
            CampAllies.raiseAlarm(level, this, attacker);
        }
        return hurt;
    }

    public boolean removeWhenFarAway(double distanceSquared) {
        return false;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        level.broadcastEntityEvent(this, ATTACK_EVENT);
        return super.doHurtTarget(level, target);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == ATTACK_EVENT) {
            this.attackTicks = 10;
        } else {
            super.handleEntityEvent(id);
        }
    }

    public float getAttackProgress() {
        return this.attackTicks / 10.0F;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("DemonSummoned", this.demonSummoned);
        output.putString("DemonSpecies", this.demonSpecies);
        output.putInt("OrcLevel", this.orcLevel);
        output.putBoolean("Albino", isAlbino());
        if (this.demonUUID != null) {
            output.store("OrcDemon", UUIDUtil.CODEC, this.demonUUID);
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.demonSummoned = input.getBooleanOr("DemonSummoned", false);
        this.demonSpecies = input.getStringOr("DemonSpecies", "");
        this.demonUUID = input.read("OrcDemon", UUIDUtil.CODEC).orElse(null);
        int savedLevel = input.getIntOr("OrcLevel", 0);
        boolean savedAlbino = input.getBooleanOr("Albino", false);
        if (savedLevel > 0) {
            applyThreat(savedLevel, savedAlbino, false);
        }
    }

    private List<String> speciesPool(Kind kind, int wantedClass) {
        List<String> all = switch (kind) {
            case WARRIOR -> List.of("canid", "enfield", "baku", "barkling", "vulpid", "jackalope",
                    "felid", "anubid", "lycan", "hydra", "sobek", "nanaue", "oni", "sleipnir");
            case ARCHER -> List.of("lavellan", "vulpid", "jackalope", "damsel", "kamaitachi", "gryphowl", "chamrosh", "shrike");
            case SHAMAN -> List.of("pyrausta", "kappa", "coatl", "gorgon", "arach", "raiju", "caladrius", "vesp", "strix", "hippogriff", "ahool");
        };
        List<String> filtered = all.stream()
                .filter(path -> {
                    var entry = DemonSpeciesRegistry.getById("the_summoner:" + path);
                    return entry != null && entry.demonClass() == wantedClass;
                })
                .toList();
        if (!filtered.isEmpty()) {
            return filtered;
        }
        List<String> nearest = all.stream()
                .filter(path -> {
                    var entry = DemonSpeciesRegistry.getById("the_summoner:" + path);
                    return entry != null && Math.abs(entry.demonClass() - wantedClass) <= 1;
                })
                .toList();
        return nearest.isEmpty() ? all : nearest;
    }

    /** Qualquer Orc pode montar um rinoceronte livre: na hora da luta ou de vez em quando. */
    private static class MountRhinoGoal extends Goal {
        private final OrcEntity orc;
        @Nullable
        private WarRhinoEntity rhino;
        private int ticks;

        MountRhinoGoal(OrcEntity orc) {
            this.orc = orc;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (orc.isPassenger() || (orc.getTarget() == null && orc.getRandom().nextInt(300) != 0)) {
                return false;
            }
            WarRhinoEntity nearest = null;
            for (WarRhinoEntity candidate : orc.level().getEntitiesOfClass(WarRhinoEntity.class,
                    orc.getBoundingBox().inflate(16.0D), r -> r.isAlive() && r.getPassengers().isEmpty())) {
                if (nearest == null || orc.distanceToSqr(candidate) < orc.distanceToSqr(nearest)) {
                    nearest = candidate;
                }
            }
            this.rhino = nearest;
            return nearest != null;
        }

        @Override
        public boolean canContinueToUse() {
            return !orc.isPassenger() && rhino != null && rhino.isAlive() && rhino.getPassengers().isEmpty() && ticks < 100;
        }

        @Override
        public void start() {
            this.ticks = 0;
        }

        @Override
        public void stop() {
            this.rhino = null;
        }

        @Override
        public void tick() {
            if (rhino == null) return;
            ticks++;
            orc.getNavigation().moveTo(rhino, 1.2D);
            if (orc.distanceToSqr(rhino) < 6.0D) {
                orc.startRiding(rhino);
            }
        }
    }

    /** Arqueiro atira flechas; Xama lanca fogo e cura o proprio demonio. */
    private static class RangedOrcGoal extends Goal {
        private final OrcEntity orc;
        private int cooldown = 20;

        RangedOrcGoal(OrcEntity orc) {
            this.orc = orc;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = orc.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            orc.setAggressive(true);
        }

        @Override
        public void stop() {
            orc.setAggressive(false);
            orc.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = orc.getTarget();
            if (target == null || !(orc.level() instanceof ServerLevel level)) {
                return;
            }
            orc.getLookControl().setLookAt(target, 30.0F, 30.0F);
            boolean sees = orc.hasLineOfSight(target);
            if (sees && orc.distanceToSqr(target) <= 196.0D) {
                orc.getNavigation().stop();
            } else {
                orc.getNavigation().moveTo(target, 1.1D);
            }
            if (cooldown > 0) {
                cooldown--;
                return;
            }
            if (!sees || orc.distanceToSqr(target) > 400.0D) {
                return;
            }
            level.broadcastEntityEvent(orc, ATTACK_EVENT);
            if (orc.getKind() == Kind.ARCHER) {
                shootArrow(level, target);
                cooldown = 40;
            } else {
                castSpell(level, target);
                cooldown = 60;
            }
        }

        private void shootArrow(ServerLevel level, LivingEntity target) {
            Arrow arrow = new Arrow(level, orc, new ItemStack(Items.ARROW), null);
            double dx = target.getX() - orc.getX();
            double dz = target.getZ() - orc.getZ();
            double dy = target.getY(0.33D) - arrow.getY() + Math.sqrt(dx * dx + dz * dz) * 0.2D;
            arrow.shoot(dx, dy, dz, 1.6F, 6.0F);
            level.addFreshEntity(arrow);
            level.playSound(null, orc.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.HOSTILE, 1.0F, 0.8F);
        }

        private void castSpell(ServerLevel level, LivingEntity target) {
            SalamanderEntity demon = orc.getDemon();
            if (demon != null && demon.getHealth() < demon.getMaxHealth() * 0.6F) {
                demon.heal(8.0F);
                level.sendParticles(ParticleTypes.WITCH, demon.getX(), demon.getY() + 0.5D, demon.getZ(), 20, 0.3D, 0.3D, 0.3D, 0.1D);
                return;
            }
            Vec3 dir = new Vec3(target.getX() - orc.getX(), target.getY(0.5D) - orc.getEyeY(), target.getZ() - orc.getZ()).normalize();
            SmallFireball fireball = new SmallFireball(level, orc, dir);
            fireball.setPos(orc.getX() + dir.x * 0.8D, orc.getEyeY(), orc.getZ() + dir.z * 0.8D);
            level.addFreshEntity(fireball);
            level.playSound(null, orc.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.8F, 0.7F);
        }
    }
}
