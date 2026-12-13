package dev.priyme.legitcrystalmacro.util;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.hit.BlockHitResult;

public final class ServerSyncUtil {
   private static int lastSlot = -1;
   private static Object lastPlayer = null;
   private static Object lastWorld = null;

   private ServerSyncUtil() {
   }

   public static void reset() {
      lastSlot = -1;
      lastPlayer = null;
      lastWorld = null;
   }

   public static void syncSelectedSlot(MinecraftClient var0) {
      if (var0 != null && var0.player != null && var0.getNetworkHandler() != null) {
         MacroConfig var1 = MacroConfig.get();
         if (var1 == null || var1.serverSync) {
            int var2 = InventoryUtil.getSelectedSlot(var0);
            if (var0.player != lastPlayer || var0.world != lastWorld || var2 != lastSlot) {
               lastPlayer = var0.player;
               lastWorld = var0.world;
               lastSlot = var2;
               var0.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(var2));
            }
         }
      }
   }

   public static void forceSyncSelectedSlot(MinecraftClient var0) {
      if (var0 != null && var0.player != null && var0.getNetworkHandler() != null) {
         int var1 = InventoryUtil.getSelectedSlot(var0);
         lastPlayer = var0.player;
         lastWorld = var0.world;
         lastSlot = var1;
         var0.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(var1));
      }
   }

   public static boolean opensContainer(MinecraftClient var0, BlockHitResult var1) {
      if (var0 != null && var0.player != null && var0.world != null && var1 != null) {
         MacroConfig var2 = MacroConfig.get();
         if (var2 != null && !var2.serverSync) {
            return false;
         } else if (var0.player.isSneaking()) {
            return false;
         } else {
            BlockState var3 = var0.world.getBlockState(var1.getBlockPos());
            Block var4 = var3.getBlock();
            return var0.world.getBlockEntity(var1.getBlockPos()) != null
               ? true
               : var4 == Blocks.CHEST
                  || var4 == Blocks.TRAPPED_CHEST
                  || var4 == Blocks.ENDER_CHEST
                  || var4 == Blocks.BARREL
                  || var4 instanceof ShulkerBoxBlock
                  || var4 == Blocks.CRAFTING_TABLE
                  || var4 == Blocks.ANVIL
                  || var4 == Blocks.CHIPPED_ANVIL
                  || var4 == Blocks.DAMAGED_ANVIL
                  || var4 == Blocks.HOPPER
                  || var4 == Blocks.DISPENSER
                  || var4 == Blocks.DROPPER
                  || var4 == Blocks.FURNACE
                  || var4 == Blocks.BLAST_FURNACE
                  || var4 == Blocks.SMOKER
                  || var4 == Blocks.ENCHANTING_TABLE
                  || var4 == Blocks.BREWING_STAND
                  || var4 == Blocks.BEACON
                  || var4 == Blocks.LOOM
                  || var4 == Blocks.CARTOGRAPHY_TABLE
                  || var4 == Blocks.GRINDSTONE
                  || var4 == Blocks.SMITHING_TABLE
                  || var4 == Blocks.STONECUTTER;
         }
      } else {
         return false;
      }
   }
}
