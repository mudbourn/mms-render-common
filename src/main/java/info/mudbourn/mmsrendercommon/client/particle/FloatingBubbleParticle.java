package info.mudbourn.mmsrendercommon.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

// Floating Bubble Particle //
    public final class FloatingBubbleParticle extends SingleQuadParticle {
        private static final float FADE_OUT = 0.25F;

        private final SpriteSet sprites;

        public FloatingBubbleParticle(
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
            yd = velocityY + 0.004;
            zd = velocityZ;
            friction = 0.94F;
            gravity = -0.015F;
            hasPhysics = true;
            lifetime = 30 + random.nextInt(20);
            quadSize = 0.1F + random.nextFloat() * 0.08F;
            setSpriteFromAge(sprites);
        }

        @Override
        public void tick() {
            super.tick();

            if (removed) {
                return;
            }

            setSpriteFromAge(sprites);

            float progress = (float) age / (float) lifetime;
            alpha = Mth.clamp(
                (1.0F - progress) / FADE_OUT,
                0.0F,
                1.0F
            );
            xd += (random.nextFloat() - 0.5F) * 0.004F;
            zd += (random.nextFloat() - 0.5F) * 0.004F;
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
