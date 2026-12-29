package info.mudbourn.mmsrendercommon.client.mobanimation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.zigythebird.playeranim.util.RenderUtil;
import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.HumanoidAnimationController;
import com.zigythebird.playeranimcore.animation.RawAnimation;
import com.zigythebird.playeranimcore.animation.layered.AnimationStack;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import com.zigythebird.playeranimcore.animation.layered.modifier.AbstractFadeModifier;
import com.zigythebird.playeranimcore.animation.layered.modifier.MirrorModifier;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import com.zigythebird.playeranimcore.easing.EasingType;
import com.zigythebird.playeranimcore.enums.PlayState;
import com.zigythebird.playeranimcore.molang.MolangLoader;
import info.mudbourn.mmsrendercommon.mobanimation.MobAnimationLayer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.util.EnumMap;

// Mob Animation State //
    public final class MobAnimationState {
        private static final float PIXELS_PER_BLOCK = 16.0F;
        private static final float BODY_PIVOT_HEIGHT = 0.75F;

        // Slot //
            static final class Slot {
                final HumanoidAnimationController controller = controller();
                final GearSpeedModifier speed = new GearSpeedModifier();
                final MirrorModifier mirror = new MirrorModifier();

                private Slot(LivingEntity entity) {
                    mirror.enabled = false;
                    controller.addModifier(
                        mirror,
                        0
                    );
                    controller.addModifier(
                        speed,
                        0
                    );
                    controller.setPostAnimationSetupConsumer(
                        bones -> {
                            bones.apply("torso").setEnabled(true);
                            bones.apply("head").rotXEnabled = false;

                            if (entity.isPassenger()) {
                                bones.apply("left_leg").setEnabled(false);
                                bones.apply("right_leg").setEnabled(false);
                            }
                        }
                    );
                }
            }
        // END //

        private final LivingEntity entity;
        private final AnimationStack stack = new AnimationStack();
        private final EnumMap<MobAnimationLayer, Slot> slots = new EnumMap<>(MobAnimationLayer.class);
        private final MobWeaponPoses weaponPoses;
        private float partialTick;
        private boolean dirty;

        public MobAnimationState(LivingEntity entity) {
            this.entity = entity;

            for (MobAnimationLayer layer : MobAnimationLayer.values()) {
                Slot slot = new Slot(entity);

                slots.put(
                    layer,
                    slot
                );
                stack.addAnimLayer(
                    layer.priority(),
                    slot.controller
                );
            }

            weaponPoses = new MobWeaponPoses(
                entity,
                stack
            );
        }

        static HumanoidAnimationController controller() {
            return new HumanoidAnimationController(
                (controller, data, setter) -> PlayState.STOP,
                MolangLoader::createNewEngine
            );
        }

        static void fadeOut(
            HumanoidAnimationController controller,
            int ticks
        ) {
            if (controller.isActive()) {
                controller.replaceAnimationWithFade(
                    fade(ticks),
                    RawAnimation.begin().thenWait(Math.max(
                        1,
                        ticks
                    ))
                );
            }
        }

        static AbstractFadeModifier fade(int ticks) {
            return AbstractFadeModifier.standardFadeIn(
                Math.max(
                    1,
                    ticks
                ),
                EasingType.EASE_IN_OUT_SINE
            );
        }

        Slot slot(MobAnimationLayer layer) {
            return slots.get(layer);
        }

        MobWeaponPoses weaponPoses() {
            return weaponPoses;
        }

        public void tick() {
            weaponPoses.tick(slot(MobAnimationLayer.CASTING).controller.isActive());
            stack.tick(data(0.0F));
        }

        public boolean isActive() {
            return stack.isActive();
        }

        public boolean needsRender() {
            return dirty || stack.isActive();
        }

        void markDirty() {
            dirty = true;
        }

        void markApplied() {
            dirty = stack.isActive();
        }

        void setPartialTick(float partialTick) {
            this.partialTick = partialTick;

            for (var layer : stack.getLayers()) {
                IAnimation animation = layer.right();

                if (animation.isActive()) {
                    animation.setupAnim(data(partialTick));
                }
            }
        }

        float partialTick() {
            return partialTick;
        }

        void pose(MobModelParts parts) {
            pose(
                "head",
                parts.head()
            );
            pose(
                "left_arm",
                parts.leftArm()
            );
            pose(
                "right_arm",
                parts.rightArm()
            );
            pose(
                "left_leg",
                parts.leftLeg()
            );
            pose(
                "right_leg",
                parts.rightLeg()
            );
            pose(
                "torso",
                parts.torso()
            );
        }

        void transformBody(PoseStack poses) {
            PlayerAnimBone body = bone("body");

            poses.translate(
                -body.position.x / PIXELS_PER_BLOCK,
                body.position.y / PIXELS_PER_BLOCK + BODY_PIVOT_HEIGHT,
                body.position.z / PIXELS_PER_BLOCK
            );
            poses.rotate(new Quaternionf().rotationZYX(
                body.rotation.z,
                -body.rotation.y,
                -body.rotation.x
            ));
            poses.scale(
                body.scale.x,
                body.scale.y,
                body.scale.z
            );
            poses.translate(
                0.0F,
                -BODY_PIVOT_HEIGHT,
                0.0F
            );
        }

        void transformHeldItem(
            HumanoidArm arm,
            PoseStack poses
        ) {
            PlayerAnimBone item = bone(arm == HumanoidArm.LEFT ? "left_item" : "right_item");

            poses.translate(
                item.position.x / PIXELS_PER_BLOCK,
                -item.position.y / PIXELS_PER_BLOCK,
                item.position.z / PIXELS_PER_BLOCK
            );
            poses.rotate(
                Axis.ZP,
                -item.rotation.y
            );
            poses.rotate(
                Axis.YP,
                -item.rotation.z
            );
            poses.rotate(
                Axis.XP,
                -item.rotation.x
            );
            poses.scale(
                item.scale.x,
                item.scale.y,
                item.scale.z
            );
        }

        private void pose(
            String name,
            ModelPart part
        ) {
            PlayerAnimBone bone = RenderUtil.copyVanillaPart(
                part,
                new PlayerAnimBone(name)
            );

            stack.get3DTransform(bone);
            RenderUtil.translatePartToBone(
                part,
                bone,
                part.getInitialPose()
            );
        }

        private PlayerAnimBone bone(String name) {
            PlayerAnimBone bone = new PlayerAnimBone(name);

            bone.setToInitialPose();
            stack.get3DTransform(bone);

            return bone;
        }

        private AnimationData data(float partialTick) {
            Vec3 velocity = entity.getDeltaMovement();

            return new AnimationData(
                (float) ((Math.abs(velocity.x) + Math.abs(velocity.z)) / 2.0),
                partialTick,
                false
            );
        }
    }
// END //
