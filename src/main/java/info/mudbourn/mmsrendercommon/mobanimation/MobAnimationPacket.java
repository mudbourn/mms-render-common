package info.mudbourn.mmsrendercommon.mobanimation;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

// Mob Animation Packet //
    public record MobAnimationPacket(
        int entityId,
        @Nullable Identifier animationId,
        MobAnimationLayer layer,
        float speed,
        int fadeTicks,
        MobAnimationOptions.Mirror mirror,
        float length,
        float upswingRate,
        float upswingMultiplier,
        MobAnimationOptions.PoseStyle poseStyle
    ) implements CustomPacketPayload {
        public static final Type<MobAnimationPacket> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(
                "mrpg_lib",
                "mob_animation"
            )
        );

        public static final StreamCodec<FriendlyByteBuf, MobAnimationPacket> CODEC = CustomPacketPayload.codec(
            MobAnimationPacket::write,
            MobAnimationPacket::read
        );

        public boolean isStop() {
            return animationId == null;
        }

        @Override
        public Type<MobAnimationPacket> type() {
            return TYPE;
        }

        private void write(FriendlyByteBuf buffer) {
            buffer.writeVarInt(entityId);
            buffer.writeBoolean(animationId != null);

            if (animationId != null) {
                buffer.writeIdentifier(animationId);
            }

            buffer.writeEnum(layer);
            buffer.writeFloat(speed);
            buffer.writeVarInt(fadeTicks + 1);
            buffer.writeEnum(mirror);
            buffer.writeFloat(length);
            buffer.writeFloat(upswingRate);
            buffer.writeFloat(upswingMultiplier);
            buffer.writeEnum(poseStyle);
        }

        private static MobAnimationPacket read(FriendlyByteBuf buffer) {
            int entityId = buffer.readVarInt();
            Identifier animationId = buffer.readBoolean() ? buffer.readIdentifier() : null;
            MobAnimationLayer layer = buffer.readEnum(MobAnimationLayer.class);
            float speed = buffer.readFloat();
            int fadeTicks = buffer.readVarInt() - 1;
            MobAnimationOptions.Mirror mirror = buffer.readEnum(MobAnimationOptions.Mirror.class);
            float length = buffer.readFloat();
            float upswingRate = buffer.readFloat();
            float upswingMultiplier = buffer.readFloat();
            MobAnimationOptions.PoseStyle poseStyle = buffer.readEnum(MobAnimationOptions.PoseStyle.class);

            return new MobAnimationPacket(
                entityId,
                animationId,
                layer,
                speed,
                fadeTicks,
                mirror,
                length,
                upswingRate,
                upswingMultiplier,
                poseStyle
            );
        }
    }
// END //
