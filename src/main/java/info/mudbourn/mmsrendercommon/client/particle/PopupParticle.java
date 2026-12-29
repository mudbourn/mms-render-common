package info.mudbourn.mmsrendercommon.client.particle;

import info.mudbourn.mmsrendercommon.particle.PopupParticleEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;


// Popup Particle //
    public final class PopupParticle extends SingleQuadParticle {
        private static final int POP_UP_TICKS = 8;
        private static final int STAY_TICKS = 40;
        private static final int SHRINK_TICKS = 6;
        private static final float BASE_SIZE = 0.5F;
        private static final float MAX_SIZE = 0.55F;

        private final int entityId;
        private Identifier texture;
        private float minU = 0.0F;
        private float maxU = 1.0F;
        private float minV = 0.0F;
        private float maxV = 1.0F;

        private PopupParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            PopupParticleEffect effect
        ) {
            super(
                level,
                x,
                y,
                z,
                null
            );
            entityId = effect.entityId;
            lifetime = POP_UP_TICKS + STAY_TICKS + SHRINK_TICKS;
            quadSize = 0.0F;
            hasPhysics = false;

            if (effect.isSpell) {
                texture = Identifier.fromNamespaceAndPath(
                    effect.iconId.getNamespace(),
                    "textures/spell/" + effect.iconId.getPath() + ".png"
                );
            } else {
                useEffectSprite(effect.iconId);
            }
        }

        private void useEffectSprite(Identifier effectId) {
            Holder<MobEffect> effect = BuiltInRegistries.MOB_EFFECT.get(effectId).orElseThrow();
            TextureAtlasSprite icon = Minecraft.getInstance()
                .getAtlasManager()
                .getAtlasOrThrow(AtlasIds.GUI)
                .getSprite(Hud.getMobEffectSprite(effect));
            texture = icon.atlasLocation();
            minU = icon.getU0();
            maxU = icon.getU1();
            minV = icon.getV0();
            maxV = icon.getV1();
        }

        @Override
        public void tick() {
            xo = x;
            yo = y;
            zo = z;

            Entity entity = level.getEntity(entityId);

            if (entity == null) {
                remove();
                return;
            }

            float offset = 0.5F;

            if (age < POP_UP_TICKS) {
                float progress = (float) age / POP_UP_TICKS;
                offset = progress * 0.5F;
                quadSize = BASE_SIZE * progress;
            } else if (age < POP_UP_TICKS + STAY_TICKS) {
                float progress = (float) (age - POP_UP_TICKS) / STAY_TICKS;
                quadSize = BASE_SIZE + (MAX_SIZE - BASE_SIZE) * progress;
            } else {
                float progress = (float) (age - POP_UP_TICKS - STAY_TICKS) / SHRINK_TICKS;
                quadSize = MAX_SIZE * (1.0F - progress);
                alpha = 1.0F - progress;
            }

            setPos(
                entity.getX(),
                entity.getY() + entity.getBbHeight() + 0.3 + offset,
                entity.getZ()
            );
            age++;

            if (age >= lifetime) {
                remove();
            }
        }

        @Override
        protected float getU0() {
            return minU;
        }

        @Override
        protected float getU1() {
            return maxU;
        }

        @Override
        protected float getV0() {
            return minV;
        }

        @Override
        protected float getV1() {
            return maxV;
        }

        @Override
        protected Layer getLayer() {
            return new Layer(
                true,
                texture,
                RenderPipelines.TRANSLUCENT_PARTICLE,
                RenderPipelines.OIT_PARTICLE
            );
        }

        public static final class Factory implements ParticleProvider<PopupParticleEffect> {
            @Override
            public Particle createParticle(
                PopupParticleEffect effect,
                ClientLevel level,
                double x,
                double y,
                double z,
                double velocityX,
                double velocityY,
                double velocityZ,
                RandomSource random
            ) {
                if (!effect.isSpell && !BuiltInRegistries.MOB_EFFECT.containsKey(effect.iconId)) {
                    return null;
                }

                return new PopupParticle(
                    level,
                    x,
                    y,
                    z,
                    effect
                );
            }
        }
    }
// END //
