package dev.priyme.legitcrystalmacro.combat;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.mixin.MinecraftClientAccessor;
import dev.priyme.legitcrystalmacro.util.BlockUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class CombatUtil {
   private static Object activeTarget;
   private static long slotChangeCount;
   private static long interactionCount;
   private static int lastSlot = -1;
   private static boolean interactionInProgress;
   private static int lastInteractionAge = Integer.MIN_VALUE;
   private static MinecraftClient client;

   private CombatUtil() {
   }

   public static void reset() {
      activeTarget = null;
      slotChangeCount = 0L;
      interactionCount = 0L;
      lastSlot = -1;
      interactionInProgress = false;
      lastInteractionAge = Integer.MIN_VALUE;
      client = null;
   }

   public static Vec3d getEntityPos(Entity var0) {
      return new Vec3d(var0.getX(), var0.getY(), var0.getZ());
   }

   public static Vec3d getLastEntityPos(Entity var0) {
      return new Vec3d(var0.lastX, var0.lastY, var0.lastZ);
   }

   public static boolean isOpaqueBlock(MinecraftClient var0, BlockState var1, BlockPos var2) {
      return var1.isOpaqueFullCube();
   }

   public static void trackActionResult(MinecraftClient var0, ActionResult var1) {
      if (!interactionInProgress && var0.player != null && var1 != null && var1.isAccepted()) {
         interactionCount++;
         lastInteractionAge = var0.player.age;
      }
   }

   public static void updateSlotTracking(MinecraftClient var0) {
      client = var0;
      int var1 = InventoryUtil.getSelectedSlot(var0);
      if (var1 != lastSlot) {
         lastSlot = var1;
         slotChangeCount++;
      }
   }

   public static int getSelectedSlot(PlayerInventory var0) {
      return InventoryUtil.getSelectedSlot(MinecraftClient.getInstance());
   }

   public static int getSelectedSlot(MinecraftClient var0) {
      return InventoryUtil.getSelectedSlot(var0);
   }

   public static long getSlotChangeCount() {
      return slotChangeCount;
   }

   public static long getInteractionCount() {
      return interactionCount;
   }

   public static int getItemUseCooldown(MinecraftClient var0) {
      return ((MinecraftClientAccessor)var0).getItemUseCooldown();
   }

   public static void setItemUseCooldown(MinecraftClient var0, int var1) {
      ((MinecraftClientAccessor)var0).setItemUseCooldown(var1);
   }

   public static boolean isActiveTarget(Object var0) {
      return activeTarget == var0;
   }

   public static void clearActiveTarget(Object var0) {
      if (activeTarget == var0) {
         activeTarget = null;
      }
   }

   public static void clearActiveTargetFor(MinecraftClient var0, Object var1) {
      clearActiveTarget(var1);
   }

   public static boolean hasOtherActiveTarget(Object var0) {
      return activeTarget != null && activeTarget != var0;
   }

   public static void swapSlotAndClearTarget(MinecraftClient var0, Object var1, int var2) {
      if (var0.player != null) {
         InventoryUtil.selectSlot(var0, var2);
      }

      clearActiveTarget(var1);
   }

   public static void releaseActiveTarget(MinecraftClient var0, Object var1, int var2) {
      clearActiveTarget(var1);
   }

   public static boolean runWithActiveTarget(MinecraftClient var0, Object var1, int var2, boolean var3, BooleanSupplier var4) {
      if (var0.player != null && var0.getNetworkHandler() != null && var2 >= 0 && var2 <= 8 && !hasOtherActiveTarget(var1)) {
         int var5 = InventoryUtil.getSelectedSlot(var0);
         activeTarget = var1;
         if (var5 != var2) {
            InventoryUtil.selectSlot(var0, var2);
            lastSlot = var2;
            slotChangeCount++;
         }

         boolean var6;
         try {
            var6 = var4.getAsBoolean();
         } finally {
            if (var3) {
               swapSlotAndClearTarget(var0, var1, var5);
            }
         }

         return var6;
      } else {
         return false;
      }
   }

   public static boolean interactWithRotation(MinecraftClient var0, BlockHitResult var1, CombatUtil.RotationMode var2) {
      if (var0.player != null && var0.interactionManager != null && var1 != null && !interactionInProgress) {
         MacroConfig var3 = MacroConfig.get();
         if (var3 != null
            && var3.safeAnchorEnabled
            && !var3.safeAnchorExplodeUnsafe
            && !var0.player.isCreative()
            && !var0.world.getRegistryKey().equals(World.NETHER)
            && var0.world.getBlockState(var1.getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR)
            && !var0.player.getMainHandStack().isOf(Items.GLOWSTONE)) {
            if (!var0.player.isOnGround() || var0.world.getBlockState(var0.player.getBlockPos().down()).getBlock().getBlastResistance() < 600.0F) {
               return false;
            }

            float var4 = CombatUtil.DamageCalculator.calculateDamage(var0.player, var1.getBlockPos(), null, getEntityPos(var0.player));
            if (var4 + 1.0F >= var0.player.getHealth() + var0.player.getAbsorptionAmount()) {
               return false;
            }
         }

         int var12 = getItemUseCooldown(var0);
         boolean var5 = false;
         interactionInProgress = true;

         boolean var13;
         try {
            ((MinecraftClientAccessor)var0).setItemUseCooldown(0);

            ActionResult var6 = switch (var2) {
               case PLACE -> var0.player.getMainHandStack().getItem() instanceof BlockItem var7
                  ? BlockUtil.placeBlock(var0, Hand.MAIN_HAND, var1, var7.getBlock())
                  : ActionResult.FAIL;
               case CHARGE -> BlockUtil.chargeAnchor(var0, Hand.MAIN_HAND, var1);
               case EXPLODE -> BlockUtil.interactBlock(var0, Hand.MAIN_HAND, var1);
            };
            var5 = var6 != null && var6.isAccepted();
            if (var5) {
               interactionCount++;
               lastInteractionAge = var0.player.age;
               if (var2 == CombatUtil.RotationMode.EXPLODE && var3 != null && var3.safeAnchorAutoPearl) {
                  throwAutoPearl(var0, var1.getBlockPos(), var3);
               }
            }

            var13 = var5;
         } finally {
            ((MinecraftClientAccessor)var0).setItemUseCooldown(var5 ? Math.max(var12, 4) : var12);
            interactionInProgress = false;
         }

         return var13;
      } else {
         return false;
      }
   }

   private static void throwAutoPearl(MinecraftClient var0, BlockPos var1, MacroConfig var2) {
      if (var0 != null && var0.player != null && var0.world != null && var1 != null) {
         if (ThreadLocalRandom.current().nextInt(100) < var2.safeAnchorPearlChance) {
            int var3 = InventoryUtil.findItemSlot(var0, Items.ENDER_PEARL);
            if (var3 >= 0) {
               Vec3d var4 = var0.player.getEyePos();
               Vec3d var5 = new Vec3d(var1.getX() + 0.5, var1.getY() + 0.5, var1.getZ() + 0.5);
               double var6 = var5.x - var4.x;
               double var8 = var5.y - var4.y;
               double var10 = var5.z - var4.z;
               double var12 = Math.sqrt(var6 * var6 + var10 * var10);
               float var14 = (float)Math.toDegrees(Math.atan2(var10, var6)) - 90.0F;
               float var15 = (float)(-Math.toDegrees(Math.atan2(var8, var12)));
               int var16 = InventoryUtil.getSelectedSlot(var0);
               InventoryUtil.selectSlot(var0, var3);
               float var17 = var0.player.getYaw();
               float var18 = var0.player.getPitch();

               try {
                  RotationUtil.setRotation(var0, var14, var15);
                  RotationUtil.sendLookPacket(var0);
                  BlockUtil.useItem(var0, Hand.MAIN_HAND);
               } finally {
                  RotationUtil.setRotation(var0, var17, var18);
                  RotationUtil.sendLookPacket(var0);
                  InventoryUtil.selectSlot(var0, var16);
               }
            }
         }
      }
   }

   public static boolean isReplaceable(BlockState var0) {
      return var0 == null || var0.isAir() || var0.isOf(Blocks.WATER) || var0.isOf(Blocks.LAVA);
   }

   public static BlockHitResult raycastBlocks(MinecraftClient var0, Entity var1, Vec3d var2, Vec3d var3) {
      return var0.world.raycast(new RaycastContext(var2, var3, ShapeType.OUTLINE, FluidHandling.NONE, var1));
   }

   public static boolean isInteractKeyPressed(MinecraftClient var0) {
      return var0.options.useKey.isPressed() || var0.options.attackKey.isPressed();
   }

   public static boolean didInteractThisTick(MinecraftClient var0) {
      return var0.player != null && var0.player.age == lastInteractionAge && !interactionInProgress;
   }

   public static boolean isUsingItem(MinecraftClient var0) {
      return var0.player != null && var0.player.isUsingItem();
   }

   public static boolean isInteracting() {
      return interactionInProgress;
   }

   public static void drainKeyPresses(KeyBinding var0) {
      while (var0.wasPressed()) {
      }
   }

   public record BlockTarget(BlockPos blockPos, Vec3d hitVec, BlockHitResult hitResult) {
      public BlockHitResult getHitResult() {
         return this.hitResult;
      }

      public BlockPos getBlockPos() {
         return this.blockPos;
      }

      public Vec3d getHitVec() {
         return this.hitVec;
      }
   }

   public static class CustomRaycastContext extends RaycastContext {
      public CustomRaycastContext(Vec3d var1, Vec3d var2, ShapeType var3, FluidHandling var4, ShapeContext var5) {
         super(var1, var2, var3, var4, var5);
      }

      public VoxelShape getBlockShape(BlockState state, BlockView world, BlockPos pos) {
         return CombatUtil.isReplaceable(state) ? VoxelShapes.empty() : super.getBlockShape(state, world, pos);
      }
   }

   public static final class DamageCalculator {
      public static float calculateDamage(LivingEntity var0, BlockPos var1, BlockPos var2, Vec3d var3) {
         MinecraftClient var4 = MinecraftClient.getInstance();
         if (var0 != null && var1 != null && var4.world != null) {
            Vec3d var5 = Vec3d.ofCenter(var1);
            Vec3d var6 = new Vec3d(var0.getX(), var0.getY(), var0.getZ());
            Vec3d var7 = var3 == null ? var6 : var3;
            double var8 = Math.sqrt(var7.squaredDistanceTo(var5)) / 10.0;
            if (var8 > 1.0) {
               return 0.0F;
            } else {
               Box var10 = var0.getBoundingBox().offset(var7.subtract(var6));
               double var11 = calculateExposure(var4, var0, var5, var10, var1, var2);
               double var13 = (1.0 - var8) * var11;
               float var15 = (float)((var13 * var13 + var13) * 0.5 * 7.0 * 10.0 + 1.0);

               var15 = switch (var4.world.getDifficulty()) {
                  case PEACEFUL -> 0.0F;
                  case EASY -> Math.min(var15 * 0.5F + 1.0F, var15);
                  case HARD -> var15 * 1.5F;
                  default -> var15;
               };
               float var16 = var0.getArmor();
               float var17 = (float)var0.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS);
               float var18 = MathHelper.clamp(var16 - var15 / (2.0F + var17 / 4.0F), var16 * 0.2F, 20.0F);
               return var15 * (1.0F - var18 / 25.0F);
            }
         } else {
            return 0.0F;
         }
      }

      private static float calculateExposure(MinecraftClient var0, Entity var1, Vec3d var2, Box var3, BlockPos var4, BlockPos var5) {
         double var6 = 1.0 / (var3.getLengthX() * 2.0 + 1.0);
         double var8 = 1.0 / (var3.getLengthY() * 2.0 + 1.0);
         double var10 = 1.0 / (var3.getLengthZ() * 2.0 + 1.0);
         double var12 = (1.0 - Math.floor(1.0 / var6) * var6) * 0.5;
         double var14 = (1.0 - Math.floor(1.0 / var10) * var10) * 0.5;
         int var16 = 0;
         int var17 = 0;

         for (double var18 = 0.0; var18 <= 1.0; var18 += var6) {
            for (double var20 = 0.0; var20 <= 1.0; var20 += var8) {
               for (double var22 = 0.0; var22 <= 1.0; var22 += var10) {
                  Vec3d var24 = new Vec3d(
                     MathHelper.lerp(var18, var3.minX, var3.maxX) + var12,
                     MathHelper.lerp(var20, var3.minY, var3.maxY),
                     MathHelper.lerp(var22, var3.minZ, var3.maxZ) + var14
                  );
                  boolean var25 = var5 != null && rayIntersectsBox(var24, var2, new Box(var5));
                  if (!var25) {
                     BlockHitResult var26 = var0.world.raycast(new RaycastContext(var24, var2, ShapeType.COLLIDER, FluidHandling.NONE, var1));
                     if (var26.getType() == Type.MISS || var26.getBlockPos().equals(var4)) {
                        var16++;
                     }
                  }

                  var17++;
               }
            }
         }

         return var17 == 0 ? 0.0F : (float)var16 / var17;
      }

      private static boolean rayIntersectsBox(Vec3d var0, Vec3d var1, Box var2) {
         double var3 = 0.0;
         double var5 = 1.0;
         double[] var7 = new double[]{var0.x, var0.y, var0.z};
         double[] var8 = new double[]{var1.x - var0.x, var1.y - var0.y, var1.z - var0.z};
         double[] var9 = new double[]{var2.minX, var2.minY, var2.minZ};
         double[] var10 = new double[]{var2.maxX, var2.maxY, var2.maxZ};

         for (int var11 = 0; var11 < 3; var11++) {
            if (Math.abs(var8[var11]) < 1.0E-9) {
               if (var7[var11] < var9[var11] || var7[var11] > var10[var11]) {
                  return false;
               }
            } else {
               double var12 = (var9[var11] - var7[var11]) / var8[var11];
               double var14 = (var10[var11] - var7[var11]) / var8[var11];
               var3 = Math.max(var3, Math.min(var12, var14));
               var5 = Math.min(var5, Math.max(var12, var14));
               if (var3 > var5) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   public static enum InteractionType {
      EXPANDED,
      DIRECT;
   }

   public static final class PlacementHelper {
      public static boolean canInteract() {
         return !CombatUtil.interactionInProgress;
      }

      public static Box getOutlineBox(World var0, BlockPos var1) {
         VoxelShape var2 = var0.getBlockState(var1).getOutlineShape(var0, var1);
         return var2.isEmpty() ? new Box(var1) : var2.getBoundingBox().offset(var1);
      }

      public static boolean hasLineOfSight(World var0, BlockPos var1, Vec3d var2, Vec3d var3, double var4) {
         return var0 != null
            && var1 != null
            && var2 != null
            && var3 != null
            && getOutlineBox(var0, var1).raycast(var2, var2.add(var3.multiply(var4))).isPresent();
      }

      public static boolean isPointOnFace(Vec3d var0, Box var1, Direction var2) {
         if (var0 == null || var1 == null || var2 == null) {
            return false;
         } else if (var1.contains(var0)) {
            return true;
         } else {
            return switch (var2) {
               case UP -> var0.y >= var1.maxY;
               case DOWN -> var0.y <= var1.minY;
               case NORTH -> var0.z <= var1.minZ;
               case SOUTH -> var0.z >= var1.maxZ;
               case WEST -> var0.x <= var1.minX;
               case EAST -> var0.x >= var1.maxX;
               default -> throw new MatchException(null, null);
            };
         }
      }

      private static Vec3d getFaceCenter(Box var0, Direction var1) {
         Vec3d var2 = var0.getCenter();

         return switch (var1) {
            case UP -> new Vec3d(var2.x, var0.maxY, var2.z);
            case DOWN -> new Vec3d(var2.x, var0.minY, var2.z);
            case NORTH -> new Vec3d(var2.x, var2.y, var0.minZ);
            case SOUTH -> new Vec3d(var2.x, var2.y, var0.maxZ);
            case WEST -> new Vec3d(var0.minX, var2.y, var2.z);
            case EAST -> new Vec3d(var0.maxX, var2.y, var2.z);
            default -> throw new MatchException(null, null);
         };
      }

      private static BlockHitResult createFaceHit(World var0, Vec3d var1, BlockPos var2, Direction var3) {
         return isPointOnFace(var1, new Box(var2), var3) ? new BlockHitResult(getFaceCenter(getOutlineBox(var0, var2), var3), var3, var2, false) : null;
      }

      private static BlockHitResult closestHit(Vec3d var0, BlockHitResult var1, BlockHitResult var2) {
         return var2 == null || var1 != null && !(var2.getPos().squaredDistanceTo(var0) < var1.getPos().squaredDistanceTo(var0)) ? var1 : var2;
      }

      public static BlockHitResult findOpenFace(World var0, Vec3d var1, BlockPos var2) {
         BlockHitResult var3 = null;

         for (Direction var7 : Direction.values()) {
            BlockPos var8 = var2.offset(var7);
            if (var0.getBlockState(var8).getCollisionShape(var0, var8).isEmpty()) {
               var3 = closestHit(var1, var3, createFaceHit(var0, var1, var2, var7));
            }
         }

         return var3;
      }

      public static BlockHitResult findSupportFace(World var0, Vec3d var1, BlockPos var2) {
         return findSupportedFace(var0, var1, var2, (BlockPos)null);
      }

      public static BlockHitResult findSupportedFace(World var0, Vec3d var1, BlockPos var2, BlockPos var3) {
         BlockHitResult var4 = null;

         for (Direction var8 : Direction.values()) {
            BlockPos var9 = var2.offset(var8.getOpposite());
            BlockState var10 = var0.getBlockState(var9);
            if (!var9.equals(var3)
               && !var10.isAir()
               && var10.isSolidBlock(var0, var9)
               && var10.getFluidState().isEmpty()
               && !var10.getCollisionShape(var0, var9).isEmpty()) {
               var4 = closestHit(var1, var4, createFaceHit(var0, var1, var9, var8));
            }
         }

         return var4;
      }
   }

   public record RangedValue(IntSupplier minSupplier, IntSupplier maxSupplier) {
      public double getMinValue() {
         return this.minSupplier.getAsInt();
      }

      public double getMaxValue() {
         return this.maxSupplier.getAsInt();
      }

      public double nextRandom() {
         int var1 = Math.min(this.minSupplier.getAsInt(), this.maxSupplier.getAsInt());
         int var2 = Math.max(this.minSupplier.getAsInt(), this.maxSupplier.getAsInt());
         return var1 == var2 ? var1 : ThreadLocalRandom.current().nextDouble(var1, var2);
      }
   }

   public static final class RotationCalculator {
      private static float spoofYaw;
      private static float spoofPitch;
      private static boolean spoofActive;

      public static boolean isRotationBlocked() {
         return false;
      }

      public static boolean isSpoofActive() {
         return spoofActive;
      }

      public static float[] calculateAngles(MinecraftClient var0, Vec3d var1) {
         if (var0.player != null && var1 != null) {
            Vec3d var2 = var1.subtract(var0.player.getEyePos());
            return new float[]{
               (float)(Math.toDegrees(Math.atan2(var2.z, var2.x)) - 90.0),
               MathHelper.clamp((float)(-Math.toDegrees(Math.atan2(var2.y, Math.hypot(var2.x, var2.z)))), -90.0F, 90.0F)
            };
         } else {
            return null;
         }
      }

      public static boolean isSpoofedHitValid(MinecraftClient var0, BlockHitResult var1, boolean var2) {
         if (spoofActive && var0.player != null && var1 != null) {
            Vec3d var3 = var0.player.getEyePos();
            Vec3d var4 = var3.add(Vec3d.fromPolar(spoofPitch, spoofYaw).multiply(Math.max(0.0, var0.player.getBlockInteractionRange() - 0.05)));
            BlockHitResult var5 = CombatUtil.raycastBlocks(var0, var0.player, var3, var4);
            return var5.getType() == Type.BLOCK && var5.getBlockPos().equals(var1.getBlockPos()) && (!var2 || var5.getSide() == var1.getSide());
         } else {
            return false;
         }
      }

      public static boolean runWithSpoofedRotation(MinecraftClient var0, Object var1, int var2, Vec3d var3, BooleanSupplier var4) {
         float[] var5 = calculateAngles(var0, var3);
         if (var5 != null && RotationUtil.isWithinFov(var0, var3)) {
            float var6 = var0.player.getYaw();
            float var7 = var0.player.getPitch();
            RotationUtil.setRotation(var0, var5[0], var5[1]);
            spoofYaw = var0.player.getYaw();
            spoofPitch = var0.player.getPitch();
            spoofActive = true;

            boolean var8;
            try {
               RotationUtil.sendLookPacket(var0);
               var8 = var4.getAsBoolean();
            } finally {
               spoofActive = false;
               RotationUtil.setRotation(var0, var6, var7);
               RotationUtil.sendLookPacket(var0);
            }

            return var8;
         } else {
            return false;
         }
      }

      public static boolean runWithSpoofedRotationUnchecked(MinecraftClient var0, Object var1, int var2, Vec3d var3, BooleanSupplier var4) {
         return runWithSpoofedRotation(var0, var1, var2, var3, var4);
      }
   }

   public static enum RotationMode {
      PLACE,
      CHARGE,
      EXPLODE;
   }

   public static final class RotationSmoother {
      private long lastRotationNanos;

      public void reset() {
         this.lastRotationNanos = 0L;
      }

      public void clearState() {
         this.reset();
      }

      public void resetTimer() {
         this.reset();
      }

      public float smoothTowardsTarget(MinecraftClient var1, BlockHitResult var2, float var3) {
         float[] var4 = CombatUtil.RotationCalculator.calculateAngles(var1, var2.getPos());
         if (var4 == null) {
            return Float.MAX_VALUE;
         } else {
            long var5 = System.nanoTime();
            float var7 = this.lastRotationNanos == 0L ? 0.05F : MathHelper.clamp((float)(var5 - this.lastRotationNanos) / 1.0E9F, 0.0033333334F, 0.055555556F);
            this.lastRotationNanos = var5;
            float var8 = MathHelper.wrapDegrees(var4[0] - var1.player.getYaw());
            float var9 = var4[1] - var1.player.getPitch();
            float var10 = Math.min(1.0F, Math.max(1.0F, var3) / 100.0F * var7 * 20.0F);
            double var11 = (Double)var1.options.getMouseSensitivity().getValue() * 0.6 + 0.2;
            float var13 = (float)(var11 * var11 * var11 * 8.0 * 0.15);
            float var14 = (float)(Math.floor(Math.abs(var8 * var10) / var13 + 1.0E-4) * var13);
            float var15 = (float)(Math.floor(Math.abs(var9 * var10) / var13 + 1.0E-4) * var13);
            RotationUtil.rotateTo(var1, var1.player.getYaw() + Math.copySign(var14, var8), var1.player.getPitch() + Math.copySign(var15, var9));
            return (float)Math.hypot(MathHelper.wrapDegrees(var4[0] - var1.player.getYaw()), var4[1] - var1.player.getPitch());
         }
      }
   }

   public static enum SlotMode {
      GLOWSTONE,
      OBSIDIAN,
      RANDOM;
   }

   public static enum SwingMode {
      SILENT,
      NORMAL;
   }

   public static enum SwitchMode {
      FOV,
      HEALTH,
      DISTANCE;
   }

   public record TargetInfo(PlayerEntity player, double distance, double fov, float health) {
      public float getHealth() {
         return this.health;
      }

      public double getFov() {
         return this.fov;
      }

      public double getDistance() {
         return this.distance;
      }
   }
}
