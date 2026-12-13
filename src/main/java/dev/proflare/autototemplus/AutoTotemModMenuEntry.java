package dev.proflare.autototemplus;

import dev.proflare.autototemplus.screen.AutoTotemConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class AutoTotemModMenuEntry implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return AutoTotemConfigScreen::new;
    }
}
