package ly.ssc_furniture.client.mixin;

import ly.ssc_furniture.block.BathtubBedBlock;
import ly.ssc_furniture.block.WaterbedBlock;
import ly.ssc_furniture.client.render.bathtub.FormCheck;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(PlayerEntityRenderer.class)
public class PlayerRendererMixin {

    @Inject(method = "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"), cancellable = true)
    private void ssc_furniture$hideWhenBathtubSleep(AbstractClientPlayerEntity player, float entityYaw, float partialTicks,
                                                    net.minecraft.client.util.math.MatrixStack poseStack,
                                                    net.minecraft.client.render.VertexConsumerProvider bufferSource,
                                                    int packedLight, CallbackInfo ci) {
        if (!player.isSleeping()) return;
        if (!FormCheck.isAnyAxolotlSleepPoseEnabled(player)) return;
        Optional<BlockPos> posOpt = player.getSleepingPosition();
        if (posOpt.isEmpty()) return;
        World level = player.getWorld();
        BlockState bs = level.getBlockState(posOpt.get());
        boolean isBathtub = bs.getBlock() instanceof BathtubBedBlock;
        boolean isWaterbed = bs.getBlock() instanceof WaterbedBlock;
        if (!isBathtub && !isWaterbed) return;
        // tier 4 睡姿只在浴缸床上隐藏玩家; tier 3 睡姿在浴缸床和水床上都隐藏
        if (!isBathtub && !FormCheck.isAxolotl2SleepPoseEnabled(player)) return;
        ci.cancel();
    }
}
