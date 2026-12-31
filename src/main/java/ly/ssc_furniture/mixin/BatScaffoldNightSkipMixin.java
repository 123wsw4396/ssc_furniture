package ly.ssc_furniture.mixin;

import ly.ssc_furniture.util.NightSkipState;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerWorld.class)
public class BatScaffoldNightSkipMixin {
	@Inject(method = "wakeSleepingPlayers", at = @At("HEAD"))
	private void ssc_furniture$onNightSkipHead(CallbackInfo ci) {
		NightSkipState.SKIPPING_NIGHT.set(Boolean.TRUE);
	}

	@Inject(method = "wakeSleepingPlayers", at = @At("RETURN"))
	private void ssc_furniture$onNightSkipReturn(CallbackInfo ci) {
		NightSkipState.SKIPPING_NIGHT.set(Boolean.FALSE);
	}
}
