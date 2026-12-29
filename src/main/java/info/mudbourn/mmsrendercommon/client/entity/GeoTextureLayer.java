package info.mudbourn.mmsrendercommon.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.LightCoordsUtil;

public class GeoTextureLayer extends GeoEntityLayer {

    private final boolean emissive;

    public GeoTextureLayer(RenderLayerParent<GeoEntityRenderState, EntityModel<GeoEntityRenderState>> parent,
                           boolean emissive) {
        super(parent);
        this.emissive = emissive;
    }

    @Override
    protected void submitGeo(PoseStack poseStack, SubmitNodeCollector collector, int light,
                             GeoEntityRenderState state) {
        GeoEntityDefinition definition = state.definition;
        if (!this.emissive) {
            submitBody(poseStack, collector, light, state, definition.texture().at(state.ticks));
        } else if (!state.isInvisible && definition.emissiveTexture().isPresent()) {
            submitModel(
                    poseStack,
                    collector,
                    RenderTypes.eyes(definition.emissiveTexture().get().at(state.ticks)),
                    state,
                    LightCoordsUtil.FULL_BRIGHT,
                    -1
            );
        }
    }

    public static GeoTextureLayer base(RenderLayerParent<GeoEntityRenderState, EntityModel<GeoEntityRenderState>> parent) {
        return new GeoTextureLayer(parent, false);
    }

    public static GeoTextureLayer glow(RenderLayerParent<GeoEntityRenderState, EntityModel<GeoEntityRenderState>> parent) {
        return new GeoTextureLayer(parent, true);
    }
}
