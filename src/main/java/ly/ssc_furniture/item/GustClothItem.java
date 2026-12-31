package ly.ssc_furniture.item;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.DyeableItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

/**
 * 轻快缠布. 实现 DyeableLeatherItem 以复用 vanilla 皮革盔甲染色 (ArmorDyeRecipe / CauldronInteraction / tooltip).
 */
public class GustClothItem extends ArmorItem implements DyeableItem {
    public GustClothItem(ArmorMaterial material, Type type, Settings settings) {
        super(material, type, settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World level, List<Text> tooltip, TooltipContext flag) {
        tooltip.add(Text.translatable("item.ssc_furniture.gust_cloth_for_foot_binding.tooltip").formatted(Formatting.BLUE));
        tooltip.add(Text.translatable("item.ssc_furniture.gust_cloth_for_foot_binding.tooltip.effect").formatted(Formatting.BLUE));
        tooltip.add(Text.translatable("item.ssc_furniture.gust_cloth_for_foot_binding.tooltip.dyeable").formatted(Formatting.BLUE));
        super.appendTooltip(stack, level, tooltip, flag);
    }
}
