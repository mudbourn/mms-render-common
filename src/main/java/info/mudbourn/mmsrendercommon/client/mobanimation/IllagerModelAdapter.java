package info.mudbourn.mmsrendercommon.client.mobanimation;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.illager.IllagerModel;
import org.jspecify.annotations.Nullable;

// Illager Model Adapter //
    public final class IllagerModelAdapter implements MobModelAdapter {
        @Override
        @Nullable
        public MobModelParts parts(EntityModel<?> model) {
            if (!(model instanceof IllagerModel<?> illager)) {
                return null;
            }

            ModelPart root = illager.root();

            return new MobModelParts(
                illager.getHead(),
                root.getChild("body"),
                root.getChild("left_arm"),
                root.getChild("right_arm"),
                root.getChild("left_leg"),
                root.getChild("right_leg")
            );
        }

        @Override
        public void prepare(EntityModel<?> model) {
            ModelPart root = model.root();

            root.getChild("arms").visible = false;
            root.getChild("left_arm").visible = true;
            root.getChild("right_arm").visible = true;
        }
    }
// END //
