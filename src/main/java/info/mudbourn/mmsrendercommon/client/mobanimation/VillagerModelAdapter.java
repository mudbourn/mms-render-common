package info.mudbourn.mmsrendercommon.client.mobanimation;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.VillagerLikeModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;

// Villager Model Adapter //
    public final class VillagerModelAdapter implements MobModelAdapter {
        private static final PartPose PLAYER_LEFT_ARM = PartPose.offset(
            5.0F,
            2.0F,
            0.0F
        );
        private static final PartPose PLAYER_RIGHT_ARM = PartPose.offset(
            -5.0F,
            2.0F,
            0.0F
        );

        @Override
        @Nullable
        public MobModelParts parts(EntityModel<?> model) {
            if (!hasVillagerParts(model)) {
                return null;
            }

            ModelPart root = model.root();

            return new MobModelParts(
                root.getChild("head"),
                root.getChild("body"),
                proxyArm(PLAYER_LEFT_ARM),
                proxyArm(PLAYER_RIGHT_ARM),
                root.getChild("left_leg"),
                root.getChild("right_leg")
            );
        }

        @Override
        public void prepare(EntityModel<?> model) {
            if (hasVillagerParts(model)) {
                model.root().getChild("arms").resetPose();
            }
        }

        @Override
        public void finish(EntityModel<?> model) {
            MobModelAdapters.Binding binding = MobModelAdapters.resolve(model);

            if (binding == null || !hasVillagerParts(model)) {
                return;
            }

            ModelPart proxy = binding.parts().rightArm();
            ModelPart arms = model.root().getChild("arms");
            PartPose rest = arms.getInitialPose();

            arms.x = rest.x() + proxy.x - PLAYER_RIGHT_ARM.x();
            arms.y = rest.y() + proxy.y - PLAYER_RIGHT_ARM.y();
            arms.z = rest.z() + proxy.z - PLAYER_RIGHT_ARM.z();
            arms.xRot = rest.xRot() + proxy.xRot;
            arms.yRot = rest.yRot() + proxy.yRot;
            arms.zRot = rest.zRot() + proxy.zRot;
        }

        private static boolean hasVillagerParts(EntityModel<?> model) {
            if (!(model instanceof VillagerLikeModel)) {
                return false;
            }

            ModelPart root = model.root();

            return root.hasChild("head")
                && root.hasChild("body")
                && root.hasChild("arms")
                && root.hasChild("left_leg")
                && root.hasChild("right_leg");
        }

        private static ModelPart proxyArm(PartPose rest) {
            ModelPart part = new ModelPart(
                List.of(),
                Map.of()
            );

            part.setInitialPose(rest);
            part.resetPose();

            return part;
        }
    }
// END //
