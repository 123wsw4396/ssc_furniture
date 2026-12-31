package ly.ssc_furniture.client.render.bathtub;

import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class BathtubSleepAxolotl2FormGeoModel extends GeoModel<BathtubSleepAxolotl2FormAnimatable> {

    private static final Identifier MODEL =
            new Identifier("ssc_furniture", "geo/form_axolotl_2_bathtub_sleep_form.geo.json");
    private static final Identifier TEXTURE =
            new Identifier("ssc_furniture", "textures/entity/form_axolotl_2_bathtub_sleep.png");

    @Override
    public Identifier getModelResource(BathtubSleepAxolotl2FormAnimatable animatable) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(BathtubSleepAxolotl2FormAnimatable animatable) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(BathtubSleepAxolotl2FormAnimatable animatable) {
        return null;
    }
}
