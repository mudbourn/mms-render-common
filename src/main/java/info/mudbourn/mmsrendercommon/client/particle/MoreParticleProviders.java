package info.mudbourn.mmsrendercommon.client.particle;

import info.mudbourn.mmsrendercommon.particle.MoreParticles;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;

// More Particle Providers //
    public final class MoreParticleProviders {
        private MoreParticleProviders() {
        }

        public static void register() {
            ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();

            registry.register(
                MoreParticles.FADING_MOTE,
                sprites -> (type, level, x, y, z, velocityX, velocityY, velocityZ, random) -> new FadingMoteParticle(
                    level,
                    x,
                    y,
                    z,
                    velocityX,
                    velocityY,
                    velocityZ,
                    sprites
                )
            );

            registry.register(
                MoreParticles.FLOATING_BUBBLE,
                sprites -> (type, level, x, y, z, velocityX, velocityY, velocityZ, random) -> new FloatingBubbleParticle(
                    level,
                    x,
                    y,
                    z,
                    velocityX,
                    velocityY,
                    velocityZ,
                    sprites
                )
            );

            registry.register(
                MoreParticles.POPUP,
                new PopupParticle.Factory()
            );

            registry.register(
                MoreParticles.SPELL_STOLEN_POPUP,
                new PopupParticle.Factory()
            );
        }
    }
// END //
