package ly.ssc_furniture.item;

import ly.ssc_furniture.SSCFurniture;
import ly.ssc_furniture.entity.GrapplingHookEntity;
import ly.ssc_furniture.server.HookRegistry;
import ly.ssc_furniture.sound.ModSounds;
import ly.ssc_furniture.compat.SscFormRecognition;
import ly.ssc_furniture.compat.SscManaAccess;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import java.util.List;

public class GrapplingHookItem extends Item {

    private static final double BASE_SILK_COST = 12.0;
    private static final double BASE_MAX_DISTANCE = 30.0;
    private static final double BASE_PULL_SPEED = 0.5;
    private static final float BASE_SHOOT_VELOCITY = 1.5F;
    private static final double DISTANCE_BONUS = 11.0;
    private static final double SPEED_MULT = 0.25;

    public GrapplingHookItem(Settings properties) {
        super(properties);
    }

    @Override
    public void appendTooltip(ItemStack stack, World level, List<Text> tooltip, TooltipContext flag) {
        tooltip.add(Text.translatable("item.ssc_furniture.grappling_hook.tooltip"));
        tooltip.add(Text.translatable("item.ssc_furniture.grappling_hook.tooltip.mode_b"));
        super.appendTooltip(stack, level, tooltip, flag);
    }

    public static double getSilkCostForTier(int tier) {
        switch (tier) {
            case 3: return 8.0;
            case 2: return 10.0;
            default: return BASE_SILK_COST;
        }
    }

    public static double getTrinketSilkCostForTier(int tier) {
        switch (tier) {
            case 3: return 7.0;
            case 2: return 9.0;
            default: return 11.0;
        }
    }

    @Override
    public TypedActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        SscFormRecognition.SpiderFormInfo spiderInfo = SscFormRecognition.getSpiderFormInfo(player);
        if (spiderInfo == null) {
            if (!level.isClient) {
                player.sendMessage(
                        Text.translatable("item.ssc_furniture.grappling_hook.not_spider"), true);
            }
            return TypedActionResult.fail(stack);
        }

        int tier = Math.min(spiderInfo.tier, 3);
        double cost = getSilkCostForTier(tier);

        double silk = SscManaAccess.getPlayerSilk(player);
        if (silk < cost) {
            if (!level.isClient) {
                player.sendMessage(
                        Text.translatable("item.ssc_furniture.grappling_hook.no_silk", (int) cost), true);
            }
            return TypedActionResult.fail(stack);
        }

        boolean modeB;
        if (HookRegistry.hasAnyStuckModeA(player)) {
            modeB = false;
        } else if (HookRegistry.hasAnyStuckModeB(player)) {
            modeB = true;
        } else {
            modeB = player.isSneaking();
        }

        if (!level.isClient) {
            fireHook(player, level, spiderInfo, modeB, cost);
            stack.damage(1, player, p -> p.sendToolBreakStatus(hand));
        }

        player.getItemCooldownManager().set(this, 20);
        return TypedActionResult.success(stack);
    }

    /**
     * 发射钩爪. 由手持 use() 与饰品 Mixin 共享.
     * 调用前需自行检查 silk 是否足够. 不会 hurtAndBreak (由 caller 处理).
     */
    public static void fireHook(PlayerEntity player, World level,
                                SscFormRecognition.SpiderFormInfo spiderInfo,
                                boolean modeB, double silkCost) {
        if (level.isClient) return;

        SscManaAccess.tryConsumeSilk(player, silkCost);

        int tier = Math.min(spiderInfo.tier, 3);
        double mult = 1.0 + SPEED_MULT * tier / 3.0;
        double maxDist = BASE_MAX_DISTANCE + DISTANCE_BONUS * tier / 3.0;
        double pullSpd = BASE_PULL_SPEED * mult;
        float shootVel = (float) (BASE_SHOOT_VELOCITY * mult);

        GrapplingHookEntity hook = new GrapplingHookEntity(level, player);
        hook.setMaxDistance(maxDist);
        hook.setPullSpeed(pullSpd);
        hook.setBModeSpeed(0.022 * spiderInfo.tier);
        hook.setModeB(modeB);
        hook.setNovice(spiderInfo.tier == 0);
        Vec3d look = player.getRotationVector();
        float bodyYawRad = player.bodyYaw * ((float) Math.PI / 180F);
        double backX = -Math.sin(bodyYawRad);
        double backZ = Math.cos(bodyYawRad);
        double backOffset = spiderInfo.tier >= 3 ? 0.75 : 0.5;
        double spawnX = player.getX() - backX * backOffset;
        double spawnZ = player.getZ() - backZ * backOffset;
        double spawnY = player.getY() + (spiderInfo.tier >= 3 ? 0.7 : 0.9);
        hook.setPosition(spawnX, spawnY, spawnZ);
        hook.setVelocity(look.x, look.y, look.z, shootVel, 0.5F);
        level.spawnEntity(hook);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.GRAPPLING_HOOK_SHOOT, SoundCategory.PLAYERS, 0.5F, 0.4F);
    }
}
