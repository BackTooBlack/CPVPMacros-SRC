package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import dev.priyme.legitcrystalmacro.util.TargetFilter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class AimAssistMacro {
   private AimAssistMacro() {
   }

   public static void applyAimAssist(MinecraftClient var0, MacroConfig var1) {
      if (var1 != null && var1.aimAssistEnabled) {
         if (RotationUtil.canInteract(var0)) {
            if (var1.aimAssistOnlyWhileMoving) {
               boolean var2 = var0.options.forwardKey.isPressed()
                  || var0.options.backKey.isPressed()
                  || var0.options.leftKey.isPressed()
                  || var0.options.rightKey.isPressed()
                  || var0.player.getVelocity().horizontalLengthSquared() > 5.0E-4;
               if (!var2) {
                  return;
               }
            }

            Vec3d var43 = var0.player.getEyePos();
            Vec3d var3 = var0.player.getRotationVec(1.0F).normalize();
            double var4 = Math.max(1.0, var1.aimAssistRange);
            Box var6 = var0.player.getBoundingBox().expand(var4);
            LivingEntity var7 = null;
            Vec3d var8 = null;
            double var9 = var1.aimAssistFov;
            boolean var11 = false;

            for (Entity var13 : var0.world.getOtherEntities(var0.player, var6)) {
               if (var13 instanceof LivingEntity var14
                  && var14.isAlive()
                  && !var14.isRemoved()
                  && TargetFilter.isValidTarget(var0, var14, var1)
                  && (var1.aimAssistTargetMode != 1 || !(var14 instanceof PlayerEntity))
                  && (var1.aimAssistTargetMode != 0 || var14 instanceof PlayerEntity)) {
                  double var15 = var0.player.squaredDistanceTo(var14);
                  if (!(var15 > var4 * var4)) {
                     Box var17 = var14.getBoundingBox().expand(var1.aimAssistDeadzone);
                     Vec3d var18 = var43.add(var3.multiply(var4));
                     boolean var19 = var17.raycast(var43, var18).isPresent();
                     Vec3d[] var20 = new Vec3d[]{
                        var14.getEyePos(),
                        new Vec3d(var14.getX(), var14.getY() + var14.getHeight() * 0.75, var14.getZ()),
                        new Vec3d(var14.getX(), var14.getY() + var14.getHeight() * 0.5, var14.getZ()),
                        new Vec3d(var14.getX(), var14.getY() + var14.getHeight() * 0.15, var14.getZ())
                     };
                     Vec3d var21;
                     if (var1.aimAssistBoneMode == 1) {
                        var21 = var20[0];
                     } else if (var1.aimAssistBoneMode == 2) {
                        var21 = var20[1];
                     } else {
                        Vec3d var22 = var20[0];
                        double var23 = -Double.MAX_VALUE;

                        for (Vec3d var28 : var20) {
                           Vec3d var29 = var28.subtract(var43);
                           double var30 = var29.length();
                           if (!(var30 < 1.0E-4)) {
                              double var32 = var3.dotProduct(var29.multiply(1.0 / var30));
                              if (var32 > var23) {
                                 var23 = var32;
                                 var22 = var28;
                              }
                           }
                        }

                        var21 = var22;
                     }

                     Vec3d var49 = var21.subtract(var43);
                     double var51 = var49.length();
                     if (!(var51 < 1.0E-4)) {
                        double var53 = MathHelper.clamp(var3.dotProduct(var49.multiply(1.0 / var51)), -1.0, 1.0);
                        double var57 = Math.toDegrees(Math.acos(var53));
                        if (var19) {
                           var7 = var14;
                           var8 = var21;
                           var11 = true;
                           var9 = var57;
                           break;
                        }

                        if (var57 <= var1.aimAssistFov && var57 < var9) {
                           var9 = var57;
                           var7 = var14;
                           var8 = var21;
                        }
                     }
                  }
               }
            }

            if (var7 != null && var8 != null) {
               if (!var11 || !(var9 <= 0.78)) {
                  double var44 = var8.x - var43.x;
                  double var45 = var8.y - var43.y;
                  double var16 = var8.z - var43.z;
                  double var46 = Math.sqrt(var44 * var44 + var16 * var16);
                  float var47 = (float)Math.toDegrees(Math.atan2(var16, var44)) - 90.0F;
                  float var48 = (float)(-Math.toDegrees(Math.atan2(var45, var46)));
                  float var50 = var0.player.getYaw();
                  float var52 = var0.player.getPitch();
                  float var24 = MathHelper.wrapDegrees(var47 - var50);
                  float var54 = MathHelper.wrapDegrees(var48 - var52);
                  double var55 = 1.0 - var9 / Math.max(1.0, var1.aimAssistFov);
                  var55 = MathHelper.clamp(var55, 0.0, 1.0);
                  double var58 = var55 * var55 * (3.0 - 2.0 * var55);
                  double var59 = MathHelper.clamp(var58, 0.0, 1.0);
                  double var60 = 0.35 + 0.65 * Math.pow(var59, 0.85);
                  double var34 = var11 ? var1.aimAssistTrackingScale : 1.0;
                  float var36 = (float)(var1.aimAssistSmoothingSpeed * var60 * var1.aimAssistMicroAdjustment * var34);
                  float var37;
                  float var38;
                  if (var1.aimAssistGcdSmoothing) {
                     double var39 = (Double)var0.options.getMouseSensitivity().getValue() * 0.6 + 0.2;
                     double var41 = var39 * var39 * var39 * 8.0 * 0.15;
                     if (var41 < 0.001) {
                        var41 = 0.001;
                     }

                     var37 = (float)(Math.round(var24 * var36 / var41) * var41);
                     var38 = (float)(Math.round(var54 * var36 * var1.aimAssistPitchWeight / var41) * var41);
                  } else {
                     var37 = var24 * var36;
                     var38 = (float)(var54 * var36 * var1.aimAssistPitchWeight);
                  }

                  if (Math.abs(var38) <= 0.0015F) {
                     var38 = 0.0F;
                  }

                  if (!(Math.abs(var37) <= 0.01F) || !(Math.abs(var38) <= 0.0015F)) {
                     if (Math.abs(var37) > 0.001F || Math.abs(var38) > 0.001F) {
                        RotationUtil.rotateTo(var0, var50 + var37, var52 + var38);
                     }
                  }
               }
            }
         }
      }
   }
}
