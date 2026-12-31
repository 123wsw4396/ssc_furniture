package ly.ssc_furniture.item;

import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import net.onixary.shapeShifterCurseFabric.items.accessory.AccessoryItem;

/**
 * 塑形蛛丝发射器 (钻石). 装备到手/额外手饰品槽后, 蜘蛛形态主/备能力键触发发射.
 * 装备无耐久; 消耗蛛丝更省 (11/9/7).
 */
public class ShapingGrapplingHookDiamondItem extends AccessoryItem {

    public ShapingGrapplingHookDiamondItem(Settings settings) {
        super(settings);
    }

    @Override
    public void onEquip(ItemStack stack, LivingEntity owner, SlotData slotData) {
        if (owner.getWorld().isClient) return;
        owner.getWorld().playSound(null, owner.getX(), owner.getY(), owner.getZ(),
                SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, SoundCategory.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public void appendTooltip(ItemStack stack, World level, List<Text> tooltip, TooltipContext flag) {
        tooltip.add(Text.translatable("item.ssc_furniture.shaping_grappling_hook.tooltip"));
        tooltip.add(Text.translatable("item.ssc_furniture.shaping_grappling_hook.tooltip.usage"));
        super.appendTooltip(stack, level, tooltip, flag);
    }
}
