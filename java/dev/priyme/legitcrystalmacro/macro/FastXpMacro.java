package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.BlockUtil;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public final class FastXpMacro {
   private static long lastThrowTime;
   private static long switchDelayUntil;
   private static int targetSlot = -1;
   private static Object cachedPlayer = null;
   private static Object cachedWorld = null;

   private FastXpMacro() {
   }

   public static void reset() {
      targetSlot = -1;
      switchDelayUntil = 0L;
      lastThrowTime = 0L;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0 != null && (var0.player != cachedPlayer || var0.world != cachedWorld)) {
         reset();
         if (var0.player != null) {
            cachedPlayer = var0.player;
         }

         if (var0.world != null) {
            cachedWorld = var0.world;
         }
      }

      if (var1 != null
         && var1.fastXpEnabled
         && var0 != null
         && var0.player != null
         && var0.world != null
         && var0.interactionManager != null
         && var0.player.isAlive()
         && !var0.player.isSpectator()
         && !var0.player.isUsingItem()
         && InputUtil.isNoScreenOpen(var0)
         && var0.options.useKey.isPressed()) {
         long var2 = System.currentTimeMillis();
         if (!var0.player.getMainHandStack().isOf(Items.EXPERIENCE_BOTTLE)) {
            int var4 = InventoryUtil.findItemSlot(var0, Items.EXPERIENCE_BOTTLE);
            if (var4 < 0) {
               targetSlot = -1;
               return;
            }

            if (targetSlot != var4) {
               targetSlot = var4;
               switchDelayUntil = var2 + Math.max(0, var1.fastXpSwitchDelay);
            }

            if (var2 < switchDelayUntil) {
               return;
            }

            InventoryUtil.selectSlot(var0, var4);
         }

         targetSlot = -1;
         if (var2 - lastThrowTime >= Math.max(1, var1.fastXpDelay) * 50L && BlockUtil.useItem(var0, Hand.MAIN_HAND).isAccepted()) {
            lastThrowTime = var2;
         }
      } else {
         targetSlot = -1;
         switchDelayUntil = 0L;
      }
   }
}
