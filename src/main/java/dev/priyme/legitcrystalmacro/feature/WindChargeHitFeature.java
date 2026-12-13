package dev.priyme.legitcrystalmacro.feature;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.macro.MaceSwapMacro;
import dev.priyme.legitcrystalmacro.mixin.MinecraftClientAccessor;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.AbstractWindChargeEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class WindChargeHitFeature {
   private static final double SEARCH_RADIUS = 7.0;
   private static final double SEARCH_RADIUS_SQUARED = 49.0;
   private static final double MIN_AIM_ANGLE = 4.0;
   private static AbstractWindChargeEntity trackedCharge = null;
   private static boolean aimedAtCharge = false;
   private static float aimedYaw;
   private static float aimedPitch;
   private static int trackedTicks = 0;
   private static long lastAttackTime = 0L;
   private static final Set<Integer> hitChargeIds = new HashSet<>();

   private WindChargeHitFeature() {
   }

   public static void reset() {
      trackedCharge = null;
      aimedAtCharge = false;
      trackedTicks = 0;
      hitChargeIds.clear();
   }

   private static boolean isValidCharge(MinecraftClient var0, Entity var1) {
      return var1 instanceof AbstractWindChargeEntity var2
         && var2.isAlive()
         && !var2.isRemoved()
         && var2.getOwner() != var0.player
         && !hitChargeIds.contains(var2.getId());
   }

   private static boolean isWithinFov(MinecraftClient var0, Entity var1, double var2) {
      if (var2 >= 360.0) {
         return true;
      } else {
         Vec3d var4 = var1.getBoundingBox().getCenter().subtract(var0.player.getEyePos());
         if (var4.lengthSquared() < 1.0E-6) {
            return true;
         } else {
            double var5 = var0.player.getRotationVec(1.0F).dotProduct(var4.normalize());
            double var7 = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, var5))));
            return var7 <= var2 / 2.0;
         }
      }
   }

   private static double getAngleDifference(MinecraftClient var0, float var1, float var2) {
      double var3 = MathHelper.wrapDegrees(var1 - var0.player.getYaw());
      double var5 = var2 - var0.player.getPitch();
      return Math.sqrt(var3 * var3 + var5 * var5);
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var1 != null && var1.windChargeHitEnabled && RotationUtil.canInteract(var0)) {
         int var2 = var1.windChargeHitKey;
         if (var2 >= 0 && InputUtil.isKeyDown(var0, var2) && !RotationUtil.isGliding(var0) && !MaceSwapMacro.isSwapActive()) {
            if (hitChargeIds.size() > 64) {
               hitChargeIds.clear();
            }

            long var3 = System.currentTimeMillis();
            if (trackedCharge != null) {
               boolean var5 = aimedAtCharge && getAngleDifference(var0, aimedYaw, aimedPitch) >= 4.0;
               if (!isValidCharge(var0, trackedCharge) || ++trackedTicks > 20 || var5 || var0.player.squaredDistanceTo(trackedCharge) > 81.0) {
                  if (trackedCharge.isAlive() && var5) {
                     hitChargeIds.add(trackedCharge.getId());
                  }

                  trackedCharge = null;
                  aimedAtCharge = false;
               }
            }

            Entity var19 = var0.crosshairTarget instanceof EntityHitResult var6 ? var6.getEntity() : null;
            if (var19 != null && isValidCharge(var0, var19) && var3 - lastAttackTime >= 100L) {
               if (var0 instanceof MinecraftClientAccessor var22) {
                  var22.setAttackCooldown(0);
                  var22.invokeDoAttack();
               }

               lastAttackTime = var3;
               hitChargeIds.add(var19.getId());
               trackedCharge = null;
               aimedAtCharge = false;
            } else {
               if (trackedCharge == null) {
                  double var20 = 49.0;
                  Box var8 = var0.player.getBoundingBox().expand(10.0);

                  for (Entity var10 : var0.world.getOtherEntities(var0.player, var8)) {
                     if (isValidCharge(var0, var10) && var0.player.canSee(var10) && isWithinFov(var0, var10, var1.windChargeHitFov)) {
                        Vec3d var11 = var10.getBoundingBox().getCenter().add(var10.getVelocity());
                        double var12 = Math.min(var0.player.squaredDistanceTo(var10), var11.squaredDistanceTo(var0.player.getEyePos()));
                        if (var12 <= var20) {
                           var20 = var12;
                           trackedCharge = (AbstractWindChargeEntity)var10;
                        }
                     }
                  }

                  trackedTicks = 0;
                  aimedAtCharge = false;
               }

               if (trackedCharge != null) {
                  Vec3d var21 = var0.player.getEyePos().add(var0.player.getVelocity());
                  Vec3d var23 = trackedCharge.getBoundingBox().getCenter().add(trackedCharge.getVelocity());
                  Vec3d var24 = var23.subtract(var21);
                  double var25 = Math.sqrt(var24.x * var24.x + var24.z * var24.z);
                  float var26 = (float)Math.toDegrees(Math.atan2(var24.z, var24.x)) - 90.0F;
                  float var27 = (float)(-Math.toDegrees(Math.atan2(var24.y, var25)));
                  double var13 = Math.max(1.0, var1.windChargeHitTurnSpeed / 20.0);
                  float var15 = var0.player.getYaw();
                  float var16 = var0.player.getPitch();
                  float var17 = (float)Math.max(-var13, Math.min(var13, (double)MathHelper.wrapDegrees(var26 - var15)));
                  float var18 = (float)Math.max(-var13, Math.min(var13, (double)(MathHelper.clamp(var27, -90.0F, 90.0F) - var16)));
                  RotationUtil.setRotation(var0, var15 + var17, var16 + var18);
                  aimedYaw = var0.player.getYaw();
                  aimedPitch = var0.player.getPitch();
                  aimedAtCharge = true;
               }
            }
         } else {
            trackedCharge = null;
            aimedAtCharge = false;
         }
      } else {
         reset();
      }
   }
}
