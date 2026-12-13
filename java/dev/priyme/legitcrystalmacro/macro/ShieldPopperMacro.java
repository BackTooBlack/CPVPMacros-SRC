package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.feature.BreachSwapFeature;
import dev.priyme.legitcrystalmacro.feature.StunSlamFeature;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.MotionTracker;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import dev.priyme.legitcrystalmacro.util.TargetFilter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.hit.EntityHitResult;

public final class ShieldPopperMacro {
   private static final int MAX_HITS_PER_TICK = 10;
   private static boolean popping = false;
   private static boolean manualActive = false;
   private static int previousSlot = -1;
   private static int maceSlot = -1;
   private static int lastMaceSlot = -1;
   private static int remainingHits = 0;
   private static int hitsDone = 0;
   private static int lastHitCount = 0;
   private static long activeUntil = 0L;
   private static LivingEntity target = null;
   private static double targetReach = 4.2;
   private static Object lastPlayer = null;
   private static Object lastWorld = null;

   private ShieldPopperMacro() {
   }

   public static void reset() {
      popping = false;
      manualActive = false;
      previousSlot = -1;
      maceSlot = -1;
      lastMaceSlot = -1;
      remainingHits = 0;
      hitsDone = 0;
      lastHitCount = 0;
      activeUntil = 0L;
      target = null;
      lastPlayer = null;
      lastWorld = null;
   }

   public static boolean isActive() {
      return popping || activeUntil > 0L;
   }

   public static int getLastHitCount() {
      return lastHitCount;
   }

   public static boolean isModeEnabled(MacroConfig var0, ShieldPopperMacro.Mode var1) {
      if (var0 != null && var0.shieldPopperEnabled && var1 != null) {
         return switch (var1) {
            case AUTO_MACE -> var0.shieldPopperAutoMace;
            case MACE_SWAP -> var0.shieldPopperMaceSwap;
            case TRIGGER_BOT -> var0.shieldPopperTriggerBot;
            case MANUAL -> var0.shieldPopperManual;
         };
      } else {
         return false;
      }
   }

   public static int computeHitCount(int var0, double var1, int var3, MacroConfig var4) {
      int var5 = var4 != null ? Math.max(1, var4.shieldPopperMaxHits) : 180;
      if (var4 != null && var4.shieldPopperHitsMode == 1) {
         return Math.max(1, Math.min(var5, var4.shieldPopperFixedHits));
      } else {
         double var6 = Math.max(1.5, var1);
         double var8 = var6 <= 3.0 ? 4.0 * var6 : (var6 <= 8.0 ? 12.0 + 2.0 * (var6 - 3.0) : 22.0 + (var6 - 8.0));
         var8 += 0.5 * Math.max(0, var3) * var6;
         double var10 = Math.max(4.0, Math.floor(6.0 + var8) + 1.0);
         int var12 = var0 > 0 ? var0 : 336;
         int var13 = var4 != null ? Math.max(0, var4.shieldPopperExtraHits) : 4;
         int var14 = (int)Math.ceil(var12 / var10) + var13;
         return Math.max(2, Math.min(var5, var14));
      }
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0.player != lastPlayer || var0.world != lastWorld) {
         reset();
         lastPlayer = var0.player;
         lastWorld = var0.world;
      }

      if (var1 != null && var1.shieldPopperEnabled && RotationUtil.canInteract(var0)) {
         long var2 = System.currentTimeMillis();
         if (popping) {
            updatePop(var0, var1, var2);
         } else {
            if (activeUntil > 0L && var2 >= activeUntil) {
               swapBack(var0);
               clearState();
            }
         }
      } else {
         swapBack(var0);
         clearState();
      }
   }

   public static boolean isManualPopStarted(MinecraftClient var0, MacroConfig var1) {
      if (!manualActive
         && isModeEnabled(var1, ShieldPopperMacro.Mode.MANUAL)
         && !isActive()
         && !LungeMacro.isLunging()
         && !LungeMacro.isAttacking()
         && !SpearReachMacro.isActive()
         && !StunSlamFeature.isActive()
         && !ShieldBreakerMacro.isActive()
         && !AutoMaceMacro.isSwapping()
         && !MaceSwapMacro.isSwapActive()
         && !BreachSwapFeature.isActive()) {
         if (!(RotationUtil.canInteract(var0) && var0.crosshairTarget instanceof EntityHitResult var2)) {
            return false;
         } else if (var2.getEntity() instanceof LivingEntity var8) {
            manualActive = true;

            boolean var9;
            try {
               var9 = isPopStarted(var0, var1, var8, 4.5, ShieldPopperMacro.Mode.MANUAL);
            } finally {
               manualActive = false;
            }

            return var9;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isPopStarted(MinecraftClient var0, MacroConfig var1, LivingEntity var2, double var3, ShieldPopperMacro.Mode var5) {
      if (!isModeEnabled(var1, var5) || isActive()) {
         return false;
      } else if (!RotationUtil.canInteract(var0) || RotationUtil.isGliding(var0) || var2 == null || !TargetFilter.isValidTarget(var0, var2, var1)) {
         return false;
      } else if (!RotationUtil.canReachEntity(var0, var2, var3)) {
         return false;
      } else {
         double var6 = MotionTracker.getFallDistance(var0.player.fallDistance);
         if (AutoMaceMacro.isAttackAllowed(var0) && !(var6 <= 1.5) && !(var6 < var1.shieldPopperMinFallDistance)) {
            boolean var8 = ShieldBreakerMacro.isBlocking(var2);
            if (!var1.shieldPopperOnlyBlocking || var8 && ShieldBreakerMacro.isFacingTarget(var0, var2)) {
               int var9 = InventoryUtil.getSelectedSlot(var0);
               int var10 = isMace(var0.player.getMainHandStack()) ? var9 : (var1.shieldPopperSwapToMace ? StunSlamFeature.findMaceSlot(var0, var2) : -1);
               if (var10 >= 0 && RotationUtil.beginAttack(var0)) {
                  LungeMacro.swapBack(var0, var1);
                  int var11 = RotationUtil.getCachedSelectedSlot(var0);
                  ItemStack var12 = var0.player.getInventory().getStack(var10);
                  int var13 = getDensityLevel(var12);
                  int var14 = getShieldDurability(var2);
                  int var15 = computeHitCount(var14, var6, var13, var1);
                  lastPlayer = var0.player;
                  lastWorld = var0.world;
                  previousSlot = var11;
                  maceSlot = var10;
                  lastMaceSlot = var10;
                  if (var9 != var10) {
                     InventoryUtil.selectSlot(var0, var10);
                  }

                  long var16 = System.currentTimeMillis();
                  if (var1.shieldPopperPopMode == 1) {
                     popping = true;
                     target = var2;
                     targetReach = var3;
                     remainingHits = var15;
                     hitsDone = 0;
                     updatePop(var0, var1, var16);
                     return true;
                  } else {
                     int var18 = 0;
                     boolean var19 = var1.shieldPopperPopMode == 2;

                     for (int var20 = 0;
                        var20 < var15
                           && RotationUtil.canReachEntity(var0, var2, var3)
                           && (!var19 || var20 < 1 || ShieldBreakerMacro.isBlocking(var2))
                           && RotationUtil.attackEntity(var0, var2, var3);
                        var20++
                     ) {
                        var18++;
                     }

                     if (RotationUtil.canReachEntity(var0, var2, var3) && RotationUtil.attackEntity(var0, var2, var3)) {
                        var18++;
                     }

                     lastHitCount = var18;
                     if (var18 == 0) {
                        swapBack(var0);
                        clearState();
                        return false;
                     } else {
                        RotationUtil.holdRotation(100L);
                        if (previousSlot != maceSlot) {
                           activeUntil = var16 + 40L;
                        } else {
                           clearState();
                        }

                        return true;
                     }
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   private static void updatePop(MinecraftClient var0, MacroConfig var1, long var2) {
      if (target != null
         && target.isAlive()
         && !target.isRemoved()
         && InventoryUtil.getSelectedSlot(var0) == maceSlot
         && AutoMaceMacro.isAttackAllowed(var0)
         && RotationUtil.canReachEntity(var0, target, targetReach)) {
         int var4 = Math.min(10, remainingHits);

         for (int var5 = 0; var5 < var4; var5++) {
            if (var1.shieldPopperOnlyBlocking && hitsDone >= 1 && !ShieldBreakerMacro.isBlocking(target)) {
               remainingHits = 0;
               break;
            }

            if (!RotationUtil.canReachEntity(var0, target, targetReach) || !RotationUtil.attackEntity(var0, target, targetReach)) {
               break;
            }

            hitsDone++;
            remainingHits--;
         }

         if (remainingHits <= 0 || var1.shieldPopperOnlyBlocking && !ShieldBreakerMacro.isBlocking(target)) {
            if (RotationUtil.canReachEntity(var0, target, targetReach) && RotationUtil.attackEntity(var0, target, targetReach)) {
               hitsDone++;
            }

            lastHitCount = hitsDone;
            if (hitsDone > 0) {
               RotationUtil.holdRotation(100L);
            }

            finishPop(var0, var2, hitsDone > 0);
         }
      } else {
         lastHitCount = hitsDone;
         finishPop(var0, var2, hitsDone > 0);
      }
   }

   private static void finishPop(MinecraftClient var0, long var1, boolean var3) {
      popping = false;
      target = null;
      remainingHits = 0;
      hitsDone = 0;
      if (var3 && previousSlot >= 0 && previousSlot != maceSlot) {
         activeUntil = var1 + 40L;
      } else {
         swapBack(var0);
         clearState();
      }
   }

   private static void swapBack(MinecraftClient var0) {
      if (var0 != null && var0.player != null && previousSlot >= 0 && maceSlot != previousSlot && InventoryUtil.getSelectedSlot(var0) == maceSlot) {
         InventoryUtil.selectSlot(var0, previousSlot);
      }

      RotationUtil.invalidateSlotCache();
   }

   private static void clearState() {
      popping = false;
      previousSlot = -1;
      maceSlot = -1;
      lastMaceSlot = -1;
      remainingHits = 0;
      hitsDone = 0;
      activeUntil = 0L;
      target = null;
   }

   private static int getShieldDurability(LivingEntity var0) {
      ItemStack var1 = var0.getActiveItem();
      return var1 != null && !var1.isEmpty() && var1.getMaxDamage() > 0 ? Math.max(1, var1.getMaxDamage() - var1.getDamage()) : 336;
   }

   private static boolean isMace(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && (var0.isOf(Items.MACE) || var0.getItem().toString().toLowerCase().contains("mace"));
   }

   private static int getDensityLevel(ItemStack var0) {
      if (!isMace(var0)) {
         return 0;
      } else {
         try {
            ItemEnchantmentsComponent var1 = (ItemEnchantmentsComponent)var0.get(DataComponentTypes.ENCHANTMENTS);
            if (var1 == null) {
               return 0;
            }

            for (RegistryEntry var3 : var1.getEnchantments()) {
               if (var3.getIdAsString().toLowerCase().contains("density")) {
                  return var1.getLevel(var3);
               }
            }
         } catch (Throwable var4) {
         }

         return 0;
      }
   }

   public static enum Mode {
      AUTO_MACE,
      MACE_SWAP,
      TRIGGER_BOT,
      MANUAL;
   }
}
