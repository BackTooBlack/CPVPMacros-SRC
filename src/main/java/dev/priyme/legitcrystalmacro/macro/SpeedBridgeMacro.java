package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public final class SpeedBridgeMacro {
   private static boolean sneaking;
   private static long sneakStartTime;
   private static Object lastPlayer = null;
   private static Object lastWorld = null;

   private SpeedBridgeMacro() {
   }

   public static void reset() {
      sneaking = false;
      sneakStartTime = 0L;
   }

   public static void releaseSneak(MinecraftClient var0) {
      if (sneaking && var0 != null && var0.options != null) {
         var0.options.sneakKey.setPressed(false);
      }

      sneaking = false;
      sneakStartTime = 0L;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0 != null && (var0.player != lastPlayer || var0.world != lastWorld)) {
         releaseSneak(var0);
         if (var0.player != null) {
            lastPlayer = var0.player;
         }

         if (var0.world != null) {
            lastWorld = var0.world;
         }
      }

      if (var1 != null
         && var1.movementSpeedBridgeEnabled
         && var0 != null
         && var0.player != null
         && var0.world != null
         && var0.player.isAlive()
         && InputUtil.isNoScreenOpen(var0)) {
         double var2 = (var0.options.forwardKey.isPressed() ? 1 : 0) - (var0.options.backKey.isPressed() ? 1 : 0);
         double var4 = (var0.options.leftKey.isPressed() ? 1 : 0) - (var0.options.rightKey.isPressed() ? 1 : 0);
         if (var0.player.isOnGround() && (var2 != 0.0 || var4 != 0.0) && (!var1.speedBridgeBackwardsOnly || !(var2 >= 0.0))) {
            double var6 = Math.toRadians(var0.player.getYaw());
            double var8 = -Math.sin(var6) * var2 + Math.cos(var6) * var4;
            double var10 = Math.cos(var6) * var2 + Math.sin(var6) * var4;
            double var12 = Math.hypot(var8, var10);
            double var14 = 0.32 / Math.max(1.0, var12);
            BlockPos var16 = BlockPos.ofFloored(var0.player.getX() + var8 * var14, var0.player.getY() - 0.1, var0.player.getZ() + var10 * var14);
            boolean var17 = var0.world.getBlockState(var16).getCollisionShape(var0.world, var16).isEmpty();
            long var18 = System.currentTimeMillis();
            if (var17) {
               sneakStartTime = var18;
               if (!var0.options.sneakKey.isPressed()) {
                  var0.options.sneakKey.setPressed(true);
                  sneaking = true;
               }
            } else if (sneaking && var18 - sneakStartTime >= Math.max(0, var1.movementSpeedBridgeDelay)) {
               releaseSneak(var0);
            }
         } else {
            releaseSneak(var0);
         }
      } else {
         releaseSneak(var0);
      }
   }
}
