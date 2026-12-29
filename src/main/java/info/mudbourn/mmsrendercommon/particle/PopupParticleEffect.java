package info.mudbourn.mmsrendercommon.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

// Popup Particle Effect //
    public final class PopupParticleEffect implements ParticleOptions {
        private final ParticleType<PopupParticleEffect> type;
        public final Identifier iconId;
        public final boolean isSpell;
        public final int entityId;

        public PopupParticleEffect(
            ParticleType<PopupParticleEffect> type,
            Identifier iconId,
            boolean isSpell,
            int entityId
        ) {
            this.type = type;
            this.iconId = iconId;
            this.isSpell = isSpell;
            this.entityId = entityId;
        }

        @Override
        public ParticleType<PopupParticleEffect> getType() {
            return type;
        }

        public static MapCodec<PopupParticleEffect> createCodec(ParticleType<PopupParticleEffect> type) {
            return RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                    Identifier.CODEC.fieldOf("icon").forGetter(effect -> effect.iconId),
                    Codec.BOOL.fieldOf("is_spell").forGetter(effect -> effect.isSpell),
                    Codec.INT.fieldOf("entity").forGetter(effect -> effect.entityId)
                ).apply(
                    instance,
                    (iconId, isSpell, entityId) -> new PopupParticleEffect(
                        type,
                        iconId,
                        isSpell,
                        entityId
                    )
                )
            );
        }

        public static StreamCodec<RegistryFriendlyByteBuf, PopupParticleEffect> createPacketCodec(
            ParticleType<PopupParticleEffect> type
        ) {
            return StreamCodec.composite(
                Identifier.STREAM_CODEC,
                effect -> effect.iconId,
                ByteBufCodecs.BOOL,
                effect -> effect.isSpell,
                ByteBufCodecs.VAR_INT,
                effect -> effect.entityId,
                (iconId, isSpell, entityId) -> new PopupParticleEffect(
                    type,
                    iconId,
                    isSpell,
                    entityId
                )
            );
        }
    }
// END //
