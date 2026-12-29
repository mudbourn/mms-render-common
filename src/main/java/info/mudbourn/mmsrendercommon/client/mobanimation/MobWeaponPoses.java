package info.mudbourn.mmsrendercommon.client.mobanimation;

import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.HumanoidAnimationController;
import com.zigythebird.playeranimcore.animation.layered.AnimationStack;
import com.zigythebird.playeranimcore.animation.layered.modifier.MirrorModifier;
import info.mudbourn.mmsrendercommon.mobanimation.MobAnimationLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.CrossbowItem;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;

// Mob Weapon Poses //
    final class MobWeaponPoses {
        private static final int FADE_TICKS = 5;
        private static final double WALKING_SPEED = 0.03;

        private record Request(
            Identifier id,
            Animation animation,
            boolean twoHanded
        ) {
        }

        // Channel //
            private static final class Channel {
                private final HumanoidAnimationController controller = MobAnimationState.controller();
                private final MirrorModifier mirror = new MirrorModifier();
                private boolean started;
                @Nullable
                private Identifier current;
                private boolean currentMirror;

                private Channel(
                    LivingEntity entity,
                    boolean bodyChannel
                ) {
                    mirror.enabled = false;
                    controller.addModifier(
                        mirror,
                        0
                    );
                    controller.setPostAnimationSetupConsumer(
                        bones -> {
                            List<String> disabled;

                            if (!bodyChannel) {
                                disabled = List.of(
                                    "head",
                                    "torso",
                                    "body",
                                    "right_arm",
                                    "left_arm",
                                    "right_leg",
                                    "left_leg"
                                );
                            } else if (entity.isPassenger() || entity.getPose() == Pose.SWIMMING) {
                                disabled = List.of(
                                    "right_item",
                                    "left_item",
                                    "right_leg",
                                    "left_leg"
                                );
                            } else {
                                disabled = List.of(
                                    "right_item",
                                    "left_item"
                                );
                            }

                            for (String bone : disabled) {
                                bones.apply(bone).setEnabled(false);
                            }
                        }
                    );
                }

                private void set(
                    @Nullable Request request,
                    boolean mirrored,
                    int fadeTicks
                ) {
                    Identifier id = request == null ? null : request.id();

                    if (started && Objects.equals(
                        id,
                        current
                    ) && (id == null || mirrored == currentMirror)) {
                        return;
                    }

                    started = true;
                    current = id;
                    currentMirror = mirrored;

                    if (request == null) {
                        MobAnimationState.fadeOut(
                            controller,
                            fadeTicks
                        );
                        return;
                    }

                    mirror.enabled = mirrored;
                    controller.replaceAnimationWithFade(
                        MobAnimationState.fade(fadeTicks),
                        request.animation()
                    );
                }
            }
        // END //

        private final LivingEntity entity;
        private final Channel mainBody;
        private final Channel mainItem;
        private final Channel offBody;
        private final Channel offItem;
        @Nullable
        private Request main;
        @Nullable
        private Request off;
        private double lastX = Double.NaN;
        private double lastZ = Double.NaN;

        MobWeaponPoses(
            LivingEntity entity,
            AnimationStack stack
        ) {
            this.entity = entity;
            this.mainBody = new Channel(
                entity,
                true
            );
            this.mainItem = new Channel(
                entity,
                false
            );
            this.offBody = new Channel(
                entity,
                true
            );
            this.offItem = new Channel(
                entity,
                false
            );

            int offPriority = MobAnimationLayer.OFF_HAND_POSE.priority();
            int mainPriority = MobAnimationLayer.POSE.priority();

            stack.addAnimLayer(
                offPriority - 1,
                offItem.controller
            );
            stack.addAnimLayer(
                offPriority,
                offBody.controller
            );
            stack.addAnimLayer(
                mainPriority - 1,
                mainItem.controller
            );
            stack.addAnimLayer(
                mainPriority,
                mainBody.controller
            );
        }

        static boolean handles(MobAnimationLayer layer) {
            return layer == MobAnimationLayer.POSE || layer == MobAnimationLayer.OFF_HAND_POSE;
        }

        void set(
            MobAnimationLayer layer,
            Identifier id,
            Animation animation,
            boolean twoHanded
        ) {
            Request request = new Request(
                id,
                animation,
                twoHanded
            );

            if (layer == MobAnimationLayer.POSE) {
                main = request;
            } else {
                off = request;
            }
        }

        void clear(
            MobAnimationLayer layer,
            int fadeTicks
        ) {
            if (layer == MobAnimationLayer.POSE) {
                main = null;
                mainBody.set(
                    null,
                    false,
                    fadeTicks
                );
                mainItem.set(
                    null,
                    false,
                    fadeTicks
                );
            } else {
                off = null;
                offBody.set(
                    null,
                    false,
                    fadeTicks
                );
                offItem.set(
                    null,
                    false,
                    fadeTicks
                );
            }
        }

        void tick(boolean casting) {
            double dx = entity.getX() - lastX;
            double dz = entity.getZ() - lastZ;
            boolean moved = dx * dx + dz * dz > WALKING_SPEED * WALKING_SPEED;

            lastX = entity.getX();
            lastZ = entity.getZ();

            if (main == null && off == null) {
                return;
            }

            boolean leftHanded = entity.getMainArm() == HumanoidArm.LEFT;

            if (casting || busy()) {
                for (Channel channel : List.of(
                    mainBody,
                    mainItem,
                    offBody,
                    offItem
                )) {
                    channel.set(
                        null,
                        leftHanded,
                        FADE_TICKS
                    );
                }

                return;
            }

            mainItem.set(
                main,
                leftHanded,
                FADE_TICKS
            );
            offItem.set(
                off,
                leftHanded,
                FADE_TICKS
            );

            boolean twoHanded = main != null && main.twoHanded();
            boolean walking = !entity.isDeadOrDying() && (entity.isSwimming() || moved);
            boolean itemsOnly = !twoHanded && (walking || entity.isCrouching());

            mainBody.set(
                itemsOnly ? null : main,
                leftHanded,
                FADE_TICKS
            );
            offBody.set(
                itemsOnly ? null : off,
                !leftHanded,
                FADE_TICKS
            );
        }

        private boolean busy() {
            return entity.isSwinging()
                || entity.isSwimming()
                || entity.isUsingItem()
                || entity.onClimbable()
                || entity.isFallFlying()
                || CrossbowItem.isCharged(entity.getMainHandItem());
        }
    }
// END //
