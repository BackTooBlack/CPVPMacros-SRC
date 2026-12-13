package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.feature.BreachSwapFeature;
import dev.priyme.legitcrystalmacro.feature.StunSlamFeature;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.MotionTracker;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import dev.priyme.legitcrystalmacro.util.TargetFilter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class AutoMaceMacro {
   private static boolean awaitingSwitchBack = false;
   private static int previousSlot = -1;
   private static int weaponSlot = -1;
   private static long lastActionTime = 0L;
   private static int lastTargetId = -1;
   private static int failedRotationAttempts = 0;
   private static Object cachedPlayer = null;
   private static Object cachedWorld = null;

   private AutoMaceMacro() {
   }

   public static void reset() {
      awaitingSwitchBack = false;
      previousSlot = -1;
      weaponSlot = -1;
      lastTargetId = -1;
      failedRotationAttempts = 0;
   }

   private static void switchBackAndReset(MinecraftClient var0, MacroConfig var1) {
      if (var0 != null
         && var0.player != null
         && previousSlot != -1
         && (var1 == null || var1.autoMaceSwitchBack)
         && InventoryUtil.getSelectedSlot(var0) == weaponSlot) {
         InventoryUtil.selectSlot(var0, previousSlot);
      }

      RotationUtil.invalidateSlotCache();
      reset();
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0.player != cachedPlayer || var0.world != cachedWorld) {
         reset();
         cachedPlayer = var0.player;
         cachedWorld = var0.world;
      }

      if (var1 == null || !var1.autoMaceEnabled) {
         switchBackAndReset(var0, var1);
      } else if (var0.player != null && var0.world != null && var0.interactionManager != null) {
         if (var0.player.isDead() || var0.player.getHealth() <= 0.0F || var0.player.isSpectator()) {
            switchBackAndReset(var0, var1);
         } else if (!InputUtil.isNoScreenOpen(var0)) {
            switchBackAndReset(var0, var1);
         } else {
            long var2 = System.currentTimeMillis();
            if (awaitingSwitchBack) {
               if (var2 - lastActionTime >= var1.autoMaceSwitchDelay) {
                  switchBackAndReset(var0, var1);
               }
            } else if (!StunSlamFeature.isActive()
               && !MaceSwapMacro.isSwapActive()
               && !ShieldBreakerMacro.isActive()
               && !ShieldPopperMacro.isActive()
               && !BreachSwapFeature.isActive()
               && hasLethalFall(var0, var1.autoMaceMinFallDistance)) {
               LivingEntity var4 = findTarget(var0, var1);
               if (var4 == null) {
                  if (previousSlot != -1) {
                     switchBackAndReset(var0, var1);
                  }
               } else {
                  int var5 = findBestMace(var0, var4);
                  if (var5 == -1) {
                     if (previousSlot != -1) {
                        switchBackAndReset(var0, var1);
                     }
                  } else {
                     Vec3d var6 = var0.player.getEyePos();
                     Box var7 = var4.getBoundingBox();
                     double var8 = MathHelper.clamp(var6.x, var7.minX, var7.maxX);
                     double var10 = MathHelper.clamp(var6.y, var7.minY, var7.maxY);
                     double var12 = MathHelper.clamp(var6.z, var7.minZ, var7.maxZ);
                     Vec3d var14 = new Vec3d(var8, var10, var12);
                     double var15 = var14.x - var6.x;
                     double var17 = var14.y - var6.y;
                     double var19 = var14.z - var6.z;
                     double var21 = Math.sqrt(var15 * var15 + var19 * var19);
                     float var23 = (float)Math.toDegrees(Math.atan2(var19, var15)) - 90.0F;
                     float var24 = (float)(-Math.toDegrees(Math.atan2(var17, var21)));
                     float var25 = var0.player.getYaw();
                     float var26 = var0.player.getPitch();
                     float var27 = MathHelper.wrapDegrees(var23 - var25);
                     float var28 = MathHelper.wrapDegrees(var24 - var26);
                     boolean var29 = RotationUtil.canReachEntity(var0, var4, var1.autoMaceReach);
                     if (!var29 && var1.autoMaceAimSteadier) {
                        double var30 = (Double)var0.options.getMouseSensitivity().getValue() * 0.6 + 0.2;
                        double var32 = var30 * var30 * var30 * 8.0 * 0.15;
                        if (var32 < 0.001) {
                           var32 = 0.001;
                        }

                        if (Math.abs(var27) <= Math.max((float)(var32 * 1.5), 0.35F) && Math.abs(var28) <= Math.max((float)(var32 * 1.5), 0.35F)) {
                           RotationUtil.rotateTo(var0, var23, var24);
                        } else {
                           double var34 = 0.0;
                           double var36 = 0.0;
                           if (var1.autoMaceAimShake > 0 && (Math.abs(var27) > 1.5F || Math.abs(var28) > 1.5F)) {
                              double var38 = var1.autoMaceAimShake / 100.0 * 0.35;
                              double var40 = System.nanoTime() * 1.0E-9;
                              var34 = Math.sin(var40 * 21.0) * var38;
                              var36 = Math.cos(var40 * 17.0) * var38 * 0.7;
                           }

                           float var43 = (float)(Math.round((var27 * 0.65 + var34) / var32) * var32);
                           float var39 = (float)(Math.round((var28 * 0.65 + var36) / var32) * var32);
                           if (Math.abs(var43) > 0.001F || Math.abs(var39) > 0.001F) {
                              RotationUtil.rotateTo(var0, var25 + var43, var26 + var39);
                           }
                        }
                     }

                     if (var2 - lastActionTime >= var1.autoMaceCooldown) {
                        if (!(var0.player.getAttackCooldownProgress(0.0F) < var1.autoMaceCooldownThreshold)) {
                           if (var1.autoMaceConnectWhileMoving || isGroundedOrLanding(var0) || !(Math.abs(var27) > 12.0F) && !(Math.abs(var28) > 12.0F)) {
                              if (!var29) {
                                 if (previousSlot != -1) {
                                    switchBackAndReset(var0, var1);
                                 }
                              } else if (ShieldPopperMacro.isPopStarted(var0, var1, var4, var1.autoMaceReach, ShieldPopperMacro.Mode.AUTO_MACE)) {
                                 lastActionTime = var2;
                              } else if (!var1.autoMaceStunSlam
                                 || !ShieldBreakerMacro.isBlocking(var4)
                                 || !StunSlamFeature.startAutoMace(var0, var1, var4, var5)) {
                                 LungeMacro.swapBack(var0, var1);
                                 int var42 = InventoryUtil.getSelectedSlot(var0);
                                 if (previousSlot == -1) {
                                    previousSlot = RotationUtil.getCachedSelectedSlot(var0);
                                 }

                                 weaponSlot = var5;
                                 if (var42 != var5) {
                                    InventoryUtil.selectSlot(var0, var5);
                                 }

                                 if (!RotationUtil.attackEntityOnce(var0, var4, var1.autoMaceReach)) {
                                    failedRotationAttempts++;
                                    if (failedRotationAttempts >= 2) {
                                       switchBackAndReset(var0, var1);
                                    }
                                 } else {
                                    RotationUtil.holdRotation(100L);
                                    failedRotationAttempts = 0;
                                    awaitingSwitchBack = true;
                                    lastActionTime = var2;
                                    lastTargetId = var4.getId();
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            } else {
               if (previousSlot != -1) {
                  switchBackAndReset(var0, var1);
               }
            }
         }
      } else {
         reset();
         cachedPlayer = null;
         cachedWorld = null;
      }
   }

   public static boolean isAttackAllowed(MinecraftClient var0) {
      if (RotationUtil.canInteract(var0)
         && !var0.player.isOnGround()
         && !(var0.player.getVelocity().y >= 0.0)
         && !var0.player.isUsingItem()
         && !PerfectWindChargeMacro.isWindChargeActive(var0)
         && !var0.player.getAbilities().flying
         && !var0.player.isTouchingWater()
         && !var0.player.isClimbing()
         && !var0.player.hasVehicle()) {
         MacroConfig var1 = MacroConfig.get();
         return var1 != null && !var1.autoMaceIgnoreElytra || !var0.player.isGliding();
      } else {
         return false;
      }
   }

   public static boolean hasLethalFall(MinecraftClient var0, double var1) {
      if (!isAttackAllowed(var0)) {
         return false;
      } else {
         double var3 = MotionTracker.getFallDistance(var0.player.fallDistance);
         return var3 > 1.5 && var3 >= var1;
      }
   }

   public static boolean isSwapping() {
      return awaitingSwitchBack;
   }

   private static LivingEntity findTarget(MinecraftClient var0, MacroConfig var1) {
      if (var0.player != null && var0.world != null) {
         if (var0.crosshairTarget instanceof EntityHitResult var3
            && var3.getEntity() instanceof LivingEntity var4
            && TargetFilter.isValidTarget(var0, var4, var1)
            && RotationUtil.canReachEntity(var0, var4, var1.autoMaceReach)) {
            return var4;
         } else if (!var1.autoMaceAimSteadier) {
            return null;
         } else {
            double var21 = RotationUtil.clampEntityRange(var0, var1.autoMaceReach);
            Box var22 = var0.player.getBoundingBox().expand(var21);
            Vec3d var6 = var0.player.getEyePos();
            Vec3d var7 = var0.player.getRotationVec(1.0F);
            LivingEntity var8 = null;
            double var9 = Double.MAX_VALUE;

            for (Entity var12 : var0.world.getOtherEntities(var0.player, var22)) {
               if (var12 instanceof LivingEntity var13
                  && var13.isAlive()
                  && var12 != var0.player
                  && TargetFilter.isValidTarget(var0, var13, var1)
                  && RotationUtil.isWithinFov(var0, var13.getEyePos())
                  && var0.player.canSee(var13)
                  && !(var13.getY() - var0.player.getY() > 3.0)) {
                  double var14 = var0.player.squaredDistanceTo(var13);
                  if (!(var14 > var21 * var21)) {
                     Vec3d var16 = var13.getEyePos().subtract(var6).normalize();
                     double var17 = var7.dotProduct(var16);
                     if (var1.autoMaceFov < 360.0) {
                        double var19 = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, var17))));
                        if (var19 > var1.autoMaceFov / 2.0) {
                           continue;
                        }
                     }

                     if (var14 < var9) {
                        var9 = var14;
                        var8 = var13;
                     }
                  }
               }
            }

            return var8;
         }
      } else {
         return null;
      }
   }

   public static boolean isGroundedOrLanding(MinecraftClient var0) {
      if (var0.player == null || var0.world == null) {
         return false;
      } else if (var0.player.isOnGround()) {
         return true;
      } else {
         double var1 = var0.player.getVelocity().y;
         return var1 < 0.0 && !var0.world.isSpaceEmpty(var0.player, var0.player.getBoundingBox().offset(0.0, var1, 0.0));
      }
   }

   public static int findBestMace(MinecraftClient var0, LivingEntity var1) {
      if (var0.player == null) {
         return -1;
      } else {
         double var2 = MotionTracker.getFallDistance(var0.player.fallDistance);
         String var4 = var2 < 4.0 ? "breach" : "density";
         int var5 = -1;
         int var6 = 0;
         double var7 = -1.0;
         int var9 = -1;
         double var10 = -1.0;

         for (int var12 = 0; var12 < 9; var12++) {
            ItemStack var13 = var0.player.getInventory().getStack(var12);
            if (isMace(var13)) {
               int var14 = getEnchantLevel(var13, var4);
               double var15 = estimateDamage(var13, var2, var1);
               if (var14 > var6 || var14 == var6 && var14 > 0 && var15 > var7) {
                  var6 = var14;
                  var7 = var15;
                  var5 = var12;
               }

               double var17 = var15 + getEnchantLevel(var13, "wind_burst") * 0.001;
               if (var17 > var10) {
                  var10 = var17;
                  var9 = var12;
               }
            }
         }

         return var5 != -1 ? var5 : var9;
      }
   }

   private static double estimateDamage(ItemStack var0, double var1, LivingEntity var3) {
      double var4 = var1 <= 1.5 ? 0.0 : (var1 <= 3.0 ? 4.0 * var1 : (var1 <= 8.0 ? 12.0 + 2.0 * (var1 - 3.0) : 22.0 + (var1 - 8.0)));
      double var6 = 6.0 + var4 + (var1 > 1.5 ? 0.5 * getEnchantLevel(var0, "density") * var1 : 0.0);
      if (var3 == null) {
         return var6;
      } else {
         double var8 = var3.getArmor();
         double var10 = 0.0;

         try {
            var10 = var3.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS);
         } catch (Throwable var14) {
         }

         double var12 = MathHelper.clamp(var8 - var6 / (2.0 + var10 / 4.0), var8 * 0.2, 20.0) / 25.0;
         var12 *= Math.max(0.0, 1.0 - 0.15 * getEnchantLevel(var0, "breach"));
         return var6 * (1.0 - MathHelper.clamp(var12, 0.0, 1.0));
      }
   }

   private static boolean isMace(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && (var0.isOf(Items.MACE) || var0.getItem().toString().toLowerCase().contains("mace"));
   }

   private static int getEnchantLevel(ItemStack var0, String var1) {
      if (!isMace(var0)) {
         return 0;
      } else {
         try {
            ItemEnchantmentsComponent var2 = (ItemEnchantmentsComponent)var0.get(DataComponentTypes.ENCHANTMENTS);
            if (var2 == null) {
               return 0;
            }

            for (RegistryEntry var4 : var2.getEnchantments()) {
               if (var4.getIdAsString().toLowerCase().contains(var1)) {
                  return var2.getLevel(var4);
               }
            }
         } catch (Throwable var5) {
         }

         return 0;
      }
   }
}
