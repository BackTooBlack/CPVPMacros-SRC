package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;

public final class NoInteractMacro {
   private NoInteractMacro() {
   }

   public static boolean shouldCancelInteraction(MinecraftClient var0, BlockHitResult var1) {
      MacroConfig var2 = MacroConfig.get();
      if (var2 == null || !var2.noInteractEnabled || var0.world == null || var1 == null) {
         return false;
      } else if (var0.player != null && var0.player.shouldCancelInteraction()) {
         return false;
      } else {
         Block var3 = var0.world.getBlockState(var1.getBlockPos()).getBlock();
         return var3 == Blocks.CHEST || var3 == Blocks.TRAPPED_CHEST || var3 == Blocks.ENDER_CHEST || var3 == Blocks.BARREL || var3 instanceof ShulkerBoxBlock;
      }
   }
}
