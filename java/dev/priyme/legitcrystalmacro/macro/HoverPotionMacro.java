package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.mixin.HandledScreenAccessor;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public final class HoverPotionMacro {
   private static Object trackedScreen = null;
   private static int focusedSlotId = -1;
   private static long hoverStartTime = 0L;
   private static int lastHandledSlotId = -1;
   private static Object cachedPlayer = null;
   private static Object cachedWorld = null;

   private HoverPotionMacro() {
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0 != null && (var0.player != cachedPlayer || var0.world != cachedWorld)) {
         reset();
         if (var0.player != null) {
            cachedPlayer = var0.player;
         }

         if (var0.world != null) {
            cachedWorld = var0.world;
         }
      }

      if (var1 != null && var1.hoverPotionEnabled && var0 != null && var0.player != null && var0.interactionManager != null && var0.player.isAlive()) {
         if (var0.currentScreen instanceof HandledScreen var2) {
            if (var0.currentScreen != trackedScreen) {
               reset();
               trackedScreen = var0.currentScreen;
            }

            ScreenHandler var10 = var2.getScreenHandler();
            if (var10 == var0.player.currentScreenHandler && var10.getCursorStack().isEmpty()) {
               Slot var4 = ((HandledScreenAccessor)var2).getFocusedSlot();
               if (var4 != null
                  && var4.id >= 0
                  && var4.hasStack()
                  && var4.canTakeItems(var0.player)
                  && (var4.inventory != var0.player.getInventory() || var4.getIndex() != 40)) {
                  ItemStack var5 = var4.getStack();
                  if (!(var5.getItem() instanceof PotionItem)) {
                     reset();
                  } else {
                     int var6 = Math.max(0, Math.min(8, var1.hoverPotionTargetSlot - 1));
                     if (var4.inventory == var0.player.getInventory() && var4.getIndex() == var6) {
                        reset();
                     } else {
                        ItemStack var7 = var0.player.getInventory().getStack(var6);
                        if (var7.isEmpty() || var4.canInsert(var7) && var7.getCount() <= var4.getMaxItemCount(var7)) {
                           long var8 = System.currentTimeMillis();
                           if (var4.id != focusedSlotId) {
                              focusedSlotId = var4.id;
                              hoverStartTime = var8;
                              lastHandledSlotId = -1;
                           } else {
                              if (var8 - hoverStartTime >= var1.hoverPotionDelay && var4.id != lastHandledSlotId) {
                                 InventoryUtil.swapSlot(var0, var4.id, var6);
                                 lastHandledSlotId = var4.id;
                              }
                           }
                        } else {
                           reset();
                        }
                     }
                  }
               } else {
                  reset();
               }
            } else {
               reset();
            }
         } else {
            reset();
            lastHandledSlotId = -1;
            trackedScreen = null;
         }
      } else {
         reset();
         lastHandledSlotId = -1;
         trackedScreen = null;
      }
   }

   public static void reset() {
      focusedSlotId = -1;
      hoverStartTime = 0L;
      lastHandledSlotId = -1;
      trackedScreen = null;
   }
}
