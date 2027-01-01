package com.thesummoner;

import com.mojang.blaze3d.platform.InputConstants;
import com.thesummoner.client.ClientSummonerCache;
import com.thesummoner.client.DemonHud;
import com.thesummoner.client.DemonTargeting;
import com.thesummoner.client.gui.DemonAttackWheelScreen;
import com.thesummoner.network.RecallDemonPayload;
import com.thesummoner.client.model.ArcturusModel;
import com.thesummoner.client.model.CaulderModel;
import com.thesummoner.client.model.DemonModel;
import com.thesummoner.client.model.GoblinModel;
import com.thesummoner.client.model.HominumGuardModel;
import com.thesummoner.client.model.GoodwinModel;
import com.thesummoner.client.model.LovettModel;
import com.thesummoner.client.model.ScipioModel;
import com.thesummoner.client.model.WarRhinoModel;
import com.thesummoner.client.renderer.SimpleMobRenderer;
import com.thesummoner.entity.ScholarEntity;
import com.thesummoner.client.gui.AcademyScreen;
import com.thesummoner.client.gui.SummonerGrimoireScreen;
import com.thesummoner.client.gui.RuneWheelScreen;
import com.thesummoner.client.renderer.DemonRenderer;
import com.thesummoner.client.renderer.OrcRenderer;
import com.thesummoner.entity.OrcEntity;
import com.thesummoner.entity.DemonEntity;
import com.thesummoner.client.renderer.LesserMiteRenderer;
import com.thesummoner.network.OpenAcademyPayload;
import com.thesummoner.network.RequestSyncProfilePayload;
import com.thesummoner.network.SyncSummonerProfilePayload;
import com.thesummoner.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class TheSummonerClient implements ClientModInitializer {

    public static final KeyMapping OPEN_GRIMOIRE_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.the_summoner.open_grimoire",
                    InputConstants.KEY_F,
                    KeyMapping.Category.MISC
            )
    );

    public static final KeyMapping RUNE_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.the_summoner.rune_wheel", InputConstants.KEY_B, KeyMapping.Category.MISC)
    );

    public static final KeyMapping ATTACK_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.the_summoner.demon_attack", InputConstants.KEY_V, KeyMapping.Category.MISC)
    );

    public static final KeyMapping NEXT_DEMON_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.the_summoner.next_demon", InputConstants.KEY_X, KeyMapping.Category.MISC)
    );

    public static final KeyMapping PREV_DEMON_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.the_summoner.prev_demon", InputConstants.KEY_Z, KeyMapping.Category.MISC)
    );

    public static final KeyMapping RECALL_DEMON_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.the_summoner.recall_demon", InputConstants.KEY_R, KeyMapping.Category.MISC)
    );

    public static final KeyMapping TARGET_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.the_summoner.demon_target", InputConstants.KEY_G, KeyMapping.Category.MISC)
    );

    public static final KeyMapping VESSEL_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.the_summoner.vessels", InputConstants.KEY_K, KeyMapping.Category.MISC)
    );

    private static String syncedSelection;

    @Override
    public void onInitializeClient() {
        ModEntities.ETHER_DEMONS.forEach((species, type) -> {
            String name = species.substring(species.indexOf(':') + 1);
            TheSummonerClient.<DemonEntity>registerRenderer(type, context -> new DemonRenderer(context, name));
        });

        DemonHud.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (RUNE_KEY.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    client.gui.setScreen(new RuneWheelScreen());
                }
            }
            while (VESSEL_KEY.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    ClientPlayNetworking.send(new RequestSyncProfilePayload());
                    client.gui.setScreen(new com.thesummoner.client.gui.VesselScreen());
                }
            }
            while (ATTACK_KEY.consumeClick()) {
                if (client.player != null && client.gui.screen() == null && DemonHud.selectedDemon() != null) {
                    client.gui.setScreen(new DemonAttackWheelScreen());
                }
            }
            while (NEXT_DEMON_KEY.consumeClick()) {
                if (client.gui.screen() == null) {
                    DemonHud.cycle(1);
                }
            }
            while (PREV_DEMON_KEY.consumeClick()) {
                if (client.gui.screen() == null) {
                    DemonHud.cycle(-1);
                }
            }
            while (RECALL_DEMON_KEY.consumeClick()) {
                var demon = DemonHud.selectedDemon();
                if (client.gui.screen() == null && demon != null) {
                    ClientPlayNetworking.send(new RecallDemonPayload(demon.getBondId()));
                }
            }
            if (client.player != null) {
                var selected = DemonHud.selectedDemon();
                String bondId = selected == null || selected.getBondId() == null ? "" : selected.getBondId();
                if (!bondId.equals(syncedSelection)
                        && ClientPlayNetworking.canSend(com.thesummoner.network.SelectDemonPayload.TYPE)) {
                    ClientPlayNetworking.send(new com.thesummoner.network.SelectDemonPayload(bondId));
                    syncedSelection = bondId;
                }
            }
            while (TARGET_KEY.consumeClick()) {
                if (client.gui.screen() == null) {
                    DemonTargeting.toggle();
                }
            }
            if (client.gui.screen() == null && DemonTargeting.isTargeting() && client.options.keyUse.consumeClick()) {
                DemonTargeting.tryMarkLooked();
            }
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClientSide() && DemonTargeting.tryMark(entity)) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClientSide() && DemonTargeting.tryMarkCrosshair()) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        registerRenderer(ModEntities.LESSER_MITE, LesserMiteRenderer::new);
        registerRenderer(ModEntities.ORC_WARRIOR, context -> new OrcRenderer(context, OrcEntity.Kind.WARRIOR));
        registerRenderer(ModEntities.ORC_ARCHER, context -> new OrcRenderer(context, OrcEntity.Kind.ARCHER));
        registerRenderer(ModEntities.ORC_SHAMAN, context -> new OrcRenderer(context, OrcEntity.Kind.SHAMAN));
        registerRenderer(ModEntities.SALAMANDER, context -> new DemonRenderer(context, "salamander"));
        registerRenderer(ModEntities.IMP_DEMON, context -> new DemonRenderer(context, "salamander"));

        TheSummonerClient.<com.thesummoner.entity.HominumGuardEntity>registerRenderer(ModEntities.HOMINUM_GUARD, context -> new SimpleMobRenderer<>(context,
                new HominumGuardModel(HominumGuardModel.createBodyLayer().bakeRoot()), "hominum_guard", 0.5F));
        TheSummonerClient.<com.thesummoner.entity.GoblinEntity>registerRenderer(ModEntities.GOBLIN, context -> new SimpleMobRenderer<>(context,
                new GoblinModel(GoblinModel.createBodyLayer().bakeRoot()), "goblin", 0.35F));
        TheSummonerClient.<com.thesummoner.entity.GremlinEntity>registerRenderer(ModEntities.GREMLIN, context -> new SimpleMobRenderer<>(context,
                new com.thesummoner.client.model.GremlinFolkModel(com.thesummoner.client.model.GremlinFolkModel.createBodyLayer().bakeRoot()), "gremlin", 0.35F));
        TheSummonerClient.<com.thesummoner.entity.WarRhinoEntity>registerRenderer(ModEntities.WAR_RHINO, context -> new SimpleMobRenderer<>(context,
                new WarRhinoModel(WarRhinoModel.createBodyLayer().bakeRoot()), "war_rhino", 1.1F));
        ModEntities.SCHOLARS.forEach((name, type) -> TheSummonerClient.<ScholarEntity>registerRenderer(type,
                context -> new SimpleMobRenderer<>(context, scholarModel(name), name, 0.5F)));
        TheSummonerClient.<com.thesummoner.entity.SummonerBossEntity>registerRenderer(ModEntities.ORC_WARLORD, context ->
                new SimpleMobRenderer<>(context, new com.thesummoner.client.model.OrcWarriorModel(
                        com.thesummoner.client.model.OrcWarriorModel.createBodyLayer().bakeRoot()), "orc_warrior", 0.7F));
        TheSummonerClient.<com.thesummoner.entity.SummonerBossEntity>registerRenderer(ModEntities.ETHER_WARDEN, context ->
                new SimpleMobRenderer<>(context, new HominumGuardModel(HominumGuardModel.createBodyLayer().bakeRoot()), "ether_warden", 0.7F));
        ModEntities.NPCS.forEach((name, type) -> TheSummonerClient.<com.thesummoner.entity.SummonerNpcEntity>registerRenderer(type,
                context -> new SimpleMobRenderer<>(context, npcModel(name), npcTexture(name), 0.5F)));

        ClientPlayNetworking.registerGlobalReceiver(SyncSummonerProfilePayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientSummonerCache.update(payload)));

        ClientPlayNetworking.registerGlobalReceiver(OpenAcademyPayload.TYPE, (payload, context) ->
                context.client().execute(() -> context.client().gui.setScreen(new AcademyScreen(payload.professor()))));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClientSummonerCache.reset();
            syncedSelection = null;
            DemonTargeting.reset();
        });

        // O painel tem prioridade sobre a troca de mao quando usam a mesma tecla.
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player != null && OPEN_GRIMOIRE_KEY.same(client.options.keySwapOffhand)) {
                while (client.options.keySwapOffhand.consumeClick()) {
                }
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_GRIMOIRE_KEY.consumeClick()) {
                if (client.player == null) {
                    continue;
                }
                if (client.gui.screen() instanceof SummonerGrimoireScreen) {
                    client.gui.setScreen(null);
                } else if (client.gui.screen() == null) {
                    ClientPlayNetworking.send(new RequestSyncProfilePayload());
                    client.gui.setScreen(new SummonerGrimoireScreen());
                }
            }
        });
    }

    private static DemonModel npcModel(String name) {
        return switch (name) {
            case "vocans_quartermaster" -> new GoodwinModel(GoodwinModel.createBodyLayer().bakeRoot());
            case "ether_scout", "corcillum_herald" -> new ArcturusModel(ArcturusModel.createBodyLayer().bakeRoot());
            default -> new LovettModel(LovettModel.createBodyLayer().bakeRoot());
        };
    }

    private static String npcTexture(String name) {
        return switch (name) {
            case "vocans_quartermaster" -> "major_goodwin";
            case "ether_scout", "corcillum_herald" -> "captain_arcturus";
            default -> "captain_lovett";
        };
    }

    private static DemonModel scholarModel(String name) {
        return switch (name) {
            case "provost_scipio" -> new ScipioModel(ScipioModel.createBodyLayer().bakeRoot());
            case "captain_arcturus" -> new ArcturusModel(ArcturusModel.createBodyLayer().bakeRoot());
            case "captain_lovett" -> new LovettModel(LovettModel.createBodyLayer().bakeRoot());
            case "major_goodwin" -> new GoodwinModel(GoodwinModel.createBodyLayer().bakeRoot());
            case "sir_caulder" -> new CaulderModel(CaulderModel.createBodyLayer().bakeRoot());
            default -> throw new IllegalArgumentException("Professor sem modelo: " + name);
        };
    }

    // Registro de renderizador no Minecraft 26.4, sem reflection
    private static <T extends Entity> void registerRenderer(EntityType<? extends T> type,
                                                            EntityRendererProvider<T> provider) {
        ResourceKey<EntityRendererProvider<?>> key = ResourceKey.create(
                ClientRegistries.ENTITY_RENDERER,
                BuiltInRegistries.ENTITY_TYPE.getKey(type));
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, key, provider);
    }
}
