package info.mudbourn.mmsrendercommon.mixin.mobanimation;

import info.mudbourn.mmsrendercommon.client.mobanimation.MobAnimatable;
import info.mudbourn.mmsrendercommon.client.mobanimation.MobAnimationState;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Living Entity Animation Mixin //
    @Mixin(LivingEntity.class)
    public abstract class LivingEntityAnimationMixin implements MobAnimatable {
        @Unique
        @Nullable
        private MobAnimationState mrpgLib$animationState;

        @Override
        public MobAnimationState mrpgLib$animationState() {
            if (mrpgLib$animationState == null) {
                mrpgLib$animationState = new MobAnimationState((LivingEntity) (Object) this);
            }

            return mrpgLib$animationState;
        }

        @Override
        @Nullable
        public MobAnimationState mrpgLib$animationStateIfPresent() {
            return mrpgLib$animationState;
        }

        @Inject(
            method = "tick",
            at = @At("HEAD")
        )
        private void mrpgLib$tickAnimation(CallbackInfo ci) {
            if (mrpgLib$animationState != null && ((LivingEntity) (Object) this).level().isClientSide()) {
                mrpgLib$animationState.tick();
            }
        }
    }
// END //
