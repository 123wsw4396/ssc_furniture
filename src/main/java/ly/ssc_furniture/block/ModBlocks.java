package ly.ssc_furniture.block;

import ly.ssc_furniture.SSCFurniture;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import java.util.List;

public class ModBlocks {

    public static final Block WATERBED = registerBlock("waterbed",
            new WaterbedBlock(AbstractBlock.Settings.copy(Blocks.WHITE_BED).nonOpaque()));

    public static final Block BATHTUB_BED = registerBlock("bathtub_bed",
            new BathtubBedBlock(AbstractBlock.Settings.copy(Blocks.WHITE_BED).nonOpaque()));

    public static final Block FOUR_LEGGED_CUSHION = registerBlockWithTooltip("four_legged_cushion",
            new FourLeggedCushionBlock(AbstractBlock.Settings.copy(Blocks.WHITE_WOOL).nonOpaque()),
            "block.ssc_furniture.four_legged_cushion.tooltip");

    public static final Block DIGESTION_WEB_BOX = registerBlockWithTooltip("digestion_web_box",
            new DigestionWebBoxBlock(AbstractBlock.Settings.copy(Blocks.WHITE_WOOL).nonOpaque()),
            "block.ssc_furniture.digestion_web_box.tooltip");

    public static final Block BAT_CLIMBING_SCAFFOLD = registerBlockWithTooltip("bat_climbing_scaffold",
            new BatClimbingScaffoldBlock(AbstractBlock.Settings.copy(Blocks.OAK_PLANKS).nonOpaque().strength(0.4f)),
            "block.ssc_furniture.bat_climbing_scaffold.tooltip");

    public static final BlockEntityType<WaterbedBlockEntity> WATERBED_BLOCK_ENTITY =
            Registry.register(Registries.BLOCK_ENTITY_TYPE,
                    new Identifier(SSCFurniture.MOD_ID, "waterbed"),
                    FabricBlockEntityTypeBuilder.create(WaterbedBlockEntity::new, WATERBED).build());

    public static final BlockEntityType<BathtubBedBlockEntity> BATHTUB_BED_BLOCK_ENTITY =
            Registry.register(Registries.BLOCK_ENTITY_TYPE,
                    new Identifier(SSCFurniture.MOD_ID, "bathtub_bed"),
                    FabricBlockEntityTypeBuilder.create(BathtubBedBlockEntity::new, BATHTUB_BED).build());

    public static final BlockEntityType<DigestionWebBoxBlockEntity> DIGESTION_WEB_BOX_BE =
            Registry.register(Registries.BLOCK_ENTITY_TYPE,
                    new Identifier(SSCFurniture.MOD_ID, "digestion_web_box"),
                    FabricBlockEntityTypeBuilder.create(DigestionWebBoxBlockEntity::new, DIGESTION_WEB_BOX).build());

    public static final BlockEntityType<BatClimbingScaffoldBlockEntity> BAT_CLIMBING_SCAFFOLD_BE =
            Registry.register(Registries.BLOCK_ENTITY_TYPE,
                    new Identifier(SSCFurniture.MOD_ID, "bat_climbing_scaffold"),
                    FabricBlockEntityTypeBuilder.create(BatClimbingScaffoldBlockEntity::new, BAT_CLIMBING_SCAFFOLD).build());

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK,
                new Identifier(SSCFurniture.MOD_ID, name), block);
    }

    private static Item registerBlockItem(String name, Block block) {
        Item item = new BlockItem(block, new FabricItemSettings());
        return Registry.register(Registries.ITEM,
                new Identifier(SSCFurniture.MOD_ID, name), item);
    }

    private static Block registerBlockWithTooltip(String name, Block block, String tooltipKey) {
        Item item = new BlockItem(block, new FabricItemSettings()) {
            @Override
            public void appendTooltip(ItemStack stack, World level, List<Text> tooltip, TooltipContext flag) {
                tooltip.add(Text.translatable(tooltipKey));
                super.appendTooltip(stack, level, tooltip, flag);
            }
        };
        Registry.register(Registries.ITEM, new Identifier(SSCFurniture.MOD_ID, name), item);
        return Registry.register(Registries.BLOCK,
                new Identifier(SSCFurniture.MOD_ID, name), block);
    }

    public static void registerModBlocks() {
        SSCFurniture.LOGGER.info("Registering blocks for " + SSCFurniture.MOD_ID);
    }
}
