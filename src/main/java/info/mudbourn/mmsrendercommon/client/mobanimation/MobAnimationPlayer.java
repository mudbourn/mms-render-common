package info.mudbourn.mmsrendercommon.client.mobanimation;

import com.zigythebird.playeranim.animation.PlayerAnimResources;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.ExtraAnimationData;
import info.mudbourn.mmsrendercommon.mobanimation.MobAnimationOptions;
import info.mudbourn.mmsrendercommon.mobanimation.MobAnimationPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

// Mob Animation Player //
    final class MobAnimationPlayer {
        private static final int DEFAULT_STOP_FADE_TICKS = 5;
        private static final Logger LOGGER = LoggerFactory.getLogger("mms_render_common");
        private static final Set<Identifier> WARNED = new HashSet<>();

        private MobAnimationPlayer() {
        }

        static void apply(
            LivingEntity entity,
            MobAnimationState state,
            MobAnimationPacket packet
        ) {
            if (packet.isStop()) {
                stop(
                    state,
                    packet
                );
            } else if (packet.poseStyle() != MobAnimationOptions.PoseStyle.PLAIN && MobWeaponPoses.handles(packet.layer())) {
                playWeaponPose(
                    state,
                    packet
                );
            } else {
                if (MobWeaponPoses.handles(packet.layer())) {
                    state.weaponPoses().clear(
                        packet.layer(),
                        DEFAULT_STOP_FADE_TICKS
                    );
                }

                play(
                    entity,
                    state,
                    packet
                );
            }
        }

        private static void stop(
            MobAnimationState state,
            MobAnimationPacket packet
        ) {
            int fade = packet.fadeTicks() >= 0 ? packet.fadeTicks() : DEFAULT_STOP_FADE_TICKS;

            if (MobWeaponPoses.handles(packet.layer())) {
                state.weaponPoses().clear(
                    packet.layer(),
                    fade
                );
            }

            MobAnimationState.fadeOut(
                state.slot(packet.layer()).controller,
                fade
            );
        }

        private static void playWeaponPose(
            MobAnimationState state,
            MobAnimationPacket packet
        ) {
            Optional<Animation> animation = animation(packet.animationId());

            if (animation.isEmpty()) {
                return;
            }

            MobAnimationState.fadeOut(
                state.slot(packet.layer()).controller,
                DEFAULT_STOP_FADE_TICKS
            );
            state.weaponPoses().set(
                packet.layer(),
                packet.animationId(),
                animation.get(),
                packet.poseStyle() == MobAnimationOptions.PoseStyle.WEAPON_TWO_HANDED
            );
            state.markDirty();
        }

        private static void play(
            LivingEntity entity,
            MobAnimationState state,
            MobAnimationPacket packet
        ) {
            Optional<Animation> found = animation(packet.animationId());

            if (found.isEmpty()) {
                return;
            }

            Animation animation = found.get();
            float beginTick = animation.data().<Float>get(ExtraAnimationData.BEGIN_TICK_KEY).orElse(0.0F);
            float endTick = animation.data().<Float>get(ExtraAnimationData.END_TICK_KEY).orElse(animation.length());
            int fade = packet.fadeTicks() >= 0 ? packet.fadeTicks() : Math.round(beginTick);
            float scale = Float.isFinite(packet.speed()) && packet.speed() > 0 ? packet.speed() : 1.0F;
            MobAnimationState.Slot slot = state.slot(packet.layer());

            slot.mirror.enabled = mirrored(
                entity,
                packet.mirror()
            );
            slot.controller.replaceAnimationWithFade(
                MobAnimationState.fade(fade),
                animation
            );
            applySpeed(
                slot.speed,
                scale,
                endTick,
                packet
            );
            state.markDirty();
        }

        private static void applySpeed(
            GearSpeedModifier modifier,
            float scale,
            float endTick,
            MobAnimationPacket packet
        ) {
            float length = packet.length();

            if (!(length > 0) || endTick <= 0) {
                modifier.set(
                    scale,
                    List.of()
                );
                return;
            }

            float speed = endTick / length;
            float upswing = packet.upswingRate();
            float multiplier = packet.upswingMultiplier();

            if (!(upswing > 0) || upswing >= 1 || !(multiplier > 0)) {
                modifier.set(
                    scale * speed,
                    List.of()
                );
                return;
            }

            float upswingSpeed = speed / (upswing / multiplier);
            float downwindSpeed = (float) (speed * Mth.lerp(
                Math.max(
                    multiplier - 0.5,
                    0
                ) / 0.5,
                1.0F - upswing,
                upswing / (1.0F - upswing)
            ));

            modifier.set(
                scale * upswingSpeed,
                List.of(
                    new GearSpeedModifier.Gear(
                        length * upswing,
                        scale * downwindSpeed
                    ),
                    new GearSpeedModifier.Gear(
                        length,
                        scale * speed
                    )
                )
            );
        }

        private static boolean mirrored(
            LivingEntity entity,
            MobAnimationOptions.Mirror mirror
        ) {
            return switch (mirror) {
                case ALWAYS -> true;
                case NEVER -> false;
                case AUTO -> entity.getMainArm() == HumanoidArm.LEFT;
            };
        }

        private static Optional<Animation> animation(Identifier id) {
            Optional<Animation> found = PlayerAnimResources.getAnimationOptional(id);

            if (found.isEmpty() && WARNED.add(id)) {
                LOGGER.warn(
                    "Mob animation {} is not a loaded player animation",
                    id
                );
            }

            return found;
        }
    }
// END //
