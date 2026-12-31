package ly.ssc_furniture.item;

import ly.ssc_furniture.SSCFurniture;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import java.util.UUID;

/**
 * 轻快缠布运行时属性管理:
 * 装备到 FEET 槽 && 处于雪狐 tier 2/3 时, 挂 3 个 modifier:
 *   - MOVEMENT_SPEED +11% (MULTIPLY_TOTAL)
 *   - ARMOR +2 (ADDITION)
 *   - ARMOR_TOUGHNESS +1 (ADDITION)
 * 条件不满足时立即移除.
 */
public final class GustClothEffects {

    private static final UUID SPEED_UUID = UUID.fromString("a7f3c9e2-4b6d-4e51-9c8a-1f2b3d4e5a6b");
    private static final UUID ARMOR_UUID = UUID.fromString("b8e4dab3-5c7e-4f62-8d9b-2a3c4d5e6f7c");
    private static final UUID TOUGH_UUID = UUID.fromString("c9f5ebc4-6d8f-4073-9e0c-3b4d5e6f708d");

    private static final EntityAttributeModifier SPEED_MOD = new EntityAttributeModifier(
            SPEED_UUID, "ssc_furniture:gust_cloth_speed", 0.11D, EntityAttributeModifier.Operation.MULTIPLY_TOTAL);
    private static final EntityAttributeModifier ARMOR_MOD = new EntityAttributeModifier(
            ARMOR_UUID, "ssc_furniture:gust_cloth_armor", 2.0D, EntityAttributeModifier.Operation.ADDITION);
    private static final EntityAttributeModifier TOUGH_MOD = new EntityAttributeModifier(
            TOUGH_UUID, "ssc_furniture:gust_cloth_toughness", 1.0D, EntityAttributeModifier.Operation.ADDITION);

    private GustClothEffects() {}

    public static void tick(PlayerEntity player) {
        boolean shouldApply = shouldApply(player);
        applyOrRemove(player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED), SPEED_MOD, shouldApply);
        applyOrRemove(player.getAttributeInstance(EntityAttributes.GENERIC_ARMOR), ARMOR_MOD, shouldApply);
        applyOrRemove(player.getAttributeInstance(EntityAttributes.GENERIC_ARMOR_TOUGHNESS), TOUGH_MOD, shouldApply);
    }

    private static boolean shouldApply(PlayerEntity player) {
        ItemStack boots = player.getEquippedStack(EquipmentSlot.FEET);
        if (!boots.isOf(ModItems.GUST_CLOTH_FOR_FOOT_BINDING)) return false;
        return SSCFurniture.isGustClothActive(player);
    }

    private static void applyOrRemove(EntityAttributeInstance inst, EntityAttributeModifier mod, boolean apply) {
        if (inst == null) return;
        boolean has = inst.hasModifier(mod);
        if (apply && !has) {
            inst.addPersistentModifier(mod);
        } else if (!apply && has) {
            inst.removeModifier(mod);
        }
    }
}
