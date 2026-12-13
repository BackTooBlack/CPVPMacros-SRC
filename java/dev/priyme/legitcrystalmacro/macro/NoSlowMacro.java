package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;

public final class NoSlowMacro {
   private NoSlowMacro() {
   }

   public static boolean isEnabled(MacroConfig var0) {
      return var0 != null && var0.noSlowEnabled;
   }

   public static boolean isNoSlowEnabled(MacroConfig var0) {
      return isEnabled(var0);
   }

   public static void reset() {
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (isEnabled(var1) && var0.player != null && var0.getNetworkHandler() != null) {
         if (!var0.player.isDead() && !(var0.player.getHealth() <= 0.0F) && !var0.player.isSleeping()) {
            if (var0.player.isUsingItem() && !var0.player.hasVehicle()) {
               if (var1.noSlowMode == 1) {
                  int var2 = InventoryUtil.getSelectedSlot(var0);
                  if (var2 >= 0 && var2 <= 8) {
                     var0.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(var2));
                  }
               }
            }
         }
      }
   }

   public static void tickSprint(MinecraftClient var0, MacroConfig var1) {
      if (isEnabled(var1) && var0.player != null && var0.getNetworkHandler() != null) {
         if (!var0.player.isDead() && !(var0.player.getHealth() <= 0.0F) && !var0.player.isSleeping()) {
            if (var0.player.isUsingItem() && !var0.player.hasVehicle()) {
               if (var1.noSlowMode == 1 && var0.player.isSprinting()) {
                  var0.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(var0.player, Mode.START_SPRINTING));
               }
            }
         }
      }
   }
}
