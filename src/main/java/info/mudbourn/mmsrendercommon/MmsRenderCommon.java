package info.mudbourn.mmsrendercommon;

import info.mudbourn.mmsrendercommon.mobanimation.MobAnimations;
import info.mudbourn.mmsrendercommon.particle.MoreParticles;
import info.mudbourn.mmsrendercommon.trigger.GeoTriggerPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class MmsRenderCommon implements ModInitializer {

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay().register(
            GeoTriggerPayload.TYPE,
            GeoTriggerPayload.CODEC
        );

        MoreParticles.register();

        MobAnimations.register();
    }
}
