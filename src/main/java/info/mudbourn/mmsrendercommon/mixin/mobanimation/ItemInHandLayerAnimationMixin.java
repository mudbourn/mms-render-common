package info.mudbourn.mmsrendercommon.mixin.mobanimation;

import com.mojang.blaze3d.vertex.PoseStack;
import info.mudbourn.mmsrendercommon.client.mobanimation.MobAnimationModelSetup;
import info.mudbourn.mmsrendercommon.client.mobanimation.MobAnimationRenderHook;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Item In Hand Layer Animation Mixin //
    @Mixin(ItemInHandLayer.class)
    public abstract class ItemInHandLayerAnimationMixin {
        @Inject(
            method = "submitArmWithItem",
            at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"
            )
        )
        private void mrpgLib$transformHeldItem(
            ArmedEntityRenderState state,
            ItemStackRenderState item,
            ItemStack stack,
            HumanoidArm arm,
            PoseStack poses,
            SubmitNodeCollector collector,
            int light,
            CallbackInfo ci
        ) {
            LivingEntity entity = MobAnimationModelSetup.entity(state);

            if (entity != null) {
                MobAnimationRenderHook.applyHeldItemTransform(
                    entity,
                    arm,
                    poses
                );
            }
        }
    }
// END //
