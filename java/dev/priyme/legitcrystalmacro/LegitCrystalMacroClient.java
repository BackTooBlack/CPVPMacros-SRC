package dev.priyme.legitcrystalmacro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.gui.modern.ClickGuiScreen;
import dev.priyme.legitcrystalmacro.macro.MacroManager;
import dev.priyme.legitcrystalmacro.macro.TrajectoryRenderer;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.UpdateChecker;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.KeyBinding.Category;
import net.minecraft.client.util.InputUtil.Type;
import net.minecraft.util.Identifier;

public final class LegitCrystalMacroClient implements ClientModInitializer {
   public static final String MOD_ID = "legitcrystalmacro";
   public static final String MOD_NAME = "CPvP Macros";
   public static final String MOD_VERSION = "3.7";
   public static MacroConfig config;
   public static MacroManager macroManager;
   private static KeyBinding clickGuiKey;

   public void onInitializeClient() {
      config = MacroConfig.load();
      macroManager = new MacroManager();
      if (Boolean.getBoolean("cpvp.liveTest")) {
         try {
            Class.forName("dev.priyme.legitcrystalmacro.test.LiveSingleplayerTest").getMethod("init").invoke(null);
         } catch (Throwable var2) {
         }
      }

      UpdateChecker.checkForUpdates();
      TrajectoryRenderer.register();
      ClientPlayConnectionEvents.JOIN.register((Join)(var0, var1, var2x) -> {
         MacroConfig.reloadIfExternallyModified();
         if (macroManager != null) {
            macroManager.resetState();
         } else {
            MacroManager.resetAll();
         }
      });
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(var0, var1) -> {
         if (macroManager != null) {
            macroManager.resetState();
         } else {
            MacroManager.resetAll();
         }
      });
      clickGuiKey = KeyBindingHelper.registerKeyBinding(
         createKeyBinding("key.legitcrystalmacro.open_gui", Type.KEYSYM, 344, "category.legitcrystalmacro.title")
      );
      ClientTickEvents.START_CLIENT_TICK.register((StartTick)var0 -> {
         if (clickGuiKey != null && clickGuiKey.wasPressed()) {
            if (var0.currentScreen instanceof ClickGuiScreen var1) {
               var1.requestClose();
            } else if (var0.currentScreen == null) {
               var0.setScreen(new ClickGuiScreen(null));
            }
         }

         if (var0.currentScreen != null && InputUtil.isTitleScreen(var0.currentScreen)) {
            UpdateChecker.showUpdateScreenIfAvailable(var0, var0.currentScreen);
         }

         if (var0.player != null && var0.world != null) {
            macroManager.tick(var0, config);
         }
      });
   }

   private static KeyBinding createKeyBinding(String var0, Type var1, int var2, String var3) {
      try {
         for (Constructor var7 : KeyBinding.class.getConstructors()) {
            Class[] var8 = var7.getParameterTypes();
            if (var8.length == 4 && var8[0] == String.class && var8[1] == Type.class && var8[2] == int.class) {
               if (var8[3] == String.class) {
                  return (KeyBinding)var7.newInstance(var0, var1, var2, var3);
               }

               Class var9 = var8[3];
               Object var10 = null;

               for (Method var14 : var9.getMethods()) {
                  if (Modifier.isStatic(var14.getModifiers()) && var14.getParameterCount() == 1 && var14.getReturnType() == var9) {
                     var10 = var14.invoke(null, Identifier.of("legitcrystalmacro", "general"));
                     break;
                  }
               }

               if (var10 != null) {
                  return (KeyBinding)var7.newInstance(var0, var1, var2, var10);
               }
            }
         }
      } catch (Throwable var15) {
      }

      return new KeyBinding(var0, var1, var2, Category.create(Identifier.of("legitcrystalmacro", "general")));
   }
}
