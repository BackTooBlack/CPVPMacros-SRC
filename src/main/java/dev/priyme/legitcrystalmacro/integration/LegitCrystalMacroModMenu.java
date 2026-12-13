package dev.priyme.legitcrystalmacro.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.priyme.legitcrystalmacro.gui.modern.ClickGuiScreen;

public final class LegitCrystalMacroModMenu implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return ClickGuiScreen::new;
   }
}
