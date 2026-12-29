package info.mudbourn.mmsrendercommon.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import info.mudbourn.mmsrendercommon.client.geo.BonePose;
import info.mudbourn.mmsrendercommon.client.geo.GeoModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

import java.util.Map;

public abstract class GeoEntityLayer extends RenderLayer<GeoEntityRenderState, EntityModel<GeoEntityRenderState>> {

    private static final int OPAQUE_COLOR = -1;
    private static final int INVISIBLE_COLOR = 0x26FFFFFF;

    protected GeoEntityLayer(RenderLayerParent<GeoEntityRenderState, EntityModel<GeoEntityRenderState>> parent) {
        super(parent);
    }

    @Override
    public final void submit(PoseStack poseStack, SubmitNodeCollector collector, int light,
                             GeoEntityRenderState state, float yRot, float xRot) {
        if (state.definition == null || state.model == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0F, 1.501F, 0.0F);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        submitGeo(poseStack, collector, light, state);
        poseStack.popPose();
    }

    protected abstract void submitGeo(PoseStack poseStack, SubmitNodeCollector collector, int light,
                                      GeoEntityRenderState state);

    protected static void submitBody(PoseStack poseStack, SubmitNodeCollector collector, int light,
                                     GeoEntityRenderState state, Identifier texture) {
        if (!state.isInvisible) {
            RenderType renderType = state.definition.translucent()
                    ? RenderTypes.entityTranslucent(texture)
                    : RenderTypes.entityCutout(texture);
            submitModel(poseStack, collector, renderType, state, light, OPAQUE_COLOR);
        } else if (!state.isInvisibleToPlayer) {
            submitModel(poseStack, collector, RenderTypes.entityTranslucent(texture), state, light, INVISIBLE_COLOR);
        }
        if (state.appearsGlowing()) {
            submitModel(poseStack, collector, RenderTypes.outline(texture), state, light, state.outlineColor);
        }
    }

    protected static void submitModel(PoseStack poseStack, SubmitNodeCollector collector, RenderType renderType,
                                      GeoEntityRenderState state, int light, int color) {
        GeoModel model = state.model;
        Map<String, BonePose> poses = state.poses;
        int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
        collector.submitCustomGeometry(
                poseStack,
                renderType,
                (pose, consumer) -> model.draw(pose, consumer, light, overlay, color, poses)
        );
    }
}
