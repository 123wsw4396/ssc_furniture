package ly.ssc_furniture.block;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;

public class WaterbedBlockEntity extends BlockEntity {
    public WaterbedBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.WATERBED_BLOCK_ENTITY, pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModBlocks.WATERBED_BLOCK_ENTITY;
    }
}
