package dev.priyme.legitcrystalmacro.feature;

import dev.priyme.legitcrystalmacro.combat.CombatUtil;
import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.BlockUtil;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import dev.priyme.legitcrystalmacro.util.TargetFilter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class PearlCatchFeature {
   private static final Set<Integer> caughtPearls = new HashSet<>();
   private static final Set<Integer> ownPearls = new HashSet<>();
   private static final Set<Integer> handledPearls = new HashSet<>();
   private static boolean keyPressed = false;
   private static boolean pearlCoolingDown = false;
   private static boolean pearlThrown = false;
   private static float lastYaw = 0.0F;
   private static float lastPitch = 0.0F;
   private static Vec3d lastEyePos = null;
   private static Vec3d lastVelocity = null;
   private static long lastCatchTime = 0L;
   private static long lastThrowTime = 0L;
   private static long lastWindChargeTime = 0L;
   private static int restoreSlot = -1;
   private static int swappedSlot = -1;
   private static float restoreYaw = 0.0F;
   private static float restorePitch = 0.0F;
   private static int state;
   private static int actionAge;
   private static int throwAge;
   private static float currentYaw;
   private static float currentPitch;
   private static float targetYaw;
   private static float targetPitch;
   private static Vec3d pearlOrigin;
   private static Vec3d pearlVelocity;
   private static EnderPearlEntity targetPearl;
   private static boolean pingCompensation = false;
   private static int candidatePearlId = -1;
   private static int lastSelectedSlot = -1;
   private static int farPearlId = -1;
   private static int farPearlAge = 0;
   private static Object lastPlayer = null;
   private static Object lastWorld = null;

   private PearlCatchFeature() {
   }

   public static void setThrowTime(long var0) {
      lastThrowTime = var0;
   }

   private static boolean isPearlCoolingDown(MinecraftClient var0) {
      return var0.player == null ? false : var0.player.getItemCooldownManager().isCoolingDown(new ItemStack(Items.ENDER_PEARL));
   }

   public static void reset() {
      caughtPearls.clear();
      ownPearls.clear();
      handledPearls.clear();
      keyPressed = false;
      pearlCoolingDown = false;
      pearlThrown = false;
      lastEyePos = null;
      lastVelocity = null;
      restoreSlot = -1;
      swappedSlot = -1;
      state = 0;
      actionAge = 0;
      throwAge = 0;
      lastCatchTime = 0L;
      lastThrowTime = 0L;
      lastWindChargeTime = 0L;
      pearlOrigin = null;
      pearlVelocity = null;
      targetPearl = null;
      pingCompensation = false;
      candidatePearlId = -1;
      lastSelectedSlot = -1;
      farPearlId = -1;
      farPearlAge = 0;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0.player != lastPlayer || var0.world != lastWorld) {
         reset();
         lastPlayer = var0.player;
         lastWorld = var0.world;
      }

      if (var0.player != null
         && var0.world != null
         && var0.player.isAlive()
         && !var0.player.isDead()
         && !(var0.player.getHealth() <= 0.0F)
         && !var0.player.isSpectator()) {
         boolean var2 = var1 != null && var1.sattelaPearlCatchKey >= 0 && InputUtil.isKeyDown(var0, var1.sattelaPearlCatchKey);
         boolean var3 = var2 && !keyPressed;
         keyPressed = var2;
         boolean var4 = var1 != null && var1.sattelaPearlCatchEnabled && RotationUtil.canInteract(var0) && !var0.player.isUsingItem();
         if (state == 2 && (!var4 || InventoryUtil.getSelectedSlot(var0) != restoreSlot)) {
            state = 1;
         }

         if (state == 4 && !var4) {
            stopAndRestore(var0, var1);
         } else if (state == 1) {
            stopAndRestore(var0, var1);
         } else if (var4) {
            if (state == 2 && !isRotationRestored(var0)) {
               clearState();
            } else {
               long var5 = System.currentTimeMillis();
               boolean var7 = isPearlCoolingDown(var0);
               boolean var8 = var7 && !pearlCoolingDown && var5 - lastThrowTime >= 250L;
               if (var8) {
                  pearlThrown = true;
                  targetYaw = lastYaw;
                  targetPitch = lastPitch;
                  pearlOrigin = lastEyePos != null ? lastEyePos : var0.player.getEyePos().add(0.0, -0.1, 0.0);
                  Vec3d var9 = lastVelocity != null ? lastVelocity : getPlayerVelocity(var0);
                  pearlVelocity = Vec3d.fromPolar(targetPitch, targetYaw).multiply(1.5).add(var9);
                  throwAge = var0.player.age - 1;
                  pingCompensation = false;
               }

               pearlCoolingDown = var7;
               lastYaw = var0.player.getYaw();
               lastPitch = var0.player.getPitch();
               lastEyePos = var0.player.getEyePos().add(0.0, -0.1, 0.0);
               lastVelocity = getPlayerVelocity(var0);
               if (state == 0
                  && var8
                  && !var1.sattelaPearlCatchUseKeybind
                  && var5 - lastCatchTime >= var1.sattelaPearlCatchDelay
                  && var5 - lastWindChargeTime > 1000L
                  && InventoryUtil.findItemSlot(var0, Items.WIND_CHARGE) >= 0) {
                  pearlThrown = false;
                  restoreSlot = InventoryUtil.getSelectedSlot(var0);
                  restoreYaw = currentYaw = targetYaw;
                  restorePitch = currentPitch = targetPitch;
                  int var16 = Math.max(0, (var1.sattelaPearlCatchDelay + 25) / 50);
                  actionAge = var0.player.age + var16;
                  state = 4;
                  if (var16 == 0) {
                     tick(var0, var1);
                  }
               } else if (state == 4) {
                  if (var0.player.age >= actionAge) {
                     int var15 = InventoryUtil.findItemSlot(var0, Items.WIND_CHARGE);
                     if (var15 < 0) {
                        stopAndRestore(var0, var1);
                     } else {
                        float[] var18 = solveAim(var0, var1, targetYaw, targetPitch);
                        if (var18 == null) {
                           stopAndRestore(var0, var1);
                        } else {
                           RotationUtil.setRotation(var0, var18[0], var18[1]);
                           RotationUtil.sendLookPacket(var0);
                           currentYaw = var0.player.getYaw();
                           currentPitch = var0.player.getPitch();
                           swappedSlot = var15;
                           if (InventoryUtil.getSelectedSlot(var0) != var15) {
                              InventoryUtil.selectSlot(var0, var15);
                           }

                           InputUtil.setItemUseCooldown(var0, 0);
                           if (BlockUtil.useItem(var0, Hand.MAIN_HAND).isAccepted()) {
                              if (candidatePearlId >= 0) {
                                 handledPearls.add(candidatePearlId);
                                 candidatePearlId = -1;
                              }

                              lastCatchTime = var5;
                              swappedSlot = -1;
                           }

                           state = 1;
                        }
                     }
                  }
               } else {
                  if (state == 0) {
                     int var13 = InventoryUtil.getSelectedSlot(var0);
                     boolean var10 = var13 != lastSelectedSlot && isWindChargeSlot(var0, var13);
                     lastSelectedSlot = var13;
                     if (var10 && var1.pearlCatchFarCatch) {
                        EnderPearlEntity var11 = findFarPearl(var0);
                        if (var11 != null) {
                           farPearlId = var11.getId();
                           farPearlAge = var0.player.age;
                        }
                     }

                     if (farPearlId != -1) {
                        handleFarPearl(var0, var1, var5);
                        return;
                     }

                     if (var5 - lastCatchTime < var1.sattelaPearlCatchDelay) {
                        return;
                     }

                     if (!var1.sattelaPearlCatchUseKeybind && var5 - lastWindChargeTime > 1000L && InventoryUtil.findItemSlot(var0, Items.WIND_CHARGE) >= 0) {
                        EnderPearlEntity var19 = findRecentPearl(var0, var1);
                        if (var19 != null) {
                           handledPearls.add(var19.getId());
                           pearlThrown = false;
                           pingCompensation = true;
                           restoreSlot = InventoryUtil.getSelectedSlot(var0);
                           restoreYaw = currentYaw = var0.player.getYaw();
                           restorePitch = currentPitch = var0.player.getPitch();
                           targetYaw = var19.getYaw();
                           targetPitch = var19.getPitch();
                           pearlOrigin = new Vec3d(var19.getX(), var19.getY(), var19.getZ());
                           pearlVelocity = var19.getVelocity();
                           throwAge = var0.player.age;
                           int var12 = Math.max(0, (var1.sattelaPearlCatchDelay + 25) / 50);
                           actionAge = var0.player.age + var12;
                           state = 4;
                           if (var12 == 0) {
                              tick(var0, var1);
                           }

                           return;
                        }
                     }

                     if (var3 && pearlThrown && var7 && var0.player.age - throwAge <= 40 && InventoryUtil.findItemSlot(var0, Items.WIND_CHARGE) >= 0) {
                        pearlThrown = false;
                        restoreSlot = InventoryUtil.getSelectedSlot(var0);
                        restoreYaw = currentYaw = var0.player.getYaw();
                        restorePitch = currentPitch = var0.player.getPitch();
                        int var21 = Math.max(0, (var1.sattelaPearlCatchDelay + 25) / 50);
                        actionAge = var0.player.age + var21;
                        state = 4;
                        if (var21 == 0) {
                           tick(var0, var1);
                        }

                        return;
                     }

                     if (isPearlCoolingDown(var0)) {
                        return;
                     }

                     if (!var3 && var1.sattelaPearlCatchUseKeybind) {
                        return;
                     }

                     targetPearl = findCatchablePearl(var0, var1, var5);
                     if (targetPearl == null) {
                        if (var3) {
                           throwDown(var0, var1, var5);
                        }

                        return;
                     }

                     restoreYaw = currentYaw = var0.player.getYaw();
                     restorePitch = currentPitch = var0.player.getPitch();
                     restoreSlot = InventoryUtil.getSelectedSlot(var0);
                     state = 2;
                  }

                  int var14 = InventoryUtil.findItemSlot(var0, Items.ENDER_PEARL);
                  float[] var17 = targetPearl.isRemoved() ? null : solveThrowAngles(var0, predictPearlImpact(var0, targetPearl));
                  if (var17 != null && var14 >= 0) {
                     boolean var20 = RotationUtil.rotateTo(var0, var17[0], var17[1]);
                     currentYaw = var0.player.getYaw();
                     currentPitch = var0.player.getPitch();
                     if (var20) {
                        swappedSlot = var14;
                        if (restoreSlot != var14) {
                           InventoryUtil.selectSlot(var0, var14);
                        }

                        RotationUtil.sendLookPacket(var0);
                        InputUtil.setItemUseCooldown(var0, 0);
                        if (!BlockUtil.useItem(var0, Hand.MAIN_HAND).isAccepted()) {
                           stopAndRestore(var0, var1);
                        } else {
                           caughtPearls.add(targetPearl.getId());
                           lastThrowTime = var5;
                           lastWindChargeTime = var5;
                           lastCatchTime = var5;
                           state = 1;
                        }
                     }
                  } else {
                     stopAndRestore(var0, var1);
                  }
               }
            }
         }
      } else {
         reset();
      }
   }

   private static void throwDown(MinecraftClient var0, MacroConfig var1, long var2) {
      if (!isPearlCoolingDown(var0)) {
         int var4 = InventoryUtil.findItemSlot(var0, Items.ENDER_PEARL);
         if (var4 >= 0) {
            restoreSlot = InventoryUtil.getSelectedSlot(var0);
            restoreYaw = var0.player.getYaw();
            restorePitch = var0.player.getPitch();
            float var5 = restoreYaw;
            float var6 = restorePitch > -15.0F ? -90.0F : restorePitch;
            RotationUtil.setRotation(var0, var5, var6);
            RotationUtil.sendLookPacket(var0);
            currentYaw = var0.player.getYaw();
            currentPitch = var0.player.getPitch();
            swappedSlot = var4;
            if (restoreSlot != var4) {
               InventoryUtil.selectSlot(var0, var4);
            }

            InputUtil.setItemUseCooldown(var0, 0);
            if (!BlockUtil.useItem(var0, Hand.MAIN_HAND).isAccepted()) {
               stopAndRestore(var0, var1);
            } else {
               targetYaw = var5;
               targetPitch = var6;
               pearlOrigin = var0.player.getEyePos().add(0.0, -0.1, 0.0);
               Vec3d var7 = Vec3d.fromPolar(var6, var5);
               pearlVelocity = var7.multiply(1.5).add(getPlayerVelocity(var0));
               throwAge = var0.player.age;
               pingCompensation = false;
               lastThrowTime = var2;
               int var8 = InventoryUtil.findItemSlot(var0, Items.WIND_CHARGE);
               if (var8 >= 0) {
                  int var9 = Math.max(0, (var1.sattelaPearlCatchDelay + 25) / 50);
                  actionAge = var0.player.age + var9;
                  state = 4;
                  if (var9 == 0) {
                     tick(var0, var1);
                  }
               } else {
                  lastCatchTime = var2;
                  state = 1;
               }
            }
         }
      }
   }

   private static boolean isWindChargeSlot(MinecraftClient var0, int var1) {
      return var0.player != null && var1 >= 0 && var1 < 9 && var0.player.getInventory().getStack(var1).isOf(Items.WIND_CHARGE);
   }

   private static EnderPearlEntity findFarPearl(MinecraftClient var0) {
      if (var0.player != null && var0.world != null) {
         Box var1 = var0.player.getBoundingBox().expand(96.0);
         Vec3d var2 = var0.player.getEyePos();
         Vec3d var3 = var0.player.getRotationVec(1.0F);

         for (Entity var5 : var0.world.getOtherEntities(var0.player, var1)) {
            if (var5 instanceof EnderPearlEntity var6
               && !var6.isRemoved()
               && var6.isAlive()
               && !handledPearls.contains(var6.getId())
               && var6.getOwner() == var0.player) {
               Vec3d var7 = var6.getBoundingBox().getCenter();
               double var8 = var7.distanceTo(var2);
               if (!(var8 <= 25.0)) {
                  Vec3d var10 = var7.subtract(var2).normalize();
                  double var11 = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, var3.dotProduct(var10)))));
                  if (var11 <= 6.0) {
                     return var6;
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static void handleFarPearl(MinecraftClient var0, MacroConfig var1, long var2) {
      Entity var4 = var0.world.getEntityById(farPearlId);
      int var5 = InventoryUtil.getSelectedSlot(var0);
      if (var4 instanceof EnderPearlEntity var6
         && !var6.isRemoved()
         && var6.isAlive()
         && !handledPearls.contains(farPearlId)
         && var0.player.age - farPearlAge <= 30
         && isWindChargeSlot(var0, var5)) {
         boolean var7 = var0.player.getItemCooldownManager().isCoolingDown(new ItemStack(Items.WIND_CHARGE));
         if (!var7) {
            pingCompensation = true;
            pearlOrigin = new Vec3d(var6.getX(), var6.getY(), var6.getZ());
            pearlVelocity = var6.getVelocity();
            throwAge = var0.player.age;
            float[] var8 = solveAim(var0, var1, var0.player.getYaw(), var0.player.getPitch());
            if (var8 != null) {
               if (RotationUtil.rotateTo(var0, var8[0], var8[1])) {
                  RotationUtil.sendLookPacket(var0);
                  InputUtil.setItemUseCooldown(var0, 0);
                  if (BlockUtil.useItem(var0, Hand.MAIN_HAND).isAccepted()) {
                     handledPearls.add(farPearlId);
                     lastCatchTime = var2;
                  }

                  farPearlId = -1;
                  pingCompensation = false;
               }
            }
         }
      } else {
         farPearlId = -1;
      }
   }

   private static EnderPearlEntity findRecentPearl(MinecraftClient var0, MacroConfig var1) {
      double var2 = var1.pearlCatchSearchRange > 0.0 ? Math.min(var1.pearlCatchSearchRange, 48.0) : 48.0;
      Box var4 = var0.player.getBoundingBox().expand(var2);
      handledPearls.removeIf(var1x -> var0.world.getEntityById(var1x) == null);

      for (Entity var6 : var0.world.getOtherEntities(var0.player, var4)) {
         if (var6 instanceof EnderPearlEntity var7
            && !var7.isRemoved()
            && var7.isAlive()
            && !handledPearls.contains(var7.getId())
            && var7.getOwner() == var0.player
            && var7.age <= 3
            && var7.getVelocity().y > 0.05) {
            return var7;
         }
      }

      return null;
   }

   private static EnderPearlEntity findYoungestPearl(MinecraftClient var0, MacroConfig var1, int var2) {
      if (var0.player != null && var0.world != null) {
         double var3 = var1 != null && var1.pearlCatchSearchRange > 0.0 ? Math.min(var1.pearlCatchSearchRange, 48.0) : 48.0;
         Box var5 = var0.player.getBoundingBox().expand(var3);
         handledPearls.removeIf(var1x -> var0.world.getEntityById(var1x) == null);
         EnderPearlEntity var6 = null;
         int var7 = Integer.MAX_VALUE;

         for (Entity var9 : var0.world.getOtherEntities(var0.player, var5)) {
            if (var9 instanceof EnderPearlEntity var10
               && !var10.isRemoved()
               && var10.isAlive()
               && !handledPearls.contains(var10.getId())
               && var10.getOwner() == var0.player
               && var10.age <= var2
               && var10.getVelocity().y > 0.05
               && var10.age < var7) {
               var7 = var10.age;
               var6 = var10;
            }
         }

         return var6;
      } else {
         return null;
      }
   }

   static int computeTickOffset(int var0, int var1, boolean var2, boolean var3, int var4) {
      return var2 ? Math.max(0, Math.max(0, var0) - Math.max(0, var1)) : Math.max(0, var0) + (var3 ? Math.max(0, var4) : 0);
   }

   private static Vec3d getPlayerVelocity(MinecraftClient var0) {
      if (var0.player == null) {
         return Vec3d.ZERO;
      } else {
         Vec3d var1 = CombatUtil.getEntityPos(var0.player);
         Vec3d var2 = CombatUtil.getLastEntityPos(var0.player);
         double var3 = var1.x - var2.x;
         double var5 = var1.y - var2.y;
         double var7 = var1.z - var2.z;
         return var3 * var3 + var5 * var5 + var7 * var7 <= 2.0E-4 ? Vec3d.ZERO : new Vec3d(var3, var0.player.isOnGround() ? 0.0 : var5, var7);
      }
   }

   private static int getPingTicks(MinecraftClient var0) {
      if (var0.player != null && var0.getNetworkHandler() != null) {
         PlayerListEntry var1 = var0.getNetworkHandler().getPlayerListEntry(var0.player.getUuid());
         int var2 = var1 != null ? Math.max(0, var1.getLatency()) : 0;
         return Math.clamp((long)((var2 + 25) / 50), 0, 8);
      } else {
         return 0;
      }
   }

   private static boolean hasClearPath(MinecraftClient var0, Vec3d var1, Vec3d var2) {
      return var0.world.raycast(new RaycastContext(var1, var2, ShapeType.COLLIDER, FluidHandling.NONE, var0.player)).getType() == Type.MISS;
   }

   private static float[] solveAim(MinecraftClient var0, MacroConfig var1, float var2, float var3) {
      candidatePearlId = -1;
      Vec3d var4 = var0.player.getEyePos();
      int var5 = Math.max(0, var0.player.age - throwAge);
      int var6 = pingCompensation ? getPingTicks(var0) : 0;
      EnderPearlEntity var7 = !pingCompensation ? findYoungestPearl(var0, var1, Math.max(3, var5 + 1)) : null;
      Vec3d var8;
      Vec3d var9;
      int var10;
      if (var7 != null) {
         candidatePearlId = var7.getId();
         var8 = new Vec3d(var7.getX(), var7.getY(), var7.getZ());
         var9 = var7.getVelocity();
         var10 = computeTickOffset(var5, var7.age, true, pingCompensation, var6);
      } else {
         var8 = pearlOrigin != null ? pearlOrigin : var4.add(0.0, -0.1, 0.0);
         var9 = pearlVelocity != null ? pearlVelocity : Vec3d.fromPolar(var3, var2).multiply(1.5).add(getPlayerVelocity(var0));
         var10 = computeTickOffset(var5, 0, false, pingCompensation, var6);
      }

      ArrayList var11 = new ArrayList(61);

      for (int var12 = 0; var12 <= 60; var12++) {
         var11.add(var8);
         Vec3d var13 = var8.add(var9);
         BlockHitResult var14 = var0.world.raycast(new RaycastContext(var8, var13, ShapeType.COLLIDER, FluidHandling.NONE, var0.player));
         if (var14.getType() != Type.MISS) {
            var11.add(var14.getPos());
            break;
         }

         var8 = var13;
         var9 = var9.multiply(0.99).subtract(0.0, 0.03, 0.0);
      }

      if (var10 + 1 >= var11.size()) {
         return null;
      } else {
         Vec3d var43 = getPlayerVelocity(var0);
         Vec3d var44 = var4.add(var43.multiply(var6));
         double var45 = -Double.MAX_VALUE;
         Vec3d var16 = null;
         int var17 = Math.min(var11.size() - 1, var10 + 40);

         for (int var18 = var10 + 1; var18 <= var17; var18++) {
            int var19 = var18 - var10;
            Vec3d var20 = (Vec3d)var11.get(var18 - 1);
            Vec3d var21 = (Vec3d)var11.get(var18);

            for (int var22 = 0; var22 < 8; var22++) {
               double var23 = var22 / 8.0;
               double var25 = (var22 + 1) / 8.0;
               double var27 = computeAimError(var20, var21, var23, var44, var43, var19);
               double var29 = computeAimError(var20, var21, var25, var44, var43, var19);
               if (var27 * var29 <= 0.0 || Math.abs(var27) < 0.05 || Math.abs(var29) < 0.05) {
                  double var31 = var23;
                  double var33 = var25;

                  for (int var35 = 0; var35 < 24; var35++) {
                     double var36 = 0.5 * (var31 + var33);
                     if (Math.abs(computeAimError(var20, var21, var31, var44, var43, var19))
                        <= Math.abs(computeAimError(var20, var21, var33, var44, var43, var19))) {
                        var33 = var36;
                     } else {
                        var31 = var36;
                     }
                  }

                  double var56 = 0.5 * (var31 + var33);
                  double var37 = var19 - 1.0 + var56;
                  if (!(var37 <= 0.1)) {
                     Vec3d var39 = var20.add(var21.subtract(var20).multiply(var56));
                     Vec3d var40 = var39.subtract(var44).subtract(var43.multiply(var37)).multiply(1.0 / (1.5 * var37));
                     if (!(Math.abs(var40.length() - 1.0) > 0.02)) {
                        var40 = var40.normalize();
                        if (hasClearPath(var0, var44, var39)) {
                           double var41 = scoreAimDirection(var11, var10, var44, var43, var40);
                           if (var41 > var45) {
                              var45 = var41;
                              var16 = var40;
                           }
                        }
                     }
                  }
               }
            }
         }

         if (var16 == null) {
            for (int var46 = var10 + 1; var46 <= Math.min(var11.size() - 1, var10 + 4); var46++) {
               Vec3d var48 = (Vec3d)var11.get(var46);
               Vec3d var49 = var48.subtract(var44).subtract(var43.multiply(var46 - var10));
               if (!(var49.lengthSquared() < 1.0E-4)) {
                  Vec3d var51 = var49.normalize();
                  if (hasClearPath(var0, var44, var48)) {
                     double var52 = scoreAimDirection(var11, var10, var44, var43, var51);
                     if (var52 > 0.0 && var52 > var45) {
                        var45 = var52;
                        var16 = var51;
                     }
                  }
               }
            }
         }

         if (var16 != null) {
            double var47 = var16.x * var16.x + var16.z * var16.z;
            double var50 = var47 < 1.0E-6 ? var2 : Math.toDegrees(Math.atan2(var16.z, var16.x)) - 90.0;
            double var53 = -Math.toDegrees(Math.atan2(var16.y, Math.sqrt(var47)));
            double[] var24 = new double[]{1.5, 0.25, 0.3, 0.05};

            for (byte var54 = 0; var54 < var24.length; var54 += 2) {
               double var26 = var24[var54];
               double var28 = var24[var54 + 1];
               double var30 = var50;
               double var32 = var53;

               for (double var34 = -var26; var34 <= var26 + 1.0E-4; var34 += var28) {
                  for (double var57 = -var26; var57 <= var26 + 1.0E-4; var57 += var28) {
                     Vec3d var38 = Vec3d.fromPolar(MathHelper.clamp((float)(var32 + var57), -90.0F, 90.0F), (float)(var30 + var34));
                     double var58 = scoreAimDirection(var11, var10, var44, var43, var38);
                     if (var58 > var45) {
                        var45 = var58;
                        var50 = var30 + var34;
                        var53 = var32 + var57;
                     }
                  }
               }
            }

            Vec3d var55 = var44.add(Vec3d.fromPolar(MathHelper.clamp((float)var53, -90.0F, 90.0F), (float)var50).multiply(3.0));
            return !hasClearPath(var0, var44, var55) ? null : new float[]{MathHelper.wrapDegrees((float)var50), MathHelper.clamp((float)var53, -89.9F, 89.9F)};
         } else {
            return var3 <= -88.0F && hasClearPath(var0, var4, var4.add(0.0, 2.2, 0.0)) ? new float[]{MathHelper.wrapDegrees(var2), -90.0F} : null;
         }
      }
   }

   private static double computeAimError(Vec3d var0, Vec3d var1, double var2, Vec3d var4, Vec3d var5, int var6) {
      double var7 = var6 - 1.0 + var2;
      if (var7 <= 0.05) {
         return 10.0;
      } else {
         Vec3d var9 = var0.add(var1.subtract(var0).multiply(var2));
         return var9.subtract(var4).subtract(var5.multiply(var7)).multiply(1.0 / (1.5 * var7)).length() - 1.0;
      }
   }

   private static double scoreAimDirection(List<Vec3d> var0, int var1, Vec3d var2, Vec3d var3, Vec3d var4) {
      Vec3d var5 = var4.multiply(1.5).add(var3);
      double var6 = -1.0E9;

      for (int var8 = 1; var8 <= 40; var8++) {
         int var9 = var1 + var8;
         if (var9 >= var0.size()) {
            break;
         }

         double var10 = segmentDistance(var2.add(var5.multiply(var8 - 1)), var2.add(var5.multiply(var8)), (Vec3d)var0.get(var9 - 1), (Vec3d)var0.get(var9));
         double var12 = 0.15625 + Math.min(0.3, Math.max(0.0, (var8 + 1 - 2) / 20.0)) - 0.04;
         var6 = Math.max(var6, var12 - var10);
      }

      return var6;
   }

   private static double segmentDistance(Vec3d var0, Vec3d var1, Vec3d var2, Vec3d var3) {
      Vec3d var4 = var1.subtract(var0);
      Vec3d var5 = var3.subtract(var2);
      Vec3d var6 = var0.subtract(var2);
      double var7 = var4.lengthSquared();
      double var9 = var4.dotProduct(var5);
      double var11 = var5.lengthSquared();
      double var13 = var4.dotProduct(var6);
      double var15 = var5.dotProduct(var6);
      double var17 = var7 * var11 - var9 * var9;
      double var21 = var17;
      double var25 = var17;
      double var19;
      double var23;
      if (var17 < 1.0E-12) {
         var19 = 0.0;
         var21 = 1.0;
         var23 = var15;
         var25 = var11;
      } else {
         var19 = var9 * var15 - var11 * var13;
         var23 = var7 * var15 - var9 * var13;
         if (var19 < 0.0) {
            var19 = 0.0;
            var23 = var15;
            var25 = var11;
         } else if (var19 > var17) {
            var19 = var17;
            var23 = var15 + var9;
            var25 = var11;
         }
      }

      if (var23 < 0.0) {
         var23 = 0.0;
         if (-var13 < 0.0) {
            var19 = 0.0;
         } else if (-var13 > var7) {
            var19 = var21;
         } else {
            var19 = -var13;
            var21 = var7;
         }
      } else if (var23 > var25) {
         var23 = var25;
         if (-var13 + var9 < 0.0) {
            var19 = 0.0;
         } else if (-var13 + var9 > var7) {
            var19 = var21;
         } else {
            var19 = -var13 + var9;
            var21 = var7;
         }
      }

      double var27 = Math.abs(var19) < 1.0E-12 ? 0.0 : var19 / var21;
      double var29 = Math.abs(var23) < 1.0E-12 ? 0.0 : var23 / var25;
      return var6.add(var4.multiply(var27)).subtract(var5.multiply(var29)).length();
   }

   private static void stopAndRestore(MinecraftClient var0, MacroConfig var1) {
      state = 1;
      if (restoreSlot >= 0 && swappedSlot >= 0 && InventoryUtil.getSelectedSlot(var0) == swappedSlot && restoreSlot != swappedSlot) {
         InventoryUtil.selectSlot(var0, restoreSlot);
      }

      swappedSlot = -1;
      if (RotationUtil.canInteract(var0) && var1 != null && var1.sattelaPearlCatchEnabled && var1.pearlCatchRestoreRotation && isRotationRestored(var0)) {
         boolean var2 = RotationUtil.rotateTo(var0, restoreYaw, restorePitch);
         currentYaw = var0.player.getYaw();
         currentPitch = var0.player.getPitch();
         if (!var2) {
            return;
         }
      }

      clearState();
   }

   private static boolean isRotationRestored(MinecraftClient var0) {
      return Math.abs(MathHelper.wrapDegrees(var0.player.getYaw() - currentYaw)) <= 5.0F && Math.abs(var0.player.getPitch() - currentPitch) <= 5.0F;
   }

   private static void clearState() {
      state = 0;
      targetPearl = null;
      pearlOrigin = null;
      pearlVelocity = null;
      pingCompensation = false;
      candidatePearlId = -1;
      swappedSlot = -1;
      restoreSlot = -1;
   }

   private static EnderPearlEntity findCatchablePearl(MinecraftClient var0, MacroConfig var1, long var2) {
      if (var0.player != null && var0.world != null && !isPearlCoolingDown(var0)) {
         double var4 = var1.pearlCatchSearchRange > 0.0 ? var1.pearlCatchSearchRange : 48.0;
         Box var6 = var0.player.getBoundingBox().expand(var4);
         caughtPearls.removeIf(var1x -> var0.world.getEntityById(var1x) == null);
         ownPearls.removeIf(var1x -> var0.world.getEntityById(var1x) == null);
         EnderPearlEntity var7 = null;
         double var8 = var4 * var4;
         Vec3d var10 = var0.player.getEyePos();

         for (Entity var12 : var0.world.getOtherEntities(var0.player, var6)) {
            if (var12 instanceof EnderPearlEntity var13
               && !var13.isRemoved()
               && var13.isAlive()
               && !caughtPearls.contains(var13.getId())
               && !ownPearls.contains(var13.getId())) {
               Entity var14 = var13.getOwner();
               if (var14 != null) {
                  if (var14 == var0.player) {
                     ownPearls.add(var13.getId());
                     continue;
                  }

                  if (var14 instanceof LivingEntity var15 && !TargetFilter.isValidTarget(var0, var15, var1)) {
                     caughtPearls.add(var13.getId());
                     continue;
                  }

                  if (var1.pearlCatchHealthCheck && var14 instanceof LivingEntity var18) {
                     float var16 = var0.player.getHealth() + var0.player.getAbsorptionAmount();
                     float var17 = var18.getHealth() + var18.getAbsorptionAmount();
                     if (var16 < var17) {
                        caughtPearls.add(var13.getId());
                        continue;
                     }
                  }
               } else if (var2 - lastThrowTime < 800L && var13.age <= 10 && var13.squaredDistanceTo(var10) < 25.0) {
                  ownPearls.add(var13.getId());
                  continue;
               }

               double var19 = var0.player.squaredDistanceTo(var13);
               if (var19 < var8) {
                  var8 = var19;
                  var7 = var13;
               }
            }
         }

         return var7;
      } else {
         return null;
      }
   }

   private static Vec3d predictPearlImpact(MinecraftClient var0, EnderPearlEntity var1) {
      Vec3d var2 = new Vec3d(var1.getX(), var1.getY(), var1.getZ());
      Vec3d var3 = var1.getVelocity();

      for (int var4 = 0; var4 < 120; var4++) {
         Vec3d var5 = var2.add(var3);
         BlockHitResult var6 = var0.world.raycast(new RaycastContext(var2, var5, ShapeType.COLLIDER, FluidHandling.NONE, var1));
         if (var6.getType() != Type.MISS) {
            return var6.getPos();
         }

         var2 = var5;
         var3 = var3.multiply(0.99).subtract(0.0, 0.03, 0.0);
      }

      return var2;
   }

   private static float[] solveThrowAngles(MinecraftClient var0, Vec3d var1) {
      if (var0.player == null) {
         return null;
      } else {
         Vec3d var2 = var0.player.getEyePos();
         Vec3d var3 = var1.subtract(var2);
         float var4 = (float)Math.toDegrees(Math.atan2(var3.z, var3.x)) - 90.0F;
         float var5 = -45.0F;
         double var6 = Double.MAX_VALUE;

         for (float var8 = -85.0F; var8 <= 45.0F; var8 += 2.5F) {
            float var9 = (float)(-Math.sin(Math.toRadians(var4)) * Math.cos(Math.toRadians(var8)));
            float var10 = (float)(-Math.sin(Math.toRadians(var8)));
            float var11 = (float)(Math.cos(Math.toRadians(var4)) * Math.cos(Math.toRadians(var8)));
            Vec3d var12 = new Vec3d(var9, var10, var11).normalize().multiply(1.5).add(var0.player.getVelocity());
            Vec3d var13 = var2;
            Vec3d var14 = var12;

            for (int var15 = 0; var15 < 90; var15++) {
               Vec3d var16 = var13.add(var14);
               BlockHitResult var17 = var0.world.raycast(new RaycastContext(var13, var16, ShapeType.COLLIDER, FluidHandling.NONE, var0.player));
               if (var17.getType() != Type.MISS) {
                  double var20 = var17.getPos().squaredDistanceTo(var1);
                  if (var20 < var6) {
                     var6 = var20;
                     var5 = var8;
                  }
                  break;
               }

               double var18 = var16.squaredDistanceTo(var1);
               if (var18 < var6) {
                  var6 = var18;
                  var5 = var8;
               }

               var13 = var16;
               var14 = var14.multiply(0.99).subtract(0.0, 0.03, 0.0);
            }
         }

         return new float[]{var4, var5};
      }
   }
}
