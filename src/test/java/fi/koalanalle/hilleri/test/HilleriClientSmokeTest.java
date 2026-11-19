package fi.koalanalle.hilleri.test;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import fi.koalanalle.hilleri.HilleriMod;
import fi.koalanalle.hilleri.client.HilleriModel;
import fi.koalanalle.hilleri.client.HilleriRenderState;
import fi.koalanalle.hilleri.client.HilleriRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** An opt-in client render check with the real entity renderer, without touching saved worlds. */
@EventBusSubscriber(modid = "hilleri_tests", value = Dist.CLIENT)
public final class HilleriClientSmokeTest {
    private static boolean checked;
    private static boolean opened;

    @SubscribeEvent
    public static void checkLayers(EntityRenderersEvent.AddLayers event) throws Exception {
        if (!Boolean.getBoolean("hilleri.clientSmokeTest")) return;
        if (!(event.getRenderer(HilleriMod.HILLERI.get()) instanceof HilleriRenderer)) {
            throw new IllegalStateException("Hilleri renderer was not registered");
        }
        for (var layer : new net.minecraft.client.model.geom.ModelLayerLocation[]{HilleriModel.LAYER, HilleriModel.BABY_LAYER}) {
            var root = event.getEntityModels().bakeLayer(layer);
            var body = root.getChild("Body");
            for (int i = 1; i <= 5; i++) {
                body.getChild("Left_Leg_" + i);
                body.getChild("Right_Leg_" + i);
            }
            body.getChild("Head").getChild("Right_Ear_r1");
            body.getChild("Head").getChild("Left_Ear_r1");
            var model = new HilleriModel(root);
            HilleriRenderState state = state(1, 20);
            model.setupAnim(state);
            float before = body.getChild("Left_Leg_3").xRot;
            model.setupAnim(state);
            if (before != body.getChild("Left_Leg_3").xRot) throw new IllegalStateException("Animation transforms accumulate");
        }
        try (var stream = Minecraft.getInstance().getResourceManager()
                .open(HilleriMod.id("textures/entity/hilleri.png")); var image = NativeImage.read(stream)) {
            if (image.getWidth() != 32 || image.getHeight() != 32) throw new IllegalStateException("Wrong texture dimensions");
        }
        checked = true;
        LogUtils.getLogger().info("HILLERI CLIENT CHECK: renderer, adult/baby layers, ten leg joints, ears, animation reset, and 32x32 texture passed");
    }

    @SubscribeEvent
    public static void showPreview(ClientTickEvent.Post event) {
        if (checked && !opened) {
            opened = true;
            Minecraft.getInstance().gui.setScreen(new PreviewScreen());
        }
    }

    private static HilleriRenderState state(int index, float ticks) {
        HilleriRenderState state = new HilleriRenderState();
        state.entityType = HilleriMod.HILLERI.get();
        state.boundingBoxWidth = 0.5F;
        state.boundingBoxHeight = 0.3F;
        state.eyeHeight = 0.2F;
        state.bodyRot = 225;
        state.ageInTicks = ticks;
        state.walkAnimationPos = ticks * 0.5F;
        state.walkAnimationSpeed = index == 1 || index == 4 ? 0.65F : 0;
        state.eating = index == 2;
        state.scared = index == 3;
        state.isInWater = index == 4;
        state.isBaby = index == 5;
        state.ageScale = state.isBaby ? 0.5F : 1;
        state.yRot = (float) Math.sin(ticks * 0.03) * 35;
        return state;
    }

    private static final class PreviewScreen extends Screen {
        private int ticks;
        private PreviewScreen() { super(Component.literal("Hilleri render check")); }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            graphics.fill(0, 0, width, height, 0xff17241c);
            graphics.text(font, "HILLERI  /  Minecraft 26.3", 16, 12, 0xfff3ecd8);
            String[] labels = {"Idle / ears tracking", "Ten-leg walking wave", "Eating", "Afraid", "Swimming", "Baby"};
            int cellWidth = (width - 32) / 3;
            int cellHeight = (height - 54) / 2;
            for (int i = 0; i < 6; i++) {
                int x = 16 + (i % 3) * cellWidth;
                int y = 34 + (i / 3) * cellHeight;
                graphics.fill(x, y, x + cellWidth - 5, y + cellHeight - 5, 0xff354537);
                graphics.text(font, labels[i], x + 6, y + 6, 0xffe2dac4);
                Quaternionf tilt = new Quaternionf().rotateX(0.3F);
                graphics.entity(state(i, ticks + partialTick), cellWidth * 1.1F,
                        new Vector3f(0, 0.17F, 0), new Quaternionf().rotateZ((float) Math.PI).mul(tilt), tilt,
                        x, y + 18, x + cellWidth - 5, y + cellHeight - 5);
            }
        }

        @Override
        public void tick() {
            ticks++;
            if (ticks == 80) Screenshot.grab(minecraft.gameDirectory, "hilleri-client-smoke.png",
                    minecraft.gameRenderer.mainRenderTarget(), 1,
                    message -> LogUtils.getLogger().info("HILLERI CLIENT SCREENSHOT: {}", message.getString()));
            if (ticks == 140) {
                LogUtils.getLogger().info("HILLERI CLIENT CHECK: six animation states rendered successfully");
                minecraft.stop();
            }
        }
    }
}
