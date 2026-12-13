package dev.priyme.legitcrystalmacro.util;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import java.util.concurrent.ThreadLocalRandom;

public final class DelayUtil {
   private DelayUtil() {
   }

   public static int randomizeDelay(int var0, MacroConfig var1) {
      var0 = Math.max(0, var0);
      if (var1 != null && var1.randomizeDelays && var0 != 0) {
         ThreadLocalRandom var2 = ThreadLocalRandom.current();
         if (var1.humanizerGaussian) {
            double var7 = var1.randomizationRange / 2.0;
            int var5 = (int)Math.round(var2.nextGaussian() * var7);
            var5 = Math.max(-var1.randomizationRange, Math.min(var1.randomizationRange, var5));
            return Math.max(0, var0 + var5);
         } else {
            int var3 = var2.nextInt(-var1.randomizationRange, var1.randomizationRange + 1);
            return Math.max(0, var0 + var3);
         }
      } else {
         return var0;
      }
   }
}
