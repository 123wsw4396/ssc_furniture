package ly.ssc_furniture.block;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;

public class BathtubBedBlockEntity extends BlockEntity {
    public BathtubBedBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.BATHTUB_BED_BLOCK_ENTITY, pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModBlocks.BATHTUB_BED_BLOCK_ENTITY;
    }
}
