package info.mudbourn.mmsrendercommon.client.mobanimation;

import net.minecraft.client.model.geom.ModelPart;

// Mob Model Parts //
    public record MobModelParts(
        ModelPart head,
        ModelPart torso,
        ModelPart leftArm,
        ModelPart rightArm,
        ModelPart leftLeg,
        ModelPart rightLeg
    ) {
        public void resetTransforms() {
            head.resetPose();
            torso.resetPose();
            leftArm.resetPose();
            rightArm.resetPose();
            leftLeg.resetPose();
            rightLeg.resetPose();
        }
    }
// END //
