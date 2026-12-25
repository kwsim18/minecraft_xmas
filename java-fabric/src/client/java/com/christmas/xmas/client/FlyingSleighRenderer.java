package com.christmas.xmas.client;

import com.christmas.xmas.XmasMod;
import com.christmas.xmas.entity.FlyingSleigh;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class FlyingSleighRenderer extends EntityRenderer<FlyingSleigh, FlyingSleighRenderState> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(XmasMod.MOD_ID, "textures/entity/flying_sleigh.png");
    private final FlyingSleighModel model;

    public FlyingSleighRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new FlyingSleighModel(context.bakeLayer(XmasClient.FLYING_SLEIGH_LAYER));
        this.shadowRadius = 0.6F;
    }

    @Override
    public FlyingSleighRenderState createRenderState() {
        return new FlyingSleighRenderState();
    }

    @Override
    public void extractRenderState(FlyingSleigh entity, FlyingSleighRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yRot = entity.getYRot(partialTick);
        state.xRot = entity.getXRot(partialTick);
    }

    @Override
    public void submit(FlyingSleighRenderState state, PoseStack poseStack,
                       SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, 180.0F - state.yRot);
        poseStack.rotateDegrees(Axis.XP, -state.xRot);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        collector.submitModel(this.model, state, poseStack, TEXTURE,
                state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
