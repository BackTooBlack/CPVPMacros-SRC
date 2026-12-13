package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

public final class SprintResetMacro {
   private static long resetUntil;
   private static boolean tapBack;
   private static boolean resetTriggered;
   private static Object lastPlayer = null;
   private static Object lastWorld = null;

   private SprintResetMacro() {
   }

   public static boolean isActive() {
      return resetUntil != 0L;
   }

   public static void finishReset() {
      if (resetUntil != 0L) {
         KeyBinding.updatePressedStates();
         MinecraftClient var0 = MinecraftClient.getInstance();
         if (var0 != null && var0.options != null && InputUtil.isNoScreenOpen(var0)) {
            var0.options.forwardKey.setPressed(InputUtil.isKeyBindingDown(var0, var0.options.forwardKey));
         }
      }

      resetUntil = 0L;
      resetTriggered = false;
   }

   public static void startReset(MinecraftClient var0, boolean var1) {
      MacroConfig var2 = MacroConfig.get();
      if (var2 != null
         && (var2.tapResetEnabled || var2.sTabSprintResetEnabled)
         && var0 != null
         && var0.player != null
         && var0.player.isAlive()
         && InputUtil.isNoScreenOpen(var0)
         && var1
         && var0.options.forwardKey.isPressed()) {
         tapBack = !var2.tapResetEnabled || var2.tapResetSTap && !var2.tapResetWTap;
         int var3 = var2.tapResetEnabled ? Math.max(20, Math.min(500, var2.tapResetDuration)) : 100;
         resetUntil = System.nanoTime() + var3 * 1000000L;
         resetTriggered = false;
         applyReset(var0);
      }
   }

   private static void applyReset(MinecraftClient var0) {
      var0.player.setSprinting(false);
      var0.options.forwardKey.setPressed(false);
      if (tapBack) {
         var0.options.backKey.setPressed(true);
      }
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      update(var0, var1);
      if (resetUntil != 0L) {
         resetTriggered = true;
      }
   }

   public static void update(MinecraftClient var0, MacroConfig var1) {
      if (var0 != null && (var0.player != lastPlayer || var0.world != lastWorld)) {
         finishReset();
         if (var0.player != null) {
            lastPlayer = var0.player;
         }

         if (var0.world != null) {
            lastWorld = var0.world;
         }
      }

      if (var1 != null
         && (var1.tapResetEnabled || var1.sTabSprintResetEnabled)
         && var0 != null
         && var0.player != null
         && var0.world != null
         && var0.player.isAlive()
         && (resetUntil == 0L || !resetTriggered || System.nanoTime() < resetUntil)) {
         if (!InputUtil.isNoScreenOpen(var0)) {
            resetUntil = 0L;
            resetTriggered = false;
         } else {
            if (resetUntil != 0L) {
               applyReset(var0);
            }
         }
      } else {
         finishReset();
      }
   }
}
