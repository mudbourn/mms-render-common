package info.mudbourn.mmsrendercommon.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

// Fading Mote Particle //
    public final class FadingMoteParticle extends SingleQuadParticle {
        private static final float FADE_IN = 0.2F;
        private static final float FADE_OUT = 0.5F;

        private final float baseSize;
        private final SpriteSet sprites;

        public FadingMoteParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ,
            SpriteSet sprites
        ) {
            super(
                level,
                x,
                y,
                z,
                sprites.first()
            );
            this.sprites = sprites;
            xd = velocityX;
            yd = velocityY;
            zd = velocityZ;
            friction = 0.98F;
            gravity = 0.0F;
            hasPhysics = false;
            lifetime = 40 + random.nextInt(30);
            baseSize = 0.08F + random.nextFloat() * 0.05F;
            quadSize = baseSize;
            alpha = 0.0F;
            setSpriteFromAge(sprites);
        }

        @Override
        public void tick() {
            super.tick();

            if (!removed) {
                setSpriteFromAge(sprites);
            }

            float progress = (float) age / (float) lifetime;
            float fadeIn = Mth.clamp(
                progress / FADE_IN,
                0.0F,
                1.0F
            );
            float fadeOut = Mth.clamp(
                (1.0F - progress) / FADE_OUT,
                0.0F,
                1.0F
            );
            alpha = fadeIn * fadeOut;
            quadSize = baseSize * (0.6F + 0.4F * fadeIn);
        }

        @Override
        protected int getLightCoords(float partialTick) {
            return LightCoordsUtil.FULL_BRIGHT;
        }

        @Override
        protected Layer getLayer() {
            return Layer.TRANSLUCENT;
        }
    }
// END //
