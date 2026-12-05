package dev.lumifox.client;

import dev.lumifox.LumiFox;
import dev.lumifox.client.model.LumiFoxModel;
import dev.lumifox.client.renderer.LumiFoxRenderer;
import dev.lumifox.registry.LumiFoxEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = LumiFox.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class LumiFoxClientEvents {
    private LumiFoxClientEvents() {
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LumiFoxModel.LAYER_LOCATION, LumiFoxModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(LumiFoxEntities.LUMI_FOX.get(), LumiFoxRenderer::new);
    }
}
