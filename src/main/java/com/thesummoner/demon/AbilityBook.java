package com.thesummoner.demon;

import com.thesummoner.data.DemonSpeciesRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.thesummoner.demon.DemonEffects.dust;

import static com.thesummoner.demon.DemonEffects.dust;

/** Tabela de ataques: o que cada ataque de cada especie faz. Edite aqui para balancear. */
final class AbilityBook {

    enum Kind { STRIKE, LUNGE, DIVE, CHARGE, BOLT, FAN, BREATH, BEAM, NOVA, ZONE, BLINK, BUFF, SWOOP }

    record Effect(Holder<MobEffect> effect, int ticks, int amplifier) {
    }

    static final class Ability {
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

    static final Map<String, Ability> ABILITIES = new HashMap<>();

    static final ParticleOptions POISON = dust(0x84CC16, 1.3F);
    static final ParticleOptions TOXIC = dust(0x4D7C0F, 1.6F);
    static final ParticleOptions BLOOD = dust(0xB91C1C, 1.1F);
    static final ParticleOptions SHADOW = dust(0x1E1B2E, 1.6F);
    static final ParticleOptions ETHER = dust(0x38BDF8, 1.3F);
    static final ParticleOptions VIOLET = dust(0xA855F7, 1.3F);
    static final ParticleOptions FIRE = dust(0xF97316, 1.4F);
    static final ParticleOptions GOLD = dust(0xFACC15, 1.4F);
    static final ParticleOptions WIND = dust(0xE0F2FE, 1.0F);
    static final ParticleOptions WATER = dust(0x2563EB, 1.3F);
    static final ParticleOptions EARTH = dust(0x92400E, 1.4F);
    static final ParticleOptions SAND = dust(0xE7C873, 1.4F);
    static final ParticleOptions FROST = dust(0xBAE6FD, 1.2F);
    static final ParticleOptions EMBER = dust(0xFBBF24, 1.0F);

    static Ability def(String species, int index, Kind kind, ParticleOptions main, ParticleOptions accent) {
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

    static Ability find(String species, DemonSpeciesRegistry.DemonEntry entry, DemonSpeciesRegistry.DemonAttack attack) {
        String path = species.substring(species.indexOf(':') + 1);
        int index = entry.attacks().indexOf(attack);
        Ability ability = ABILITIES.get(path + "#" + index);
        if (ability == null) {
            ability = def(path, index, Kind.LUNGE, ETHER, ParticleTypes.CRIT);
        }
        return ability;
    }

    private AbilityBook() {
    }
}
