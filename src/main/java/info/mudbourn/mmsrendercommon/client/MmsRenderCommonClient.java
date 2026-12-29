package info.mudbourn.mmsrendercommon.client;

import info.mudbourn.mmsrendercommon.client.anim.GeoAnimations;
import info.mudbourn.mmsrendercommon.client.geo.GeoAssets;
import info.mudbourn.mmsrendercommon.client.mobanimation.MobAnimationClient;
import info.mudbourn.mmsrendercommon.client.particle.MoreParticleProviders;
import info.mudbourn.mmsrendercommon.trigger.GeoTriggerPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public final class MmsRenderCommonClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(
            GeoTriggerPayload.TYPE,
            (payload, context) -> GeoAnimations.receive(payload)
        );

        ResourceManagerReloadListener clearAssets = resources -> GeoAssets.clear();

        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
            Identifier.fromNamespaceAndPath(
                "mms_render_common",
                "geo_assets"
            ),
            clearAssets
        );

        MoreParticleProviders.register();

        MobAnimationClient.register();
    }
}
