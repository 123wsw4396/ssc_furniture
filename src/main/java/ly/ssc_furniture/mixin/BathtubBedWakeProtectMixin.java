package ly.ssc_furniture.mixin;

import ly.ssc_furniture.block.BathtubBedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(ServerPlayerEntity.class)
public class BathtubBedWakeProtectMixin {
	@Inject(method = "wakeUp(ZZ)V", at = @At("HEAD"), cancellable = true)
	private void ssc_furniture$protectBathtubDaySleep(boolean wakeImmediately, boolean updateLevelForSleepingPlayers, CallbackInfo ci) {
		if (!wakeImmediately) return;
		ServerPlayerEntity self = (ServerPlayerEntity)(Object)this;
		if (self.getWorld().isClient) return;
		Optional<BlockPos> spOpt = self.getSleepingPosition();
		if (spOpt.isEmpty()) return;
		BlockPos sp = spOpt.get();
		BlockState st = self.getWorld().getBlockState(sp);
		if (!(st.getBlock() instanceof BathtubBedBlock)) return;
		if (!self.getWorld().isDay()) return;
		ci.cancel();
	}
}
