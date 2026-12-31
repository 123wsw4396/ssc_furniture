package ly.ssc_furniture.entity;

import ly.ssc_furniture.SSCFurniture;
import ly.ssc_furniture.compat.SscFormRecognition;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.List;

public class SeatEntity extends Entity {

    private static final double BASE_OFFSET = -0.4D;
    private static final Identifier ANUBIS_WOLF_3 =
            new Identifier("shape-shifter-curse", "anubis_wolf_3");

    private BlockPos seatPos;

    public SeatEntity(EntityType<? extends SeatEntity> type, World level) {
        super(type, level);
        this.noClip = true;
    }

    public SeatEntity(World level, BlockPos pos, double yOffset) {
        this(ModEntities.SEAT, level);
        this.seatPos = pos;
        this.setPosition(pos.getX() + 0.5, pos.getY() + yOffset, pos.getZ() + 0.5);
    }

    public BlockPos getSeatPos() {
        return seatPos;
    }

    @Override
    public double getMountedHeightOffset() {
        List<Entity> passengers = getPassengerList();
        if (!passengers.isEmpty() && passengers.get(0) instanceof PlayerEntity player) {
            Identifier formId = SscFormRecognition.getPlayerFormId(player);
            if (formId != null && formId.equals(ANUBIS_WOLF_3)) {
                return BASE_OFFSET + 0.2D;
            }
        }
        return BASE_OFFSET;
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;

        if (seatPos == null) {
            discard();
            return;
        }
        if (getPassengerList().isEmpty()) {
            discard();
            return;
        }
        BlockState state = getWorld().getBlockState(seatPos);
        if (!(state.getBlock() instanceof ly.ssc_furniture.block.FourLeggedCushionBlock)) {
            removeAllPassengers();
            discard();
        }
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound tag) {
        if (tag.contains("SeatX")) {
            this.seatPos = new BlockPos(tag.getInt("SeatX"), tag.getInt("SeatY"), tag.getInt("SeatZ"));
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound tag) {
        if (seatPos != null) {
            tag.putInt("SeatX", seatPos.getX());
            tag.putInt("SeatY", seatPos.getY());
            tag.putInt("SeatZ", seatPos.getZ());
        }
    }

    @Override
    public boolean shouldRender(double dist) {
        return false;
    }

    @Override
    public boolean canHit() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
