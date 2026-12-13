package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class PanicMacro {
   private static boolean wasPanicKeyPressed = false;

   private PanicMacro() {
   }

   public static void reset() {
      wasPanicKeyPressed = false;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var1 == null || var0 == null || var0.player == null || var0.world == null || !var1.playerPanicEnabled) {
         wasPanicKeyPressed = false;
      } else if (InputUtil.isNoScreenOpen(var0)) {
         if (var1.playerPanicKey >= 0) {
            boolean var2 = InputUtil.isKeyDown(var0, var1.playerPanicKey);
            if (var2 && !wasPanicKeyPressed) {
               disconnect(var0, "Panic key pressed!");
               wasPanicKeyPressed = true;
               return;
            }

            wasPanicKeyPressed = var2;
         }
      } else {
         wasPanicKeyPressed = var1.playerPanicKey >= 0 && InputUtil.isKeyDown(var0, var1.playerPanicKey);
      }
   }

   private static void disconnect(MinecraftClient var0, String var1) {
      if (var0.getNetworkHandler() != null && var0.getNetworkHandler().getConnection() != null) {
         var0.getNetworkHandler().getConnection().disconnect(Text.literal("§c[Panic Disconnect] " + var1));
      }
   }
}
