package info.mudbourn.mmsrendercommon.client.legacy;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// Held Item Renderer //
    public final class HeldItemRenderer {
        public static final HeldItemRenderer INSTANCE = new HeldItemRenderer();

        private HeldItemRenderer() {
        }

        public void renderItem(
            LivingEntity entity,
            ItemStack stack,
            ItemDisplayContext context,
            boolean leftHand,
            PoseStack poses,
            MultiBufferSource buffers,
            int light
        ) {
            SubmitNodeCollector collector = SubmitBufferSource.collectorOf(buffers);
            if (collector == null) {
                return;
            }

            ItemStackRenderState state = new ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver().updateForLiving(
                state,
                stack,
                context,
                entity
            );

            state.submit(
                poses,
                collector,
                light,
                OverlayTexture.NO_OVERLAY,
                0
            );
        }
    }
// END //
