package ly.ssc_furniture.compat;

import net.minecraft.entity.player.PlayerEntity;
import net.onixary.shapeShifterCurseFabric.mana.ManaUtils;

/**
 * SSC 蛛丝/法力访问包装. 唯一职责: 读取 / 消耗玩家法力.
 */
public final class SscManaAccess {

    private SscManaAccess() {}

    public static double getPlayerSilk(PlayerEntity player) {
        return ManaUtils.getPlayerMana(player);
    }

    public static boolean tryConsumeSilk(PlayerEntity player, double amount) {
        ManaUtils.consumePlayerMana(player, amount);
        return true;
    }
}
