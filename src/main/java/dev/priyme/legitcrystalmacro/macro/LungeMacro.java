package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.feature.BreachSwapFeature;
import dev.priyme.legitcrystalmacro.feature.StunSlamFeature;
import dev.priyme.legitcrystalmacro.mixin.MinecraftClientAccessor;
import dev.priyme.legitcrystalmacro.util.FriendUtil;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttackRangeComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;

public final class LungeMacro {
   private static LungeMacro.State state = LungeMacro.State.IDLE;
   private static int lungeStartAge;
   private static boolean wasKeyPressed;
   private static boolean awaitingKeyRelease;
   private static boolean attacking;
   private static int previousSlot = -1;
   private static int lungeSlot = -1;
   private static int swapBackAge;
   private static int lastAttackAge = -1;
   private static long lastLungeTime;
   private static Object lastPlayer;
   private static Object lastWorld;

   private LungeMacro() {
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      resetIfContextChanged(var0);
      boolean var2 = var1 != null && var1.lungeMacroKey >= 0 && InputUtil.isKeyDown(var0, var1.lungeMacroKey);
      boolean var3 = var2 && !wasKeyPressed;
      wasKeyPressed = var2;
      if (!var2) {
         awaitingKeyRelease = false;
      }

      boolean var4 = var1 != null && var1.lungeMacroEnabled && RotationUtil.canInteract(var0);
      boolean var5 = StunSlamFeature.isActive()
         || AutoMaceMacro.isSwapping()
         || ShieldBreakerMacro.isActive()
         || MaceSwapMacro.isSwapActive()
         || ShieldPopperMacro.isActive()
         || BreachSwapFeature.isActive()
         || SpearReachMacro.isActive();
      if (state == LungeMacro.State.SWAPPING_BACK) {
         if (var3
            && var4
            && !var5
            && InventoryUtil.getSelectedSlot(var0) == lungeSlot
            && isLungeSpear(var0.player.getMainHandStack())
            && canPerformAction(var0, true)) {
            lungeStartAge = var0.player.age - 1;
            state = LungeMacro.State.LUNGING;
            tick(var0, var1);
         } else {
            if (!var4 || InventoryUtil.getSelectedSlot(var0) != lungeSlot || var0.player.age >= swapBackAge) {
               resetLunge(var0, var1 == null || var1.lungeSwapBack);
            }
         }
      } else if (state == LungeMacro.State.LUNGING) {
         if (!var4
            || var5
            || InventoryUtil.getSelectedSlot(var0) != lungeSlot
            || !isLungeSpear(var0.player.getMainHandStack())
            || !canPerformAction(var0, true)
            || var0.player.age - lungeStartAge > 40) {
            resetLunge(var0, true);
            awaitingKeyRelease = var2;
         } else if (var0.player.age > lungeStartAge && tryAttack(var0)) {
            int var10 = Math.max(0, var1.lungeSwapBackDelay);
            if (var1.lungeRandomize) {
               var10 += ThreadLocalRandom.current().nextInt(2);
            }

            if (var10 == 0) {
               resetLunge(var0, var1 == null || var1.lungeSwapBack);
            } else {
               swapBackAge = var0.player.age + var10;
               state = LungeMacro.State.SWAPPING_BACK;
            }
         }
      } else if (var4 && !awaitingKeyRelease && !var5) {
         long var6 = System.currentTimeMillis();
         if (var3 || var1.lungeContinuous && var2 && var6 - lastLungeTime >= var1.lungeContinuousDelay) {
            int var8 = InventoryUtil.getSelectedSlot(var0);
            int var9 = InventoryUtil.findSlot(var0, LungeMacro::isLungeSpear);
            if (var9 >= 0 && !var0.player.isUsingItem() && canPerformAction(var0, true)) {
               if (var9 == var8) {
                  if (!tryAttack(var0)) {
                     previousSlot = -1;
                     lungeSlot = var8;
                     lungeStartAge = var0.player.age - 1;
                     state = LungeMacro.State.LUNGING;
                  }
               } else {
                  previousSlot = var8;
                  lungeSlot = var9;
                  lungeStartAge = var0.player.age;
                  InventoryUtil.selectSlot(var0, var9);
                  state = LungeMacro.State.LUNGING;
               }
            }
         }
      }
   }

   public static boolean isLunging() {
      return state != LungeMacro.State.IDLE;
   }

   public static boolean isAttacking() {
      return attacking;
   }

   public static void swapBack(MinecraftClient var0, MacroConfig var1) {
      resetIfContextChanged(var0);
      resetLunge(var0, state == LungeMacro.State.LUNGING || var1.lungeSwapBack);
      awaitingKeyRelease = true;
   }

   private static void resetLunge(MinecraftClient var0, boolean var1) {
      if (var1 && previousSlot >= 0 && var0.player != null && InventoryUtil.getSelectedSlot(var0) == lungeSlot) {
         InventoryUtil.selectSlot(var0, previousSlot);
      }

      lungeSlot = -1;
      previousSlot = -1;
      state = LungeMacro.State.IDLE;
   }

   static boolean tryAttack(MinecraftClient var0) {
      resetIfContextChanged(var0);
      if (RotationUtil.canInteract(var0) && var0.player.age != lastAttackAge) {
         ItemStack var1 = var0.player.getMainHandStack();
         if (var1.isOf(Items.TRIDENT) && hasEnchantment(var1, Enchantments.RIPTIDE)) {
            if (!var0.player.isUsingItem()
               || var0.player.getActiveHand() != Hand.MAIN_HAND
               || var0.player.getItemUseTime() < 10
               || !var0.player.isTouchingWaterOrRain()
               || !canPerformAction(var0, false)) {
               return false;
            }

            var0.interactionManager.stopUsingItem(var0.player);
         } else {
            if (!canAttackWithStack(var0, var1) || !RotationUtil.beginAttack(var0)) {
               return false;
            }

            attacking = true;

            boolean var2;
            try {
               var2 = ((MinecraftClientAccessor)var0).invokeDoAttack();
            } finally {
               attacking = false;
            }

            if (!var2) {
               return false;
            }
         }

         lastAttackAge = var0.player.age;
         lastLungeTime = System.currentTimeMillis();
         return true;
      } else {
         return false;
      }
   }

   private static boolean canAttackWithStack(MinecraftClient var0, ItemStack var1) {
      if (isLungeSpear(var1) && !var0.player.isUsingItem() && var0 instanceof MinecraftClientAccessor && canPerformAction(var0, true)) {
         if (var0.player.getAttackCooldownProgress(0.0F) < 1.0F) {
            return false;
         } else {
            AttackRangeComponent var2 = (AttackRangeComponent)var1.get(DataComponentTypes.ATTACK_RANGE);
            if (var2 == null) {
               return false;
            } else if (var2.getHitResult(var0.player, 1.0F, var1x -> var1x != var0.player && var1x.isAlive() && !var1x.isSpectator()) instanceof EntityHitResult var4
               )
             {
               Entity var5 = var4.getEntity();
               return var5 instanceof PlayerEntity && FriendUtil.isFriend(var5.getName().getString())
                  ? false
                  : RotationUtil.canSeeEntity(var0, var5, var2.getEffectiveMaxRange(var0.player));
            } else {
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private static boolean isLungeSpear(ItemStack var0) {
      return var0.isIn(ItemTags.SPEARS) && hasEnchantment(var0, Enchantments.LUNGE);
   }

   private static boolean hasEnchantment(ItemStack var0, RegistryKey<Enchantment> var1) {
      ItemEnchantmentsComponent var2 = (ItemEnchantmentsComponent)var0.get(DataComponentTypes.ENCHANTMENTS);
      return var2 != null && var2.getEnchantments().stream().anyMatch(var1x -> var1x.matchesKey(var1));
   }

   private static boolean canPerformAction(MinecraftClient var0, boolean var1) {
      if (var0.player.hasVehicle() || PerfectWindChargeMacro.isWindChargeActive(var0)) {
         return false;
      } else if (var1 && var0.player.isTouchingWater()) {
         return false;
      } else if (var1 && !var0.player.isCreative() && var0.player.getHungerManager().getFoodLevel() < 7) {
         return false;
      } else if (var0.player.isGliding()) {
         return false;
      } else {
         Vec3d var2 = var0.player.getRotationVec(1.0F);
         return Double.isFinite(var2.x) && Double.isFinite(var2.y) && Double.isFinite(var2.z) && (!var1 || !(var2.x * var2.x + var2.z * var2.z < 0.25))
            ? var0.world.isSpaceEmpty(var0.player, var0.player.getBoundingBox().offset(var2.x * 0.5, Math.max(0.0, var2.y * 0.5), var2.z * 0.5))
            : false;
      }
   }

   private static void resetIfContextChanged(MinecraftClient var0) {
      if (lastPlayer != var0.player || lastWorld != var0.world) {
         reset();
         lastPlayer = var0.player;
         lastWorld = var0.world;
      }
   }

   public static void reset() {
      state = LungeMacro.State.IDLE;
      lungeSlot = -1;
      previousSlot = -1;
      attacking = false;
      awaitingKeyRelease = false;
      wasKeyPressed = false;
      lastLungeTime = 0L;
      lastAttackAge = -1;
      lastWorld = null;
      lastPlayer = null;
   }

   private static enum State {
      IDLE,
      LUNGING,
      SWAPPING_BACK;
   }
}
