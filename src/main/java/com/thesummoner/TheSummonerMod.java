package com.thesummoner;

import com.thesummoner.command.SummonerCommand;
import com.thesummoner.data.BoundDemon;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.entity.LesserMiteEntity;
import com.thesummoner.entity.DemonEntity;
import com.thesummoner.demon.DemonBond;
import com.thesummoner.demon.DemonCommand;
import com.thesummoner.demon.DemonFrenzy;
import com.thesummoner.demon.DemonVessel;
import com.thesummoner.entity.SummonableDemon;
import com.thesummoner.loot.VillageLootInjector;
import com.thesummoner.academy.AcademyArena;
import com.thesummoner.academy.AcademyQuest;
import com.thesummoner.world.VillageAnnexPlacer;
import com.thesummoner.world.EtherTravel;
import com.thesummoner.world.VocansCampus;
import com.thesummoner.network.ModNetworking;
import com.thesummoner.registry.ModBlocks;
import com.thesummoner.registry.ModEntities;
import com.thesummoner.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

public class TheSummonerMod implements ModInitializer {

    public static final String MOD_ID = "the_summoner";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final int SHIELD_DRAIN = 5;
    private static int tickCounter = 0;

    @Override
    public void onInitialize() {
        com.thesummoner.demon.DemonSpeciesCheck.run();
        ModEntities.registerEntities();
        ModBlocks.registerBlocks();
        ModItems.registerItems();
        ModNetworking.registerPayloads();
        ModNetworking.registerServerReceivers();
        VillageLootInjector.register();
        com.thesummoner.world.VillageAvoidingPlacement.register();
        VillageAnnexPlacer.register();
        VocansCampus.register();
        com.thesummoner.world.WorldExpeditionPlacer.register();
        com.thesummoner.world.DemonHabitats.register();
        com.thesummoner.demon.DemonEffects.register();
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            com.thesummoner.block.ManaLanternBlock.clearCooldowns();
            com.thesummoner.demon.DemonExploration.clear();
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                SummonerCommand.register(dispatcher));

        ServerLifecycleEvents.SERVER_STARTED.register(SummonerDataManager::loadServer);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> SummonerDataManager.saveAll());

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
            ModNetworking.syncProfile(player, profile);
            com.thesummoner.advancement.SummonerAdvancements.checkProfile(player, profile);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.getPlayer();
            SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
            for (BoundDemon demon : profile.getBoundDemons()) {
                if (!demon.isInfused()) {
                    Entity entity = findEntityAcrossLevels(server, demon.getActiveEntityUuid());
                    if (entity instanceof LivingEntity living) {
                        demon.setHealth(living.getHealth());
                        living.discard();
                    }
                    demon.setInfused(true);
                    demon.setActiveEntityUuid(null);
                }
            }
            AcademyArena.clear(player);
            com.thesummoner.academy.AcademyTournament.clear(player);
            DemonCommand.forget(player);
            com.thesummoner.demon.DemonExploration.forget(player);
            SummonerDataManager.saveProfile(player.getUUID());
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (hand != InteractionHand.MAIN_HAND || world.isClientSide()
                    || !(player instanceof ServerPlayer serverPlayer) || !(world instanceof ServerLevel serverLevel)) {
                return InteractionResult.PASS;
            }
            if (DemonCommand.isTargeting(serverPlayer) && entity instanceof LivingEntity) {
                return InteractionResult.SUCCESS;
            }
            if (entity instanceof SummonableDemon summon && summon.isOwnedBy(serverPlayer)
                    && DemonVessel.isSummoningScroll(serverPlayer.getMainHandItem())) {
                if (DemonVessel.recallByEntity(serverPlayer, serverLevel, entity)) {
                    return InteractionResult.SUCCESS;
                }
            }
            if (entity instanceof SummonableDemon summon && summon.isOwnedBy(serverPlayer) && entity instanceof Mob mount
                    && DemonBond.isRideable(summon.getSpeciesId()) && !serverPlayer.isShiftKeyDown()) {
                serverPlayer.startRiding(mount);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayer player) {
                SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                if (DemonBond.grantsFireImmunity(profile) && source.is(DamageTypeTags.IS_FIRE)) {
                    player.clearFire();
                    return false;
                }
                if (source.is(DamageTypeTags.IS_FREEZING) && com.thesummoner.demon.DemonExploration.hasNearby(
                        player, profile, com.thesummoner.demon.DemonSpecies.Trait.WARMTH)) {
                    return false;
                }
                if (source.is(DamageTypeTags.IS_FALL) && player.getVehicle() instanceof SummonableDemon mount
                        && com.thesummoner.demon.DemonSpecies.has(mount.getSpeciesId(),
                        com.thesummoner.demon.DemonSpecies.Trait.TRAVEL_MOUNT)) {
                    return false;
                }
            }
            if (entity instanceof com.thesummoner.entity.EtherDemonEntity phoenix
                    && phoenix.tryPhoenixRebirth(amount)) {
                return false;
            }
            return true;
        });

        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
            if (entity instanceof com.thesummoner.entity.EtherDemonEntity barkling
                    && com.thesummoner.demon.DemonSpecies.BARKLING.is(barkling.getSpeciesId())
                    && source.getDirectEntity() instanceof LivingEntity attacker
                    && barkling.level() instanceof ServerLevel barkLevel
                    && attacker != barkling
                    && !(attacker instanceof SummonableDemon other && com.thesummoner.demon.DemonSpecies.BARKLING.is(other.getSpeciesId()))
                    && !(barkling.getOwnerUUID() != null && (barkling.getOwnerUUID().equals(attacker.getUUID())
                    || attacker instanceof SummonableDemon ally && ally.getOwnerUUID() != null))) {
                var look = barkling.getLookAngle();
                var toward = attacker.position().subtract(barkling.position()).normalize();
                if (look.x * toward.x + look.z * toward.z < 0.0D) {
                    attacker.hurtServer(barkLevel, barkLevel.damageSources().mobAttack(barkling), 2.0F + barkling.getCombatLevel() * 0.15F);
                    com.thesummoner.demon.DemonAbilities.meleeFlourish(barkLevel, barkling, attacker);
                }
            }
            if (entity instanceof ServerPlayer player && source.getEntity() instanceof SummonableDemon) {
                SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                if (profile.isManaShield()) {
                    profile.setManaShield(false);
                    player.removeEffect(MobEffects.ABSORPTION);
                    player.sendOverlayMessage(Component.translatable("msg.the_summoner.shield.torn"));
                    ModNetworking.syncProfile(player, profile);
                }
            }
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof ServerPlayer deadPlayer) {
                DemonFrenzy.onSummonerDeath(deadPlayer);
                DemonCommand.clear(deadPlayer);
                AcademyArena.clear(deadPlayer);
                com.thesummoner.academy.AcademyTournament.clear(deadPlayer);
            }

            if (entity instanceof SummonableDemon defeatedDemon) {
                if (defeatedDemon.isFrenzied()) {
                    DemonFrenzy.finish(entity);
                } else if (defeatedDemon.getOwnerUUID() != null) {
                    UUID ownerId = defeatedDemon.getOwnerUUID();
                    SummonerProfile profile = SummonerDataManager.getProfile(ownerId);
                    BoundDemon bound = profile.findDemonByEntityUuid(entity.getUUID());
                    if (bound != null) {
                        ServerPlayer owner = defeatedDemon.getServerOwner();
                        if (owner != null) {
                            DemonFrenzy.dissipate(owner, bound);
                        } else {
                            bound.setInfused(true);
                            bound.setActiveEntityUuid(null);
                            bound.setHealth(1.0F);
                            bound.setResummonCooldown(DemonFrenzy.RESUMMON_COOLDOWN);
                        }
                        SummonerDataManager.saveProfile(ownerId);
                        if (owner != null) {
                            ModNetworking.syncProfile(owner, profile);
                        }
                    }
                }
            }

            if (damageSource.getEntity() instanceof LivingEntity killerEntity && killerEntity instanceof SummonableDemon killerDemon && killerDemon.getOwnerUUID() != null) {
                UUID ownerId = killerDemon.getOwnerUUID();
                ServerPlayer owner = killerDemon.getServerOwner();
                SummonerProfile profile = SummonerDataManager.getProfile(ownerId);
                BoundDemon bound = profile.findDemonByEntityUuid(killerEntity.getUUID());
                if (bound != null) {
                    boolean leveledUp = bound.addExperience(25);
                    profile.addSpellExperience(10);
                    if (leveledUp) {
                        var maxHpAttr = killerEntity.getAttribute(Attributes.MAX_HEALTH);
                        if (maxHpAttr != null) {
                            maxHpAttr.setBaseValue(bound.getMaxHealth());
                        }
                        killerEntity.setHealth(bound.getMaxHealth());
                        if (owner != null) {
                            owner.sendSystemMessage(Component.translatable(
                                    "msg.the_summoner.demon.level_up", bound.getName(), bound.getLevel()));
                            if (bound.getLevel() >= 5) {
                                com.thesummoner.advancement.SummonerAdvancements.grant(owner, "demon_five");
                            }
                        }
                    }
                    SummonerDataManager.saveProfile(ownerId);
                    if (owner != null) {
                        ModNetworking.syncProfile(owner, profile);
                        AcademyQuest.onKill(owner, entity);
                    }
                }
            }

            if (damageSource.getEntity() instanceof ServerPlayer killerPlayer
                    && !(entity instanceof ServerPlayer)
                    && !(entity instanceof SummonableDemon)) {
                AcademyQuest.onKill(killerPlayer, entity);
            }

            if (entity instanceof SummonableDemon wild && wild.getOwnerUUID() == null
                    && entity.level() instanceof ServerLevel dropLevel) {
                String species = wild.getSpeciesId();
                if (com.thesummoner.demon.DemonSpecies.has(species, com.thesummoner.demon.DemonSpecies.Trait.ETHER_NATIVE)
                        || com.thesummoner.demon.DemonSpecies.DRAKE.is(species)) {
                    entity.spawnAtLocation(dropLevel, new net.minecraft.world.item.ItemStack(
                            com.thesummoner.registry.ModItems.ETHER_SHARD, 1 + dropLevel.getRandom().nextInt(2)));
                    if (damageSource.getEntity() instanceof ServerPlayer shardHunter) {
                        com.thesummoner.academy.BountyBoard.onKill(shardHunter, "ether_shard");
                    } else if (damageSource.getEntity() instanceof SummonableDemon hunter
                            && hunter.getServerOwner() != null) {
                        com.thesummoner.academy.BountyBoard.onKill(hunter.getServerOwner(), "ether_shard");
                    }
                }
            }
            if ((entity instanceof com.thesummoner.entity.OrcEntity || entity instanceof com.thesummoner.entity.GoblinEntity)
                    && entity.level() instanceof ServerLevel orcLevel
                    && orcLevel.getRandom().nextFloat() < 0.35F) {
                entity.spawnAtLocation(orcLevel, new net.minecraft.world.item.ItemStack(
                        com.thesummoner.registry.ModItems.ORC_TOKEN));
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % 20 != 0) {
                return;
            }

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                EtherTravel.tickPlayer(player);
                SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                boolean dirty = false;

                if (player.level() instanceof ServerLevel serverLevel) {
                    AABB scanBox = player.getBoundingBox().inflate(
                            com.thesummoner.demon.DemonExploration.discoveryRange(player, profile));

                    for (LivingEntity near : serverLevel.getEntitiesOfClass(LivingEntity.class, scanBox)) {
                        if (near instanceof SummonableDemon seen && profile.discoverSpecies(seen.getSpeciesId())) {
                            var entry = com.thesummoner.data.DemonSpeciesRegistry.getById(seen.getSpeciesId());
                            player.sendSystemMessage(Component.translatable("msg.the_summoner.dex.new",
                                    Component.translatable(com.thesummoner.data.DemonSpeciesRegistry.translationKey(seen.getSpeciesId()))));
                            AcademyQuest.onDiscover(player);
                            dirty = true;
                        }
                    }
                }

                if (profile.hasDemon()) {
                    com.thesummoner.demon.DemonExploration.tick(player, profile, tickCounter / 20);
                    if (DemonBond.grantsFireImmunity(profile)) {
                        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, false, false));
                        player.clearFire();
                    }
                    if (DemonBond.grantsPoisonImmunity(profile)) {
                        player.removeEffect(MobEffects.POISON);
                    }
                    if (profile.isManaShield()) {
                        if (!player.hasInfiniteMaterials() && !profile.consumeMana(SHIELD_DRAIN)) {
                            profile.setManaShield(false);
                            player.removeEffect(MobEffects.ABSORPTION);
                            player.sendOverlayMessage(Component.translatable("msg.the_summoner.shield.empty"));
                        } else {
                            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 40, 1, false, false));
                        }
                        dirty = true;
                    }

                    int maxMana = profile.getMaxMana();
                    // Enquanto o escudo está erguido, a mana não se regenera.
                    if (profile.getMana() < maxMana && !profile.isManaShield()) {
                        // Sifão Etéreo: +1 Mana/s extra por cada Ácaro Menor infuso
                        int baseRegen = profile.hasAnyInfused() ? 3 : 2;
                        int siphonBonus = profile.getInfusedLesserMiteCount();
                        profile.setMana(Math.min(maxMana, profile.getMana() + baseRegen + siphonBonus));
                        dirty = true;
                    }

                    for (BoundDemon demon : profile.getBoundDemons()) {
                        if (demon.isOnResummonCooldown()) {
                            demon.setResummonCooldown(demon.getResummonCooldown() - 20);
                            dirty = true;
                        }
                        if (demon.isInfused()) {
                            if (demon.getHealth() < demon.getMaxHealth()) {
                                demon.setHealth(Math.min(demon.getMaxHealth(), demon.getHealth() + 1.5F));
                                dirty = true;
                            }
                        } else if (demon.getActiveEntityUuid() != null) {
                            Entity active = findEntityAcrossLevels(server, demon.getActiveEntityUuid());
                            if (active instanceof LivingEntity living && living.isAlive()) {
                                if (Math.abs(demon.getHealth() - living.getHealth()) > 0.1F) {
                                    demon.setHealth(living.getHealth());
                                    dirty = true;
                                }
                            }
                        }
                    }

                    // A barra de mana e o painel do demônio agora ficam no HUD do cliente.
                }

                if (dirty) {
                    ModNetworking.syncProfile(player, profile);
                }
            }
        });

        LOGGER.info("The Summoner v{} inicializado com sucesso!",
                net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(MOD_ID)
                        .map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("?"));
    }

    @Nullable
    public static Entity findEntityAcrossLevels(@Nullable MinecraftServer server, @Nullable UUID uuid) {
        if (server == null || uuid == null) return null;
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity != null) {
                return entity;
            }
        }
        return null;
    }
}
