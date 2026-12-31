package ly.ssc_furniture.client.renderer;

import ly.ssc_furniture.block.DigestionWebBoxBlockEntity;
import ly.ssc_furniture.client.model.DigestionWebBoxModel;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class DigestionWebBoxRenderer extends GeoBlockRenderer<DigestionWebBoxBlockEntity> {

    public DigestionWebBoxRenderer(BlockEntityRendererFactory.Context context) {
        super(new DigestionWebBoxModel());
    }
}
