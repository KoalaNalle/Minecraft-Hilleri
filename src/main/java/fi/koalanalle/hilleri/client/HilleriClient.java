package fi.koalanalle.hilleri.client;

import fi.koalanalle.hilleri.HilleriMod;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = HilleriMod.ID, value = Dist.CLIENT)
public final class HilleriClient {
    private HilleriClient() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HilleriMod.HILLERI.get(), HilleriRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HilleriModel.LAYER, HilleriModel::createBodyLayer);
        event.registerLayerDefinition(HilleriModel.BABY_LAYER,
                () -> HilleriModel.createBodyLayer().apply(MeshTransformer.scaling(0.5F)));
    }
}
