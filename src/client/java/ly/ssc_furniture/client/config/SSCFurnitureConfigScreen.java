package ly.ssc_furniture.client.config;

import ly.ssc_furniture.client.anim.CameraRollState;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

public class SSCFurnitureConfigScreen extends Screen {

    private final Screen parent;
    private ButtonWidget hangCameraButton;
    private ButtonWidget shapingHandRenderButton;

    public SSCFurnitureConfigScreen(Screen parent) {
        super(Text.translatable("ssc_furniture.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = this.height / 2 - 40;

        hangCameraButton = ButtonWidget.builder(buildHangCameraLabel(), btn -> {
            SSCFurnitureConfig.INSTANCE.hangCameraInverted = !SSCFurnitureConfig.INSTANCE.hangCameraInverted;
            SSCFurnitureConfig.save();
            CameraRollState.updateTargetFromHanging();
            btn.setMessage(buildHangCameraLabel());
        }).dimensions(centerX - 100, y, 200, 20).build();
        this.addDrawableChild(hangCameraButton);

        shapingHandRenderButton = ButtonWidget.builder(buildShapingHandRenderLabel(), btn -> {
            SSCFurnitureConfig.INSTANCE.showShapingHookInExtraHand =
                    !SSCFurnitureConfig.INSTANCE.showShapingHookInExtraHand;
            SSCFurnitureConfig.save();
            btn.setMessage(buildShapingHandRenderLabel());
        }).dimensions(centerX - 100, y + 30, 200, 20)
                .tooltip(Tooltip.of(Text.translatable("ssc_furniture.config.shaping_hand_render.tooltip")))
                .build();
        this.addDrawableChild(shapingHandRenderButton);

        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE,
                btn -> this.client.setScreen(parent))
                .dimensions(centerX - 100, y + 60, 200, 20).build());
    }

    private static Text buildHangCameraLabel() {
        String stateKey = SSCFurnitureConfig.INSTANCE.hangCameraInverted
                ? "ssc_furniture.config.hang_camera.inverted"
                : "ssc_furniture.config.hang_camera.normal";
        return Text.translatable("ssc_furniture.config.hang_camera.label")
                .append(Text.literal(": "))
                .append(Text.translatable(stateKey));
    }

    private static Text buildShapingHandRenderLabel() {
        String stateKey = SSCFurnitureConfig.INSTANCE.showShapingHookInExtraHand
                ? "ssc_furniture.config.shaping_hand_render.on"
                : "ssc_furniture.config.shaping_hand_render.off";
        return Text.translatable("ssc_furniture.config.shaping_hand_render.label")
                .append(Text.literal(": "))
                .append(Text.translatable(stateKey));
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }
}
