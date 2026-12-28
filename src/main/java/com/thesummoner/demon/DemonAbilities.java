package com.thesummoner.demon;

import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.entity.GoblinEntity;
import com.thesummoner.entity.HominumGuardEntity;
import com.thesummoner.entity.OrcEntity;
import com.thesummoner.entity.SalamanderEntity;
import com.thesummoner.entity.ScholarEntity;
import com.thesummoner.entity.SummonableDemon;
import com.thesummoner.entity.SummonerBossEntity;
import com.thesummoner.entity.SummonerNpcEntity;
import com.thesummoner.entity.WarRhinoEntity;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.thesummoner.demon.DemonEffects.dust;

/** Execução de cada ataque descrito no Demonólogo. */
public final class DemonAbilities {

    private enum Kind { STRIKE, LUNGE, DIVE, CHARGE, BOLT, FAN, BREATH, BEAM, NOVA, ZONE, BLINK, BUFF, SWOOP }

    private record Effect(Holder<MobEffect> effect, int ticks, int amplifier) {
    }

    private static final class Ability {
        Kind kind;
        ParticleOptions main;
        ParticleOptions accent;
        Holder<SoundEvent> sound = net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.PLAYER_ATTACK_STRONG);
        float pitch = 1.0F;
        float power = 1.0F;
        double range = 14.0D;
        double radius = 4.0D;
        double knock = 0.4D;
        double lift = 0.15D;
        float burn;
        int hits = 1;
        int count = 1;
        boolean homing;
        boolean pierce;
        boolean claws;
        boolean lightning;
        boolean splash;
        boolean zoneOnGround;
        float heal;
        boolean cleanse;
        boolean veil;
        final List<Effect> onHit = new ArrayList<>();
        final List<Effect> owner = new ArrayList<>();
        final List<Effect> self = new ArrayList<>();
        final List<Effect> aura = new ArrayList<>();
        double auraRadius;

        Ability(Kind kind, ParticleOptions main, ParticleOptions accent) {
            this.kind = kind;
            this.main = main;
            this.accent = accent;
        }

        Ability sfx(SoundEvent event, float pitch) { this.sound = net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(event); this.pitch = pitch; return this; }
        Ability sfx(Holder<SoundEvent> event, float pitch) { this.sound = event; this.pitch = pitch; return this; }
        Ability power(float value) { this.power = value; return this; }
        Ability range(double value) { this.range = value; return this; }
        Ability radius(double value) { this.radius = value; return this; }
        Ability push(double knock, double lift) { this.knock = knock; this.lift = lift; return this; }
        Ability burn(float seconds) { this.burn = seconds; return this; }
        Ability hits(int value) { this.hits = value; return this; }
        Ability count(int value) { this.count = value; return this; }
        Ability homing() { this.homing = true; return this; }
        Ability pierce() { this.pierce = true; return this; }
        Ability claws() { this.claws = true; return this; }
        Ability lightning() { this.lightning = true; return this; }
        Ability splash(double radius) { this.splash = true; this.radius = radius; return this; }
        Ability ground() { this.zoneOnGround = true; return this; }
        Ability heal(float value) { this.heal = value; return this; }
        Ability cleanse() { this.cleanse = true; return this; }
        Ability veil() { this.veil = true; return this; }
        Ability hit(Holder<MobEffect> effect, int seconds, int amp) { onHit.add(new Effect(effect, seconds * 20, amp)); return this; }
        Ability owner(Holder<MobEffect> effect, int seconds, int amp) { owner.add(new Effect(effect, seconds * 20, amp)); return this; }
        Ability self(Holder<MobEffect> effect, int seconds, int amp) { self.add(new Effect(effect, seconds * 20, amp)); return this; }
        Ability aura(double radius, Holder<MobEffect> effect, int seconds, int amp) {
            this.auraRadius = radius;
            aura.add(new Effect(effect, seconds * 20, amp));
            return this;
        }

        boolean offensive() {
            return kind != Kind.BUFF;
        }
    }

    private static final Map<String, Ability> ABILITIES = new HashMap<>();

    private static final ParticleOptions POISON = dust(0x84CC16, 1.3F);
    private static final ParticleOptions TOXIC = dust(0x4D7C0F, 1.6F);
    private static final ParticleOptions BLOOD = dust(0xB91C1C, 1.1F);
    private static final ParticleOptions SHADOW = dust(0x1E1B2E, 1.6F);
    private static final ParticleOptions ETHER = dust(0x38BDF8, 1.3F);
    private static final ParticleOptions VIOLET = dust(0xA855F7, 1.3F);
    private static final ParticleOptions FIRE = dust(0xF97316, 1.4F);
    private static final ParticleOptions GOLD = dust(0xFACC15, 1.4F);
    private static final ParticleOptions WIND = dust(0xE0F2FE, 1.0F);
    private static final ParticleOptions WATER = dust(0x2563EB, 1.3F);
    private static final ParticleOptions EARTH = dust(0x92400E, 1.4F);
    private static final ParticleOptions SAND = dust(0xE7C873, 1.4F);
    private static final ParticleOptions FROST = dust(0xBAE6FD, 1.2F);
    private static final ParticleOptions EMBER = dust(0xFBBF24, 1.0F);

    private static Ability def(String species, int index, Kind kind, ParticleOptions main, ParticleOptions accent) {
        Ability ability = new Ability(kind, main, accent);
        ABILITIES.put(species + "#" + index, ability);
        return ability;
    }

    static {
        def("lesser_mite", 2, Kind.NOVA, ETHER, ParticleTypes.END_ROD).power(0.4F).radius(5).push(1.3, 0.35)
                .hit(MobEffects.GLOWING, 8, 0).sfx(SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F);
        def("scarab_mite", 0, Kind.LUNGE, POISON, ParticleTypes.ITEM_SLIME)
                .hit(MobEffects.POISON, 6, 0).hit(MobEffects.SLOWNESS, 5, 2).sfx(SoundEvents.BEE_STING, 1.0F);
        def("damsel", 0, Kind.LUNGE, POISON, dust(0x14B8A6, 1.2F)).claws()
                .hit(MobEffects.POISON, 7, 0).sfx(SoundEvents.PLAYER_ATTACK_SWEEP, 1.3F);
        def("pyrausta", 0, Kind.BOLT, FIRE, ParticleTypes.FLAME).burn(4).aura(18, MobEffects.GLOWING, 10, 0)
                .sfx(SoundEvents.BLAZE_SHOOT, 1.3F);
        def("will_o_the_wisp", 0, Kind.BUFF, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.GLOW)
                .owner(MobEffects.NIGHT_VISION, 60, 0).aura(10, MobEffects.BLINDNESS, 5, 0).aura(10, MobEffects.SLOWNESS, 3, 1)
                .sfx(SoundEvents.BEACON_POWER_SELECT, 1.6F);
        def("lavellan", 0, Kind.LUNGE, POISON, BLOOD).hit(MobEffects.POISON, 7, 0).sfx(SoundEvents.FOX_BITE, 1.2F);
        def("jackalope", 0, Kind.CHARGE, EARTH, ParticleTypes.CLOUD).push(1.4, 0.4).owner(MobEffects.JUMP_BOOST, 20, 1)
                .sfx(SoundEvents.GOAT_RAM_IMPACT, 1.3F);
        def("kappa", 0, Kind.BUFF, WATER, ParticleTypes.SPLASH).owner(MobEffects.WATER_BREATHING, 90, 0)
                .self(MobEffects.WATER_BREATHING, 90, 0).sfx(SoundEvents.PLAYER_SPLASH, 1.1F);
        def("baku", 0, Kind.BUFF, VIOLET, ParticleTypes.HAPPY_VILLAGER).cleanse().sfx(SoundEvents.GENERIC_EAT, 0.8F);
        def("coatl", 0, Kind.LUNGE, dust(0x10B981, 1.3F), GOLD).hit(MobEffects.POISON, 8, 1)
                .owner(MobEffects.INVISIBILITY, 2, 0).self(MobEffects.INVISIBILITY, 1, 0).sfx(SoundEvents.PHANTOM_BITE, 1.2F);
        def("enfield", 0, Kind.LUNGE, BLOOD, WIND).claws().owner(MobEffects.SPEED, 20, 1).sfx(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F);

        def("canid", 0, Kind.LUNGE, SHADOW, dust(0xEF4444, 1.2F)).power(1.5F).sfx(SoundEvents.RAVAGER_ATTACK, 1.3F);
        def("canid", 1, Kind.NOVA, SHADOW, ParticleTypes.SQUID_INK).power(0.3F).radius(7).push(0.1, 0.0)
                .hit(MobEffects.SLOWNESS, 4, 4).hit(MobEffects.WEAKNESS, 8, 1).sfx(SoundEvents.RAVAGER_ROAR, 1.5F);
        def("canid", 2, Kind.BLINK, SHADOW, ParticleTypes.REVERSE_PORTAL).power(1.1F).range(20).sfx(SoundEvents.ENDERMAN_TELEPORT, 0.9F);

        def("vulpid", 0, Kind.LUNGE, VIOLET, ParticleTypes.END_ROD).self(MobEffects.SPEED, 5, 1).range(16).sfx(SoundEvents.FOX_AGGRO, 1.3F);
        def("vulpid", 1, Kind.BUFF, VIOLET, ParticleTypes.CLOUD).veil().owner(MobEffects.SPEED, 8, 0).sfx(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.2F);
        def("vulpid", 2, Kind.BOLT, ParticleTypes.SOUL_FIRE_FLAME, ETHER).count(3).homing().power(0.7F).range(24).sfx(SoundEvents.ILLUSIONER_CAST_SPELL, 1.4F);

        def("salamander", 0, Kind.LUNGE, FIRE, ParticleTypes.FLAME).claws().burn(3).sfx(SoundEvents.FIRECHARGE_USE, 1.4F);
        def("salamander", 1, Kind.BREATH, ParticleTypes.FLAME, EMBER).burn(5).range(9).sfx(SoundEvents.BLAZE_SHOOT, 1.0F);
        def("salamander", 2, Kind.FAN, ParticleTypes.SMALL_FLAME, EMBER).count(7).burn(4).power(0.8F).sfx(SoundEvents.FIRECHARGE_USE, 1.2F);
        def("salamander", 3, Kind.BUFF, dust(0x7F1D2E, 1.6F), ParticleTypes.LAVA).self(MobEffects.RESISTANCE, 15, 1).sfx(SoundEvents.ARMOR_EQUIP_NETHERITE, 0.7F);

        def("golem", 0, Kind.STRIKE, EARTH, DemonEffects.blocks(Blocks.STONE)).power(1.4F).push(1.2, 0.9).sfx(SoundEvents.IRON_GOLEM_ATTACK, 0.7F);

        def("gorgon", 0, Kind.LUNGE, POISON, dust(0x10B981, 1.2F)).hit(MobEffects.POISON, 10, 0).sfx(SoundEvents.SPIDER_AMBIENT, 1.2F);
        def("gorgon", 1, Kind.BEAM, GOLD, DemonEffects.blocks(Blocks.STONE)).power(0.4F)
                .hit(MobEffects.SLOWNESS, 4, 9).hit(MobEffects.WEAKNESS, 4, 2).sfx(SoundEvents.EVOKER_CAST_SPELL, 0.8F);
        def("gorgon", 2, Kind.ZONE, TOXIC, ParticleTypes.NOXIOUS_GAS).radius(5).power(0.35F).hit(MobEffects.POISON, 6, 0)
                .sfx(SoundEvents.PUFFER_FISH_BLOW_UP, 0.7F);

        def("gryphon", 0, Kind.DIVE, GOLD, WIND).claws().power(1.4F).push(0.8, 0.4).sfx(SoundEvents.PHANTOM_SWOOP, 1.0F);
        def("gryphon", 1, Kind.FAN, WIND, ParticleTypes.SWEEP_ATTACK).count(3).pierce().push(1.0, 0.3).range(20)
                .sfx(SoundEvents.BREEZE_SHOOT, 1.0F);
        def("gryphon", 2, Kind.BUFF, WIND, GOLD).owner(MobEffects.SPEED, 20, 1).owner(MobEffects.JUMP_BOOST, 20, 1)
                .owner(MobEffects.SLOW_FALLING, 20, 0).sfx(SoundEvents.RAVAGER_ROAR, 1.7F);

        def("wyvern", 0, Kind.NOVA, dust(0x14B8A6, 1.4F), ParticleTypes.SWEEP_ATTACK).radius(5.5).push(0.9, 0.3)
                .sfx(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.8F);
        def("wyvern", 1, Kind.BOLT, POISON, ParticleTypes.FLAME).count(3).burn(3).hit(MobEffects.WITHER, 4, 0)
                .hit(MobEffects.POISON, 6, 0).power(0.6F).sfx(SoundEvents.LLAMA_SPIT, 0.7F);
        def("wyvern", 2, Kind.SWOOP, ParticleTypes.FLAME, FIRE).burn(5).range(16).ground().sfx(SoundEvents.ENDER_DRAGON_FLAP, 1.0F);

        def("phoenix", 0, Kind.BOLT, GOLD, ParticleTypes.FLAME).pierce().burn(5).power(1.3F).range(24).count(2)
                .sfx(SoundEvents.BLAZE_SHOOT, 1.5F);
        def("phoenix", 1, Kind.NOVA, GOLD, ParticleTypes.FLAME).radius(8).power(2.0F).burn(6).push(1.4, 0.6).splash(8)
                .sfx(SoundEvents.GENERIC_EXPLODE, 1.1F);

        def("barkling", 0, Kind.NOVA, EARTH, DemonEffects.blocks(Blocks.OAK_LOG)).radius(4).power(1.1F)
                .self(MobEffects.RESISTANCE, 8, 0).sfx(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F);
        def("arach", 0, Kind.BOLT, ParticleTypes.ITEM_COBWEB, dust(0xF8FAFC, 1.0F)).hit(MobEffects.POISON, 8, 0)
                .hit(MobEffects.SLOWNESS, 5, 3).sfx(SoundEvents.SPIDER_AMBIENT, 1.0F);
        def("kamaitachi", 0, Kind.CHARGE, WIND, BLOOD).hits(2).push(0.2, 0.1).hit(MobEffects.WITHER, 3, 0)
                .sfx(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F);
        def("raiju", 0, Kind.BEAM, dust(0x7DD3FC, 1.2F), ParticleTypes.ELECTRIC_SPARK).lightning().power(1.4F).range(12)
                .hit(MobEffects.SLOWNESS, 2, 3).sfx(SoundEvents.LIGHTNING_BOLT_IMPACT, 1.5F);
        def("felid", 0, Kind.LUNGE, SHADOW, BLOOD).claws().power(1.4F).range(18).sfx(SoundEvents.PLAYER_ATTACK_CRIT, 1.0F);
        def("anubid", 0, Kind.STRIKE, SAND, DemonEffects.blocks(Blocks.SAND)).hits(2).self(MobEffects.RESISTANCE, 8, 0)
                .sfx(SoundEvents.PLAYER_ATTACK_STRONG, 0.9F);
        def("lycan", 0, Kind.CHARGE, dust(0x94A3B8, 1.3F), BLOOD).aura(8, MobEffects.WEAKNESS, 8, 1).aura(8, MobEffects.SLOWNESS, 4, 1)
                .sfx(SoundEvents.RAVAGER_ROAR, 1.4F);
        def("caladrius", 0, Kind.BUFF, dust(0xFFFFFF, 1.3F), ParticleTypes.HEART).heal(8).owner(MobEffects.REGENERATION, 6, 0)
                .sfx(SoundEvents.ALLAY_ITEM_GIVEN, 1.2F);
        def("gryphowl", 0, Kind.DIVE, VIOLET, ParticleTypes.SMOKE).claws().owner(MobEffects.NIGHT_VISION, 30, 0)
                .sfx(SoundEvents.PHANTOM_SWOOP, 1.4F);
        def("chamrosh", 0, Kind.SWOOP, WIND, ParticleTypes.CLOUD).range(18).power(1.1F).sfx(SoundEvents.BREEZE_SLIDE, 1.4F);
        def("shrike", 0, Kind.LUNGE, SHADOW, BLOOD).power(1.3F).hit(MobEffects.WITHER, 3, 0).sfx(SoundEvents.TRIDENT_HIT, 1.3F);
        def("vesp", 0, Kind.LUNGE, GOLD, POISON).hit(MobEffects.POISON, 6, 0).hit(MobEffects.SLOWNESS, 5, 1).sfx(SoundEvents.BEE_STING, 1.1F);
        def("strix", 0, Kind.DIVE, BLOOD, ParticleTypes.SMOKE).power(1.2F).sfx(SoundEvents.PHANTOM_BITE, 1.0F);
        def("hydra", 0, Kind.STRIKE, WATER, ParticleTypes.SPLASH).hits(3).power(0.6F).splash(3).sfx(SoundEvents.RAVAGER_ATTACK, 1.2F);
        def("sobek", 0, Kind.NOVA, WATER, ParticleTypes.SPLASH).radius(5).push(1.3, 0.5).hit(MobEffects.SLOWNESS, 3, 2)
                .sfx(SoundEvents.GENERIC_SPLASH, 0.8F);
        def("nanaue", 0, Kind.LUNGE, BLOOD, WATER).hits(3).power(0.6F).range(14).sfx(SoundEvents.RAVAGER_ATTACK, 1.0F);
        def("oni", 0, Kind.STRIKE, BLOOD, DemonEffects.blocks(Blocks.COBBLESTONE)).power(1.5F).splash(4).push(1.2, 0.5)
                .sfx(SoundEvents.IRON_GOLEM_ATTACK, 0.6F);
        def("hippogriff", 0, Kind.DIVE, WIND, dust(0x92400E, 1.2F)).claws().power(1.4F).push(0.9, 0.4).sfx(SoundEvents.PHANTOM_SWOOP, 0.9F);
        def("sleipnir", 0, Kind.CHARGE, EARTH, ParticleTypes.CLOUD).power(1.3F).push(1.5, 0.45).range(18)
                .self(MobEffects.SPEED, 6, 1).sfx(SoundEvents.HORSE_ANGRY, 1.0F);
        def("ahool", 0, Kind.DIVE, VIOLET, ParticleTypes.SONIC_BOOM).splash(4).aura(20, MobEffects.GLOWING, 10, 0)
                .range(20).sfx(SoundEvents.BAT_TAKEOFF, 0.5F);
        def("wraith", 0, Kind.BLINK, FROST, ParticleTypes.SNOWFLAKE).hit(MobEffects.SLOWNESS, 5, 2).range(18)
                .sfx(SoundEvents.VEX_CHARGE, 0.7F);
        def("gremlin", 0, Kind.LUNGE, VIOLET, ParticleTypes.WHITE_ASH).hits(2).power(0.8F).self(MobEffects.INVISIBILITY, 3, 0)
                .self(MobEffects.SPEED, 4, 1).sfx(SoundEvents.FOX_BITE, 1.5F);
        def("manticore", 0, Kind.STRIKE, POISON, SAND).hit(MobEffects.POISON, 8, 1).push(1.1, 0.5).sfx(SoundEvents.BEE_STING, 0.7F);
        def("barghest", 0, Kind.CHARGE, ParticleTypes.ASH, FIRE).aura(10, MobEffects.SLOWNESS, 5, 3).aura(10, MobEffects.WEAKNESS, 8, 1)
                .self(MobEffects.SPEED, 8, 1).sfx(SoundEvents.FOX_AGGRO, 0.5F);
        def("drake", 0, Kind.BREATH, ParticleTypes.FLAME, FIRE).burn(6).power(1.4F).range(11).sfx(SoundEvents.ENDER_DRAGON_SHOOT, 1.3F);
    }

    private DemonAbilities() {
    }

    private static Ability find(String species, DemonSpeciesRegistry.DemonEntry entry, DemonSpeciesRegistry.DemonAttack attack) {
        String path = species.substring(species.indexOf(':') + 1);
        int index = entry.attacks().indexOf(attack);
        Ability ability = ABILITIES.get(path + "#" + index);
        if (ability == null) {
            ability = def(path, index, Kind.LUNGE, ETHER, ParticleTypes.CRIT);
        }
        return ability;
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

    private static boolean isFoe(Mob demon, SummonableDemon summon, @Nullable ServerPlayer owner, @Nullable LivingEntity target, LivingEntity other) {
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

    private static final class Cast {
        final ServerLevel level;
        final Mob demon;
        final SummonableDemon summon;
        @Nullable
        final ServerPlayer owner;
        @Nullable
        final LivingEntity target;
        final Ability ability;
        final float damage;
        final Vec3 aim;

        Cast(ServerLevel level, Mob demon, SummonableDemon summon, @Nullable ServerPlayer owner,
             @Nullable LivingEntity target, Ability ability, float damage) {
            this.level = level;
            this.demon = demon;
            this.summon = summon;
            this.owner = owner;
            this.target = target;
            this.ability = ability;
            this.damage = damage;
            Vec3 dir;
            if (target != null) {
                dir = center(target).subtract(muzzle());
            } else if (owner != null) {
                dir = owner.getLookAngle();
            } else {
                dir = demon.getLookAngle();
            }
            this.aim = dir.lengthSqr() < 1.0E-4D ? new Vec3(0, 0, 1) : dir.normalize();
        }

        boolean valid() {
            return demon.isAlive() && !demon.isRemoved() && demon.level() == level;
        }

        Vec3 center(Entity entity) {
            return entity.position().add(0.0D, entity.getBbHeight() * 0.5D, 0.0D);
        }

        Vec3 muzzle() {
            return new Vec3(demon.getX(), demon.getEyeY(), demon.getZ());
        }

        Vec3 flat() {
            Vec3 flat = new Vec3(aim.x, 0.0D, aim.z);
            return flat.lengthSqr() < 1.0E-4D ? new Vec3(0, 0, 1) : flat.normalize();
        }

        LivingEntity beneficiary() {
            return owner != null ? owner : demon;
        }

        List<LivingEntity> foes(Vec3 at, double radius) {
            return level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, radius * 2, radius * 2, radius * 2),
                    other -> isFoe(demon, summon, owner, target, other) && center(other).distanceToSqr(at) <= radius * radius);
        }

        void face(Vec3 at) {
            Vec3 d = at.subtract(demon.position());
            float yaw = (float) (Math.toDegrees(Math.atan2(d.z, d.x)) - 90.0D);
            demon.setYRot(yaw);
            demon.setYBodyRot(yaw);
            demon.setYHeadRot(yaw);
        }

        void run() {
            if (ability.offensive()) {
                face(target != null ? target.position() : demon.position().add(aim));
            }
            DemonEffects.sound(level, demon.position(), ability.sound, 0.9F, ability.pitch);
            support();
            switch (ability.kind) {
                case STRIKE -> strike();
                case LUNGE -> lunge(false);
                case DIVE -> {
                    move(demon, new Vec3(0.0D, 0.9D, 0.0D));
                    DemonEffects.burst(level, ability.accent, center(demon), 12, 0.4D, 0.05D);
                    DemonEffects.later(8, () -> {
                        if (valid()) {
                            lunge(true);
                        }
                    });
                }
                case CHARGE -> charge(false);
                case SWOOP -> charge(true);
                case BOLT -> bolts(false);
                case FAN -> bolts(true);
                case BREATH -> breath();
                case BEAM -> beam();
                case NOVA -> nova(center(demon), ability.radius);
                case ZONE -> zone(demon.position(), ability.radius);
                case BLINK -> blink();
                case BUFF -> buff();
            }
        }

        void support() {
            for (Effect e : ability.self) {
                apply(demon, e);
            }
            if (!ability.aura.isEmpty()) {
                DemonEffects.wave(level, ability.main, demon.position().add(0, 0.6, 0), Math.min(ability.auraRadius, 12));
                for (LivingEntity foe : foes(center(demon), ability.auraRadius)) {
                    for (Effect e : ability.aura) {
                        apply(foe, e);
                    }
                    DemonEffects.burst(level, ability.main, center(foe), 8, 0.3D, 0.0D);
                }
            }
            if (ability.kind != Kind.BUFF) {
                for (Effect e : ability.owner) {
                    apply(beneficiary(), e);
                }
                if (!ability.owner.isEmpty() && owner != null) {
                    DemonEffects.spiral(level, ability.accent, owner, 0.6D, 1.8D, 14);
                }
            }
        }

        void apply(LivingEntity entity, Effect e) {
            entity.addEffect(new MobEffectInstance(e.effect(), e.ticks(), e.amplifier()), demon);
        }

        void hit(LivingEntity foe) {
            hit(foe, 1.0F);
        }

        void hit(LivingEntity foe, float multiplier) {
            if (!foe.isAlive() || foe == owner) {
                return;
            }
            if (summon.getOwnerUUID() != null && foe instanceof SummonableDemon ally && ally.getOwnerUUID() != null) {
                return;
            }
            DamageSource source = switch (ability.kind) {
                case BOLT, FAN, BREATH, BEAM, ZONE -> level.damageSources().indirectMagic(demon, demon);
                default -> level.damageSources().mobAttack(demon);
            };
            foe.damageCooldownTime = 0;
            foe.hurtServer(level, source, damage * multiplier);
            if (ability.burn > 0) {
                foe.igniteForSeconds(ability.burn);
            }
            for (Effect e : ability.onHit) {
                apply(foe, e);
                if (e.effect() == MobEffects.SLOWNESS && ability.main == FROST) {
                    foe.setTicksFrozen(foe.getTicksRequiredToFreeze() + 60);
                }
            }
            Vec3 away = foe.position().subtract(demon.position());
            away = new Vec3(away.x, 0.0D, away.z);
            away = away.lengthSqr() < 1.0E-4D ? flat() : away.normalize();
            if (ability.knock > 0 || ability.lift > 0) {
                move(foe, new Vec3(away.x * ability.knock * 0.6D, ability.lift, away.z * ability.knock * 0.6D));
            }
            DemonEffects.burst(level, ability.main, center(foe), 10, 0.35D, 0.04D);
            DemonEffects.burst(level, ability.accent, center(foe), ability.accent == ParticleTypes.SONIC_BOOM ? 1 : 6, 0.3D, 0.05D);
        }

        void impact(LivingEntity foe) {
            for (int i = 0; i < ability.hits; i++) {
                int index = i;
                Runnable blow = () -> {
                    if (!valid() || !foe.isAlive()) {
                        return;
                    }
                    face(foe.position());
                    Vec3 at = center(foe);
                    if (ability.claws) {
                        DemonEffects.claws(level, ability.main, center(demon).lerp(at, 0.6D), at.subtract(center(demon)));
                    } else {
                        DemonEffects.slash(level, ability.main, demon.position().add(0, demon.getBbHeight() * 0.6, 0)
                                .lerp(at, 0.4D).add(0, index * 0.2, 0), at.subtract(center(demon)), 0.9D, index % 2 == 0 ? 0.4D : -0.4D);
                    }
                    DemonEffects.dot(level, ParticleTypes.SWEEP_ATTACK, at);
                    if (index > 0) {
                        DemonEffects.sound(level, at, SoundEvents.PLAYER_ATTACK_STRONG, 0.7F, 1.1F + index * 0.15F);
                    }
                    hit(foe);
                    if (ability.splash && index == 0) {
                        DemonEffects.wave(level, ability.accent == ParticleTypes.SONIC_BOOM ? ability.main : ability.accent,
                                foe.position().add(0, 0.2, 0), ability.radius);
                        for (LivingEntity other : foes(at, ability.radius)) {
                            if (other != foe) {
                                hit(other, 0.6F);
                            }
                        }
                    }
                };
                if (i == 0) {
                    blow.run();
                } else {
                    DemonEffects.later(i * 5, blow);
                }
            }
        }

        double reach() {
            return 1.6D + demon.getBbWidth() * 0.5D + (target == null ? 0 : target.getBbWidth() * 0.5D);
        }

        void whiff() {
            DemonEffects.slash(level, ability.main, muzzle(), aim, 1.1D, 0.4D);
            DemonEffects.burst(level, ability.accent, muzzle().add(aim), ability.accent == ParticleTypes.SONIC_BOOM ? 1 : 10, 0.3D, 0.05D);
            move(demon, flat().scale(0.5D).add(0, 0.2, 0));
        }

        void strike() {
            if (target == null) {
                whiff();
                return;
            }
            if (center(demon).distanceTo(center(target)) > reach() + 1.5D) {
                lunge(false);
                return;
            }
            impact(target);
        }

        void lunge(boolean dive) {
            if (target == null || !target.isAlive() || demon.distanceTo(target) > ability.range + 6) {
                whiff();
                return;
            }
            DemonEffects.trail(level, ability.main, demon, 14);
            DemonEffects.animate(age -> {
                if (!valid() || !target.isAlive()) {
                    return false;
                }
                face(target.position());
                Vec3 delta = target.position().subtract(demon.position());
                double dist = delta.length();
                if (dist <= reach() + 0.6D || age >= 20) {
                    if (dist <= reach() + 2.5D) {
                        move(demon, demon.getDeltaMovement().scale(0.2D));
                        impact(target);
                        if (dive) {
                            DemonEffects.wave(level, ability.main, demon.position().add(0, 0.2, 0), 2.5D);
                        }
                    }
                    return false;
                }
                double speed = Math.min(1.1D, dist * 0.35D + 0.25D);
                Vec3 velocity = delta.normalize().scale(speed);
                if (!dive && age == 0) {
                    velocity = velocity.add(0, 0.35, 0);
                } else if (!dive && demon.onGround()) {
                    velocity = velocity.add(0, 0.1, 0);
                }
                move(demon, velocity);
                demon.resetFallDistance();
                return true;
            });
        }

        double floorBelow() {
            net.minecraft.core.BlockPos.MutableBlockPos pos = demon.blockPosition().mutable();
            for (int i = 0; i < 12 && pos.getY() > level.getMinY(); i++) {
                var below = level.getBlockState(pos.below());
                if (!below.getCollisionShape(level, pos.below()).isEmpty() || !below.getFluidState().isEmpty()) {
                    break;
                }
                pos.move(0, -1, 0);
            }
            return pos.getY();
        }

        void charge(boolean swoop) {
            // Mira no ponto atual do alvo, para acompanhar quem se desloca no começo da investida.
            Vec3 toward = target != null && target.isAlive() ? target.position().subtract(demon.position()) : aim;
            toward = new Vec3(toward.x, 0.0D, toward.z);
            Vec3 dir = toward.lengthSqr() < 1.0E-4D ? flat() : toward.normalize();
            double length = Math.min(ability.range, target != null ? demon.distanceTo(target) + 3.0D : ability.range * 0.6D);
            Set<LivingEntity> struck = new HashSet<>();
            DemonEffects.trail(level, ability.accent, demon, 16);
            DemonEffects.animate(age -> {
                if (!valid()) {
                    return false;
                }
                double travelled = age * 0.9D;
                if (travelled >= length || (age > 3 && demon.horizontalCollision)) {
                    move(demon, demon.getDeltaMovement().scale(0.3D));
                    return false;
                }
                face(demon.position().add(dir));
                double y = demon.getDeltaMovement().y;
                if (swoop) {
                    y = Math.max(-0.6D, Math.min(0.4D, (floorBelow() + 1.2D - demon.getY()) * 0.3D));
                }
                move(demon, new Vec3(dir.x * 0.9D, y, dir.z * 0.9D));
                demon.resetFallDistance();
                DemonEffects.burst(level, ability.main, center(demon), 6, demon.getBbWidth() * 0.5D + 0.2D, 0.02D);
                if (ability.zoneOnGround && age % 2 == 0) {
                    embers(new Vec3(demon.getX(), floorBelow() + 0.1D, demon.getZ()));
                }
                for (LivingEntity foe : foes(center(demon), (swoop ? 2.8D : 2.0D) + demon.getBbWidth() * 0.5D)) {
                    if (struck.add(foe)) {
                        hit(foe);
                        if (ability.hits > 1) {
                            DemonEffects.later(6, () -> {
                                if (valid()) {
                                    hit(foe, 0.7F);
                                }
                            });
                        }
                    }
                }
                return true;
            });
        }

        void embers(Vec3 floor) {
            DemonEffects.repeat(60, 5, age -> {
                DemonEffects.burst(level, ParticleTypes.FLAME, floor, 3, 0.6D, 0.01D);
                if (age % 15 == 0 && valid()) {
                    for (LivingEntity foe : foes(floor.add(0, 0.8, 0), 1.8D)) {
                        foe.igniteForSeconds(3);
                    }
                }
            });
        }

        void bolts(boolean fan) {
            Vec3 origin = muzzle().add(aim.scale(demon.getBbWidth() * 0.5D + 0.2D));
            for (int i = 0; i < ability.count; i++) {
                int index = i;
                if (fan) {
                    double spread = ability.count == 1 ? 0 : (i / (double) (ability.count - 1) - 0.5D) * 1.1D;
                    bolt(origin, rotate(aim, spread), !ability.homing ? null : target);
                } else if (i == 0) {
                    bolt(origin, aim, target);
                } else {
                    DemonEffects.later(i * 4, () -> {
                        if (!valid()) {
                            return;
                        }
                        Vec3 from = muzzle();
                        Vec3 dir = target != null && target.isAlive() ? center(target).subtract(from).normalize() : aim;
                        if (ability.homing) {
                            dir = rotate(dir, index % 2 == 0 ? 0.7D : -0.7D).add(0, 0.35, 0).normalize();
                        }
                        bolt(from, dir, target);
                    });
                }
            }
        }

        void bolt(Vec3 start, Vec3 direction, @Nullable LivingEntity seek) {
            Vec3[] pos = {start};
            Vec3[] vel = {direction.normalize().scale(ability.homing ? 0.7D : 1.1D)};
            Set<LivingEntity> pierced = new HashSet<>();
            double[] travelled = {0};
            DemonEffects.animate(age -> {
                if (!valid()) {
                    return false;
                }
                if (seek != null && seek.isAlive() && (ability.homing || age < 6)) {
                    Vec3 wanted = center(seek).subtract(pos[0]).normalize().scale(vel[0].length());
                    vel[0] = vel[0].lerp(wanted, ability.homing ? 0.22D : 0.3D);
                }
                Vec3 next = pos[0].add(vel[0]);
                if (DemonEffects.blocked(level, pos[0], next, demon)) {
                    DemonEffects.burst(level, ability.main, pos[0], 12, 0.25D, 0.06D);
                    return false;
                }
                if (ability.accent == ParticleTypes.SWEEP_ATTACK) {
                    DemonEffects.slash(level, ability.main, next, vel[0], 0.7D, 0.15D);
                    if (age % 3 == 0) {
                        DemonEffects.dot(level, ParticleTypes.SWEEP_ATTACK, next);
                    }
                } else {
                    DemonEffects.line(level, ability.main, pos[0], next, 0.25D);
                    DemonEffects.burst(level, ability.accent, next, 2, 0.08D, 0.01D);
                }
                pos[0] = next;
                travelled[0] += vel[0].length();
                for (LivingEntity foe : foes(next, 1.4D)) {
                    if (pierced.add(foe)) {
                        hit(foe);
                        if (!ability.pierce) {
                            return false;
                        }
                    }
                }
                return travelled[0] < ability.range + 6;
            });
        }

        void breath() {
            Vec3 origin = muzzle();
            DemonEffects.cone(level, ability.main, origin, aim, ability.range, 14);
            DemonEffects.cone(level, ability.accent, origin, aim, ability.range * 0.8D, 10);
            DemonEffects.later(4, () -> {
                if (!valid()) {
                    return;
                }
                for (LivingEntity foe : foes(origin, ability.range + 1)) {
                    Vec3 to = center(foe).subtract(origin);
                    if (to.lengthSqr() < 4.0D || to.normalize().dot(aim) > 0.8D) {
                        hit(foe);
                    }
                }
            });
        }

        void beam() {
            Vec3 from = muzzle();
            Vec3 to = target != null && demon.distanceTo(target) <= ability.range + 8
                    ? center(target) : from.add(aim.scale(ability.range));
            if (ability.lightning) {
                DemonEffects.lightning(level, ability.main, from, to);
                DemonEffects.later(3, () -> DemonEffects.lightning(level, ability.accent, from, to));
                DemonEffects.sphere(level, ParticleTypes.ELECTRIC_SPARK, to, 0.8D, 20);
            } else {
                DemonEffects.line(level, ability.main, from, to, 0.2D);
            }
            if (target != null && to.distanceToSqr(center(target)) < 0.01D) {
                hit(target);
                if (!ability.lightning) {
                    DemonEffects.repeat(60, 6, age -> {
                        if (target.isAlive()) {
                            DemonEffects.burst(level, ability.accent, center(target), 6, 0.35D, 0.0D);
                        }
                    });
                }
            } else {
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1.0D),
                        other -> isFoe(demon, summon, owner, target, other))) {
                    Vec3 c = center(foe);
                    Vec3 seg = to.subtract(from);
                    double t = Math.max(0, Math.min(1, c.subtract(from).dot(seg) / Math.max(1.0E-4D, seg.lengthSqr())));
                    if (from.add(seg.scale(t)).distanceToSqr(c) < 1.5D) {
                        hit(foe);
                        break;
                    }
                }
            }
        }

        void nova(Vec3 at, double radius) {
            Vec3 floor = new Vec3(at.x, demon.getY() + 0.4D, at.z);
            DemonEffects.wave(level, ability.main, floor, radius);
            DemonEffects.wave(level, ability.accent, floor.add(0, 0.6, 0), radius * 0.7D);
            if (ability.splash) {
                DemonEffects.sphere(level, ability.accent, at, radius * 0.5D, 80);
                DemonEffects.burst(level, ParticleTypes.EXPLOSION, at, 4, radius * 0.3D, 0.0D);
                if (owner != null) {
                    owner.clearFire();
                }
            }
            for (LivingEntity foe : foes(at, radius + 0.5D)) {
                hit(foe);
            }
        }

        void zone(Vec3 at, double radius) {
            DemonEffects.repeat(100, 4, age -> {
                if (!valid()) {
                    return;
                }
                for (int i = 0; i < 12; i++) {
                    double angle = level.getRandom().nextDouble() * Math.PI * 2;
                    double r = Math.sqrt(level.getRandom().nextDouble()) * radius;
                    Vec3 p = at.add(Math.cos(angle) * r, 0.3 + level.getRandom().nextDouble() * 1.4, Math.sin(angle) * r);
                    DemonEffects.dot(level, i % 3 == 0 ? ability.accent : ability.main, p);
                }
                if (age % 20 == 0) {
                    for (LivingEntity foe : foes(at.add(0, 1, 0), radius)) {
                        hit(foe);
                    }
                }
            });
        }

        void blink() {
            Vec3 start = demon.position();
            Vec3 destination;
            if (target != null && demon.distanceTo(target) <= ability.range + 8) {
                Vec3 behind = new Vec3(target.getLookAngle().x, 0, target.getLookAngle().z);
                behind = behind.lengthSqr() < 1.0E-4D ? flat() : behind.normalize().reverse();
                destination = target.position().add(behind.scale(reach()));
            } else {
                destination = start.add(flat().scale(8.0D));
            }
            Vec3 safe = findSafe(destination);
            if (safe == null) {
                lunge(false);
                return;
            }
            DemonEffects.sphere(level, ability.main, center(demon), 0.9D, 30);
            DemonEffects.line(level, ability.accent == ParticleTypes.REVERSE_PORTAL ? ability.main : ability.accent,
                    center(demon), safe.add(0, demon.getBbHeight() * 0.5, 0), 0.6D);
            demon.teleportTo(safe.x, safe.y, safe.z);
            demon.getNavigation().stop();
            DemonEffects.sphere(level, ability.accent, center(demon), 1.0D, 30);
            if (target != null) {
                DemonEffects.later(4, () -> {
                    if (valid() && target.isAlive() && demon.distanceTo(target) <= reach() + 2.5D) {
                        impact(target);
                    }
                });
            }
        }

        @Nullable
        Vec3 findSafe(Vec3 wanted) {
            double[][] offsets = {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}};
            for (double[] o : offsets) {
                for (int dy = 0; dy <= 2; dy++) {
                    Vec3 at = wanted.add(o[0], dy, o[1]);
                    AABB box = demon.getBoundingBox().move(at.subtract(demon.position()));
                    if (level.noCollision(demon, box)) {
                        return at;
                    }
                }
            }
            return null;
        }

        void buff() {
            LivingEntity who = ability.owner.isEmpty() && ability.heal <= 0 && !ability.cleanse && !ability.veil && ability.aura.isEmpty()
                    ? demon : beneficiary();
            if (who != demon) {
                DemonEffects.line(level, ability.main, center(demon), center(who), 0.35D);
            }
            DemonEffects.spiral(level, ability.main, who, who.getBbWidth() + 0.3D, who.getBbHeight() + 0.4D, 24);
            DemonEffects.burst(level, ability.accent, center(who), 14, 0.5D, 0.03D);
            for (Effect e : ability.owner) {
                apply(who, e);
            }
            if (ability.heal > 0) {
                who.heal(ability.heal + summon.getCombatLevel() * 0.2F);
                DemonEffects.repeat(24, 3, age -> DemonEffects.burst(level, dust(0xFFFFFF, 1.0F),
                        who.position().add(0, who.getBbHeight() + 1.0, 0), 6, 0.6D, 0.0D));
            }
            if (ability.cleanse) {
                for (LivingEntity e : who == demon ? List.of(who) : List.of(who, demon)) {
                    e.removeEffect(MobEffects.POISON);
                    e.removeEffect(MobEffects.WEAKNESS);
                    e.removeEffect(MobEffects.BLINDNESS);
                }
                DemonEffects.animate(age -> {
                    double t = age / 12.0D;
                    DemonEffects.dot(level, ParticleTypes.SMOKE, center(who).lerp(muzzle(), t));
                    return age < 12 && valid();
                });
            }
            if (ability.veil) {
                DemonEffects.burst(level, ParticleTypes.CLOUD, center(who), 20, 0.6D, 0.02D);
                DemonEffects.repeat(160, 10, age -> {
                    if (!who.isAlive()) {
                        return;
                    }
                    DemonEffects.burst(level, ability.main, center(who), 3, 0.5D, 0.0D);
                    for (Mob mob : level.getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate(24.0D))) {
                        if (mob.getTarget() == who && mob.distanceToSqr(who) > 9.0D) {
                            mob.setTarget(null);
                        }
                    }
                });
            }
            if (!ability.self.isEmpty() && who != demon) {
                DemonEffects.spiral(level, ability.accent, demon, demon.getBbWidth() + 0.2D, demon.getBbHeight(), 16);
            }
        }

        void move(Entity entity, Vec3 velocity) {
            if (entity == demon && demon.isVehicle()) {
                return;
            }
            entity.setDeltaMovement(velocity);
            entity.needsSync = true;
            entity.syncVelocity = true;
        }

        Vec3 rotate(Vec3 v, double angle) {
            double c = Math.cos(angle);
            double s = Math.sin(angle);
            return new Vec3(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
        }
    }

    public static boolean canAutoCast(SalamanderEntity demon) {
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
