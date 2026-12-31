package ly.ssc_furniture.client.render.bathtub;

import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class BathtubSleepAxolotl2HumanGeoModel extends GeoModel<BathtubSleepAxolotl2HumanAnimatable> {

    private static final Identifier MODEL =
            new Identifier("ssc_furniture", "geo/form_axolotl_2_bathtub_sleep_human.geo.json");
    // texture 浼氬湪娓叉煋鏃堕€氳繃 RenderType 鎸囧畾 (鐜╁ skin 鎴?ssc_base_skin), 杩欓噷杩斿洖鍗犱綅
    private static final Identifier FALLBACK_TEXTURE =
            new Identifier("shape-shifter-curse",
                    "textures/entity/base_player/ssc_base_skin.png");

    @Override
    public Identifier getModelResource(BathtubSleepAxolotl2HumanAnimatable animatable) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(BathtubSleepAxolotl2HumanAnimatable animatable) {
        return FALLBACK_TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(BathtubSleepAxolotl2HumanAnimatable animatable) {
        return null;
    }
}
