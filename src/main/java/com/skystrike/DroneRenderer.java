package com.skystrike;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Delta-wing drone model built from boxes (no external model files needed). */
public class DroneRenderer extends EntityRenderer<DroneEntity, DroneRenderState> {
    private static final Identifier TEXTURE = Identifier.of(SkyStrike.MOD_ID, "textures/entity/shahed.png");
    private final ModelPart model;

    public DroneRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        ModelData data = new ModelData();
        data.getRoot().addChild("body", ModelPartBuilder.create().uv(0, 0)
                // fuselage, nose cone, engine
                .cuboid(-1.5f, -1.5f, -14f, 3f, 3f, 28f)
                .cuboid(-1f, -1f, -17f, 2f, 2f, 3f)
                .cuboid(-1f, -1f, 14f, 2f, 2f, 3f)
                // propeller blade
                .cuboid(-0.3f, -5f, 17f, 0.6f, 10f, 0.6f)
                // delta wing: stepped slabs
                .cuboid(-3f, -0.5f, -4f, 6f, 1f, 4f)
                .cuboid(-6f, -0.5f, 0f, 12f, 1f, 4f)
                .cuboid(-9f, -0.5f, 4f, 18f, 1f, 4f)
                .cuboid(-12f, -0.5f, 8f, 24f, 1f, 4f)
                .cuboid(-15f, -0.5f, 12f, 30f, 1f, 3f)
                // wingtip fins
                .cuboid(-15.5f, -5f, 10f, 1f, 6f, 4f)
                .cuboid(14.5f, -5f, 10f, 1f, 6f, 4f),
                ModelTransform.NONE);
        this.model = TexturedModelData.of(data, 64, 64).createModel();
    }

    @Override
    public DroneRenderState createRenderState() {
        return new DroneRenderState();
    }

    @Override
    public void updateRenderState(DroneEntity entity, DroneRenderState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.yaw = MathHelper.lerpAngleDegrees(tickDelta, entity.prevYaw, entity.getYaw());
        state.pitch = MathHelper.lerp(tickDelta, entity.prevPitch, entity.getPitch());
    }

    @Override
    public void render(DroneRenderState state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - state.yaw));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(state.pitch));
        matrices.scale(-1.0f, -1.0f, 1.0f);
        float sc = 1.6f / 16.0f; // model units are pixels
        matrices.scale(sc, sc, sc);
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
        model.render(matrices, vc, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
        super.render(state, matrices, vertexConsumers, light);
    }
}
