package fi.koalanalle.hilleri.client;

import fi.koalanalle.hilleri.HilleriMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Adapted from the supplied ElmoMobi.java. Cubes and UV coordinates are preserved. */
public final class HilleriModel extends EntityModel<HilleriRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(HilleriMod.id("hilleri"), "main");
    public static final ModelLayerLocation BABY_LAYER = new ModelLayerLocation(HilleriMod.id("hilleri"), "baby");
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart rightEar;
    private final ModelPart leftEar;
    private final ModelPart[] leftLegs = new ModelPart[5];
    private final ModelPart[] rightLegs = new ModelPart[5];

    public HilleriModel(ModelPart root) {
        super(root);
        body = root.getChild("Body");
        tail = body.getChild("Tail").getChild("Tail_cube_r1");
        ModelPart ears = body.getChild("Head"); // The original Head group contains ears only.
        rightEar = ears.getChild("Right_Ear_r1");
        leftEar = ears.getChild("Left_Ear_r1");
        for (int i = 0; i < 5; i++) {
            leftLegs[i] = body.getChild("Left_Leg_" + (i + 1));
            rightLegs[i] = body.getChild("Right_Leg_" + (i + 1));
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition body = mesh.getRoot().addOrReplaceChild("Body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, 0, -0.5F, 3, 2, 9), PartPose.offset(0.5F, 21, -2.5F));
        // Split the ten original body cubes into joints; neutral world positions are identical.
        int[][] leftUvs = {{8, 11}, {4, 16}, {12, 13}, {8, 13}, {0, 14}};
        int[][] rightUvs = {{12, 11}, {12, 15}, {8, 15}, {0, 16}, {4, 14}};
        for (int i = 0; i < 5; i++) {
            body.addOrReplaceChild("Left_Leg_" + (i + 1), CubeListBuilder.create()
                    .texOffs(leftUvs[i][0], leftUvs[i][1]).addBox(-0.5F, 0, -0.5F, 1, 1, 1),
                    PartPose.offset(0, 2, i * 2));
            body.addOrReplaceChild("Right_Leg_" + (i + 1), CubeListBuilder.create()
                    .texOffs(rightUvs[i][0], rightUvs[i][1]).addBox(-0.5F, 0, -0.5F, 1, 1, 1),
                    PartPose.offset(-2, 2, i * 2));
        }
        PartDefinition tail = body.addOrReplaceChild("Tail", CubeListBuilder.create(), PartPose.offset(0, 0.5F, 1));
        tail.addOrReplaceChild("Tail_cube_r1", CubeListBuilder.create().texOffs(16, 11)
                .addBox(-0.5F, -0.5F, 0.5F, 1, 1, 1),
                PartPose.offsetAndRotation(-1, -1.5F, 7.2F, -0.9599F, 0, 0));
        PartDefinition ears = body.addOrReplaceChild("Head", CubeListBuilder.create(), PartPose.offset(0, 0.5F, 1));
        ears.addOrReplaceChild("Right_Ear_r1", CubeListBuilder.create().texOffs(0, 11)
                .addBox(-0.5F, -1.5F, -0.3F, 1, 2, 1),
                PartPose.offsetAndRotation(-2, -0.5F, -1, 0, -0.4363F, -0.6545F));
        ears.addOrReplaceChild("Left_Ear_r1", CubeListBuilder.create().texOffs(4, 11)
                .addBox(-0.5F, -1.5F, -0.3F, 1, 2, 1),
                PartPose.offsetAndRotation(0, -0.5F, -1, 0, 0.4363F, 0.6545F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(HilleriRenderState state) {
        super.setupAnim(state); // Reset all joints so motion never accumulates across frames.
        float strength = Math.min(state.walkAnimationSpeed * 2.5F, 1.0F);
        float phase = state.walkAnimationPos * 1.8F;
        if (state.isInWater) {
            phase = state.ageInTicks * 0.45F;
            strength = Math.max(strength, 0.5F);
        }
        if (state.sitting) strength = 0;
        for (int i = 0; i < 5; i++) {
            float wave = phase - i * 0.85F;
            leftLegs[i].xRot = Mth.cos(wave) * 0.7F * strength;
            rightLegs[i].xRot = Mth.cos(wave + Mth.PI) * 0.7F * strength;
            leftLegs[i].y -= Math.max(0, Mth.sin(wave)) * 0.3F * strength;
            rightLegs[i].y -= Math.max(0, Mth.sin(wave + Mth.PI)) * 0.3F * strength;
        }
        body.y += Mth.sin(state.ageInTicks * 0.08F) * 0.06F;
        body.zRot = Mth.sin(phase - 1.7F) * 0.025F * strength;
        tail.yRot = Mth.sin(state.ageInTicks * 0.12F) * 0.08F + Mth.sin(phase - 3.4F) * 0.1F * strength;

        float yaw = Mth.clamp(state.yRot, -60, 60) * Mth.DEG_TO_RAD;
        float pitch = Mth.clamp(state.xRot, -25, 35) * Mth.DEG_TO_RAD;
        leftEar.yRot += yaw;
        rightEar.yRot += yaw;
        leftEar.xRot += pitch;
        rightEar.xRot += pitch;
        float twitch = (float) Math.pow(Math.max(0, Mth.sin(state.ageInTicks * 0.065F)), 18) * 0.12F;
        leftEar.zRot += twitch;
        rightEar.zRot -= twitch;
        if (state.eating) {
            body.xRot += Mth.sin(state.ageInTicks * 0.7F) * 0.025F;
            leftEar.xRot += 0.25F;
            rightEar.xRot += 0.25F;
        }
        if (state.scared) {
            leftEar.zRot += 0.45F;
            rightEar.zRot -= 0.45F;
            leftEar.xRot -= 0.35F;
            rightEar.xRot -= 0.35F;
            tail.xRot += 0.2F;
        }
        if (state.sitting) {
            body.y += 0.65F;
            for (int i = 0; i < 5; i++) {
                leftLegs[i].zRot = -0.7F;
                rightLegs[i].zRot = 0.7F;
            }
        }
    }
}
