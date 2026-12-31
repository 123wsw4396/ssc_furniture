package ly.ssc_furniture.client.anim;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;

public class HangState {

    private static final Set<UUID> hangingPlayers = new HashSet<>();

    public static void setHanging(PlayerEntity player, boolean hanging) {
        if (player == null) return;
        UUID id = player.getUuid();
        if (hanging) hangingPlayers.add(id);
        else hangingPlayers.remove(id);
    }

    public static boolean isHanging(PlayerEntity player) {
        if (player == null) return false;
        return hangingPlayers.contains(player.getUuid());
    }
}
