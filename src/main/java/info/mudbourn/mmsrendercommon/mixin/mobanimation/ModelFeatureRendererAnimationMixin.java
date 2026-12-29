package info.mudbourn.mmsrendercommon.mixin.mobanimation;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import info.mudbourn.mmsrendercommon.client.mobanimation.MobAnimationModelSetup;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Model Feature Renderer Animation Mixin //
    @Mixin(ModelFeatureRenderer.class)
    public abstract class ModelFeatureRendererAnimationMixin {
        @WrapOperation(
            method = "prepareModel",
            at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/model/Model;setupAnim(Ljava/lang/Object;)V"
            )
        )
        private void mrpgLib$poseModel(
            Model<?> model,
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
    }
// END //
