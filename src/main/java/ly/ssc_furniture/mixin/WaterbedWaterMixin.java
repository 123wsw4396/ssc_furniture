package ly.ssc_furniture.mixin;

import ly.ssc_furniture.block.BathtubBedBlock;
import ly.ssc_furniture.block.WaterbedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.Fluid;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class WaterbedWaterMixin {

    @Shadow
    public abstract World getWorld();

    @Shadow
    public abstract BlockPos getBlockPos();

    @Inject(method = "isTouchingWater", at = @At("HEAD"), cancellable = true)
    private void onIsInWater(CallbackInfoReturnable<Boolean> cir) {
        World level = getWorld();
        BlockPos pos = getBlockPos();
        if (!level.isChunkLoaded(pos)) return;
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof WaterbedBlock || state.getBlock() instanceof BathtubBedBlock) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isSubmergedIn", at = @At("HEAD"), cancellable = true)
    private void onIsEyeInFluid(TagKey<Fluid> fluidTag, CallbackInfoReturnable<Boolean> cir) {
        if (fluidTag == FluidTags.WATER) {
            World level = getWorld();
            BlockPos pos = getBlockPos();
            if (!level.isChunkLoaded(pos)) return;
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof WaterbedBlock || state.getBlock() instanceof BathtubBedBlock) {
                cir.setReturnValue(true);
            }
        }
    }
}
