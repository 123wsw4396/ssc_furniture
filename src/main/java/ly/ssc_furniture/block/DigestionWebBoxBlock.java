package ly.ssc_furniture.block;

import ly.ssc_furniture.SSCFurniture;
import ly.ssc_furniture.compat.SscFormRecognition;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.state.StateManager;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;

public class DigestionWebBoxBlock extends BlockWithEntity {

    public static final net.minecraft.state.property.DirectionProperty FACING =
            HorizontalFacingBlock.FACING;

    private static final VoxelShape SHAPE_NORTH = buildShapeNorth();
    private static final EnumMap<Direction, VoxelShape> SHAPES_BY_DIR = new EnumMap<>(Direction.class);

    static {
        SHAPES_BY_DIR.put(Direction.NORTH, SHAPE_NORTH);
        SHAPES_BY_DIR.put(Direction.SOUTH, rotateShape(SHAPE_NORTH, BlockRotation.CLOCKWISE_180));
        SHAPES_BY_DIR.put(Direction.EAST, rotateShape(SHAPE_NORTH, BlockRotation.CLOCKWISE_90));
        SHAPES_BY_DIR.put(Direction.WEST, rotateShape(SHAPE_NORTH, BlockRotation.COUNTERCLOCKWISE_90));
    }

    public DigestionWebBoxBlock(Settings properties) {
        super(properties);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rot) {
        return state.with(FACING, rot.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView level, BlockPos pos, ShapeContext ctx) {
        return SHAPES_BY_DIR.getOrDefault(state.get(FACING), SHAPE_NORTH);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView level, BlockPos pos, ShapeContext ctx) {
        return SHAPES_BY_DIR.getOrDefault(state.get(FACING), SHAPE_NORTH);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new DigestionWebBoxBlockEntity(pos, state);
    }

    @Override
    public ActionResult onUse(BlockState state, World level, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        SscFormRecognition.SpiderFormInfo info = SscFormRecognition.getSpiderFormInfo(player);
        if (info == null || info.tier < 2) {
            if (!level.isClient) {
                player.sendMessage(
                        Text.translatable("block.ssc_furniture.digestion_web_box.too_dirty")
                                .formatted(Formatting.RED),
                        true);
            }
            return ActionResult.SUCCESS;
        }
        if (level.isClient) return ActionResult.SUCCESS;
        NamedScreenHandlerFactory provider = state.createScreenHandlerFactory(level, pos);
        if (provider != null) {
            player.openHandledScreen(provider);
        }
        return ActionResult.CONSUME;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World level, BlockState state, BlockEntityType<T> type) {
        if (level.isClient) return null;
        return checkType(type, ModBlocks.DIGESTION_WEB_BOX_BE,
                (l, p, s, be) -> DigestionWebBoxBlockEntity.serverTick(l, p, s, be));
    }

    @Override
    public NamedScreenHandlerFactory createScreenHandlerFactory(BlockState state, World level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof DigestionWebBoxBlockEntity box ? box : null;
    }

    @Override
    public boolean onSyncedBlockEvent(BlockState state, World level, BlockPos pos, int id, int param) {
        BlockEntity be = level.getBlockEntity(pos);
        return be != null && be.onSyncedBlockEvent(id, param);
    }

    @Override
    public void onStateReplaced(BlockState state, World level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof DigestionWebBoxBlockEntity box) {
                net.minecraft.util.ItemScatterer.spawn(level, pos, box);
                level.updateComparators(pos, this);
            }
        }
        super.onStateReplaced(state, level, pos, newState, moved);
    }

    @Override
    public boolean hasComparatorOutput(BlockState state) {
        return true;
    }

    @Override
    public int getComparatorOutput(BlockState state, World level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof DigestionWebBoxBlockEntity box) {
            return net.minecraft.screen.ScreenHandler.calculateComparatorOutput((net.minecraft.inventory.Inventory) box);
        }
        return 0;
    }

    private static VoxelShape buildShapeNorth() {
        VoxelShape s = VoxelShapes.empty();
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.0625, 0, 0.0625, 0.5, 0.125, 0.1875), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.5, 0, 0.0625, 0.9375, 0.125, 0.1875), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.0625, 0, 0.1875, 0.5, 0.125, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.5, 0, 0.1875, 0.9375, 0.125, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.0625, 0.125, 0.0625, 0.1875, 0.25, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.1875, 0.125, 0.0625, 0.5, 0.625, 0.1875), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.5, 0.125, 0.0625, 0.8125, 0.625, 0.1875), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.0625, 0.4375, 0.0625, 0.125, 0.5, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.0625, 0.3125, 0.0625, 0.125, 0.375, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.8125, 0.375, 0.0625, 0.875, 0.5, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.875, 0.4375, 0.0625, 0.9375, 0.5, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.1875, 0.125, 0.8125, 0.5, 0.625, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.5, 0.125, 0.8125, 0.8125, 0.625, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.07103562499999999, 0.625, 0.04632124999999998, 0.508535625, 0.6875, 0.92132125), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.508535625, 0.625, 0.04632124999999998, 0.9460356249999999, 0.6875, 0.92132125), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.8125, 0.5, 0.0625, 0.875, 0.625, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.8125, 0.125, 0.0625, 0.9375, 0.375, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.125, 0.25, 0.0625, 0.1875, 0.375, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.875, 0.5625, 0.0625, 0.9375, 0.625, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.0625, 0.5625, 0.0625, 0.1875, 0.625, 0.9375), BooleanBiFunction.OR);
        s = VoxelShapes.combineAndSimplify(s, VoxelShapes.cuboid(0.125, 0.375, 0.0625, 0.1875, 0.5625, 0.9375), BooleanBiFunction.OR);
        return s;
    }

    private static VoxelShape rotateShape(VoxelShape base, BlockRotation rot) {
        VoxelShape[] buffer = new VoxelShape[]{ base, VoxelShapes.empty() };
        int times = switch (rot) {
            case CLOCKWISE_90 -> 1;
            case CLOCKWISE_180 -> 2;
            case COUNTERCLOCKWISE_90 -> 3;
            default -> 0;
        };
        for (int i = 0; i < times; i++) {
            buffer[0].forEachBox((minX, minY, minZ, maxX, maxY, maxZ) ->
                    buffer[1] = VoxelShapes.union(buffer[1], VoxelShapes.cuboid(1 - maxZ, minY, minX, 1 - minZ, maxY, maxX)));
            buffer[0] = buffer[1];
            buffer[1] = VoxelShapes.empty();
        }
        return buffer[0];
    }
}
