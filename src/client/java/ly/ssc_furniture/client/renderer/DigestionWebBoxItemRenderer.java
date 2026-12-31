package ly.ssc_furniture.client.renderer;

import ly.ssc_furniture.block.DigestionWebBoxBlock;
import ly.ssc_furniture.block.DigestionWebBoxBlockEntity;
import ly.ssc_furniture.block.ModBlocks;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class DigestionWebBoxItemRenderer implements BuiltinItemRendererRegistry.DynamicItemRenderer {

    private DigestionWebBoxBlockEntity dummy;

    @Override
    public void render(ItemStack stack, ModelTransformationMode mode, MatrixStack pose,
                       VertexConsumerProvider buffers, int light, int overlay) {
        if (dummy == null) {
            dummy = new DigestionWebBoxBlockEntity(
                    BlockPos.ORIGIN,
                    ModBlocks.DIGESTION_WEB_BOX.getDefaultState()
                            .with(DigestionWebBoxBlock.FACING, Direction.SOUTH));
        }
        MinecraftClient.getInstance().getBlockEntityRenderDispatcher()
                .renderEntity(dummy, pose, buffers, light, overlay);
    }
}
