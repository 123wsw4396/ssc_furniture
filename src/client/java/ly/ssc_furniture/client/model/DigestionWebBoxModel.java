package ly.ssc_furniture.client.model;

import ly.ssc_furniture.SSCFurniture;
import ly.ssc_furniture.block.DigestionWebBoxBlockEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

 public class DigestionWebBoxModel extends GeoModel<DigestionWebBoxBlockEntity> {

    private static final Identifier MODEL =
            new Identifier(SSCFurniture.MOD_ID, "geo/digestion_web_box.geo.json");
    private static final Identifier TEXTURE =
            new Identifier(SSCFurniture.MOD_ID, "textures/block/digestion_web_box.png");
    private static final Identifier ANIMATION =
            new Identifier(SSCFurniture.MOD_ID, "animations/digestion_web_box.animation.json");

    @Override
    public Identifier getModelResource(DigestionWebBoxBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(DigestionWebBoxBlockEntity animatable) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(DigestionWebBoxBlockEntity animatable) {
        return ANIMATION;
    }
}
