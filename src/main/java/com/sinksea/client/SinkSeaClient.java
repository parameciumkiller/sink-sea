package com.sinksea.client;

import com.sinksea.SinkSea;
import com.sinksea.registry.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = SinkSea.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SinkSeaClient {
    private SinkSeaClient() {
    }

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GlowJellyModel.LAYER, GlowJellyModel::createBodyLayer);
        event.registerLayerDefinition(ClamModel.LAYER, ClamModel::createBodyLayer);
        event.registerLayerDefinition(AbyssRayModel.LAYER, AbyssRayModel::createBodyLayer);
event.registerLayerDefinition(SharkModel.LAYER, SharkModel::createBodyLayer);
event.registerLayerDefinition(LampAnglerModel.LAYER, LampAnglerModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SINK_FISH.get(),
                ctx -> new SinkSeaFishRenderer<>(ctx, SinkSea.id("textures/entity/sink_fish.png"),
                        SinkSea.id("textures/entity/sink_fish_glow.png"), 0.3F));
        event.registerEntityRenderer(ModEntities.GLOW_JELLY.get(),
                ctx -> new SinkSeaFishRenderer<>(ctx, SinkSea.id("textures/entity/glow_jelly.png"),
                        SinkSea.id("textures/entity/glow_jelly_glow.png"), 0.3F));
        // 辉光水母：独立的水母模型 + 会变色的贴图
        event.registerEntityRenderer(ModEntities.LUMEN_JELLY.get(), LumenJellyRenderer::new);
        event.registerEntityRenderer(ModEntities.CLAM.get(), ClamRenderer::new);
        event.registerEntityRenderer(ModEntities.ABYSS_RAY.get(), AbyssRayRenderer::new);
        event.registerEntityRenderer(ModEntities.LAMP_ANGLER.get(), LampAnglerRenderer::new);
        event.registerEntityRenderer(ModEntities.SHARK.get(), SharkRenderer::new);
        event.registerEntityRenderer(ModEntities.ABYSS_LURKER.get(),
                ctx -> new SinkSeaFishRenderer<>(ctx, SinkSea.id("textures/entity/abyss_lurker.png"),
                        SinkSea.id("textures/entity/abyss_lurker_glow.png"), 0.6F));
    }
}
