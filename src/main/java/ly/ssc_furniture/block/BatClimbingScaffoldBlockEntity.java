package ly.ssc_furniture.block;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

public class BatClimbingScaffoldBlockEntity extends BlockEntity {
    public BatClimbingScaffoldBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.BAT_CLIMBING_SCAFFOLD_BE, pos, state);
    }
}
