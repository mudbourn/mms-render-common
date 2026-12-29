package info.mudbourn.mmsrendercommon.client.mobanimation;

import info.mudbourn.mmsrendercommon.duck.GeoHolderDuck;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

// Mob Animation Model Setup //
    public final class MobAnimationModelSetup {
        private MobAnimationModelSetup() {
        }

        public static void run(
            Model<?> model,
            Object state,
            Runnable setup
        ) {
            LivingEntity entity = entity(state);

            if (entity == null || !(model instanceof EntityModel<?> entityModel)) {
                setup.run();
                return;
            }

            MobAnimationRenderHook.beforeAngles(
                entity,
                entityModel,
                partialTick((LivingEntityRenderState) state)
            );
            setup.run();
            MobAnimationRenderHook.afterAngles(
                entity,
                entityModel
            );
        }

        @Nullable
        public static LivingEntity entity(Object state) {
            ClientLevel level = Minecraft.getInstance().level;

            if (level == null || !(state instanceof LivingEntityRenderState)) {
                return null;
            }

            return level.getEntity(((GeoHolderDuck) state).mmsRenderCommon$geoHolderId()) instanceof LivingEntity living
                ? living
                : null;
        }

        public static float partialTick(LivingEntityRenderState state) {
            return state.ageInTicks - (int) state.ageInTicks;
        }
    }
// END //
