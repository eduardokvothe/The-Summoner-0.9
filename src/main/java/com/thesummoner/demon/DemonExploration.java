package com.thesummoner.demon;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.demon.DemonSpecies.Trait;
import com.thesummoner.entity.DemonEntity;
import com.thesummoner.entity.GoblinEntity;
import com.thesummoner.entity.OrcEntity;
import com.thesummoner.entity.SummonerBossEntity;
import com.thesummoner.entity.WarRhinoEntity;
import com.thesummoner.world.StructureCompat;
import com.thesummoner.world.DemonHabitats;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Talentos de exploração dos demônios materializados perto do invocador. */
public final class DemonExploration {

    public static final List<Trait> ROLES = List.of(Trait.SCOUT, Trait.NIGHT_EYES, Trait.TRAVEL_MOUNT,
            Trait.FIELD_HEALER, Trait.WARMTH, Trait.SENSES, Trait.SWIMMER, Trait.SWIFT, Trait.DIGGER);

    private static final double RANGE = 16.0D;
    private static final Map<UUID, Set<Long>> REPORTED = new HashMap<>();
    private static final Map<UUID, Integer> LAST_HINT = new HashMap<>();

    private record Companion(BoundDemon bond, DemonSpecies species, Mob body) {
        String name() {
            return bond.getName();
        }
    }

    private DemonExploration() {
    }

    public static List<Trait> rolesOf(String speciesId) {
        DemonSpecies species = DemonSpecies.of(speciesId);
        List<Trait> roles = new ArrayList<>();
        if (species != null) {
            for (Trait role : ROLES) {
                if (species.has(role)) {
                    roles.add(role);
                }
            }
        }
        return roles;
    }

    public static String roleKey(Trait role) {
        return "role.the_summoner." + role.name().toLowerCase(Locale.ROOT);
    }

    public static void forget(ServerPlayer player) {
        REPORTED.remove(player.getUUID());
        LAST_HINT.remove(player.getUUID());
    }

    public static void clear() {
        REPORTED.clear();
        LAST_HINT.clear();
    }

    /** Chamado uma vez por segundo para cada invocador. */
    public static void tick(ServerPlayer player, SummonerProfile profile, int second) {
        if (!(player.level() instanceof ServerLevel level) || player.isSpectator() || !player.isAlive()) {
            return;
        }
        MinecraftServer server = level.getServer();
        Map<Trait, Companion> team = new EnumMap<>(Trait.class);
        List<Companion> all = new ArrayList<>();
        for (BoundDemon bond : profile.getBoundDemons()) {
            if (bond.isInfused() || bond.getActiveEntityUuid() == null) {
                continue;
            }
            Entity found = TheSummonerMod.findEntityAcrossLevels(server, bond.getActiveEntityUuid());
            DemonSpecies species = DemonSpecies.of(bond.getSpecies());
            if (species == null || !(found instanceof Mob mob) || !mob.isAlive() || mob.level() != level
                    || mob.distanceToSqr(player) > RANGE * RANGE) {
                continue;
            }
            Companion companion = new Companion(bond, species, mob);
            all.add(companion);
            for (Trait role : ROLES) {
                if (species.has(role)) {
                    // Cada papel conta uma vez; o demônio de maior nível conduz o grupo.
                    Companion current = team.get(role);
                    if (current == null || bond.getLevel() > current.bond().getLevel()) {
                        team.put(role, companion);
                    }
                }
            }
            if (species == DemonSpecies.BAKU) {
                player.removeEffect(MobEffects.POISON);
                player.removeEffect(MobEffects.WEAKNESS);
                player.removeEffect(MobEffects.BLINDNESS);
                player.removeEffect(MobEffects.NAUSEA);
            }
        }
        if (team.isEmpty()) {
            return;
        }

        Companion c;
        if ((c = team.get(Trait.NIGHT_EYES)) != null) {
            nightEyes(level, player, c, second);
        }
        if ((c = team.get(Trait.FIELD_HEALER)) != null) {
            heal(level, player, c, all, second);
        }
        if ((c = team.get(Trait.WARMTH)) != null) {
            warm(level, player, c, second);
        }
        if ((c = team.get(Trait.SENSES)) != null) {
            sense(level, player, c, second);
        }
        if ((c = team.get(Trait.SWIMMER)) != null) {
            give(player, MobEffects.WATER_BREATHING, 80, 0);
            if (player.isInWater()) {
                give(player, MobEffects.DOLPHINS_GRACE, 60, 0);
            }
        }
        if ((c = team.get(Trait.SWIFT)) != null) {
            give(player, MobEffects.SPEED, 60, 0);
            if (c.species() == DemonSpecies.JACKALOPE || c.species() == DemonSpecies.RAIJU) {
                give(player, MobEffects.JUMP_BOOST, 60, 0);
            }
        }
        if (team.containsKey(Trait.DIGGER) && player.getY() < level.getSeaLevel()
                && !level.canSeeSky(player.blockPosition())) {
            give(player, MobEffects.HASTE, 60, 0);
        }
        if ((c = team.get(Trait.SCOUT)) != null && second % 8 == 0) {
            scout(level, player, c);
        }
    }

    /** Raio em que o invocador descobre novas espécies. */
    public static double discoveryRange(ServerPlayer player, SummonerProfile profile) {
        return hasNearby(player, profile, Trait.SCOUT) ? 24.0D : 8.0D;
    }

    public static boolean hasNearby(ServerPlayer player, SummonerProfile profile, Trait trait) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        for (BoundDemon bond : profile.getBoundDemons()) {
            if (bond.isInfused() || bond.getActiveEntityUuid() == null || !DemonSpecies.has(bond.getSpecies(), trait)) {
                continue;
            }
            if (level.getEntity(bond.getActiveEntityUuid()) instanceof LivingEntity demon && demon.isAlive()
                    && demon.distanceToSqr(player) <= RANGE * RANGE) {
                return true;
            }
        }
        return false;
    }

    private static void give(ServerPlayer player, Holder<MobEffect> effect, int ticks, int amp) {
        MobEffectInstance current = player.getEffect(effect);
        if (current != null && (current.getAmplifier() > amp || (current.getAmplifier() == amp && current.getDuration() > ticks))) {
            return;
        }
        player.addEffect(new MobEffectInstance(effect, ticks, amp, true, false, true));
    }

    private static void nightEyes(ServerLevel level, ServerPlayer player, Companion demon, int second) {
        if (level.getMaxLocalRawBrightness(BlockPos.containing(player.getEyePosition())) > 9) {
            return;
        }
        give(player, MobEffects.NIGHT_VISION, 300, 0);
        if (second % 6 == 0) {
            sparkle(level, ParticleTypes.GLOW, demon.body(), 3);
        }
    }

    private static void heal(ServerLevel level, ServerPlayer player, Companion demon, List<Companion> all, int second) {
        boolean fighting = demon.body().getTarget() != null || player.getLastHurtByMob() != null
                && player.tickCount - player.getLastHurtByMobTimestamp() < 100;
        int interval = fighting ? 8 : 3;
        if (second % interval != 0) {
            return;
        }
        float amount = 1.0F + Math.min(1.5F, demon.bond().getLevel() * 0.05F);
        if (player.getHealth() < player.getMaxHealth()) {
            player.heal(amount);
            Vec3 from = demon.body().position().add(0, demon.body().getBbHeight() * 0.6, 0);
            DemonEffects.line(level, ParticleTypes.HAPPY_VILLAGER, from, player.position().add(0, 1, 0), 0.8D);
        }
        for (Companion ally : all) {
            if (ally.body().getHealth() < ally.body().getMaxHealth()) {
                ally.body().heal(amount);
                sparkle(level, ParticleTypes.HEART, ally.body(), 1);
            }
        }
    }

    private static void warm(ServerLevel level, ServerPlayer player, Companion demon, int second) {
        if (player.getTicksFrozen() > 0) {
            player.setTicksFrozen(0);
        }
        BlockPos pos = player.blockPosition();
        boolean cold = level.getBiome(pos).value().coldEnoughToSnow(pos, level.getSeaLevel()) || player.isInPowderSnow;
        if (cold) {
            give(player, MobEffects.SPEED, 60, 0);
            if (second % 4 == 0) {
                sparkle(level, ParticleTypes.SMALL_FLAME, player, 4);
            }
        }
        if (second % 4 != 0) {
            return;
        }
        ItemStack raw = player.getOffhandItem();
        if (raw.isEmpty()) {
            return;
        }
        SingleRecipeInput input = new SingleRecipeInput(raw);
        var recipe = level.recipeAccess().getRecipeFor(RecipeType.CAMPFIRE_COOKING, input, level);
        if (recipe.isEmpty()) {
            return;
        }
        ItemStack cooked = recipe.get().value().assemble(input);
        if (cooked.isEmpty()) {
            return;
        }
        raw.shrink(1);
        if (!player.getInventory().add(cooked) && !cooked.isEmpty()) {
            player.spawnAtLocation(level, cooked);
        }
        sparkle(level, ParticleTypes.FLAME, demon.body(), 5);
    }

    private static void sense(ServerLevel level, ServerPlayer player, Companion demon, int second) {
        if (second % 2 == 0) {
            double radius = 14.0D + Math.min(8, demon.bond().getLevel() / 3);
            for (Mob other : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(radius))) {
                if (isThreat(other)) {
                    other.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0, true, false));
                }
            }
        }
        if (second % 15 != 0 || level.canSeeSky(player.blockPosition())) {
            return;
        }
        BlockPos ore = nearestOre(level, player.blockPosition(), 7);
        if (ore == null || !hintAllowed(player, second)) {
            return;
        }
        BlockState state = level.getBlockState(ore);
        Vec3 target = Vec3.atCenterOf(ore);
        Vec3 eye = player.getEyePosition();
        Vec3 dir = target.subtract(eye);
        int steps = (int) Math.min(10, dir.length() * 2);
        for (int i = 2; i <= steps; i++) {
            Vec3 at = eye.add(dir.normalize().scale(i * 0.5D)).add(0, -0.3, 0);
            level.sendParticles(player, DemonEffects.dust(0xFACC15, 1.0F), true, true, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
        player.sendOverlayMessage(Component.translatable("msg.the_summoner.explore.ore", demon.name(),
                state.getBlock().getName(), (int) Math.ceil(Math.sqrt(player.blockPosition().distSqr(ore)))));
    }

    private static boolean isThreat(Mob other) {
        if (other instanceof Enemy || other instanceof OrcEntity || other instanceof GoblinEntity
                || other instanceof WarRhinoEntity || other instanceof SummonerBossEntity) {
            return true;
        }
        return other instanceof DemonEntity wild && wild.getOwnerUUID() == null
                && (wild.isOrcBound() || wild.getTarget() != null
                || (wild.level().dimension() == com.thesummoner.world.EtherTravel.ETHER
                && DemonHabitats.isPredator(wild.getSpeciesId())));
    }

    private static BlockPos nearestOre(ServerLevel level, BlockPos center, int radius) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    double dist = dx * dx + dy * dy + dz * dz;
                    if (dist >= bestDist || dist > radius * radius) {
                        continue;
                    }
                    pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) {
                        continue;
                    }
                    BlockState state = level.getBlockState(pos);
                    if (state.is(BlockTags.ORES) && !state.is(Blocks.COAL_ORE) && !state.is(Blocks.DEEPSLATE_COAL_ORE)) {
                        best = pos.immutable();
                        bestDist = dist;
                    }
                }
            }
        }
        return best;
    }

    private static void scout(ServerLevel level, ServerPlayer player, Companion demon) {
        Set<Long> seen = REPORTED.computeIfAbsent(player.getUUID(), id -> new HashSet<>());
        StructureStart chosen = null;
        BlockPos scoutLandmark = null;
        double best = Double.MAX_VALUE;
        String kind = null;
        for (StructureStart start : StructureCompat.surfaceStartsNear(level, player.getBlockX(), player.getBlockZ(), 6)) {
            BlockPos center = start.getBoundingBox().getCenter();
            long key = BlockPos.asLong(center.getX(), 0, center.getZ());
            if (seen.contains(key)) {
                continue;
            }
            double dx = center.getX() - player.getX();
            double dz = center.getZ() - player.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < 24.0D) {
                seen.add(key);
                continue;
            }
            if (dist < best) {
                best = dist;
                chosen = start;
                scoutLandmark = null;
                kind = structureKind(level, start);
            }
        }
        for (var landmark : com.thesummoner.world.WorldExpeditionPlacer.landmarksNear(level, player.getBlockX(), player.getBlockZ(), 8)) {
            long key = BlockPos.asLong(landmark.pos().getX(), 0, landmark.pos().getZ());
            if (seen.contains(key)) {
                continue;
            }
            double dx = landmark.pos().getX() - player.getX();
            double dz = landmark.pos().getZ() - player.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < 24.0D) {
                seen.add(key);
                continue;
            }
            if (dist < best) {
                best = dist;
                chosen = null;
                kind = landmark.kind();
                scoutLandmark = landmark.pos();
            }
        }
        if (chosen == null && scoutLandmark == null) {
            return;
        }
        BlockPos center = scoutLandmark != null ? scoutLandmark : chosen.getBoundingBox().getCenter();
        seen.add(BlockPos.asLong(center.getX(), 0, center.getZ()));
        Vec3 dir = new Vec3(center.getX() - player.getX(), 0, center.getZ() - player.getZ()).normalize();
        for (int i = 1; i <= 8; i++) {
            Vec3 at = player.position().add(dir.scale(i * 0.8D)).add(0, 1.4, 0);
            level.sendParticles(player, ParticleTypes.END_ROD, true, true, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
        player.sendSystemMessage(Component.translatable("msg.the_summoner.explore.scout", demon.name(),
                Component.translatable("explore.the_summoner." + kind),
                Component.translatable("direction.the_summoner." + compass(dir)),
                (int) Math.round(best)));
    }

    private static String structureKind(ServerLevel level, StructureStart start) {
        var holder = StructureCompat.holderOf(level, start.getStructure());
        if (StructureCompat.isSurfaceVillage(holder)) {
            return "village";
        }
        var key = holder.unwrapKey().map(k -> k.identifier()).orElse(null);
        if (key != null && TheSummonerMod.MOD_ID.equals(key.getNamespace())) {
            return key.getPath().equals("vocans_academy") ? "academy" : "camp";
        }
        return "structure";
    }

    private static String compass(Vec3 dir) {
        String[] names = {"e", "se", "s", "sw", "w", "nw", "n", "ne"};
        double angle = Math.atan2(dir.z, dir.x);
        return names[Math.floorMod((int) Math.round(angle / (Math.PI / 4)), 8)];
    }

    private static boolean hintAllowed(ServerPlayer player, int second) {
        Integer last = LAST_HINT.get(player.getUUID());
        if (last != null && second - last < 30) {
            return false;
        }
        LAST_HINT.put(player.getUUID(), second);
        return true;
    }

    private static void sparkle(ServerLevel level, ParticleOptions particle, Entity entity, int count) {
        level.sendParticles(particle, entity.getX(), entity.getY() + entity.getBbHeight() * 0.7, entity.getZ(),
                count, entity.getBbWidth() * 0.4, 0.3, entity.getBbWidth() * 0.4, 0.01);
    }
}
