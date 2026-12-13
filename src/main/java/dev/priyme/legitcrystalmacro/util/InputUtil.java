package dev.priyme.legitcrystalmacro.util;

import dev.priyme.legitcrystalmacro.mixin.MinecraftClientAccessor;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.client.util.InputUtil.Type;
import org.lwjgl.glfw.GLFW;

public final class InputUtil {
   private static int forcedKeyCode = -1;
   private static final Set<Integer> heldKeys = new HashSet<>();
   private static final Set<Integer> pressedThisTick = new HashSet<>();
   private static final Set<Integer> pressedLastTick = new HashSet<>();

   private InputUtil() {
   }

   public static void setForcedKey(int var0) {
      forcedKeyCode = var0;
   }

   public static synchronized void handleKeyEvent(int var0, int var1, boolean var2) {
      if (var0 >= 0) {
         if (var1 == 0) {
            heldKeys.remove(var0);
         } else if (!var2) {
            if (var1 == 1) {
               heldKeys.add(var0);
               pressedThisTick.add(var0);
            } else if (var1 == 2) {
               heldKeys.add(var0);
            }
         }
      }
   }

   public static synchronized void tickKeyStates(MinecraftClient var0) {
      pressedLastTick.clear();
      if (!isNoScreenOpen(var0)) {
         heldKeys.clear();
         pressedThisTick.clear();
      } else {
         pressedLastTick.addAll(pressedThisTick);
         pressedThisTick.clear();
      }
   }

   public static synchronized void clearPressedLastTick() {
      pressedLastTick.clear();
   }

   public static synchronized void resetKeyStates() {
      heldKeys.clear();
      pressedThisTick.clear();
      pressedLastTick.clear();
   }

   static synchronized boolean isKeyHeld(int var0) {
      return var0 >= 0 && (heldKeys.contains(var0) || pressedLastTick.contains(var0));
   }

   public static boolean isKeyDown(MinecraftClient var0, int var1) {
      if (var0 == null || var0.getWindow() == null || var1 == -1) {
         return false;
      } else if (var1 == forcedKeyCode) {
         return true;
      } else {
         long var2 = var0.getWindow().getHandle();
         return var1 >= 0 && var1 <= 7 ? GLFW.glfwGetMouseButton(var2, var1) == 1 : GLFW.glfwGetKey(var2, var1) == 1;
      }
   }

   public static boolean isKeyBindingDown(MinecraftClient var0, KeyBinding var1) {
      if (var0 != null && var1 != null) {
         try {
            Key var2 = net.minecraft.client.util.InputUtil.fromTranslationKey(var1.getBoundKeyTranslationKey());
            return var2 != net.minecraft.client.util.InputUtil.UNKNOWN_KEY && var2.getCategory() != Type.SCANCODE ? isKeyDown(var0, var2.getCode()) : false;
         } catch (Throwable var3) {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void handleHotbarKey(MinecraftClient var0, int var1) {
      if (var0 != null && var0.player != null) {
         if (var1 >= 49 && var1 <= 57) {
            int var2 = var1 - 49;
            if (var2 >= 0 && var2 <= 8) {
               InventoryUtil.selectSlot(var0, var2);
            }
         }
      }
   }

   public static String getKeyName(int var0) {
      return GLFW.glfwGetKeyName(var0, 0);
   }

   public static boolean isNoScreenOpen(MinecraftClient var0) {
      return var0 == null || var0.currentScreen == null;
   }

   public static Object getCurrentScreen(MinecraftClient var0) {
      return var0 != null ? var0.currentScreen : null;
   }

   public static void setItemUseCooldown(MinecraftClient var0, int var1) {
      if (var0 != null) {
         ((MinecraftClientAccessor)var0).setItemUseCooldown(Math.max(0, var1));
      }
   }

   public static boolean isTitleScreen(Object var0) {
      return var0 instanceof TitleScreen;
   }

   public static void setScreenIfClient(Object var0, Object var1) {
      if (var0 instanceof MinecraftClient var2) {
         var2.setScreen((Screen)var1);
      }
   }

   public static void setScreen(Object var0) {
      MinecraftClient var1 = MinecraftClient.getInstance();
      if (var1 != null) {
         var1.setScreen((Screen)var0);
      }
   }
}
