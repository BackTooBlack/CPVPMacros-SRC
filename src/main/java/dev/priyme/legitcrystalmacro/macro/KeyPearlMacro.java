package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.feature.PearlCatchFeature;
import dev.priyme.legitcrystalmacro.util.BlockUtil;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public final class KeyPearlMacro {
   private static boolean keyWasPressed = false;
   private static long lastPearlTime = 0L;

   private KeyPearlMacro() {
   }

   public static void reset() {
      keyWasPressed = false;
      lastPearlTime = 0L;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var1 != null
         && var0 != null
         && var0.player != null
         && var0.world != null
         && var0.interactionManager != null
         && var0.player.isAlive()
         && !var0.player.isSpectator()) {
         boolean var2 = var1.keyPearlKey >= 0 && InputUtil.isKeyDown(var0, var1.keyPearlKey);
         if (var1.keyPearlEnabled && InputUtil.isNoScreenOpen(var0) && !var0.player.isUsingItem()) {
            if (var2 && !keyWasPressed) {
               long var3 = System.currentTimeMillis();
               if (var3 - lastPearlTime >= var1.keyPearlDelay && !isPearlOnCooldown(var0)) {
                  int var5 = InventoryUtil.findItemSlot(var0, Items.ENDER_PEARL);
                  if (var5 != -1) {
                     int var6 = InventoryUtil.getSelectedSlot(var0);
                     InventoryUtil.selectSlot(var0, var5);
                     RotationUtil.sendLookPacket(var0);
                     InputUtil.setItemUseCooldown(var0, 0);
                     boolean var7 = BlockUtil.useItem(var0, Hand.MAIN_HAND).isAccepted();
                     if (var1.keyPearlSwitchBack) {
                        InventoryUtil.selectSlot(var0, var6);
                     }

                     if (var7) {
                        lastPearlTime = var3;
                        PearlCatchFeature.setThrowTime(var3);
                     }
                  }
               }
            }

            keyWasPressed = var2;
         } else {
            keyWasPressed = var2;
         }
      } else {
         keyWasPressed = false;
      }
   }

   private static boolean isPearlOnCooldown(MinecraftClient var0) {
      return var0.player.getItemCooldownManager().isCoolingDown(Items.ENDER_PEARL.getDefaultStack());
   }
}
