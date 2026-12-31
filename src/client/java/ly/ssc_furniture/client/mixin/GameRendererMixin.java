package ly.ssc_furniture.client.mixin;

import ly.ssc_furniture.client.anim.CameraRollState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(
            method = "renderWorld",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;setInverseViewRotationMatrix(Lorg/joml/Matrix3f;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void ssc_furniture$applyCameraRoll(float partialTick, long nanoTime, MatrixStack poseStack, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        if (!mc.options.getPerspective().isFirstPerson()) return;

        float roll = CameraRollState.getRoll();
        if (roll != 0f) {
            poseStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(roll));
        }
    }
}