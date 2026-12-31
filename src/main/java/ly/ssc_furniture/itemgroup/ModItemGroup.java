package ly.ssc_furniture.itemgroup;

import ly.ssc_furniture.SSCFurniture;
import ly.ssc_furniture.block.ModBlocks;
import ly.ssc_furniture.item.ModItems;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItemGroup {

    public static final ItemGroup SSC_FURNITURE_TAB = Registry.register(
            Registries.ITEM_GROUP,
            new Identifier(SSCFurniture.MOD_ID, "ssc_furniture"),
            FabricItemGroup.builder()
                    .displayName(Text.translatable("itemGroup.ssc_furniture"))
                    .icon(() -> new ItemStack(ModBlocks.BATHTUB_BED))
                    .entries((context, entries) -> {
                        entries.add(ModBlocks.WATERBED);
                        entries.add(ModBlocks.BATHTUB_BED);
                        entries.add(ModBlocks.FOUR_LEGGED_CUSHION);
                        entries.add(ModBlocks.DIGESTION_WEB_BOX);
                        entries.add(ModBlocks.BAT_CLIMBING_SCAFFOLD);
                        entries.add(ModItems.AMETHYST_SWORD);
                        entries.add(ModItems.AMETHYST_AXE);
                        entries.add(ModItems.IRON_GRAPPLING_HOOK);
                        entries.add(ModItems.DIAMOND_GRAPPLING_HOOK);
                        entries.add(ModItems.SHAPING_GRAPPLING_HOOK_IRON);
                        entries.add(ModItems.SHAPING_GRAPPLING_HOOK_DIAMOND);
                        entries.add(ModItems.GUST_CLOTH_FOR_FOOT_BINDING);
                    })
                    .build()
    );

    public static void register() {
        SSCFurniture.LOGGER.info("Registering creative tab for " + SSCFurniture.MOD_ID);
    }
}
