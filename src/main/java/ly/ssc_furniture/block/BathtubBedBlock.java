package ly.ssc_furniture.block;

import ly.ssc_furniture.util.FormRequirement;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class BathtubBedBlock extends BedBlock {

    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;
    private static final VoxelShape HEAD_SHAPE = VoxelShapes.union(
        Block.createCuboidShape(0, 0, 0, 16, 1, 16),
        Block.createCuboidShape(0, 0, 15, 3, 14, 16),
        Block.createCuboidShape(0, 0, 0, 1, 14, 15),
        Block.createCuboidShape(1, 0, 8, 15, 3, 15),
        Block.createCuboidShape(3, 0, 15, 13, 13, 16),
        Block.createCuboidShape(13, 0, 15, 16, 14, 16),
        Block.createCuboidShape(15, 0, 0, 16, 14, 15)
    );
    private static final VoxelShape FOOT_SHAPE = VoxelShapes.union(
        Block.createCuboidShape(0, 0, 0, 16, 1, 16),
        Block.createCuboidShape(0, 0, 1, 16, 14, 2),
        Block.createCuboidShape(0, 0, 0, 1, 14, 16),
        Block.createCuboidShape(10, 4, 0, 14, 6, 1),
        Block.createCuboidShape(10, 2, 0, 12, 5, 1),
        Block.createCuboidShape(9, 4, 0, 12, 7, 1),
        Block.createCuboidShape(5, 6, 0, 11, 9, 1),
        Block.createCuboidShape(4, 9, 0, 10, 11, 1),
        Block.createCuboidShape(4, 11, 0, 8, 12, 1),
        Block.createCuboidShape(6, 5, 0, 8, 6, 1),
        Block.createCuboidShape(12, 3, 0, 13, 4, 1),
        Block.createCuboidShape(15, 0, 0, 16, 14, 16)
    );

    public BathtubBedBlock(Settings properties) {
        super(DyeColor.WHITE, properties);
        this.setDefaultState(this.stateManager.getDefaultState()
                .with(FACING, Direction.NORTH)
                .with(PART, BedPart.FOOT)
                .with(OCCUPIED, false)
                .with(WATERLOGGED, true));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, OCCUPIED, WATERLOGGED);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public void onLandedUpon(World level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        entity.handleFallDamage(fallDistance, 0.0F, level.getDamageSources().fall());
    }

    @Override
    public void onEntityLand(BlockView level, Entity entity) {
    }

    @Override
    public ActionResult onUse(BlockState state, World level, BlockPos pos,
                                  PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!level.isClient) {
            ItemStack itemStack = player.getStackInHand(hand);
            if (itemStack.isOf(Items.BUCKET)) {
                itemStack.decrement(1);
                ItemStack waterBucket = new ItemStack(Items.WATER_BUCKET);
                if (itemStack.isEmpty()) {
                    player.setStackInHand(hand, waterBucket);
                } else if (!player.getInventory().insertStack(waterBucket)) {
                    player.dropItem(waterBucket, false);
                }
                level.playSound(null, pos, SoundEvents.ITEM_BUCKET_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
                return ActionResult.SUCCESS;
            }

            if (state.get(PART) != BedPart.HEAD) {
                BlockPos headPos = pos.offset(state.get(FACING));
                BlockState headState = level.getBlockState(headPos);
                if (headState.isOf(this)) {
                    return onUse(headState, level, headPos, player, hand, hit);
                }
                player.sendMessage(
                    Text.translatable("block.ssc_furniture.bathtub_bed.missing"), true);
                return ActionResult.FAIL;
            }

            if (state.get(OCCUPIED)) {
                player.sendMessage(
                    Text.translatable("block.minecraft.bed.occupied"), true);
                return ActionResult.FAIL;
            }

            if (!FormRequirement.isAxolotlTier1OrAbove(player)) {
                player.sendMessage(
                    Text.translatable("block.ssc_furniture.water_form_required"), true);
                return ActionResult.FAIL;
            }

            var result = player.trySleep(pos);
            result.ifLeft(reason -> {
                if (reason.getMessage() != null) {
                    player.sendMessage(reason.getMessage(), true);
                }
            });
            return ActionResult.SUCCESS;
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView level, BlockPos pos, ShapeContext context) {
        return rotateShape(state.get(PART) == BedPart.FOOT ? FOOT_SHAPE : HEAD_SHAPE,
                          state.get(FACING).getOpposite());
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView level, BlockPos pos, ShapeContext context) {
        return rotateShape(state.get(PART) == BedPart.FOOT ? FOOT_SHAPE : HEAD_SHAPE,
                          state.get(FACING).getOpposite());
    }

    private static VoxelShape rotateShape(VoxelShape shape, Direction facing) {
        if (facing == Direction.NORTH) return shape;
        VoxelShape[] out = {VoxelShapes.empty()};
        shape.forEachBox((x1, y1, z1, x2, y2, z2) -> {
            VoxelShape part = switch (facing) {
                case SOUTH -> VoxelShapes.cuboid(1 - x2, y1, 1 - z2, 1 - x1, y2, 1 - z1);
                case EAST  -> VoxelShapes.cuboid(1 - z2, y1, x1, 1 - z1, y2, x2);
                case WEST  -> VoxelShapes.cuboid(z1, y1, 1 - x2, z2, y2, 1 - x1);
                default -> VoxelShapes.cuboid(x1, y1, z1, x2, y2, z2);
            };
            out[0] = VoxelShapes.union(out[0], part);
        });
        return out[0];
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new BathtubBedBlockEntity(pos, state);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
}
