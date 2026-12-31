package ly.ssc_furniture.client.screen;

import ly.ssc_furniture.menu.DigestionWebBoxMenu;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class DigestionWebBoxScreen extends HandledScreen<DigestionWebBoxMenu> {

    private static final Identifier BG =
            new Identifier("ssc_furniture", "textures/gui/container/digestion_web_box.png");

    public DigestionWebBoxScreen(DigestionWebBoxMenu menu, PlayerInventory inv, Text title) {
        super(menu, inv, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 166;
        this.playerInventoryTitleY = this.backgroundHeight - 94;
    }

    @Override
    protected void drawBackground(DrawContext graphics, float delta, int mouseX, int mouseY) {
        int x = (this.width - this.backgroundWidth) / 2;
        int y = (this.height - this.backgroundHeight) / 2;
        graphics.drawTexture(BG, x, y, 0, 0, this.backgroundWidth, this.backgroundHeight, 256, 256);
    }

    @Override
    public void render(DrawContext graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(graphics, mouseX, mouseY);
    }
}
