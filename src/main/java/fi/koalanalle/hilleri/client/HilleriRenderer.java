package fi.koalanalle.hilleri.client;

import fi.koalanalle.hilleri.HilleriMod;
import fi.koalanalle.hilleri.entity.Hilleri;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public final class HilleriRenderer extends AgeableMobRenderer<Hilleri, HilleriRenderState, HilleriModel> {
    private static final Identifier TEXTURE = HilleriMod.id("textures/entity/hilleri.png");

    public HilleriRenderer(EntityRendererProvider.Context context) {
        super(context, new HilleriModel(context.bakeLayer(HilleriModel.LAYER)),
                new HilleriModel(context.bakeLayer(HilleriModel.BABY_LAYER)), 0.25F);
    }

    @Override
    public HilleriRenderState createRenderState() { return new HilleriRenderState(); }
    @Override
    public Identifier getTextureLocation(HilleriRenderState state) { return TEXTURE; }
    @Override
    public void extractRenderState(Hilleri entity, HilleriRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.scared = entity.isScared();
        state.sitting = entity.isInSittingPose();
        state.eating = entity.getEatingTicks() > 0;
    }
}
