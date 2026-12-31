package ly.ssc_furniture.menu;

import net.fabricmc.fabric.api.screenhandler.v1.ScreenHandlerRegistry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class ModMenus {

    public static ScreenHandlerType<DigestionWebBoxMenu> DIGESTION_WEB_BOX;

    public static void register() {
        DIGESTION_WEB_BOX = ScreenHandlerRegistry.registerSimple(
                new Identifier("ssc_furniture", "digestion_web_box"),
                DigestionWebBoxMenu::new
        );
    }
}
