package info.mudbourn.mmsrendercommon.client.mobanimation;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

// Mob Animation Render Hook //
    public final class MobAnimationRenderHook {
        private MobAnimationRenderHook() {
        }

        public static void beforeAngles(
            LivingEntity entity,
            EntityModel<?> model,
            float partialTick
        ) {
            MobAnimationState state = renderState(entity);

            if (state == null) {
                return;
            }

            MobModelAdapters.Binding binding = MobModelAdapters.resolve(model);

            if (binding == null) {
                return;
            }

            state.setPartialTick(partialTick);
            binding.parts().resetTransforms();
        }

        public static void afterAngles(
            LivingEntity entity,
            EntityModel<?> model
        ) {
            MobAnimationState state = renderState(entity);

            if (state == null) {
                return;
            }

            MobModelAdapters.Binding binding = MobModelAdapters.resolve(model);

            if (binding == null) {
                return;
            }

            binding.adapter().prepare(model);
            state.pose(binding.parts());
            binding.adapter().finish(model);
            state.markApplied();
        }

        public static void applyBodyTransform(
            LivingEntity entity,
            PoseStack poses,
            float partialTick
        ) {
            MobAnimationState state = renderState(entity);

            if (state == null || !state.isActive()) {
                return;
            }

            state.setPartialTick(partialTick);
            state.transformBody(poses);
        }

        public static void applyHeldItemTransform(
            LivingEntity entity,
            HumanoidArm arm,
            PoseStack poses
        ) {
            MobAnimationState state = renderState(entity);

            if (state == null || !state.isActive()) {
                return;
            }

            state.transformHeldItem(
                arm,
                poses
            );
        }

        @Nullable
        private static MobAnimationState renderState(LivingEntity entity) {
            if (entity instanceof AbstractClientPlayer || !(entity instanceof MobAnimatable animatable)) {
                return null;
            }

            MobAnimationState state = animatable.mrpgLib$animationStateIfPresent();

            return state != null && state.needsRender() ? state : null;
        }
    }
// END //
