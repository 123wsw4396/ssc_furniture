package ly.ssc_furniture.entity;

import ly.ssc_furniture.SSCFurniture;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {

    public static final EntityType<GrapplingHookEntity> GRAPPLING_HOOK = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(SSCFurniture.MOD_ID, "grappling_hook"),
            FabricEntityTypeBuilder.<GrapplingHookEntity>create(SpawnGroup.MISC,
                            GrapplingHookEntity::new)
                    .dimensions(EntityDimensions.fixed(0.25F, 0.25F))
                    .trackRangeBlocks(64)
                    .trackedUpdateRate(1)
                    .build()
    );

    public static final EntityType<SeatEntity> SEAT = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(SSCFurniture.MOD_ID, "seat"),
            FabricEntityTypeBuilder.<SeatEntity>create(SpawnGroup.MISC, SeatEntity::new)
                    .dimensions(EntityDimensions.fixed(0.01F, 0.01F))
                    .trackRangeBlocks(16)
                    .trackedUpdateRate(20)
                    .build()
    );

    public static void register() {
        SSCFurniture.LOGGER.info("Registering entities for " + SSCFurniture.MOD_ID);
    }
}
