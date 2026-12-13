package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public final class JumpResetMacro {
   private static int cooldownTicks;
   private static int previousHurtTime;
   private static boolean jumpTriggered;
   private static boolean delayedJump;
   private static boolean attackerUnknown;
   private static LivingEntity lastAttacker;
   private static PlayerEntity cachedPlayer;
   private static Object cachedWorld;

   private JumpResetMacro() {
   }

   public static void reset() {
      previousHurtTime = 0;
      cooldownTicks = 0;
      attackerUnknown = false;
      delayedJump = false;
      jumpTriggered = false;
      lastAttacker = null;
      cachedPlayer = null;
      cachedWorld = null;
   }

   public static void onDamage(DamageSource var0) {
      MacroConfig var1 = MacroConfig.get();
      if (var1 != null && var1.jumpResetEnabled) {
         Entity var2 = var0 == null ? null : var0.getAttacker();
         if (var2 == null && var0 != null) {
            var2 = var0.getSource();
         }

         if (var0 != null && var2 == null) {
            attackerUnknown = true;
            jumpTriggered = false;
            lastAttacker = null;
         } else {
            attackerUnknown = false;
            lastAttacker = var2 instanceof LivingEntity var3 ? var3 : null;
            jumpTriggered = true;
         }
      }
   }

   public static boolean shouldJump(MinecraftClient var0) {
      MacroConfig var1 = MacroConfig.get();
      if (cachedPlayer != null && var0.player != cachedPlayer || cachedWorld != null && var0.world != cachedWorld) {
         reset();
      }

      cachedPlayer = var0.player;
      cachedWorld = var0.world;
      if (var1 != null && var1.jumpResetEnabled && var0.player != null && var0.world != null && InputUtil.isNoScreenOpen(var0) && var0.player.isAlive()) {
         if (cooldownTicks > 0) {
            cooldownTicks--;
         }

         int var2 = var0.player.hurtTime;
         if (var2 == 0) {
            attackerUnknown = false;
         } else if (var2 >= 9 && previousHurtTime == 0) {
            if (attackerUnknown) {
               attackerUnknown = false;
            } else {
               jumpTriggered = true;
            }
         }

         previousHurtTime = var2;
         boolean var3 = delayedJump;
         delayedJump = false;
         if (jumpTriggered) {
            Object var4 = lastAttacker;
            if (var4 == null) {
               var4 = var0.player.getAttacker();
            }

            if (var4 == null) {
               var4 = var0.player.getAttacking();
            }

            if (var4 == null) {
               var4 = findNearestPlayer(var0);
            }

            jumpTriggered = false;
            lastAttacker = null;
            if (cooldownTicks == 0 && canJumpResetAgainst(var0, (LivingEntity)var4, var1) && Math.random() * 100.0 < var1.jumpResetChance) {
               cooldownTicks = var1.jumpResetCooldown;
               if (var1.jumpResetMode == 1) {
                  delayedJump = true;
                  var3 = false;
               } else {
                  var3 = true;
               }
            } else {
               var3 = false;
            }
         }

         return var3 && var0.player.isOnGround() && !var0.player.isUsingItem();
      } else {
         reset();
         return false;
      }
   }

   private static boolean canJumpResetAgainst(MinecraftClient var0, LivingEntity var1, MacroConfig var2) {
      if (!var0.player.isOnGround() || var0.player.isUsingItem() || var1 == var0.player) {
         return false;
      } else if (var2.jumpResetPlayersOnly && !(var1 instanceof PlayerEntity)) {
         return false;
      } else if (!var2.jumpResetFacingOnly) {
         return true;
      } else if (var1 == null) {
         return false;
      } else {
         double var3 = var1.getX() - var0.player.getX();
         double var5 = var1.getZ() - var0.player.getZ();
         return isFacingTarget(var0.player.getYaw(), var3, var5);
      }
   }

   static boolean isFacingTarget(float var0, double var1, double var3) {
      if (var1 * var1 + var3 * var3 < 1.0E-6) {
         return true;
      } else {
         float var5 = (float)(Math.toDegrees(Math.atan2(var3, var1)) - 90.0);
         return Math.abs(MathHelper.wrapDegrees(var5 - var0)) <= 90.0F;
      }
   }

   private static PlayerEntity findNearestPlayer(MinecraftClient var0) {
      PlayerEntity var1 = null;
      double var2 = 36.0;

      for (PlayerEntity var5 : var0.world.getPlayers()) {
         if (var5 != var0.player && var5.isAlive()) {
            double var6 = var0.player.squaredDistanceTo(var5);
            if (var6 < var2) {
               var2 = var6;
               var1 = var5;
            }
         }
      }

      return var1;
   }
}
