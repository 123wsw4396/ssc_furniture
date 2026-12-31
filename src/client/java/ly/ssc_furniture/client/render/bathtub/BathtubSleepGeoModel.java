package ly.ssc_furniture.client.render.bathtub;

import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class BathtubSleepGeoModel extends GeoModel<BathtubSleepAnimatable> {

    private static final Identifier MODEL =
            new Identifier("ssc_furniture", "geo/form_axolotl_3_bathtub_sleep.geo.json");
    private static final Identifier TEXTURE =
            new Identifier("ssc_furniture", "textures/entity/form_axolotl_3_bathtub_sleep.png");

    @Override
    public Identifier getModelResource(BathtubSleepAnimatable animatable) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(BathtubSleepAnimatable animatable) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(BathtubSleepAnimatable animatable) {
        return null;
    }
}
