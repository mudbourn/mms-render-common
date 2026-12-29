package info.mudbourn.mmsrendercommon.particle;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

// More Particles //
    public final class MoreParticles {
        public static final SimpleParticleType FADING_MOTE = FabricParticleTypes.simple(false);
        public static final SimpleParticleType FLOATING_BUBBLE = FabricParticleTypes.simple(false);
        public static final ParticleType<PopupParticleEffect> POPUP = popup();
        public static final ParticleType<PopupParticleEffect> SPELL_STOLEN_POPUP = popup();

        private MoreParticles() {
        }

        public static void register() {
            register(
                "fading_mote",
                FADING_MOTE
            );
            register(
                "floating_bubble",
                FLOATING_BUBBLE
            );
            register(
                "popup",
                POPUP
            );
            register(
                "spell_stolen_popup",
                SPELL_STOLEN_POPUP
            );
        }

        private static ParticleType<PopupParticleEffect> popup() {
            return FabricParticleTypes.complex(
                false,
                PopupParticleEffect::createCodec,
                PopupParticleEffect::createPacketCodec
            );
        }

        private static void register(
            String name,
            ParticleType<?> type
        ) {
            Registry.register(
                BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(
                    "mrpg_lib",
                    name
                ),
                type
            );
        }
    }
// END //
