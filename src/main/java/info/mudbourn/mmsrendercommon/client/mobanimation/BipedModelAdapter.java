package info.mudbourn.mmsrendercommon.client.mobanimation;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import org.jspecify.annotations.Nullable;

// Biped Model Adapter //
    public final class BipedModelAdapter implements MobModelAdapter {
        @Override
        @Nullable
        public MobModelParts parts(EntityModel<?> model) {
            if (!(model instanceof HumanoidModel<?> biped)) {
                return null;
            }

            return new MobModelParts(
                biped.head,
                biped.body,
                biped.leftArm,
                biped.rightArm,
                biped.leftLeg,
                biped.rightLeg
            );
        }
    }
// END //
