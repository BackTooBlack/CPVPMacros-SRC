package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.feature.BreachSwapFeature;
import dev.priyme.legitcrystalmacro.feature.StunSlamFeature;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import dev.priyme.legitcrystalmacro.util.TargetFilter;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.EntityHitResult;

public final class ShieldBreakerMacro {
   private static ShieldBreakerMacro.State state = ShieldBreakerMacro.State.IDLE;
   private static int previousSlot = -1;
   private static int axeSlot = -1;
   private static int stateStartAge;
   private static int nextCycleAge;
   private static boolean triggerBotMode;
   private static double targetReach;
   private static LivingEntity target;
   private static final Set<LivingEntity> hitTargets = new HashSet<>();
   private static Object lastPlayer;
   private static Object lastWorld;

   private ShieldBreakerMacro() {
   }

   private static boolean hasBlocksAttacks(ItemStack var0) {
      return var0.get(DataComponentTypes.BLOCKS_ATTACKS) != null;
   }

   public static boolean isBlocking(LivingEntity var0) {
      if (var0 == null) {
         return false;
      } else {
         ItemStack var1 = var0.getActiveItem();
         boolean var2 = var0.isUsingItem()
            && (
               var1 != null && !var1.isEmpty() && (var1.isOf(Items.SHIELD) || hasBlocksAttacks(var1))
                  || var0.getMainHandStack().isOf(Items.SHIELD)
                  || var0.getOffHandStack().isOf(Items.SHIELD)
            );
         if (!var0.isBlocking() && !var2) {
            return false;
         } else if (var1 == null || var1.isEmpty()) {
            return var2;
         } else if (var1.isOf(Items.SHIELD)) {
            return true;
         } else {
            return var1.getItem().toString().toLowerCase().contains("shield") ? true : hasBlocksAttacks(var1) || var2;
         }
      }
   }

   public static boolean isFacingTarget(MinecraftClient var0, LivingEntity var1) {
      if (var0 != null && var0.player != null && var1 != null) {
         double var2 = var0.player.getX() - var1.getX();
         double var4 = var0.player.getZ() - var1.getZ();
         double var6 = var2 * var2 + var4 * var4;
         if (var6 < 1.0E-5) {
            return true;
         } else {
            double var8 = Math.sqrt(var6);
            var2 /= var8;
            var4 /= var8;
            float var10 = (float)Math.toRadians(var1.getYaw());
            double var11 = -Math.sin(var10);
            double var13 = Math.cos(var10);
            return var11 * var2 + var13 * var4 > 0.0;
         }
      } else {
         return false;
      }
   }

   public static int findAxeSlot(MinecraftClient var0) {
      int var1 = InventoryUtil.getSelectedSlot(var0);
      return var0.player.getMainHandStack().isIn(ItemTags.AXES) ? var1 : InventoryUtil.findSlot(var0, var0x -> var0x.isIn(ItemTags.AXES));
   }

   public static boolean isActive() {
      return state != ShieldBreakerMacro.State.IDLE;
   }

   static boolean canStartBreak(MinecraftClient var0, LivingEntity var1, double var2) {
      resetOnWorldChange(var0);
      pruneTargets();
      startBreak(var0, var1, var2, true);
      return state != ShieldBreakerMacro.State.IDLE;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      resetOnWorldChange(var0);
      if (!RotationUtil.canInteract(var0)
         || var1 == null
         || var0.player.isUsingItem()
         || (triggerBotMode ? !var1.triggerBotEnabled : !var1.shieldBreakerEnabled)) {
         finish(var0, triggerBotMode || var1 == null || var1.shieldBreakerAutoSwapBack);
      } else {
         LivingEntity var2 = var0.crosshairTarget instanceof EntityHitResult var4 && var4.getEntity() instanceof LivingEntity var3 ? var3 : null;
         pruneTargets();
         int var6 = var0.player.age;
         if (state == ShieldBreakerMacro.State.IDLE) {
            if (var1.shieldBreakerEnabled
               && !var1.triggerBotEnabled
               && isBlocking(var2)
               && !StunSlamFeature.isActive()
               && !AutoMaceMacro.isSwapping()
               && !MaceSwapMacro.isSwapActive()
               && !ShieldPopperMacro.isActive()
               && !BreachSwapFeature.isActive()
               && !SpearReachMacro.isActive()
               && !LungeMacro.isLunging()) {
               startBreak(var0, var2, Double.MAX_VALUE, false);
            }
         } else {
            boolean var7 = triggerBotMode || var1.shieldBreakerAutoSwapBack;
            if (InventoryUtil.getSelectedSlot(var0) != axeSlot) {
               finish(var0, false);
            } else {
               switch (state) {
                  case IDLE:
                  default:
                     break;
                  case SWINGING:
                     if (!canReachTarget(var0, target, targetReach)
                        || !isBlocking(target)
                        || !var0.player.getMainHandStack().isIn(ItemTags.AXES)
                        || var6 - stateStartAge > 80) {
                        finish(var0, var7);
                        return;
                     }

                     if (var6 - stateStartAge < var1.shieldBreakerAxeSwitchDelay + 1 || triggerBotMode && var0.player.getAttackCooldownProgress(0.5F) < 1.0F) {
                        return;
                     }

                     if (!RotationUtil.attackEntityOnce(var0, target, targetReach)) {
                        finish(var0, var7);
                        return;
                     }

                     hitTargets.add(target);
                     if (triggerBotMode) {
                        TriggerBotMacro.markAttackNow(var1);
                     }

                     state = ShieldBreakerMacro.State.EVALUATING;
                     stateStartAge = var6;
                     break;
                  case EVALUATING:
                     if (var6 - stateStartAge < (triggerBotMode ? 1 : var1.shieldBreakerWeaponSwitchDelay + 1)) {
                        return;
                     }

                     if (target != null && target.isBlocking() && var6 - stateStartAge < 5) {
                        return;
                     }

                     if (!triggerBotMode && var1.shieldBreakerKillSwitch && canReachTarget(var0, target, targetReach)) {
                        if (var7) {
                           swapBack(var0);
                        }

                        state = ShieldBreakerMacro.State.KILLING;
                        stateStartAge = var6;
                     } else {
                        finish(var0, var7);
                        nextCycleAge = var6 + Math.max(1, var1.shieldBreakerCycleCooldown);
                     }
                     break;
                  case KILLING:
                     if (var6 - stateStartAge < var1.shieldBreakerKillDelay + 1) {
                        return;
                     }

                     if (canReachTarget(var0, target, targetReach)) {
                        RotationUtil.attackEntityOnce(var0, target, targetReach);
                     }

                     finish(var0, false);
                     nextCycleAge = var6 + Math.max(1, var1.shieldBreakerCycleCooldown);
               }
            }
         }
      }
   }

   private static void startBreak(MinecraftClient var0, LivingEntity var1, double var2, boolean var4) {
      if (state == ShieldBreakerMacro.State.IDLE
         && RotationUtil.canInteract(var0)
         && !var0.player.isUsingItem()
         && var0.player.age >= nextCycleAge
         && isBlocking(var1)
         && !hitTargets.contains(var1)
         && canReachTarget(var0, var1, var2)) {
         int var5 = findAxeSlot(var0);
         if (var5 >= 0) {
            previousSlot = InventoryUtil.getSelectedSlot(var0);
            axeSlot = var5;
            if (previousSlot != var5) {
               InventoryUtil.selectSlot(var0, var5);
            }

            target = var1;
            targetReach = var2;
            triggerBotMode = var4;
            stateStartAge = var0.player.age;
            state = ShieldBreakerMacro.State.SWINGING;
         }
      }
   }

   private static boolean canReachTarget(MinecraftClient var0, LivingEntity var1, double var2) {
      if (var1 != null && TargetFilter.isValidTarget(var0, var1, MacroConfig.get())) {
         MacroConfig var4 = MacroConfig.get();
         return var4 != null && var4.shieldBreakerFacingCone && isBlocking(var1) && !isFacingTarget(var0, var1)
            ? false
            : RotationUtil.canReachEntity(var0, var1, var2);
      } else {
         return false;
      }
   }

   private static void pruneTargets() {
      hitTargets.removeIf(var0 -> !var0.isAlive() || var0.isRemoved() || !isBlocking(var0));
   }

   private static void swapBack(MinecraftClient var0) {
      if (previousSlot >= 0 && axeSlot != previousSlot && var0.player != null && InventoryUtil.getSelectedSlot(var0) == axeSlot) {
         InventoryUtil.selectSlot(var0, previousSlot);
         axeSlot = previousSlot;
      }
   }

   private static void finish(MinecraftClient var0, boolean var1) {
      if (var1) {
         swapBack(var0);
      }

      axeSlot = -1;
      previousSlot = -1;
      triggerBotMode = false;
      target = null;
      state = ShieldBreakerMacro.State.IDLE;
   }

   private static void resetOnWorldChange(MinecraftClient var0) {
      if (var0.player != lastPlayer || var0.world != lastWorld) {
         reset();
         lastPlayer = var0.player;
         lastWorld = var0.world;
      }
   }

   public static void reset() {
      state = ShieldBreakerMacro.State.IDLE;
      axeSlot = -1;
      previousSlot = -1;
      nextCycleAge = 0;
      triggerBotMode = false;
      target = null;
      hitTargets.clear();
      lastWorld = null;
      lastPlayer = null;
   }

   private static enum State {
      IDLE,
      SWINGING,
      EVALUATING,
      KILLING;
   }
}
