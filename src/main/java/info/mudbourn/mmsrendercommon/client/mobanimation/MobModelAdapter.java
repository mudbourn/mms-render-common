package info.mudbourn.mmsrendercommon.client.mobanimation;

import net.minecraft.client.model.EntityModel;
import org.jspecify.annotations.Nullable;

// Mob Model Adapter //
    public interface MobModelAdapter {
        @Nullable
        MobModelParts parts(EntityModel<?> model);

        default void prepare(EntityModel<?> model) {
        }

        default void finish(EntityModel<?> model) {
        }
    }
// END //
