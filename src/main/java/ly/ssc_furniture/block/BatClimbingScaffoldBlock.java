package ly.ssc_furniture.block;

import ly.ssc_furniture.util.FormRequirement;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class BatClimbingScaffoldBlock extends BlockWithEntity {

    // 只允许贴在方块底面 (天花板下表面) -> 无 FACING 属性, 单一模型
    // 从 Bat_ClimbingScaffold.txt 转换而来 (单位 1/16)
    private static final VoxelShape SHAPE = VoxelShapes.union(
            Block.createCuboidShape(7, 8, 0, 8, 9, 16),
            Block.createCuboidShape(7, 14, 0, 10, 16, 16),
            Block.createCuboidShape(7, 9, 15, 8, 14, 16),
            Block.createCuboidShape(7, 9, 0, 8, 14, 1),
            Block.createCuboidShape(7, 12, 1, 8, 13, 15)
    );

    public BatClimbingScaffoldBlock(Settings properties) {
        super(properties);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        // 只允许玩家点击方块底面 (clickedFace = DOWN) 来放置
        if (ctx.getSide() != Direction.DOWN) return null;
        return this.getDefaultState();
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView level, BlockPos pos) {
        // 需要头顶方块支撑
        BlockPos supportPos = pos.up();
        return level.getBlockState(supportPos).isSideSolidFullSquare(level, supportPos, Direction.DOWN);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView level, BlockPos pos, ShapeContext ctx) {
        return SHAPE;
    }

    @Override
    public ActionResult onUse(BlockState state, World level, BlockPos pos,
                                  PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (level.isClient) return ActionResult.SUCCESS;

        if (!FormRequirement.isBatTier3OrAbove(player)) {
            player.sendMessage(
                    Text.translatable("block.ssc_furniture.bat_climbing_scaffold.not_bat"), true);
            return ActionResult.FAIL;
        }

        if (!(player instanceof ServerPlayerEntity serverPlayer)) return ActionResult.SUCCESS;

        var result = player.trySleep(pos);
        result.ifLeft(reason -> {
            Text msg = reason.getMessage();
            if (msg != null) {
                player.sendMessage(msg, true);
            } else {
                player.sendMessage(
                        Text.translatable("block.ssc_furniture.bat_climbing_scaffold.cannot_sleep"), true);
            }
        });
        return ActionResult.SUCCESS;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new BatClimbingScaffoldBlockEntity(pos, state);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
}
