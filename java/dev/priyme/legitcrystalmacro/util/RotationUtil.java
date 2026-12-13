package dev.priyme.legitcrystalmacro.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class RotationUtil {
   private static final double epsilon = 1.0E-7;
   private static final float maxRotationStep = 30.0F;
   public static final long defaultHoldMs = 100L;
   private static final long slotCacheTtl = 2000L;
   private static Object lastAttackPlayer;
   private static int lastAttackAge = -1;
   private static Object lastRotationPlayer;
   private static int lastRotationAge = -1;
   private static float baseYaw;
   private static float basePitch;
   private static volatile long rotationHoldUntil = 0L;
   private static int cachedSlot = -1;
   private static long slotCacheExpiry = 0L;

   private RotationUtil() {
   }

   public static void reset() {
      lastRotationPlayer = null;
      lastAttackPlayer = null;
      lastRotationAge = -1;
      lastAttackAge = -1;
      rotationHoldUntil = 0L;
      cachedSlot = -1;
      slotCacheExpiry = 0L;
   }

   public static void holdRotation(long var0) {
      if (var0 > 0L) {
         rotationHoldUntil = Math.max(rotationHoldUntil, System.currentTimeMillis() + var0);
      }
   }

   public static boolean isRotationLocked() {
      return System.currentTimeMillis() < rotationHoldUntil;
   }

   public static int getCachedSelectedSlot(MinecraftClient var0) {
      long var1 = System.currentTimeMillis();
      if (cachedSlot != -1 && var1 < slotCacheExpiry) {
         slotCacheExpiry = var1 + 2000L;
         return cachedSlot;
      } else {
         cachedSlot = InventoryUtil.getSelectedSlot(var0);
         slotCacheExpiry = var1 + 2000L;
         return cachedSlot;
      }
   }

   public static void invalidateSlotCache() {
      cachedSlot = -1;
      slotCacheExpiry = 0L;
   }

   public static boolean isGliding(MinecraftClient var0) {
      return var0 != null && var0.player != null ? var0.player.isGliding() : false;
   }

   public static boolean canInteract(MinecraftClient var0) {
      return var0.player != null
         && var0.world != null
         && var0.interactionManager != null
         && var0.player.isAlive()
         && !var0.player.isSpectator()
         && InputUtil.isNoScreenOpen(var0);
   }

   public static double clampEntityRange(MinecraftClient var0, double var1) {
      return Math.min(var1, var0.player.getEntityInteractionRange());
   }

   public static boolean canReachEntity(MinecraftClient var0, Entity var1, double var2) {
      return canInteract(var0) && canSeeEntity(var0, var1, clampEntityRange(var0, var2));
   }

   public static boolean canSeeEntity(MinecraftClient var0, Entity var1, double var2) {
      if (canInteract(var0) && isValidEntity(var1) && var1 != var0.player && Double.isFinite(var2) && !(var2 <= 0.0)) {
         Vec3d var4 = var0.player.getEyePos();
         Vec3d var5 = var4.add(var0.player.getRotationVec(1.0F).multiply(var2 + 1.0E-7));
         Vec3d var6 = raycastBox(var1.getBoundingBox(), var4, var5);
         if (var6 == null) {
            return false;
         } else {
            double var7 = var4.squaredDistanceTo(var6);
            if (var7 > var2 * var2 + 1.0E-7) {
               return false;
            } else if (!isRayBlocked(var0, var4, var5, var7, ShapeType.OUTLINE) && !isRayBlocked(var0, var4, var5, var7, ShapeType.COLLIDER)) {
               for (Entity var10 : var0.world.getOtherEntities(var0.player, new Box(var4, var6).expand(1.0E-7), RotationUtil::isValidEntity)) {
                  if (var10 != var1) {
                     Vec3d var11 = raycastBox(var10.getBoundingBox(), var4, var6);
                     if (var11 != null && var4.squaredDistanceTo(var11) < var7) {
                        return false;
                     }
                  }
               }

               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private static boolean isRayBlocked(MinecraftClient var0, Vec3d var1, Vec3d var2, double var3, ShapeType var5) {
      BlockHitResult var6 = var0.world.raycast(new RaycastContext(var1, var2, var5, FluidHandling.NONE, var0.player));
      return var6.getType() == Type.BLOCK && var1.squaredDistanceTo(var6.getPos()) <= var3 + 1.0E-7;
   }

   private static Vec3d raycastBox(Box var0, Vec3d var1, Vec3d var2) {
      return var0.contains(var1) ? var1 : (Vec3d)var0.raycast(var1, var2).orElse(null);
   }

   private static boolean isValidEntity(Entity var0) {
      return var0 != null && var0.isAlive() && !var0.isRemoved() && !var0.isSpectator() && var0.canHit();
   }

   public static boolean attackEntityOnce(MinecraftClient var0, Entity var1, double var2) {
      if (canReachEntity(var0, var1, var2) && (!(var1 instanceof LivingEntity) || beginAttack(var0))) {
         var0.interactionManager.attackEntity(var0.player, var1);
         var0.player.swingHand(Hand.MAIN_HAND);
         return true;
      } else {
         return false;
      }
   }

   public static boolean attackEntity(MinecraftClient var0, Entity var1, double var2) {
      if (!canReachEntity(var0, var1, var2)) {
         return false;
      } else {
         var0.interactionManager.attackEntity(var0.player, var1);
         var0.player.swingHand(Hand.MAIN_HAND);
         return true;
      }
   }

   public static boolean beginAttack(MinecraftClient var0) {
      if (lastAttackPlayer == var0.player && lastAttackAge == var0.player.age) {
         return false;
      } else {
         lastAttackPlayer = var0.player;
         lastAttackAge = var0.player.age;
         return true;
      }
   }

   public static boolean isWithinFov(MinecraftClient var0, Vec3d var1) {
      Vec3d var2 = var1.subtract(var0.player.getEyePos());
      if (var2.lengthSquared() == 0.0) {
         return false;
      } else {
         double var3 = ((Integer)var0.options.getFov().getValue()).intValue();
         return var2.normalize().dotProduct(var0.player.getRotationVec(1.0F)) >= Math.cos(Math.toRadians(var3 / 2.0));
      }
   }

   public static boolean rotateTo(MinecraftClient var0, float var1, float var2) {
      if (canInteract(var0) && Float.isFinite(var1) && Float.isFinite(var2)) {
         if (lastRotationPlayer != var0.player || lastRotationAge != var0.player.age) {
            lastRotationPlayer = var0.player;
            lastRotationAge = var0.player.age;
            baseYaw = var0.player.getYaw();
            basePitch = var0.player.getPitch();
         }

         float var3 = clampPitch(var2);
         float var4 = MathHelper.wrapDegrees(var1 - baseYaw);
         float var5 = var3 - basePitch;
         if (Math.abs(var4) <= 30.0F && Math.abs(var5) <= 30.0F) {
            setRotation(var0, var1, var3);
            return true;
         } else {
            setRotation(var0, baseYaw + MathHelper.clamp(var4, -30.0F, 30.0F), basePitch + MathHelper.clamp(var5, -30.0F, 30.0F));
            return false;
         }
      } else {
         return false;
      }
   }

   public static float clampPitch(float var0) {
      return MathHelper.clamp(var0, -90.0F, 90.0F);
   }

   public static void setRotation(MinecraftClient var0, float var1, float var2) {
      if (Float.isFinite(var1) && Float.isFinite(var2)) {
         var0.player.setYaw(MathHelper.wrapDegrees(var1));
         var0.player.setPitch(clampPitch(var2));
      }
   }

   public static void sendLookPacket(MinecraftClient var0) {
      if (var0.player.networkHandler != null) {
         var0.player
            .networkHandler
            .sendPacket(new LookAndOnGround(var0.player.getYaw(), var0.player.getPitch(), var0.player.isOnGround(), var0.player.horizontalCollision));
      }
   }
}
