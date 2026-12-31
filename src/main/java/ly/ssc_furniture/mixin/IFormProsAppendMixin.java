package ly.ssc_furniture.mixin;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.data.CodexData;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IForm.class)
public interface IFormProsAppendMixin {
	@Inject(method = "getContentText", at = @At("RETURN"), cancellable = true)
	default void ssc_furniture$appendSpiderPros(CodexData.ContentType type, CallbackInfoReturnable<Text> cir) {
		if (type != CodexData.ContentType.PROS) return;
		IForm self = (IForm) this;
		Identifier id = self.getFormID();
		if (id == null) return;
		if (!"shape-shifter-curse".equals(id.getNamespace())) return;
		String appendKey;
		switch (id.getPath()) {
			case "spider_0" -> appendKey = "codex.append.ssc_furniture.spider_0.pros";
			case "spider_2" -> appendKey = "codex.append.ssc_furniture.spider_2.pros";
			case "spider_3" -> appendKey = "codex.append.ssc_furniture.spider_3.pros";
			default -> { return; }
		}
		Text original = cir.getReturnValue();
		if (original == null) return;
		MutableText appended = Text.empty()
				.append(original)
				.append(Text.translatable(appendKey));
		cir.setReturnValue(appended);
	}
}
