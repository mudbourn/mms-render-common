package info.mudbourn.mmsrendercommon.mobanimation;

import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.WeakHashMap;

// Mob Animations //
    public final class MobAnimations {
        private static final int SPELL_STOP_FADE_TICKS = 5;
        private static final int WEAPON_POSE_FADE_TICKS = 5;
        private static final Map<LivingEntity, EnumMap<MobAnimationLayer, MobAnimationPacket>> PERSISTENT =
            new WeakHashMap<>();

        private MobAnimations() {
        }

        public static boolean isAvailable() {
            return FabricLoader.getInstance().isModLoaded("player_animation_library");
        }

        public static void register() {
            PayloadTypeRegistry.clientboundPlay().register(
                MobAnimationPacket.TYPE,
                MobAnimationPacket.CODEC
            );

            EntityTrackingEvents.START_TRACKING.register(
                (entity, viewer) -> {
                    if (entity instanceof LivingEntity living) {
                        resync(
                            living,
                            viewer
                        );
                    }
                }
            );
        }

        public static void play(
            LivingEntity mob,
            Identifier animationId
        ) {
            play(
                mob,
                animationId,
                MobAnimationOptions.DEFAULT
            );
        }

        public static void play(
            LivingEntity mob,
            Identifier animationId,
            MobAnimationOptions options
        ) {
            if (!canAnimate(mob)) {
                return;
            }

            MobAnimationPacket packet = new MobAnimationPacket(
                mob.getId(),
                animationId,
                options.layer(),
                options.speed(),
                Math.max(
                    -1,
                    options.fadeTicks()
                ),
                options.mirror(),
                options.length(),
                options.upswingRate(),
                options.upswingMultiplier(),
                MobAnimationOptions.PoseStyle.PLAIN
            );

            send(
                mob,
                packet,
                options.persistent()
            );
        }

        public static void playWeaponPose(
            LivingEntity mob,
            MobAnimationLayer layer,
            @Nullable Identifier poseId,
            boolean twoHanded
        ) {
            if (!canAnimate(mob)) {
                return;
            }

            if (poseId == null) {
                stop(
                    mob,
                    layer,
                    WEAPON_POSE_FADE_TICKS
                );
                return;
            }

            MobAnimationPacket packet = new MobAnimationPacket(
                mob.getId(),
                poseId,
                layer,
                1.0F,
                WEAPON_POSE_FADE_TICKS,
                MobAnimationOptions.Mirror.AUTO,
                0.0F,
                0.0F,
                0.0F,
                twoHanded
                    ? MobAnimationOptions.PoseStyle.WEAPON_TWO_HANDED
                    : MobAnimationOptions.PoseStyle.WEAPON
            );

            send(
                mob,
                packet,
                true
            );
        }

        public static void stop(
            LivingEntity mob,
            MobAnimationLayer layer,
            int fadeTicks
        ) {
            if (!canAnimate(mob)) {
                return;
            }

            forget(
                mob,
                layer
            );

            MobAnimationPacket packet = new MobAnimationPacket(
                mob.getId(),
                null,
                layer,
                1.0F,
                Math.max(
                    -1,
                    fadeTicks
                ),
                MobAnimationOptions.Mirror.AUTO,
                0.0F,
                0.0F,
                0.0F,
                MobAnimationOptions.PoseStyle.PLAIN
            );

            sendToTracking(
                mob,
                packet
            );
        }

        public static void stopAll(
            LivingEntity mob,
            int fadeTicks
        ) {
            for (MobAnimationLayer layer : MobAnimationLayer.values()) {
                stop(
                    mob,
                    layer,
                    fadeTicks
                );
            }
        }

        public static void playSpellAnimation(
            LivingEntity mob,
            MobAnimationLayer layer,
            @Nullable String animationName,
            float speed
        ) {
            Identifier id = animationName == null || animationName.isEmpty()
                ? null
                : Identifier.tryParse(animationName);

            if (id == null) {
                stop(
                    mob,
                    layer,
                    SPELL_STOP_FADE_TICKS
                );
                return;
            }

            play(
                mob,
                id,
                MobAnimationOptions.DEFAULT
                    .withLayer(layer)
                    .withSpeed(speed)
                    .withPersistent(layer == MobAnimationLayer.CASTING)
            );
        }

        public static void resync(
            LivingEntity mob,
            ServerPlayer viewer
        ) {
            EnumMap<MobAnimationLayer, MobAnimationPacket> layers = PERSISTENT.get(mob);

            if (layers == null) {
                return;
            }

            for (MobAnimationPacket packet : layers.values()) {
                sendTo(
                    viewer,
                    packet
                );
            }
        }

        private static boolean canAnimate(LivingEntity mob) {
            return isAvailable()
                && mob.level() instanceof ServerLevel
                && !(mob instanceof Player);
        }

        private static void send(
            LivingEntity mob,
            MobAnimationPacket packet,
            boolean persistent
        ) {
            if (persistent) {
                PERSISTENT.computeIfAbsent(
                    mob,
                    key -> new EnumMap<>(MobAnimationLayer.class)
                ).put(
                    packet.layer(),
                    packet
                );
            } else {
                forget(
                    mob,
                    packet.layer()
                );
            }

            sendToTracking(
                mob,
                packet
            );
        }

        private static void sendToTracking(
            LivingEntity mob,
            MobAnimationPacket packet
        ) {
            for (ServerPlayer viewer : PlayerLookup.tracking(mob)) {
                sendTo(
                    viewer,
                    packet
                );
            }
        }

        private static void sendTo(
            ServerPlayer viewer,
            MobAnimationPacket packet
        ) {
            if (ServerPlayNetworking.canSend(
                viewer,
                MobAnimationPacket.TYPE
            )) {
                ServerPlayNetworking.send(
                    viewer,
                    packet
                );
            }
        }

        private static void forget(
            LivingEntity mob,
            MobAnimationLayer layer
        ) {
            EnumMap<MobAnimationLayer, MobAnimationPacket> layers = PERSISTENT.get(mob);

            if (layers == null) {
                return;
            }

            layers.remove(layer);

            if (layers.isEmpty()) {
                PERSISTENT.remove(mob);
            }
        }
    }
// END //
