package info.mudbourn.mmsrendercommon.client.mobanimation;

import info.mudbourn.mmsrendercommon.mobanimation.MobAnimationPacket;
import info.mudbourn.mmsrendercommon.mobanimation.MobAnimations;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;

// Mob Animation Client //
    public final class MobAnimationClient {
        private MobAnimationClient() {
        }

        public static void register() {
            if (!MobAnimations.isAvailable()) {
                return;
            }

            ClientPlayNetworking.registerGlobalReceiver(
                MobAnimationPacket.TYPE,
                (packet, context) -> handle(
                    packet,
                    context.client().level
                )
            );
        }

        private static void handle(
            MobAnimationPacket packet,
            ClientLevel level
        ) {
            if (level == null) {
                return;
            }

            if (!(level.getEntity(packet.entityId()) instanceof LivingEntity entity)
                || entity instanceof AbstractClientPlayer
                || !(entity instanceof MobAnimatable animatable)) {
                return;
            }

            MobAnimationPlayer.apply(
                entity,
                animatable.mrpgLib$animationState(),
                packet
            );
        }
    }
// END //
