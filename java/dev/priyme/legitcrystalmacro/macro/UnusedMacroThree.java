package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import net.minecraft.client.MinecraftClient;

public final class UnusedMacroThree {
   private UnusedMacroThree() {
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var1 == null || var0.player == null) {
         ;
      }
   }
}
