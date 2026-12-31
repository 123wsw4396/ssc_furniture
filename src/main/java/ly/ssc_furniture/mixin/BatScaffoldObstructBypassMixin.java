package ly.ssc_furniture.mixin;

import ly.ssc_furniture.block.BatClimbingScaffoldBlock;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerEntity.class)
public class BatScaffoldObstructBypassMixin {
	@Inject(method = "isBedObstructed", at = @At("HEAD"), cancellable = true)
	private void ssc_furniture$bypassScaffoldObstruct(BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir) {
		ServerPlayerEntity self = (ServerPlayerEntity)(Object)this;
		if (self.getWorld().getBlockState(pos).getBlock() instanceof BatClimbingScaffoldBlock) {
			cir.setReturnValue(false);
		}
	}
}
