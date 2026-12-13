package dev.priyme.legitcrystalmacro.feature;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.macro.AutoMaceMacro;
import dev.priyme.legitcrystalmacro.macro.LungeMacro;
import dev.priyme.legitcrystalmacro.macro.MaceSwapMacro;
import dev.priyme.legitcrystalmacro.macro.ShieldBreakerMacro;
import dev.priyme.legitcrystalmacro.macro.ShieldPopperMacro;
import dev.priyme.legitcrystalmacro.macro.SpearReachMacro;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import dev.priyme.legitcrystalmacro.util.TargetFilter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;

public final class StunSlamFeature {
   private static StunSlamFeature.State state = StunSlamFeature.State.IDLE;
   private static boolean keyPressed;
   private static boolean attackPressed;
   private static long actionTime;
   private static long lastAutoTriggerTime;
   private static int lastActionAge;
   private static int previousSlot = -1;
   private static int currentSlot = -1;
   private static int maceSlot = -1;
   private static double reach;
   private static boolean maceSwapMode;
   private static boolean autoMaceMode;
   private static LivingEntity target;
   private static Object lastPlayer;
   private static Object lastWorld;

   private StunSlamFeature() {
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      onWorldChange(var0);
      boolean var2 = var1 != null && var1.sattelaStunSlamKey >= 0 && InputUtil.isKeyDown(var0, var1.sattelaStunSlamKey);
      boolean var3 = var2 && !keyPressed;
      keyPressed = var2;
      boolean var4 = var0 != null
         && var0.options != null
         && RotationUtil.canInteract(var0)
         && (InputUtil.isKeyDown(var0, 0) || InputUtil.isKeyBindingDown(var0, var0.options.attackKey));
      boolean var5 = var4 && !attackPressed;
      attackPressed = var4;
      if (var1 != null
         && RotationUtil.canInteract(var0)
         && (
            autoMaceMode
               ? var1.autoMaceEnabled && var1.autoMaceStunSlam
               : (maceSwapMode ? var1.maceSwapEnabled && var1.maceSwapStunSlam : var1.sattelaStunSlamEnabled)
         )) {
         long var6 = System.currentTimeMillis();
         int var8 = var0.player.age;
         if (state == StunSlamFeature.State.SWAPPED) {
            int var17 = autoMaceMode ? var1.autoMaceSwitchDelay : (maceSwapMode ? var1.maceSwapSwitchDelay : 40);
            if (var8 != lastActionAge && var6 - actionTime >= var17) {
               reset(var0, autoMaceMode ? var1.autoMaceSwitchBack : (maceSwapMode ? var1.maceSwapSwitchBack : var1.sattelaStunSlamAutoReturn));
            }
         } else if (state == StunSlamFeature.State.WAITING) {
            if (InventoryUtil.getSelectedSlot(var0) == currentSlot
               && var6 - actionTime <= 1500L
               && target != null
               && target.isAlive()
               && !target.isRemoved()
               && !(var0.player.squaredDistanceTo(target) > (reach + 2.5) * (reach + 2.5))
               && isMace(var0.player.getInventory().getStack(maceSlot))) {
               int var16 = Math.max(10, Math.min(300, var1.sattelaStunSlamDelay));
               int var18 = var1.stunSlamMode;

               int var21 = switch (var18) {
                  case 0 -> 0;
                  case 1 -> Math.max(15, var16 + lastActionAge * 17 % 31 - 15);
                  default -> var16;
                  case 3 -> Math.max(50, var16);
               };
               int var22 = var18 == 3 ? 2 : 1;
               boolean var13 = AutoMaceMacro.isGroundedOrLanding(var0) && var8 != lastActionAge;
               double var14 = autoMaceMode ? var1.autoMaceMinFallDistance : (maceSwapMode ? var1.maceSwapMinFallDistance : 1.5);
               if ((
                     var13
                        || var8 - lastActionAge >= var22
                           && var6 - actionTime >= var21
                           && (var18 != 3 || !ShieldBreakerMacro.isBlocking(target) || var6 - actionTime >= 350L)
                  )
                  && AutoMaceMacro.isAttackAllowed(var0)
                  && AutoMaceMacro.hasLethalFall(var0, var14)) {
                  InventoryUtil.selectSlot(var0, maceSlot);
                  currentSlot = maceSlot;
                  if (!RotationUtil.attackEntityOnce(var0, target, reach)) {
                     reset(var0, true);
                  } else {
                     RotationUtil.holdRotation(100L);
                     state = StunSlamFeature.State.SWAPPED;
                     actionTime = var6;
                     lastActionAge = var8;
                  }
               }
            } else {
               reset(var0, true);
            }
         } else if (!isActive()
            && !ShieldBreakerMacro.isActive()
            && !AutoMaceMacro.isSwapping()
            && !MaceSwapMacro.isSwapActive()
            && !ShieldPopperMacro.isActive()
            && !BreachSwapFeature.isActive()
            && !SpearReachMacro.isActive()
            && !LungeMacro.isLunging()
            && var0.crosshairTarget instanceof EntityHitResult var9
            && var9.getEntity() instanceof LivingEntity var10
            && TargetFilter.isValidTarget(var0, var10, var1)) {
            boolean var20 = ShieldBreakerMacro.isBlocking(var10);
            boolean var12 = var3 || var5 && AutoMaceMacro.hasLethalFall(var0, 1.5) || var1.sattelaStunSlamAuto && var20 && var6 - lastAutoTriggerTime >= 400L;
            if ((!var1.sattelaStunSlamShieldOnly || var20) && var12) {
               beginSlam(var0, var1, var10, findMaceSlot(var0, var10), var1.sattelaStunSlamReach, false, false);
            }
         }
      } else {
         reset(var0, true);
      }
   }

   public static boolean startMaceSwap(MinecraftClient var0, MacroConfig var1, LivingEntity var2, int var3) {
      onWorldChange(var0);
      return beginSlam(var0, var1, var2, var3, var1.maceSwapReach, true, false);
   }

   public static boolean startAutoMace(MinecraftClient var0, MacroConfig var1, LivingEntity var2, int var3) {
      onWorldChange(var0);
      return beginSlam(var0, var1, var2, var3, var1.autoMaceReach, false, true);
   }

   private static boolean beginSlam(MinecraftClient var0, MacroConfig var1, LivingEntity var2, int var3, double var4, boolean var6, boolean var7) {
      if (!RotationUtil.isGliding(var0)
         && !isActive()
         && !ShieldBreakerMacro.isActive()
         && !AutoMaceMacro.isSwapping()
         && !MaceSwapMacro.isSwapActive()
         && !ShieldPopperMacro.isActive()
         && !BreachSwapFeature.isActive()
         && !SpearReachMacro.isActive()
         && !LungeMacro.isLunging()
         && var3 >= 0
         && canReachTarget(var0, var2, var4)) {
         int var8 = ShieldBreakerMacro.findAxeSlot(var0);
         if (var8 < 0) {
            return false;
         } else {
            LungeMacro.swapBack(var0, var1);
            int var9 = RotationUtil.getCachedSelectedSlot(var0);
            previousSlot = var9;
            currentSlot = var8;
            if (var8 != InventoryUtil.getSelectedSlot(var0)) {
               InventoryUtil.selectSlot(var0, var8);
            }

            if (!RotationUtil.attackEntityOnce(var0, var2, var4)) {
               reset(var0, true);
               return false;
            } else {
               maceSlot = var3;
               target = var2;
               reach = var4;
               maceSwapMode = var6;
               autoMaceMode = var7;
               actionTime = lastAutoTriggerTime = System.currentTimeMillis();
               lastActionAge = var0.player.age;
               double var10 = var7 ? var1.autoMaceMinFallDistance : (var6 ? var1.maceSwapMinFallDistance : 1.5);
               if (AutoMaceMacro.isGroundedOrLanding(var0) && AutoMaceMacro.hasLethalFall(var0, var10)) {
                  InventoryUtil.selectSlot(var0, var3);
                  currentSlot = var3;
                  if (!RotationUtil.attackEntity(var0, var2, var4)) {
                     reset(var0, true);
                     return false;
                  } else {
                     RotationUtil.holdRotation(100L);
                     state = StunSlamFeature.State.SWAPPED;
                     return true;
                  }
               } else {
                  state = StunSlamFeature.State.WAITING;
                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   private static boolean canReachTarget(MinecraftClient var0, LivingEntity var1, double var2) {
      return TargetFilter.isValidTarget(var0, var1, MacroConfig.get()) && RotationUtil.canReachEntity(var0, var1, var2);
   }

   public static boolean isActive() {
      return state != StunSlamFeature.State.IDLE;
   }

   public static String getDebugInfo() {
      return state + ",own=" + currentSlot + ",mace=" + maceSlot + ",init=" + previousSlot + ",dt=" + (System.currentTimeMillis() - actionTime);
   }

   private static void reset(MinecraftClient var0, boolean var1) {
      if (var1 && previousSlot >= 0 && currentSlot != previousSlot && var0.player != null && InventoryUtil.getSelectedSlot(var0) == currentSlot) {
         InventoryUtil.selectSlot(var0, previousSlot);
      }

      RotationUtil.invalidateSlotCache();
      maceSlot = -1;
      currentSlot = -1;
      previousSlot = -1;
      target = null;
      autoMaceMode = false;
      maceSwapMode = false;
      state = StunSlamFeature.State.IDLE;
   }

   private static void onWorldChange(MinecraftClient var0) {
      if (var0.player != lastPlayer || var0.world != lastWorld) {
         resetState();
         lastPlayer = var0.player;
         lastWorld = var0.world;
      }
   }

   public static void resetState() {
      state = StunSlamFeature.State.IDLE;
      autoMaceMode = false;
      maceSwapMode = false;
      attackPressed = false;
      keyPressed = false;
      maceSlot = -1;
      currentSlot = -1;
      previousSlot = -1;
      lastAutoTriggerTime = 0L;
      target = null;
      lastWorld = null;
      lastPlayer = null;
   }

   private static boolean isMace(ItemStack var0) {
      if (var0 == null || var0.isEmpty()) {
         return false;
      } else {
         return var0.isOf(Items.MACE) ? true : var0.getItem().toString().toLowerCase().contains("mace");
      }
   }

   public static int getMaceSlot(MinecraftClient var0) {
      return AutoMaceMacro.findBestMace(var0, null);
   }

   public static int findMaceSlot(MinecraftClient var0, LivingEntity var1) {
      return AutoMaceMacro.findBestMace(var0, var1);
   }

   private static enum State {
      IDLE,
      WAITING,
      SWAPPED;
   }
}
