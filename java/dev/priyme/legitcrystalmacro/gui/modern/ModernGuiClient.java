package dev.priyme.legitcrystalmacro.gui.modern;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.KeyBinding.Category;
import net.minecraft.client.util.InputUtil.Type;
import net.minecraft.util.Identifier;

public final class ModernGuiClient implements ClientModInitializer {
   private static KeyBinding key;

   public void onInitializeClient() {
      key = new KeyBinding("key.legitcrystalmacro.modern_gui", Type.KEYSYM, 297, Category.create(Identifier.of("legitcrystalmacro", "modern_gui")));
      KeyBindingHelper.registerKeyBinding(key);
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)var0 -> {
         if (var0.player != null) {
            ClickGuiScreen.sessionUid = var0.player.getUuid().toString();
         }

         ClickGuiScreen.connected = var0.getNetworkHandler() != null;

         while (key.wasPressed()) {
            if (var0.currentScreen instanceof ClickGuiScreen var1) {
               var1.requestClose();
            } else if (var0.currentScreen == null) {
               var0.setScreen(new ClickGuiScreen());
            }
         }
      });
   }
}
