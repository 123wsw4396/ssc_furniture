package ly.ssc_furniture.sound;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {

    public static final SoundEvent GRAPPLING_HOOK_SHOOT =
            SoundEvent.of(new Identifier("ssc_furniture", "item.grappling_hook.shoot"));

    public static final SoundEvent DIGESTION_WEB_BOX_OPEN_CLOSE =
            SoundEvent.of(new Identifier("ssc_furniture", "block.digestion_web_box.open_close"));

    public static void register() {
        Registry.register(Registries.SOUND_EVENT,
                new Identifier("ssc_furniture", "item.grappling_hook.shoot"),
                GRAPPLING_HOOK_SHOOT);
        Registry.register(Registries.SOUND_EVENT,
                new Identifier("ssc_furniture", "block.digestion_web_box.open_close"),
                DIGESTION_WEB_BOX_OPEN_CLOSE);
    }
}
