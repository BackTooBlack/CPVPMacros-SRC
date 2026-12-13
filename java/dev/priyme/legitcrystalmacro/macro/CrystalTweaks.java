package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import net.minecraft.client.MinecraftClient;

public final class CrystalTweaks {
   private CrystalTweaks() {
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var1 != null && var1.crystalTweaksEnabled) {
         if (var0.player != null) {
            if (var1.crystalTweaksZeroDelay && !CrystalMacro.isStandingOnObsidian(var0)) {
               InputUtil.setItemUseCooldown(var0, 0);
            }
         }
      }
   }
}
