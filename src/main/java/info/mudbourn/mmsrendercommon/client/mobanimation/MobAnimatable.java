package info.mudbourn.mmsrendercommon.client.mobanimation;

import org.jspecify.annotations.Nullable;

// Mob Animatable //
    public interface MobAnimatable {
        MobAnimationState mrpgLib$animationState();

        @Nullable
        MobAnimationState mrpgLib$animationStateIfPresent();
    }
// END //
