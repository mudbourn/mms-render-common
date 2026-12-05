package info.mudbourn.mmsrendercommon.client.armor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import info.mudbourn.mmsrendercommon.client.anim.GeoAnimationSpec;
import info.mudbourn.mmsrendercommon.client.geo.GeoTexture;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A geo armor definition, read from {@code assets/<ns>/geo_armor/<path>.json}.
 *
 * <pre>
 * {
 *   "geo": "armoryofdestiny:geo/armor/winged_vengeance.geo.json",
 *   "texture": "armoryofdestiny:textures/item/armor/winged_vengeance.png",
 *   "translucent": true,
 *   "dye_texture": "armoryofdestiny:textures/item/armor/winged_vengeance_overlay.png",
 *   "hidden_bones": ["armorCapeEpicFight"],
 *   "animations": "armoryofdestiny:animations/armor/winged_vengeance.animation.json",
 *   "idle": "idle",
 *   "states": [{"when": "q.is_flying", "animation": "flying"}],
 *   "transition_ticks": 20
 * }
 * </pre>
 * {@code slim_geo} and {@code slim_texture} replace the geo and texture on slim-armed players.
 * The textures are {@link GeoTexture}s, so a flipbook of frames is written as
 * {@code {"texture": ..., "frames": 4, "frame_ticks": 5}}. {@code emissive_texture} draws full
 * bright over the rest, {@code translucent} (default false) draws translucent rather than cutout,
 * {@code hidden_bones} lists bones left out along with everything under them, {@code keeps_hat}
 * (default false) leaves the wearer's hat layer showing under a helmet that barely covers the
 * head, and
 * {@code attachments} places registered attachments on bones. A {@code dye_texture} is drawn over
 * the base texture, tinted by the worn stack's {@code dyed_color}, and only while the stack has
 * one; the base texture then stays untinted, where without a {@code dye_texture} the dye tints
 * the base texture itself. The animation fields are those of {@link GeoAnimationSpec}.
 */
public record GeoArmorDefinition(Identifier geo,
                                 Optional<Identifier> slimGeo,
                                 GeoTexture texture,
                                 Optional<GeoTexture> slimTexture,
                                 Optional<GeoTexture> emissiveTexture,
                                 Optional<GeoTexture> dyeTexture,
                                 List<String> hiddenBones,
                                 boolean translucent,
                                 boolean keepsHat,
                                 Map<String, Identifier> attachments,
                                 GeoAnimationSpec animation) {

    public static final Codec<GeoArmorDefinition> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Identifier.CODEC.fieldOf("geo").forGetter(GeoArmorDefinition::geo),
                    Identifier.CODEC.optionalFieldOf("slim_geo").forGetter(GeoArmorDefinition::slimGeo),
                    GeoTexture.CODEC.fieldOf("texture").forGetter(GeoArmorDefinition::texture),
                    GeoTexture.CODEC.optionalFieldOf("slim_texture").forGetter(GeoArmorDefinition::slimTexture),
                    GeoTexture.CODEC.optionalFieldOf("emissive_texture").forGetter(GeoArmorDefinition::emissiveTexture),
                    GeoTexture.CODEC.optionalFieldOf("dye_texture").forGetter(GeoArmorDefinition::dyeTexture),
                    Codec.STRING.listOf().optionalFieldOf("hidden_bones", List.of())
                            .forGetter(GeoArmorDefinition::hiddenBones),
                    Codec.BOOL.optionalFieldOf("translucent", false).forGetter(GeoArmorDefinition::translucent),
                    Codec.BOOL.optionalFieldOf("keeps_hat", false).forGetter(GeoArmorDefinition::keepsHat),
                    Codec.unboundedMap(Codec.STRING, Identifier.CODEC)
                            .optionalFieldOf("attachments", Map.of())
                            .forGetter(GeoArmorDefinition::attachments),
                    GeoAnimationSpec.MAP_CODEC.forGetter(GeoArmorDefinition::animation)
            ).apply(instance, GeoArmorDefinition::new)
    );

    /** The geo for a wearer with slim arms or not. */
    public Identifier geo(boolean slim) {
        return slim ? this.slimGeo.orElse(this.geo) : this.geo;
    }

    /** The texture for a wearer with slim arms or not. */
    public GeoTexture texture(boolean slim) {
        return slim ? this.slimTexture.orElse(this.texture) : this.texture;
    }
}
