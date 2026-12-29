package info.mudbourn.mmsrendercommon.client.mobanimation;

import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.layered.modifier.SpeedModifier;

import java.util.List;

// Gear Speed Modifier //
    public class GearSpeedModifier extends SpeedModifier {
        public record Gear(
            float time,
            float speed
        ) {
        }

        private float elapsed;
        private List<Gear> gears = List.of();

        public GearSpeedModifier() {
            super(1.0F);
        }

        public void set(
            float speed,
            List<Gear> gears
        ) {
            this.speed = speed;
            this.gears = gears;
            this.elapsed = 0;
        }

        @Override
        public void tick(AnimationData data) {
            super.tick(data);
            elapsed += 1;
        }

        @Override
        public void setupAnim(AnimationData data) {
            float time = elapsed + data.getPartialTick();

            for (Gear gear : gears) {
                if (time > gear.time()) {
                    speed = gear.speed();
                }
            }

            super.setupAnim(data);
        }
    }
// END //
