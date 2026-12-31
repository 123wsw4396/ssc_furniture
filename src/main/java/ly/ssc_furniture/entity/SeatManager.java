package ly.ssc_furniture.entity;

import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public final class SeatManager {

    private SeatManager() {}

    public static boolean isOccupied(World level, BlockPos pos) {
        Box box = new Box(pos).expand(0.5D);
        List<SeatEntity> seats = level.getEntitiesByClass(SeatEntity.class, box,
                e -> pos.equals(e.getSeatPos()) && !e.getPassengerList().isEmpty());
        return !seats.isEmpty();
    }

    public static boolean trySit(World level, BlockPos pos, PlayerEntity player, double yOffset, float yaw) {
        if (level.isClient) return true;
        if (player.hasVehicle()) return false;
        if (isOccupied(level, pos)) return false;

        SeatEntity seat = new SeatEntity(level, pos, yOffset);
        seat.setYaw(yaw);
        seat.setHeadYaw(yaw);
        ((ServerWorld) level).spawnEntity(seat);
        player.startRiding(seat, true);
        return true;
    }

    public static void ejectAt(World level, BlockPos pos) {
        if (level.isClient) return;
        Box box = new Box(pos).expand(0.5D);
        for (SeatEntity seat : level.getEntitiesByClass(SeatEntity.class, box,
                e -> pos.equals(e.getSeatPos()))) {
            seat.removeAllPassengers();
            seat.discard();
        }
    }
}
