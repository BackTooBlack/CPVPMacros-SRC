package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.mixin.HandledScreenAccessor;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public final class HoverTotemMacro {
   private static Object trackedScreen = null;
   private static int syncId = -1;
   private static int lastHoveredSlotId = -1;
   private static int hoverCount = 0;
   private static long hoverStartTime = 0L;
   private static long hoverDelayMs = 0L;
   private static int lastMovedSlotId = -1;
   private static int lastMoveAge = -1;
   private static Object cachedPlayer = null;
   private static Object cachedWorld = null;

   private HoverTotemMacro() {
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

      if (var1 != null && var1.hoverTotemEnabled && var0 != null && var0.player != null && var0.interactionManager != null && var0.player.isAlive()) {
         if (var0.currentScreen instanceof HandledScreen var2) {
            ScreenHandler var11 = var2.getScreenHandler();
            if (var11 != var0.player.currentScreenHandler) {
               reset();
            } else {
               if (var0.currentScreen != trackedScreen || var11.syncId != syncId) {
                  reset();
                  trackedScreen = var0.currentScreen;
                  syncId = var11.syncId;
               }

               if (!var11.getCursorStack().isEmpty()) {
                  reset();
               } else {
                  Slot var4 = ((HandledScreenAccessor)var2).getFocusedSlot();
                  if (var4 != null && var4.id >= 0 && var4.hasStack() && !var4.getStack().isEmpty()) {
                     if (var4.inventory == var0.player.getInventory() && var4.getIndex() == 40) {
                        reset();
                     } else if (!var4.canTakeItems(var0.player)) {
                        reset();
                     } else {
                        ItemStack var5 = var4.getStack();
                        if (var1.hoverPotionEnabled && var5.getItem() instanceof PotionItem) {
                           reset();
                        } else {
                           long var6 = System.currentTimeMillis();
                           int var8 = var4.id;
                           if (var8 != lastHoveredSlotId) {
                              lastHoveredSlotId = var8;
                              hoverCount = 1;
                              hoverStartTime = var6;
                              hoverDelayMs = Math.max(0, var1.hoverTotemDelayMs);
                              lastMovedSlotId = -1;
                           } else {
                              hoverCount++;
                           }

                           if (var8 != lastMovedSlotId) {
                              if ((var1.hoverTotemDelayMs <= 0 || hoverCount >= 2) && var6 - hoverStartTime >= hoverDelayMs) {
                                 int var9 = var0.player.age;
                                 if (lastMoveAge != var9) {
                                    int var10 = var5.isOf(Items.TOTEM_OF_UNDYING)
                                       ? findTotemDestination(var0, var1, var4)
                                       : (var1.hoverTotemHotbar ? var1.hoverTotemHotbarSlot - 1 : 40);
                                    if (!canMoveToSlot(var0, var4, var10)) {
                                       return;
                                    }

                                    InventoryUtil.swapSlot(var0, var8, var10);
                                    lastMovedSlotId = var8;
                                    lastMoveAge = var9;
                                 }
                              }
                           }
                        }
                     }
                  } else {
                     reset();
                  }
               }
            }
         } else {
            reset();
            lastMovedSlotId = -1;
            trackedScreen = null;
            syncId = -1;
         }
      } else {
         reset();
      }
   }

   private static int findTotemDestination(MinecraftClient var0, MacroConfig var1, Slot var2) {
      int var3 = var1.getHoverTotemTargetMask();
      if ((var3 & 512) != 0 && !var0.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) && canMoveToSlot(var0, var2, 40)) {
         return 40;
      } else {
         int var4 = -1;

         for (int var5 = 0; var5 < 9; var5++) {
            if ((var3 & 1 << var5) != 0 && canMoveToSlot(var0, var2, var5)) {
               ItemStack var6 = var0.player.getInventory().getStack(var5);
               if (var6.isEmpty()) {
                  return var5;
               }

               if (var4 == -1 && !var6.isOf(Items.TOTEM_OF_UNDYING)) {
                  var4 = var5;
               }
            }
         }

         return var4;
      }
   }

   private static boolean canMoveToSlot(MinecraftClient var0, Slot var1, int var2) {
      if (var2 >= 0 && (var2 <= 8 || var2 == 40)) {
         if (var1.inventory == var0.player.getInventory() && var1.getIndex() == var2) {
            return false;
         } else {
            ItemStack var3 = var2 == 40 ? var0.player.getOffHandStack() : var0.player.getInventory().getStack(var2);
            return var3.isEmpty() || var1.canInsert(var3) && var3.getCount() <= var1.getMaxItemCount(var3);
         }
      } else {
         return false;
      }
   }

   public static void reset() {
      lastHoveredSlotId = -1;
      hoverCount = 0;
      hoverStartTime = 0L;
      hoverDelayMs = 0L;
      trackedScreen = null;
      syncId = -1;
      lastMovedSlotId = -1;
      lastMoveAge = -1;
   }
}
