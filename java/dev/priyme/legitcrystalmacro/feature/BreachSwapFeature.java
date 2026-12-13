package dev.priyme.legitcrystalmacro.feature;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.macro.AutoMaceMacro;
import dev.priyme.legitcrystalmacro.macro.LungeMacro;
import dev.priyme.legitcrystalmacro.macro.MaceSwapMacro;
import dev.priyme.legitcrystalmacro.macro.ShieldBreakerMacro;
import dev.priyme.legitcrystalmacro.macro.ShieldPopperMacro;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import dev.priyme.legitcrystalmacro.util.TargetFilter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.hit.EntityHitResult;

public final class BreachSwapFeature {
   private static boolean keyPressed = false;
   private static int swapState = 0;
   private static int previousSlot = -1;
   private static long swapStartTime = 0L;
   private static int maceSlot = -1;

   private BreachSwapFeature() {
   }

   public static boolean isActive() {
      return swapState != 0;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var1 == null || !var1.sattelaBreachSwapEnabled) {
         keyPressed = false;
         restoreSlot(var0);
      } else if (var0.player != null && var0.world != null && var0.interactionManager != null) {
         boolean var2 = var1.sattelaBreachSwapKey >= 0 && InputUtil.isKeyDown(var0, var1.sattelaBreachSwapKey);
         if (var0.currentScreen != null) {
            keyPressed = var2;
            restoreSlot(var0);
         } else {
            long var3 = System.currentTimeMillis();
            boolean var5 = var2 && !keyPressed;
            keyPressed = var2;
            if (swapState == 0 && var5) {
               if (StunSlamFeature.isActive()
                  || AutoMaceMacro.isSwapping()
                  || MaceSwapMacro.isSwapActive()
                  || ShieldPopperMacro.isActive()
                  || ShieldBreakerMacro.isActive()
                  || LungeMacro.isLunging()) {
                  return;
               }

               if (RotationUtil.isGliding(var0)) {
                  return;
               }

               Entity var8 = findTarget(var0, 4.5F);
               if (var8 != null) {
                  int var7 = findBestMaceSlot(var0);
                  if (var7 != -1) {
                     previousSlot = RotationUtil.getCachedSelectedSlot(var0);
                     maceSlot = var7;
                     InventoryUtil.selectSlot(var0, var7);
                     if (!RotationUtil.attackEntityOnce(var0, var8, Double.MAX_VALUE)) {
                        restoreSlot(var0);
                        return;
                     }

                     RotationUtil.holdRotation(100L);
                     swapStartTime = var3;
                     swapState = 1;
                  }
               }
            } else if (swapState == 1) {
               long var6 = Math.max(0, Math.min(500, var1.sattelaBreachSwapDelay));
               if (var3 - swapStartTime >= var6) {
                  restoreSlot(var0);
               }
            }
         }
      } else {
         restoreSlot(var0);
      }
   }

   public static void reset() {
      previousSlot = -1;
      maceSlot = -1;
      swapState = 0;
      keyPressed = false;
      swapStartTime = 0L;
   }

   private static void restoreSlot(MinecraftClient var0) {
      if (previousSlot != -1 && var0.player != null && InventoryUtil.getSelectedSlot(var0) == maceSlot) {
         InventoryUtil.selectSlot(var0, previousSlot);
      }

      RotationUtil.invalidateSlotCache();
      previousSlot = -1;
      maceSlot = -1;
      swapState = 0;
   }

   private static Entity findTarget(MinecraftClient var0, float var1) {
      return var0.crosshairTarget instanceof EntityHitResult var2
            && var2.getEntity() instanceof LivingEntity var3
            && TargetFilter.isValidTarget(var0, var3, MacroConfig.get())
            && RotationUtil.canReachEntity(var0, var3, var1)
         ? var3
         : null;
   }

   private static boolean isMace(ItemStack var0) {
      if (var0 == null || var0.isEmpty()) {
         return false;
      } else {
         return var0.isOf(Items.MACE) ? true : var0.getItem().toString().toLowerCase().contains("mace");
      }
   }

   private static int getBreachLevel(ItemStack var0) {
      if (!isMace(var0)) {
         return 0;
      } else {
         try {
            ItemEnchantmentsComponent var1 = (ItemEnchantmentsComponent)var0.get(DataComponentTypes.ENCHANTMENTS);
            if (var1 == null) {
               return 0;
            }

            for (RegistryEntry var3 : var1.getEnchantments()) {
               String var4 = var3.getIdAsString().toLowerCase();
               if (var4.contains("breach")) {
                  return var1.getLevel(var3);
               }
            }
         } catch (Throwable var5) {
         }

         return 0;
      }
   }

   private static boolean hasWindBurst(ItemStack var0) {
      if (!isMace(var0)) {
         return false;
      } else {
         try {
            ItemEnchantmentsComponent var1 = (ItemEnchantmentsComponent)var0.get(DataComponentTypes.ENCHANTMENTS);
            if (var1 == null) {
               return false;
            }

            for (RegistryEntry var3 : var1.getEnchantments()) {
               String var4 = var3.getIdAsString().toLowerCase();
               if (var4.contains("wind_burst")) {
                  return true;
               }
            }
         } catch (Throwable var5) {
         }

         return false;
      }
   }

   private static int findBestMaceSlot(MinecraftClient var0) {
      if (var0.player == null) {
         return -1;
      } else {
         int var1 = -1;
         int var2 = 0;

         for (int var3 = 0; var3 < 9; var3++) {
            ItemStack var4 = var0.player.getInventory().getStack(var3);
            if (isMace(var4) && !hasWindBurst(var4)) {
               int var5 = getBreachLevel(var4);
               if (var5 > var2) {
                  var2 = var5;
                  var1 = var3;
               }
            }
         }

         return var1;
      }
   }
}
