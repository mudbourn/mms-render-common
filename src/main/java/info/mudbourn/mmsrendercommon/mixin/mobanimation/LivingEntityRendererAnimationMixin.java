package info.mudbourn.mmsrendercommon.mixin.mobanimation;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import info.mudbourn.mmsrendercommon.client.mobanimation.MobAnimationModelSetup;
import info.mudbourn.mmsrendercommon.client.mobanimation.MobAnimationRenderHook;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Living Entity Renderer Animation Mixin //
    @Mixin(LivingEntityRenderer.class)
    public abstract class LivingEntityRendererAnimationMixin {
        @WrapOperation(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Ljava/lang/Object;)V"
            )
        )
        private void mrpgLib$poseModel(
            EntityModel<?> model,
            Object state,
            Operation<Void> original
        ) {
            MobAnimationModelSetup.run(
                model,
                state,
                () -> original.call(
                    model,
                    state
                )
            );
        }

        @Inject(
            method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
            at = @At("TAIL")
        )
        private void mrpgLib$transformBody(
            LivingEntityRenderState state,
            PoseStack poses,
            float bodyRot,
            float scale,
            CallbackInfo ci
        ) {
            LivingEntity entity = MobAnimationModelSetup.entity(state);

            if (entity != null) {
                MobAnimationRenderHook.applyBodyTransform(
                    entity,
                    poses,
                    MobAnimationModelSetup.partialTick(state)
                );
            }
        }
    }
// END //
