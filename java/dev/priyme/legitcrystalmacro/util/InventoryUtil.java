package dev.priyme.legitcrystalmacro.util;

import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;

public final class InventoryUtil {
   private InventoryUtil() {
   }

   public static int getSelectedSlot(MinecraftClient var0) {
      return var0.player == null ? 0 : var0.player.getInventory().getSelectedSlot();
   }

   public static void selectSlot(MinecraftClient var0, int var1) {
      if (var0.player != null && var1 >= 0 && var1 <= 8) {
         var0.player.getInventory().setSelectedSlot(var1);
         if (var0.player.networkHandler != null) {
            var0.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(var1));
         }
      }
   }

   public static int findItemSlot(MinecraftClient var0, Item var1) {
      if (var0.player == null) {
         return -1;
      } else {
         for (int var2 = 0; var2 < 9; var2++) {
            ItemStack var3 = var0.player.getInventory().getStack(var2);
            if (var3.isOf(var1)) {
               return var2;
            }
         }

         return -1;
      }
   }

   public static int findSlot(MinecraftClient var0, Predicate<ItemStack> var1) {
      if (var0.player != null && var1 != null) {
         for (int var2 = 0; var2 < 9; var2++) {
            ItemStack var3 = var0.player.getInventory().getStack(var2);
            if (var1.test(var3)) {
               return var2;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static boolean isHoldingItem(MinecraftClient var0, Item var1) {
      return var0.player == null ? false : var0.player.getMainHandStack().isOf(var1) || var0.player.getOffHandStack().isOf(var1);
   }

   public static void quickMoveSlot(MinecraftClient var0, int var1) {
      if (var0.player != null && var0.interactionManager != null) {
         var0.interactionManager.clickSlot(var0.player.currentScreenHandler.syncId, var1, 0, SlotActionType.QUICK_MOVE, var0.player);
      }
   }

   public static void swapSlot(MinecraftClient var0, int var1, int var2) {
      if (var0.player != null && var0.interactionManager != null) {
         var0.interactionManager.clickSlot(var0.player.currentScreenHandler.syncId, var1, var2, SlotActionType.SWAP, var0.player);
      }
   }
}
