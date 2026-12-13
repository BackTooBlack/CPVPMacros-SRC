package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.LegitCrystalMacroClient;
import dev.priyme.legitcrystalmacro.combat.CombatUtil;
import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.BlockUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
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
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class SafeAnchorMacro {
   private static final SafeAnchorMacro INSTANCE = new SafeAnchorMacro();
   private static MacroConfig config = new MacroConfig();
   private static Object lastWorld;
   private final CombatUtil.RangedValue swapDelayRange = new CombatUtil.RangedValue(() -> config.safeAnchorSwapDelayMin, () -> config.safeAnchorSwapDelayMax);
   private int lastChargeCount;
   private static final int HOTBAR_SLOTS = 9;
   private static final int DEFAULT_ROTATION_TICKS = 2;
   private int pendingTicks;
   private boolean placementTriggered;
   private long nextActionTime;
   private static final long MIN_ACTION_DELAY_MS = 75L;
   private long swingStartTime;
   private long lastTargetScanTime;
   private int remainingCharges;
   private int chargeDeadlineAge;
   private int placedBlockExpiryAge;
   private final Map<BlockPos, Long> blockCooldowns;
   private final Set<Long> visibleAnchors;
   private static final long BLOCK_COOLDOWN_MS = 3000L;
   private CombatUtil.BlockTarget pendingTarget;
   private BlockPos pendingPlacePos;
   private int placeClickAge;
   private int anchorExpiryAge;
   private int lastActionAge;
   private static final int ANCHOR_EXPIRY_TICKS = 8;
   private int previousSlot;
   private boolean rotating;
   private int failureCount;
   private boolean exploding;
   private boolean awaitingRotation;
   private boolean chargingActive;
   private int lastAutoPlaceAge;
   private long resetCooldownUntil;
   private long lastInteractionCounter;
   private BlockPos targetPos;
   private long lastSlotChangeCounter;
   private BlockPos placePos;
   private boolean chargeMode;
   private CombatUtil.BlockTarget cachedTarget;
   private boolean fastRotation;
   private final CombatUtil.RotationSmoother rotationSmoother;
   private static final Direction[] HORIZONTAL_DIRECTIONS = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
   private final CombatUtil.RangedValue placeDelayRange = new CombatUtil.RangedValue(() -> config.safeAnchorPlaceDelayMin, () -> config.safeAnchorPlaceDelayMax);
   private BlockPos lastAutoAnchorPos;
   private long pendingTargetTime;
   private int targetSlot;
   private static final int MAX_ACTION_FAILURES = 3;
   private int pendingSlot;
   private int useWindowEndAge;
   private long placeStartTime;
   private BlockPos recentlyPlacedPos;

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var1 != null) {
         config = var1;
      }

      if (var1 != null && var1.safeAnchorEnabled && var0.player != null && var0.world != null) {
         if (lastWorld != var0.world) {
            INSTANCE.resetAll();
            lastWorld = var0.world;
         }

         CombatUtil.updateSlotTracking(var0);
         INSTANCE.tick();
         INSTANCE.tickUseKey(var0);
      } else {
         INSTANCE.resetAll();
         lastWorld = null;
      }
   }

   public static void reset() {
      INSTANCE.resetAll();
      lastWorld = null;
   }

   public static String getDebugString() {
      return "target="
         + INSTANCE.targetPos
         + ",pos="
         + INSTANCE.placePos
         + ",chg="
         + INSTANCE.chargeMode
         + ",det="
         + INSTANCE.exploding
         + ",slot="
         + INSTANCE.targetSlot
         + ",rot="
         + INSTANCE.awaitingRotation
         + ",pend="
         + (INSTANCE.pendingTarget != null)
         + ",fail="
         + INSTANCE.failureCount
         + ",waitMs="
         + Math.max(0L, INSTANCE.nextActionTime - System.currentTimeMillis());
   }

   public static void onBlockUse(MinecraftClient var0, Hand var1, BlockHitResult var2) {
      MacroConfig var3 = LegitCrystalMacroClient.config;
      if (var3 != null) {
         config = var3;
         INSTANCE.handleBlockUse(var0, var1, var2);
      }
   }

   public static void onBlockUseResult(MinecraftClient var0, Hand var1, BlockHitResult var2, ActionResult var3) {
      INSTANCE.handleBlockUseResult(var0, var1, var2, var3);
   }

   private void scanNearbyAnchors(MinecraftClient var1, boolean var2) {
      if (var1 != null && var1.player != null && var1.world != null) {
         double var3 = Math.max(0.0, var1.player.getBlockInteractionRange() + 0.75);
         double var5 = var3 * var3;
         int var7 = (int)Math.ceil(var3);
         Vec3d var8 = var1.player.getEyePos();
         BlockPos var9 = var1.player.getBlockPos();
         HashSet var10 = new HashSet();
         BlockPos var11 = null;
         double var12 = Double.POSITIVE_INFINITY;

         for (int var14 = -var7; var14 <= var7; var14++) {
            for (int var15 = -var7; var15 <= var7; var15++) {
               for (int var16 = -var7; var16 <= var7; var16++) {
                  BlockPos var17 = var9.add(var14, var15, var16);
                  double var18 = var8.squaredDistanceTo(Vec3d.ofCenter(var17));
                  if (!(var18 > var5) && var1.world.getBlockState(var17).isOf(Blocks.RESPAWN_ANCHOR)) {
                     long var20 = var17.asLong();
                     var10.add(var20);
                     if (var2 && !this.visibleAnchors.contains(var20) && var18 < var12) {
                        var11 = var17.toImmutable();
                        var12 = var18;
                     }
                  }
               }
            }
         }

         boolean var23;
         label99: {
            this.visibleAnchors.clear();
            this.visibleAnchors.addAll(var10);
            if (var11 != null) {
               if (this.lastAutoAnchorPos != null && this.lastAutoAnchorPos.equals(var11) && this.lastAutoPlaceAge != Integer.MIN_VALUE) {
                  int var24 = var1.player.age - this.lastAutoPlaceAge;
                  if (var24 < 8) {
                     var23 = false;
                     break label99;
                  }
               }

               var23 = true;
               break label99;
            }

            var23 = false;
         }

         if (var2 && var23 && this.placePos == null && this.pendingTarget == null && this.isChanceRollPassed()) {
            this.lastAutoAnchorPos = var11.toImmutable();
            this.lastAutoPlaceAge = var1.player.age;
            this.clearPendingPlace();
            this.setupAnchorTarget(var1, var11);
         }
      } else {
         this.visibleAnchors.clear();
      }
   }

   private int getDelayTicks() {
      return Math.max(1, this.rangeToTicks(this.swapDelayRange) + this.rangeToTicks(this.placeDelayRange) + 1);
   }

   private boolean isValidTarget(MinecraftClient var1, PlayerEntity var2) {
      return var2 != null && var1.player != null && var2 != var1.player && var2.isAlive() && !var2.isSpectator();
   }

   private boolean canRotateToTarget(MinecraftClient var1, CombatUtil.BlockTarget var2, CombatUtil.RotationMode var3) {
      this.rotating = true;

      boolean var4;
      try {
         var4 = CombatUtil.interactWithRotation(var1, var2.getHitResult(), var3);
      } finally {
         this.rotating = false;
      }

      return var4;
   }

   private int findObsidianSlot(MinecraftClient var1) {
      if (var1 != null && var1.player != null) {
         for (int var2 = 0; var2 < 9; var2++) {
            ItemStack var3 = var1.player.getInventory().getStack(var2);
            if (var3 != null && (var3.isOf(Items.OBSIDIAN) || var3.isOf(Items.CRYING_OBSIDIAN))) {
               return var2;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   private void addBlockCooldown(BlockPos var1) {
      if (var1 != null) {
         this.blockCooldowns.put(var1.toImmutable(), System.currentTimeMillis() + this.getExtraDelayMs());
      }
   }

   private void updateFastRotation(MinecraftClient var1) {
      if (CombatUtil.SwingMode.values()[config.safeAnchorRotationMode] == CombatUtil.SwingMode.SILENT
         && this.placePos != null
         && CombatUtil.RotationCalculator.isSpoofActive()
         && System.currentTimeMillis() >= this.nextActionTime) {
         this.fastRotation = true;

         try {
            this.attackStep(var1);
         } finally {
            this.fastRotation = false;
         }
      }
   }

   private static double squaredDistanceToSegment(Vec3d var0, Vec3d var1, Vec3d var2) {
      double var3 = var2.x - var1.x;
      double var5 = var2.z - var1.z;
      double var7 = var3 * var3 + var5 * var5;
      if (var7 <= 1.0E-9) {
         double var20 = var0.x - var1.x;
         double var21 = var0.z - var1.z;
         return var20 * var20 + var21 * var21;
      } else {
         double var9 = ((var0.x - var1.x) * var3 + (var0.z - var1.z) * var5) / var7;
         var9 = Math.max(0.0, Math.min(1.0, var9));
         double var11 = var1.x + var3 * var9;
         double var13 = var1.z + var5 * var9;
         double var15 = var0.x - var11;
         double var17 = var0.z - var13;
         return var15 * var15 + var17 * var17;
      }
   }

   private PlayerEntity findBestTarget(MinecraftClient var1) {
      if (var1 != null && var1.world != null && var1.player != null) {
         PlayerEntity var2 = null;
         CombatUtil.TargetInfo var3 = null;
         double var4 = Double.valueOf(config.safeAnchorTargetRange) * Double.valueOf(config.safeAnchorTargetRange);

         for (PlayerEntity var7 : var1.world.getPlayers()) {
            if (this.isValidTarget(var1, var7)) {
               double var8 = var1.player.squaredDistanceTo(var7);
               if (!(var8 > var4)) {
                  double var10 = Math.sqrt(var8);
                  double var12 = this.getAngleTo(var1, var7);
                  if (!(Double.valueOf(config.safeAnchorFov) < 180.0) || !(var12 > Double.valueOf(config.safeAnchorFov) * 0.5)) {
                     float var14 = var7.getHealth() + var7.getAbsorptionAmount();
                     CombatUtil.TargetInfo var15 = new CombatUtil.TargetInfo(var7, var10, var12, var14);
                     if (this.isBetterTarget(var15, var3)) {
                        var3 = var15;
                        var2 = var7;
                     }
                  }
               }
            }
         }

         return var2;
      } else {
         return null;
      }
   }

   private int selectSlotFor(PlayerEntity var1, int var2) {
      int var3 = this.findItemSlot(var1, Items.TOTEM_OF_UNDYING);
      if (var3 != -1) {
         return var3;
      } else {
         ItemStack var4 = var1.getInventory().getStack(var2);
         if (this.isNotGlowstone(var4)) {
            return var2;
         } else {
            int var5 = this.findItemSlot(var1, Items.RESPAWN_ANCHOR);
            if (var5 != -1) {
               return var5;
            } else {
               int var6 = this.findPlaceableSlot(var1);
               return var6 != -1 ? var6 : var2;
            }
         }
      }
   }

   private void updateAutoTarget(MinecraftClient var1) {
      if (Boolean.valueOf(config.safeAnchorAutoTarget)) {
         if (!this.isChanceRollPassed()) {
            this.lastTargetScanTime = System.currentTimeMillis();
         } else {
            PlayerEntity var2 = this.findBestTarget(var1);
            if (var2 == null) {
               this.lastTargetScanTime = System.currentTimeMillis() - this.getExtraDelayMs();
            } else {
               BlockPos var3 = this.findAnchorNearTarget(var1, var2);
               if (var3 != null) {
                  this.setupAnchorTarget(var1, var3);
                  this.lastTargetScanTime = System.currentTimeMillis();
                  if (this.nextActionTime <= System.currentTimeMillis()) {
                     this.updateActiveAnchor();
                  }
               } else {
                  int var4 = this.findAnchorSlot(var1);
                  int var5 = this.findGlowstoneSlot(var1);
                  if (var4 >= 0 && var5 >= 0) {
                     CombatUtil.BlockTarget var6 = this.findAnchorTargetFor(var1, var2);
                     if (var6 == null) {
                        this.lastTargetScanTime = System.currentTimeMillis() - this.getExtraDelayMs();
                     } else {
                        if (this.previousSlot < 0 && var1 != null && var1.player != null) {
                           this.previousSlot = CombatUtil.getSelectedSlot(var1.player.getInventory());
                        }

                        this.lastTargetScanTime = System.currentTimeMillis();
                        if (CombatUtil.SwingMode.values()[config.safeAnchorRotationMode] == CombatUtil.SwingMode.NORMAL) {
                           this.pendingTarget = var6;
                           this.pendingSlot = var4;
                           this.pendingTicks = 0;
                           this.pendingTargetTime = System.currentTimeMillis();
                           this.awaitingRotation = true;
                           this.swingStartTime = System.currentTimeMillis();
                           this.updatePendingTarget(var1);
                        } else {
                           this.pendingTicks = 0;
                           this.pendingTargetTime = System.currentTimeMillis();
                           this.beginTargetAction(var1, var6, var4);
                        }
                     }
                  } else {
                     this.lastTargetScanTime = System.currentTimeMillis() - this.getExtraDelayMs();
                  }
               }
            }
         }
      }
   }

   public void resetInteraction(MinecraftClient var1) {
      this.clearPendingPlace();
      this.clearTarget();
   }

   private CombatUtil.BlockTarget findCrosshairPlacement(MinecraftClient var1, BlockPos var2) {
      BlockHitResult var3 = this.getCrosshairBlock(var1);
      if (var3 == null || var2 == null || var1 == null || var1.world == null) {
         return null;
      } else if (!var1.world.getBlockState(var2).isReplaceable() && !this.isPassable(var1.world.getBlockState(var2))) {
         return null;
      } else {
         BlockPos var4 = var3.getBlockPos();
         if (this.targetPos != null && var4.equals(this.targetPos)) {
            return null;
         } else {
            BlockPos var5 = var4.offset(var3.getSide());
            if (var2.equals(var5) && this.isSolidBlock(var1, var4)) {
               CombatUtil.BlockTarget var6 = new CombatUtil.BlockTarget(var2.toImmutable(), var3.getPos(), var3);
               return this.isReachable(var1, var6) ? var6 : null;
            } else {
               return null;
            }
         }
      }
   }

   private void updateChargePhase(MinecraftClient var1) {
      if (this.remainingCharges > 0) {
         this.nextActionTime = this.computeActionTime(var1, this.targetSlot);
      } else if (this.isBehindObstacle(var1, this.targetPos)) {
         if (Boolean.valueOf(config.safeAnchorAutoExplode)) {
            this.explodeAnchor(var1);
         } else {
            this.resetTarget(var1);
         }
      } else {
         CombatUtil.BlockTarget var2 = this.findPlacementCandidates(var1, this.targetPos);
         if (var2 != null) {
            int var3 = this.selectBlockSlot(var1);
            if (var3 >= 0) {
               this.targetSlot = var3;
            }

            this.chargeMode = false;
            this.cachedTarget = var2;
            this.placePos = var2.getBlockPos().toImmutable();
            this.nextActionTime = this.computeActionTime(var1, this.targetSlot);
         } else if (Boolean.valueOf(config.safeAnchorAutoExplode)) {
            this.explodeAnchor(var1);
         } else {
            this.resetTarget(var1);
         }
      }
   }

   private BlockPos findAnchorNearTarget(MinecraftClient var1, PlayerEntity var2) {
      if (var1 != null && var1.world != null && var1.player != null && var2 != null) {
         double var3 = Math.max(0.0, var1.player.getBlockInteractionRange() - 0.1);
         double var5 = var3 * var3;
         Vec3d var7 = var1.player.getEyePos();
         BlockPos var8 = var1.player.getBlockPos();
         BlockPos var9 = null;
         float var10 = 0.0F;
         int var11 = (int)Math.ceil(var3);

         for (int var12 = -var11; var12 <= var11; var12++) {
            for (int var13 = -var11; var13 <= var11; var13++) {
               for (int var14 = -var11; var14 <= var11; var14++) {
                  BlockPos var15 = var8.add(var12, var13, var14);
                  if (!(var7.squaredDistanceTo(Vec3d.ofCenter(var15)) > var5)) {
                     BlockState var16 = var1.world.getBlockState(var15);
                     if (var16.isOf(Blocks.RESPAWN_ANCHOR)) {
                        Long var17 = this.blockCooldowns.get(var15);
                        if ((var17 == null || var17 <= System.currentTimeMillis()) && !this.isRecentlyPlaced(var1, var15)) {
                           int var18 = (Integer)var16.get(RespawnAnchorBlock.CHARGES);
                           if (var18 != 0 || Boolean.valueOf(config.safeAnchorChargeGlowstone) && this.findGlowstoneSlot(var1) >= 0) {
                              CombatUtil.BlockTarget var19 = this.findBlockTarget(var15);
                              if (var19 != null && this.isReachable(var1, var19)) {
                                 float var20 = CombatUtil.DamageCalculator.calculateDamage(var2, var15, null, CombatUtil.getEntityPos(var2));
                                 if (!(var20 <= var10)
                                    && (
                                       !Boolean.valueOf(config.safeAnchorEnforceMinDamage)
                                          || !(var20 < Double.valueOf(config.safeAnchorMinDamage).floatValue())
                                    )) {
                                    boolean var21 = this.isBehindObstacle(var1, var15);
                                    CombatUtil.BlockTarget var22 = var21 ? null : this.findPlacementCandidates(var1, var15);
                                    float var23 = !var21 && var22 == null
                                       ? CombatUtil.DamageCalculator.calculateDamage(var1.player, var15, null, this.predictPosition(var1))
                                       : CombatUtil.DamageCalculator.calculateDamage(
                                          var1.player, var15, var22 != null ? var22.getBlockPos() : null, this.predictPosition(var1)
                                       );
                                    if ((var22 != null || var21 || Boolean.valueOf(config.safeAnchorExplodeUnsafe))
                                       && (!(var23 >= var20) || Boolean.valueOf(config.safeAnchorExplodeUnsafe))
                                       && var20 > var10) {
                                       var10 = var20;
                                       var9 = var15;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return var9;
      } else {
         return null;
      }
   }

   private boolean isRecentlyPlaced(MinecraftClient var1, BlockPos var2) {
      return this.recentlyPlacedPos != null
         && var2 != null
         && this.recentlyPlacedPos.equals(var2)
         && var1 != null
         && var1.player != null
         && var1.world != null
         && var1.player.age <= this.placedBlockExpiryAge
         && var1.world.getBlockState(var2).isOf(Blocks.RESPAWN_ANCHOR);
   }

   private void clearRecentlyPlaced(BlockPos var1) {
      if (var1 != null && var1.equals(this.recentlyPlacedPos)) {
         this.recentlyPlacedPos = null;
         this.placedBlockExpiryAge = Integer.MIN_VALUE;
      }
   }

   private boolean canChargeAnchor(MinecraftClient var1, BlockPos var2) {
      if (var1 != null && var1.world != null && var2 != null) {
         BlockState var3 = var1.world.getBlockState(var2);
         return var3.isOf(Blocks.RESPAWN_ANCHOR) ? (Integer)var3.get(RespawnAnchorBlock.CHARGES) < 4 : this.isPassable(var3);
      } else {
         return false;
      }
   }

   private boolean isBetterScore(float var1, double var2, double var4, float var6, double var7, double var9) {
      if (var2 < var7 - 0.05) {
         return true;
      } else if (var2 > var7 + 0.05) {
         return false;
      } else if (var1 < var6 - 0.001F) {
         return true;
      } else {
         return Math.abs(var1 - var6) > 0.001F ? false : var4 < var9;
      }
   }

   private boolean isChanceRollPassed() {
      double var1 = Math.max(0.0, Math.min(100.0, Double.valueOf(config.safeAnchorChance)));
      return var1 >= 100.0 || var1 > 0.0 && ThreadLocalRandom.current().nextDouble(100.0) < var1;
   }

   private CombatUtil.BlockTarget createPlacementTarget(MinecraftClient var1, BlockPos var2, BlockPos var3, Direction var4) {
      if (var1 != null && var1.world != null && var1.player != null) {
         Vec3d var5 = var1.player.getEyePos();
         Vec3d var6 = Vec3d.ofCenter(var3);
         Vec3d var7 = var6.add(Vec3d.of(var4.getVector()).multiply(0.5));
         Vec3d var8 = var7.subtract(Vec3d.of(var4.getVector()).multiply(0.01));
         BlockHitResult var9 = this.raycastBlock(var1, var5, var8);
         if (var9 != null
            && var9.getType() == Type.BLOCK
            && var9.getBlockPos().equals(var3)
            && var9.getSide() == var4
            && var2.equals(var3.offset(var9.getSide()))) {
            return new CombatUtil.BlockTarget(var2.toImmutable(), var9.getPos(), var9);
         } else {
            Vec3d var10 = Vec3d.of(var4.getVector());
            Vec3d var11;
            Vec3d var12;
            if (var4.getAxis() == Axis.Y) {
               var11 = new Vec3d(1.0, 0.0, 0.0);
               var12 = new Vec3d(0.0, 0.0, 1.0);
            } else if (var4.getAxis() == Axis.X) {
               var11 = new Vec3d(0.0, 1.0, 0.0);
               var12 = new Vec3d(0.0, 0.0, 1.0);
            } else {
               var11 = new Vec3d(1.0, 0.0, 0.0);
               var12 = new Vec3d(0.0, 1.0, 0.0);
            }

            Vec3d var13 = var5.subtract(var7);
            double var14 = MathHelper.clamp(var13.dotProduct(var11) * 0.5, -0.3, 0.3);
            double var16 = MathHelper.clamp(var13.dotProduct(var12) * 0.5, -0.3, 0.3);
            Vec3d[] var18 = new Vec3d[]{
               var11.multiply(var14).add(var12.multiply(var16)),
               var11.multiply(0.25).add(var12.multiply(0.25)),
               var11.multiply(-0.25).add(var12.multiply(0.25)),
               var11.multiply(0.25).add(var12.multiply(-0.25)),
               var11.multiply(-0.25).add(var12.multiply(-0.25))
            };

            for (Vec3d var22 : var18) {
               Vec3d var23 = var7.add(var22);
               Vec3d var24 = var23.subtract(var10.multiply(0.01));
               BlockHitResult var25 = this.raycastBlock(var1, var5, var24);
               if (var25 != null
                  && var25.getType() == Type.BLOCK
                  && var25.getBlockPos().equals(var3)
                  && var25.getSide() == var4
                  && var2.equals(var3.offset(var25.getSide()))) {
                  return new CombatUtil.BlockTarget(var2.toImmutable(), var25.getPos(), var25);
               }
            }

            if (!Boolean.valueOf(config.safeAnchorRaycast)) {
               Vec3d var26 = Vec3d.of(var4.getVector());
               if (var5.subtract(var7).dotProduct(var26) <= 0.05) {
                  return null;
               } else if (!CombatUtil.PlacementHelper.isPointOnFace(var5, CombatUtil.PlacementHelper.getOutlineBox(var1.world, var3), var4)) {
                  return null;
               } else {
                  double var27 = var1.player.getBlockInteractionRange();
                  if (var5.squaredDistanceTo(var7) > var27 * var27) {
                     return null;
                  } else {
                     BlockHitResult var28 = this.raycastBlock(var1, var5, var7);
                     if (var28 != null && var28.getType() == Type.BLOCK && !var28.getBlockPos().equals(var3) && !var28.getBlockPos().equals(var2)) {
                        return null;
                     } else {
                        BlockHitResult var29 = new BlockHitResult(var7, var4, var3, false);
                        return new CombatUtil.BlockTarget(var2.toImmutable(), var7, var29);
                     }
                  }
               }
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private void explodeAnchor(MinecraftClient var1) {
      if (this.targetPos == null || var1 == null || var1.player == null) {
         this.resetTarget(var1);
      } else if (!this.hasEnoughDamage(var1, this.targetPos)) {
         if (this.targetPos != null) {
            this.addBlockCooldown(this.targetPos);
         }

         this.resetTarget(var1);
      } else {
         int var2 = this.previousSlot >= 0 ? this.previousSlot : CombatUtil.getSelectedSlot(var1.player.getInventory());
         int var3 = this.selectSlotFor(var1.player, var2);
         if (var3 < 0) {
            if (this.targetPos != null) {
               this.addBlockCooldown(this.targetPos);
            }

            this.resetTarget(var1);
         } else {
            this.awaitingRotation = false;
            this.placePos = this.targetPos.toImmutable();
            this.cachedTarget = this.findBlockTarget(this.targetPos);
            this.chargeMode = false;
            this.exploding = true;
            this.failureCount = 0;
            this.targetSlot = var3;
            long var4 = System.currentTimeMillis();
            boolean var6;
            if (var1.player != null && var3 >= 0 && var3 < 9 && CombatUtil.getSelectedSlot(var1) != var3) {
               var6 = true;
            } else {
               var6 = false;
            }

            long var8 = var6 ? this.randomInRange(this.swapDelayRange) : 0L;
            this.nextActionTime = var4 + var8;
            this.useWindowEndAge = var1.player.age + this.getDelayTicks() + 2;
         }
      }
   }

   private boolean canAct(MinecraftClient var1) {
      return var1 != null
         && var1.player != null
         && var1.world != null
         && var1.interactionManager != null
         && var1.currentScreen == null
         && var1.player.isAlive()
         && !var1.player.isUsingItem();
   }

   private Vec3d predictPosition(MinecraftClient var1) {
      if (var1 != null && var1.player != null) {
         int var2 = this.targetSlot >= 0 ? this.targetSlot : this.findGlowstoneSlot(var1);
         boolean var3 = var2 >= 0 && CombatUtil.getSelectedSlot(var1) != var2;
         double var4 = var3 ? (this.swapDelayRange.getMinValue() + this.swapDelayRange.getMaxValue()) / 2.0 : 0.0;
         double var6 = (this.placeDelayRange.getMinValue() + this.placeDelayRange.getMaxValue()) / 2.0;
         double var8 = var4 + var6;
         double var10 = Math.max(1.0, Math.min(10.0, var8 / 50.0));
         Vec3d var12 = var1.player.getVelocity();
         Vec3d var13 = new Vec3d(var1.player.getX(), var1.player.getY(), var1.player.getZ());
         return var13.add(var12.multiply(var10));
      } else {
         return Vec3d.ZERO;
      }
   }

   private boolean isActionSuccessful(MinecraftClient var1, CombatUtil.BlockTarget var2, boolean var3, boolean var4, int var5) {
      if (this.isBusy(var1)) {
         this.nextActionTime = System.currentTimeMillis();
         return false;
      } else {
         boolean var6 = CombatUtil.RotationCalculator.isSpoofedHitValid(var1, var2.getHitResult(), false);
         if (!var6 && var1.player != null) {
            Vec3d var7 = var1.player.getEyePos();
            double var8 = Math.max(0.0, var1.player.getBlockInteractionRange() - 0.05);
            Vec3d var10 = var1.player.getRotationVec(1.0F);
            if (this.targetPos != null && (var3 || var4) && CombatUtil.PlacementHelper.hasLineOfSight(var1.world, this.targetPos, var7, var10, var8)) {
               var6 = true;
            } else if (CombatUtil.SwingMode.values()[config.safeAnchorRotationMode] == CombatUtil.SwingMode.NORMAL) {
               Vec3d var11 = var7.add(var10.multiply(var8));
               BlockHitResult var12 = CombatUtil.raycastBlocks(var1, var1.player, var7, var11);
               if (var12 != null && var12.getType() == Type.BLOCK && var12.getBlockPos().equals(var2.getHitResult().getBlockPos())) {
                  var6 = true;
               }
            } else if (!Boolean.valueOf(config.safeAnchorRaycast)) {
               var6 = this.isReachable(var1, var2);
            }
         }

         if (var3) {
            var6 = BlockUtil.hasLineOfSight(var1, var2.getHitResult());
         }

         if (!var6) {
            this.awaitingRotation = false;
            if (++this.failureCount > 3) {
               if (this.targetPos != null) {
                  this.addBlockCooldown(this.targetPos);
               }

               this.resetTarget(var1);
               return false;
            } else {
               this.nextActionTime = System.currentTimeMillis() + Math.max(5L, this.getExtraDelayMs());
               return false;
            }
         } else if (!var3 && !var4 && !this.isTargetValid(var1, var2)) {
            this.awaitingRotation = false;
            if (++this.failureCount > 3) {
               if (this.targetPos != null) {
                  this.addBlockCooldown(this.targetPos);
               }

               this.resetTarget(var1);
               return false;
            } else {
               this.nextActionTime = System.currentTimeMillis() + Math.max(5L, this.getExtraDelayMs());
               return false;
            }
         } else {
            boolean var13 = CombatUtil.runWithActiveTarget(
               var1,
               this,
               var5,
               false,
               () -> this.canRotateToTarget(
                  var1, var2, var3 ? CombatUtil.RotationMode.CHARGE : (var4 ? CombatUtil.RotationMode.EXPLODE : CombatUtil.RotationMode.PLACE)
               )
            );
            if (!var13) {
               this.awaitingRotation = false;
               if (++this.failureCount > 3) {
                  if (this.targetPos != null) {
                     this.addBlockCooldown(this.targetPos);
                  }

                  this.resetTarget(var1);
                  return false;
               } else {
                  this.nextActionTime = System.currentTimeMillis() + Math.max(5L, this.getExtraDelayMs());
                  return false;
               }
            } else {
               this.lastActionAge = var1.player.age;
               this.lastSlotChangeCounter = CombatUtil.getSlotChangeCount();
               this.lastInteractionCounter = CombatUtil.getInteractionCount();
               if (var3) {
                  this.placementTriggered = true;
                  this.awaitingRotation = false;
                  this.remainingCharges = Math.max(0, this.remainingCharges - 1);
                  if (this.remainingCharges > 0) {
                     this.nextActionTime = System.currentTimeMillis();
                  } else {
                     this.updateChargePhase(var1);
                  }

                  this.updateFastRotation(var1);
                  return true;
               } else if (!var4) {
                  this.awaitingRotation = false;
                  if (Boolean.valueOf(config.safeAnchorAutoExplode)) {
                     this.explodeAnchor(var1);
                     this.updateFastRotation(var1);
                     return true;
                  } else {
                     this.resetTarget(var1);
                     return true;
                  }
               } else {
                  this.awaitingRotation = false;
                  this.recentlyPlacedPos = this.targetPos == null ? null : this.targetPos.toImmutable();
                  this.placedBlockExpiryAge = var1.player.age + 8;
                  this.resetTarget(var1);
                  return var13;
               }
            }
         }
      }
   }

   private CombatUtil.BlockTarget findBlockTarget(BlockPos var1) {
      if (var1 == null) {
         return null;
      } else {
         MinecraftClient var2 = MinecraftClient.getInstance();
         if (var2 != null && var2.world != null && var2.player != null) {
            BlockHitResult var3 = this.getCrosshairBlock(var2);
            if (var3 != null && var3.getBlockPos().equals(var1)) {
               CombatUtil.BlockTarget var4 = new CombatUtil.BlockTarget(var1.toImmutable(), var3.getPos(), var3);
               if (this.isReachable(var2, var4)) {
                  return var4;
               }
            }

            Vec3d var23 = var2.player.getEyePos();
            Vec3d var5 = Vec3d.ofCenter(var1);
            BlockHitResult var6 = CombatUtil.PlacementHelper.findOpenFace(var2.world, var23, var1);
            if (var6 != null) {
               Vec3d var7 = Vec3d.of(var6.getSide().getVector());
               Vec3d var8 = var6.getPos().subtract(var7.multiply(0.01));
               BlockHitResult var9 = this.raycastBlock(var2, var23, var8);
               if (var9 != null && var9.getType() == Type.BLOCK && var9.getBlockPos().equals(var1)) {
                  CombatUtil.BlockTarget var32 = new CombatUtil.BlockTarget(var1.toImmutable(), var6.getPos(), var6);
                  if (this.isReachable(var2, var32)) {
                     return var32;
                  }
               } else if (!Boolean.valueOf(config.safeAnchorRaycast)
                  || CombatUtil.PlacementHelper.hasLineOfSight(
                     var2.world, var1, var23, var6.getPos().subtract(var23).normalize(), var2.player.getBlockInteractionRange()
                  )) {
                  CombatUtil.BlockTarget var10 = new CombatUtil.BlockTarget(var1.toImmutable(), var6.getPos(), var6);
                  if (this.isReachable(var2, var10)) {
                     return var10;
                  }
               }
            }

            for (Direction var33 : Direction.values()) {
               Vec3d var11 = var5.add(Vec3d.of(var33.getVector()).multiply(0.5));
               Vec3d var12 = var11.subtract(Vec3d.of(var33.getVector()).multiply(0.01));
               BlockHitResult var13 = this.raycastBlock(var2, var23, var12);
               if (var13 != null && var13.getType() == Type.BLOCK && var13.getBlockPos().equals(var1)) {
                  CombatUtil.BlockTarget var14 = new CombatUtil.BlockTarget(var1.toImmutable(), var13.getPos(), var13);
                  if (this.isReachable(var2, var14)) {
                     return var14;
                  }
               }
            }

            for (Direction var34 : Direction.values()) {
               Vec3d var36 = Vec3d.of(var34.getVector());
               Vec3d var39 = var5.add(var36.multiply(0.5));
               if (!(var23.subtract(var39).dotProduct(var36) <= 0.0)) {
                  Vec3d var42 = var34.getAxis() == Axis.Y
                     ? new Vec3d(1.0, 0.0, 0.0)
                     : (var34.getAxis() == Axis.X ? new Vec3d(0.0, 1.0, 0.0) : new Vec3d(1.0, 0.0, 0.0));
                  Vec3d var44 = var34.getAxis() == Axis.Y
                     ? new Vec3d(0.0, 0.0, 1.0)
                     : (var34.getAxis() == Axis.X ? new Vec3d(0.0, 1.0, 0.0) : new Vec3d(0.0, 1.0, 0.0));
                  Vec3d[] var15 = new Vec3d[]{
                     var42.multiply(0.25).add(var44.multiply(0.25)),
                     var42.multiply(-0.25).add(var44.multiply(0.25)),
                     var42.multiply(0.25).add(var44.multiply(-0.25)),
                     var42.multiply(-0.25).add(var44.multiply(-0.25))
                  };

                  for (Vec3d var19 : var15) {
                     Vec3d var20 = var39.add(var19).subtract(var36.multiply(0.01));
                     BlockHitResult var21 = this.raycastBlock(var2, var23, var20);
                     if (var21 != null && var21.getType() == Type.BLOCK && var21.getBlockPos().equals(var1)) {
                        CombatUtil.BlockTarget var22 = new CombatUtil.BlockTarget(var1.toImmutable(), var21.getPos(), var21);
                        if (this.isReachable(var2, var22)) {
                           return var22;
                        }
                     }
                  }
               }
            }

            if (!Boolean.valueOf(config.safeAnchorRaycast)) {
               Direction var26 = null;
               double var29 = Double.POSITIVE_INFINITY;
               Vec3d var35 = var5;

               for (Direction var45 : Direction.values()) {
                  BlockPos var46 = var1.offset(var45);
                  BlockState var47 = var2.world.getBlockState(var46);
                  if (!CombatUtil.isOpaqueBlock(var2, var47, var46)) {
                     Vec3d var48 = var5.add(Vec3d.of(var45.getVector()).multiply(0.5));
                     Vec3d var49 = Vec3d.of(var45.getVector());
                     if (!(var23.subtract(var48).dotProduct(var49) <= 0.05)
                        && CombatUtil.PlacementHelper.isPointOnFace(var23, CombatUtil.PlacementHelper.getOutlineBox(var2.world, var1), var45)) {
                        double var50 = var23.squaredDistanceTo(var48);
                        if (var50 < var29) {
                           var29 = var50;
                           var26 = var45;
                           var35 = var48;
                        }
                     }
                  }
               }

               if (var26 != null) {
                  BlockHitResult var38 = new BlockHitResult(var35, var26, var1, false);
                  CombatUtil.BlockTarget var41 = new CombatUtil.BlockTarget(var1.toImmutable(), var35, var38);
                  if (this.isReachable(var2, var41)) {
                     return var41;
                  }
               }
            }

            return null;
         } else {
            return null;
         }
      }
   }

   private void abortAction(MinecraftClient var1, BlockPos var2) {
      this.addBlockCooldown(var2);
      this.pendingTarget = null;
      this.pendingSlot = -1;
      this.pendingTicks = 0;
      this.pendingTargetTime = 0L;
      this.awaitingRotation = false;
      this.rotationSmoother.reset();
      this.lastTargetScanTime = System.currentTimeMillis() - 75L;
      if (this.previousSlot >= 0 && this.previousSlot < 9 && var1 != null && var1.player != null) {
         if (Boolean.valueOf(config.safeAnchorSwitchBack)) {
            CombatUtil.swapSlotAndClearTarget(var1, this, this.previousSlot);
         } else {
            CombatUtil.releaseActiveTarget(var1, this, 0);
         }

         this.previousSlot = -1;
      } else {
         if (CombatUtil.isActiveTarget(this)) {
            CombatUtil.clearActiveTarget(this);
         }
      }
   }

   private CombatUtil.BlockTarget findCrosshairTarget(MinecraftClient var1, BlockPos var2) {
      BlockHitResult var3 = this.getCrosshairBlock(var1);
      if (var3 != null && var2 != null && var2.equals(var3.getBlockPos())) {
         CombatUtil.BlockTarget var4 = new CombatUtil.BlockTarget(var2.toImmutable(), var3.getPos(), var3);
         return this.isReachable(var1, var4) ? var4 : null;
      } else {
         return null;
      }
   }

   private CombatUtil.BlockTarget findSafePlacement(MinecraftClient var1, BlockPos var2) {
      Direction var3 = this.getFacingDirection(var1, var2);
      Direction[] var4 = new Direction[]{var3, var3.rotateYClockwise(), var3.rotateYCounterclockwise(), var3.getOpposite()};
      Vec3d var5 = this.predictPosition(var1);

      for (Direction var10 : var4) {
         BlockPos var11 = var2.offset(var10);
         if (this.isPassable(var1.world.getBlockState(var11)) && !this.isBlockIntersectingPlayer(var1, var11, var5) && !this.isBlockOccupied(var1, var11)) {
            CombatUtil.BlockTarget var12 = this.findPlacementNear(var1, var11);
            if (var12 == null && (!var1.world.getBlockState(var2).isOf(Blocks.RESPAWN_ANCHOR) || var1.player.shouldCancelInteraction())) {
               var12 = this.createPlacementTarget(var1, var11, var2, var10);
            }

            if (var12 != null) {
               return var12;
            }
         }
      }

      return null;
   }

   private boolean isAnchorMissing(MinecraftClient var1) {
      return var1 != null
         && var1.player != null
         && var1.world != null
         && this.targetPos != null
         && (this.chargeMode || this.exploding)
         && !var1.world.getBlockState(this.targetPos).isOf(Blocks.RESPAWN_ANCHOR)
         && var1.player.age <= this.anchorExpiryAge;
   }

   private void clearExpiredPlaced(MinecraftClient var1) {
      if (this.recentlyPlacedPos != null && !this.isRecentlyPlaced(var1, this.recentlyPlacedPos)) {
         this.recentlyPlacedPos = null;
         this.placedBlockExpiryAge = Integer.MIN_VALUE;
      }
   }

   private boolean isSlowRotationMode() {
      return CombatUtil.SwingMode.values()[config.safeAnchorRotationMode] == CombatUtil.SwingMode.NORMAL;
   }

   private long getExtraDelayMs() {
      return 0L;
   }

   private boolean hasEnoughDamage(MinecraftClient var1, BlockPos var2) {
      if (!Boolean.valueOf(config.safeAnchorEnforceMinDamage)) {
         return true;
      } else {
         double var3 = Double.valueOf(config.safeAnchorMinDamage);
         if (var3 <= 0.0) {
            return true;
         } else if (var1 != null && var1.world != null && var2 != null) {
            PlayerEntity var5 = this.findBestTarget(var1);
            if (var5 == null) {
               return false;
            } else {
               float var6 = CombatUtil.DamageCalculator.calculateDamage(var5, var2, null, CombatUtil.getEntityPos(var5));
               return var6 >= (float)var3;
            }
         } else {
            return false;
         }
      }
   }

   private CombatUtil.BlockTarget chooseBestPlacement(
      MinecraftClient var1, BlockPos var2, List<BlockPos> var3, Vec3d var4, double var5, double var7, double var9
   ) {
      CombatUtil.BlockTarget var11 = null;
      float var12 = Float.POSITIVE_INFINITY;
      double var13 = Double.POSITIVE_INFINITY;
      double var15 = Double.POSITIVE_INFINITY;
      Vec3d var17 = Vec3d.ofCenter(var2);
      float var18 = Float.NaN;

      for (BlockPos var20 : var3) {
         if (var9 > 1.0E-4) {
            Vec3d var21 = Vec3d.ofCenter(var20).subtract(var17);
            double var22 = Math.sqrt(var21.x * var21.x + var21.z * var21.z);
            double var24 = (var21.x * var5 + var21.z * var7) / Math.max(0.1, var22);
            if (var24 < 0.55) {
               continue;
            }
         }

         CombatUtil.BlockTarget var27 = this.findPlacementNear(var1, var20);
         if (var27 != null && this.isReachable(var1, var27) && !this.isBlockIntersectingPlayer(var1, var20, var4)) {
            if (Float.isNaN(var18)) {
               var18 = CombatUtil.DamageCalculator.calculateDamage(var1.player, var2, null, var4);
            }

            float var28 = CombatUtil.DamageCalculator.calculateDamage(var1.player, var2, var20, var4);
            if (!(var28 > var18 - 0.05F) || !(var18 > 1.0F)) {
               double var23 = squaredDistanceToSegment(Vec3d.ofCenter(var20), var17, var4);
               double var25 = var1.player.getEyePos().squaredDistanceTo(var27.getHitVec());
               if (this.isBetterScore(var28, var23, var25, var12, var13, var15)) {
                  var11 = var27;
                  var12 = var28;
                  var13 = var23;
                  var15 = var25;
               }
            }
         }
      }

      return var11;
   }

   private int findGlowstoneSlot(MinecraftClient var1) {
      for (int var2 = 0; var2 < 9; var2++) {
         ItemStack var3 = var1.player.getInventory().getStack(var2);
         if (var3 != null && var3.isOf(Items.GLOWSTONE)) {
            return var2;
         }
      }

      return -1;
   }

   private boolean isGlowstoneSlot(MinecraftClient var1, int var2) {
      return var1 != null && var1.player != null && var2 >= 0 && var2 < 9 && var1.player.getInventory().getStack(var2).isOf(Items.GLOWSTONE);
   }

   private void updatePendingTarget(MinecraftClient var1) {
      if (config != null && config.safeAnchorEnabled && this.canAct(var1) && this.pendingTarget != null && this.isTargetValid(var1, this.pendingTarget)) {
         if (CombatUtil.SwingMode.values()[config.safeAnchorRotationMode] == CombatUtil.SwingMode.NORMAL) {
            CombatUtil.BlockTarget var2 = this.findPlacementAt(var1, this.pendingTarget.getBlockPos());
            if (var2 != null) {
               this.awaitingRotation = false;
               this.rotationSmoother.reset();
               this.beginTargetAction(var1, var2, this.pendingSlot);
            } else {
               float var3 = this.rotationSmoother
                  .smoothTowardsTarget(var1, this.pendingTarget.getHitResult(), Double.valueOf(config.safeAnchorStrength).floatValue());
               if (var3 <= 3.5F) {
                  this.awaitingRotation = false;
                  this.rotationSmoother.reset();
                  this.beginTargetAction(var1, this.pendingTarget, this.pendingSlot);
               } else if (System.currentTimeMillis() - this.swingStartTime >= 1500L) {
                  this.pendingTarget = null;
                  this.pendingSlot = -1;
                  this.pendingTicks = 0;
                  this.pendingTargetTime = 0L;
                  this.awaitingRotation = false;
                  this.rotationSmoother.reset();
               }
            }
         } else {
            this.beginTargetAction(var1, this.pendingTarget, this.pendingSlot);
         }
      } else {
         this.pendingTarget = null;
         this.pendingSlot = -1;
         this.pendingTicks = 0;
         this.pendingTargetTime = 0L;
         this.awaitingRotation = false;
         this.rotationSmoother.reset();
      }
   }

   private void attackStep(MinecraftClient var1) {
      boolean var2 = CombatUtil.SwingMode.values()[config.safeAnchorRotationMode] == CombatUtil.SwingMode.SILENT && this.isStateUnchanged(var1);
      if (var2 || var1.player == null || var1.player.age != this.lastActionAge) {
         boolean var3 = var2 ? this.isBusyWithoutSwing(var1) : this.isBusy(var1);
         if (!var3 && CombatUtil.PlacementHelper.canInteract()) {
            CombatUtil.BlockTarget var4 = this.resolveTarget(var1);
            if (var4 != null) {
               int var5 = this.targetSlot;
               if (var5 >= 0 && var5 < 9) {
                  boolean var6 = this.chargeMode;
                  boolean var7 = this.exploding;
                  if (var1.player != null) {
                     this.useWindowEndAge = var1.player.age + 2;
                  }

                  BooleanSupplier var8 = () -> this.isActionSuccessful(var1, var4, var6, var7, var5);
                  if (CombatUtil.SwingMode.values()[config.safeAnchorRotationMode] == CombatUtil.SwingMode.SILENT) {
                     boolean var9;
                     if (this.fastRotation) {
                        var9 = CombatUtil.RotationCalculator.runWithSpoofedRotationUnchecked(var1, this, 175, var4.getHitVec(), var8);
                     } else {
                        var9 = CombatUtil.RotationCalculator.runWithSpoofedRotation(var1, this, 175, var4.getHitVec(), var8);
                     }

                     if (!var9) {
                        this.nextActionTime = System.currentTimeMillis();
                     }
                  } else {
                     var8.getAsBoolean();
                  }

                  return;
               }

               if (Boolean.valueOf(config.safeAnchorExplodeUnsafe)
                  && Boolean.valueOf(config.safeAnchorAutoExplode)
                  && !this.chargeMode
                  && this.targetPos != null
                  && !this.exploding) {
                  this.explodeAnchor(var1);
               } else {
                  this.resetTarget(var1);
               }
            } else if (!this.isAnchorMissing(var1)) {
               if (Boolean.valueOf(config.safeAnchorExplodeUnsafe)
                  && Boolean.valueOf(config.safeAnchorAutoExplode)
                  && !this.chargeMode
                  && this.targetPos != null
                  && !this.exploding) {
                  this.explodeAnchor(var1);
               } else {
                  if (this.exploding && this.targetPos != null) {
                     this.addBlockCooldown(this.targetPos);
                  }

                  this.resetTarget(var1);
               }
            }
         } else {
            this.nextActionTime = System.currentTimeMillis();
         }
      }
   }

   private boolean shouldPressUse(MinecraftClient var1) {
      return var1 != null && var1.player != null && var1.options != null && var1.options.useKey != null
         ? this.placePos != null || var1.player.age <= this.useWindowEndAge
         : false;
   }

   private CombatUtil.BlockTarget findPlacementCandidates(MinecraftClient var1, BlockPos var2) {
      if (var1 != null && var1.player != null && var1.world != null && var2 != null) {
         if (CombatUtil.InteractionType.values()[config.safeAnchorSafetyPlacement] == CombatUtil.InteractionType.DIRECT) {
            return this.findSafePlacement(var1, var2);
         } else {
            Vec3d var3 = this.predictPosition(var1);
            Vec3d var4 = Vec3d.ofCenter(var2);
            double var5 = var3.x - var4.x;
            double var7 = var3.z - var4.z;
            double var9 = Math.sqrt(var5 * var5 + var7 * var7);
            double var11 = var9 > 1.0E-4 ? var5 / var9 : 0.0;
            double var13 = var9 > 1.0E-4 ? var7 / var9 : 0.0;
            Direction var15 = var9 > 1.0E-4
               ? (Math.abs(var5) >= Math.abs(var7) ? (var5 > 0.0 ? Direction.EAST : Direction.WEST) : (var7 > 0.0 ? Direction.SOUTH : Direction.NORTH))
               : Direction.NORTH;
            Direction var16 = var9 > 1.0E-4
               ? (Math.abs(var5) >= Math.abs(var7) ? (var7 > 0.0 ? Direction.SOUTH : Direction.NORTH) : (var5 > 0.0 ? Direction.EAST : Direction.WEST))
               : Direction.EAST;
            boolean var17 = var9 > 1.0E-4 && Math.min(Math.abs(var5), Math.abs(var7)) / var9 > 0.3;
            ArrayList var18 = new ArrayList();
            var18.add(var2.offset(var15, 2));
            if (var17) {
               var18.add(var2.offset(var15, 1).offset(var16, 1));
               var18.add(var2.offset(var15, 2).offset(var16, 1));
               var18.add(var2.offset(var15, 1).offset(var16, 2));
               var18.add(var2.offset(var16, 2));
            } else {
               var18.add(var2.offset(var15, 1).offset(var16, 1));
               var18.add(var2.offset(var15, 1).offset(var16.getOpposite(), 1));
               var18.add(var2.offset(var16, 2));
            }

            for (Direction var22 : HORIZONTAL_DIRECTIONS) {
               BlockPos var23 = var2.offset(var22, 2);
               if (!var18.contains(var23)) {
                  var18.add(var23);
               }
            }

            CombatUtil.BlockTarget var26 = this.chooseBestPlacement(var1, var2, var18, var3, var11, var13, var9);
            if (var26 != null) {
               return var26;
            } else {
               ArrayList var27 = new ArrayList();
               var27.add(var2.offset(var15, 1));
               if (var17) {
                  var27.add(var2.offset(var15, 1).offset(var16, 1));
                  var27.add(var2.offset(var16, 1));
               } else {
                  var27.add(var2.offset(var15, 1).offset(var16, 1));
                  var27.add(var2.offset(var15, 1).offset(var16.getOpposite(), 1));
                  var27.add(var2.offset(var16, 1));
               }

               for (Direction var24 : HORIZONTAL_DIRECTIONS) {
                  BlockPos var25 = var2.offset(var24, 1);
                  if (!var27.contains(var25)) {
                     var27.add(var25);
                  }
               }

               return this.chooseBestPlacement(var1, var2, var27, var3, var11, var13, var9);
            }
         }
      } else {
         return null;
      }
   }

   private boolean isTargetValid(MinecraftClient var1, CombatUtil.BlockTarget var2) {
      if (var1 != null && var1.world != null && var2 != null && var2.getHitResult() != null) {
         BlockHitResult var3 = var2.getHitResult();
         return this.isPassable(var1.world.getBlockState(var2.getBlockPos()))
            && !this.isBlockOccupied(var1, var2.getBlockPos())
            && var2.getBlockPos().equals(var3.getBlockPos().offset(var3.getSide()))
            && this.isSolidBlock(var1, var3.getBlockPos())
            && this.isReachable(var1, var2);
      } else {
         return false;
      }
   }

   private boolean isDisabled(MinecraftClient var1) {
      return false;
   }

   public void handleBlockUse(MinecraftClient var1, Hand var2, BlockHitResult var3) {
      if (!this.rotating) {
         this.clearPendingPlace();
         if (config != null
            && config.safeAnchorEnabled
            && this.canAct(var1)
            && var2 == Hand.MAIN_HAND
            && var3 != null
            && var3.getType() == Type.BLOCK
            && var1.player.getMainHandStack().isOf(Items.RESPAWN_ANCHOR)) {
            if (config.anchorEnabled && (AnchorMacro.isActive() || var1.world.getBlockState(var3.getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR))) {
               return;
            }

            BlockState var4 = var1.world.getBlockState(var3.getBlockPos());
            if (var4.isOf(Blocks.RESPAWN_ANCHOR)) {
               if (this.placePos == null && this.pendingTarget == null && this.isChanceRollPassed()) {
                  this.setupAnchorTarget(var1, var3.getBlockPos().toImmutable());
               }
            } else {
               BlockPos var5 = !var4.isReplaceable() && !this.isPassable(var4) ? var3.getBlockPos().offset(var3.getSide()) : var3.getBlockPos();
               if (this.isPassable(var1.world.getBlockState(var5))) {
                  this.placeClickAge = var1.player.age;
                  this.pendingPlacePos = var5.toImmutable();
               }
            }
         }
      }
   }

   public void tick() {
      MinecraftClient var1 = MinecraftClient.getInstance();
      if (this.isDisabled(var1)) {
         this.resetTargetState(var1);
      } else if (config != null && config.safeAnchorEnabled && this.canAct(var1)) {
         long var2 = System.currentTimeMillis();
         this.blockCooldowns.entrySet().removeIf(var2x -> isCooldownExpired(var2, (Entry<BlockPos, Long>)var2x));
         this.clearExpiredPlaced(var1);
         if (!CombatUtil.RotationCalculator.isRotationBlocked() && !CombatUtil.hasOtherActiveTarget(this)) {
            if (this.placePos != null && this.placeStartTime > 0L && System.currentTimeMillis() - this.placeStartTime > 4000L) {
               this.clearTarget();
            }

            if (this.pendingTarget != null && this.pendingTargetTime > 0L && System.currentTimeMillis() - this.pendingTargetTime > 1500L) {
               this.pendingTarget = null;
               this.pendingSlot = -1;
               this.pendingTicks = 0;
               this.pendingTargetTime = 0L;
               this.awaitingRotation = false;
               this.rotationSmoother.reset();
            }

            if (this.pendingTarget != null) {
               this.updatePendingTarget(var1);
            } else if (this.placePos != null) {
               this.updateActiveAnchor();
            } else if (this.pendingPlacePos != null) {
               this.updatePendingPlacement(var1);
            } else {
               if (config.anchorEnabled && AnchorMacro.isActive()) {
                  return;
               }

               if (this.awaitingRotation && this.pendingTarget == null) {
                  this.awaitingRotation = false;
                  this.rotationSmoother.reset();
               }

               if (Boolean.valueOf(config.safeAnchorAutoTarget)
                  && System.currentTimeMillis() - this.lastTargetScanTime >= Math.max(this.getExtraDelayMs(), 75L)) {
                  this.updateAutoTarget(var1);
               }
            }
         }
      }
   }

   private boolean isBehindObstacle(MinecraftClient var1, BlockPos var2) {
      if (var1 != null && var1.world != null && var1.player != null && var2 != null) {
         Vec3d var3 = this.predictPosition(var1);
         Vec3d var4 = Vec3d.ofCenter(var2);
         double var5 = var3.x - var4.x;
         double var7 = var3.z - var4.z;
         double var9 = Math.sqrt(var5 * var5 + var7 * var7);
         if (var9 > 1.0E-4) {
            Direction var11 = Math.abs(var5) >= Math.abs(var7)
               ? (var5 > 0.0 ? Direction.EAST : Direction.WEST)
               : (var7 > 0.0 ? Direction.SOUTH : Direction.NORTH);
            BlockPos var12 = var2.offset(var11, 2);
            BlockPos var13 = var2.offset(var11, 1);
            if (this.isBlockingPlacement(var1, var12) || this.isBlockingPlacement(var1, var13)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean isChargingInProgress(MinecraftClient var1) {
      if (this.chargingActive) {
         int var2 = this.getAnchorCharges(var1, this.targetPos);
         if (var2 < this.lastChargeCount) {
            if (var1.player.age <= this.chargeDeadlineAge) {
               return true;
            } else {
               this.chargingActive = false;
               this.lastChargeCount = -1;
               this.chargeDeadlineAge = Integer.MIN_VALUE;
               this.failureCount = 0;
               this.updateChargePhase(var1);
               return true;
            }
         } else {
            this.chargingActive = false;
            this.lastChargeCount = -1;
            this.chargeDeadlineAge = Integer.MIN_VALUE;
            this.failureCount = 0;
            this.updateChargePhase(var1);
            return this.placePos == null || System.currentTimeMillis() < this.nextActionTime;
         }
      } else {
         return false;
      }
   }

   private static boolean isLowerScore(double var0, double var2, double var4, double var6, double var8, double var10) {
      if (Math.abs(var0 - var6) > 1.0E-4) {
         return var0 < var6;
      } else {
         return Math.abs(var2 - var8) > 1.0E-4 ? var2 < var8 : var4 < var10;
      }
   }

   private boolean isBetterTarget(CombatUtil.TargetInfo var1, CombatUtil.TargetInfo var2) {
      if (var2 == null) {
         return true;
      } else {
         return switch (CombatUtil.SwitchMode.values()[config.safeAnchorTargetMode]) {
            case FOV -> isLowerScore(var1.getFov(), var1.getDistance(), var1.getHealth(), var2.getFov(), var2.getDistance(), var2.getHealth());
            case HEALTH -> isLowerScore(var1.getHealth(), var1.getDistance(), var1.getFov(), var2.getHealth(), var2.getDistance(), var2.getFov());
            case DISTANCE -> isLowerScore(var1.getDistance(), var1.getFov(), var1.getHealth(), var2.getDistance(), var2.getFov(), var2.getHealth());
            default -> throw new IllegalStateException("Unknown target mode");
         };
      }
   }

   private boolean isBusy(MinecraftClient var1) {
      return this.isDisabled(var1)
         || CombatUtil.isInteractKeyPressed(var1)
         || CombatUtil.didInteractThisTick(var1)
         || CombatUtil.isUsingItem(var1)
         || CombatUtil.isInteracting();
   }

   private static boolean isValidEntity(Entity var0) {
      return !var0.isSpectator() && !var0.isRemoved();
   }

   public void handleBlockUseResult(MinecraftClient var1, Hand var2, BlockHitResult var3, ActionResult var4) {
      if (this.placeClickAge != Integer.MIN_VALUE && !this.rotating) {
         if (config.anchorEnabled && AnchorMacro.isActive()) {
            this.clearPendingPlace();
            return;
         }

         int var5 = var1.player.age - this.placeClickAge;
         if (config != null
            && config.safeAnchorEnabled
            && this.canAct(var1)
            && var2 == Hand.MAIN_HAND
            && var5 >= 0
            && var5 <= 10
            && this.pendingPlacePos != null) {
            if (var4 != null && var4.isAccepted()) {
               BlockPos var6 = this.pendingPlacePos.toImmutable();
               this.clearPendingPlace();
               this.clearRecentlyPlaced(var6);
               if (var1.player != null) {
                  int var7 = CombatUtil.getItemUseCooldown(var1);
                  if (var7 < 4) {
                     CombatUtil.setItemUseCooldown(var1, 4);
                  }
               }

               if (this.isChanceRollPassed()) {
                  this.setupAnchorTarget(var1, var6);
               }

               return;
            }

            return;
         }

         this.clearPendingPlace();
      }
   }

   private boolean isBlockIntersectingPlayer(MinecraftClient var1, BlockPos var2, Vec3d var3) {
      if (var1 != null && var1.player != null) {
         Box var4 = new Box(var2.getX(), var2.getY(), var2.getZ(), var2.getX() + 1.0, var2.getY() + 1.0, var2.getZ() + 1.0);
         Box var5 = var1.player.getBoundingBox();
         if (var4.intersects(var5)) {
            return true;
         } else {
            if (var3 != null) {
               Vec3d var6 = CombatUtil.getEntityPos(var1.player);
               Vec3d var7 = var3.subtract(var6);
               if (var7.lengthSquared() > 0.0025) {
                  Box var8 = var5.offset(var7);
                  if (var4.intersects(var8)) {
                     return true;
                  }
               }
            }

            return false;
         }
      } else {
         return true;
      }
   }

   private boolean isStateUnchanged(MinecraftClient var1) {
      return var1 != null
         && var1.player != null
         && var1.player.age == this.lastActionAge
         && CombatUtil.getSlotChangeCount() == this.lastSlotChangeCounter
         && CombatUtil.getInteractionCount() == this.lastInteractionCounter;
   }

   public boolean isRotating() {
      return this.rotating;
   }

   private void resetTarget(MinecraftClient var1) {
      if (Boolean.valueOf(config.safeAnchorAutoTarget)) {
         this.lastTargetScanTime = System.currentTimeMillis();
      }

      this.clearTarget();
      if (var1 != null && var1.player != null) {
         int var2 = CombatUtil.getItemUseCooldown(var1);
         if (var2 < 4) {
            CombatUtil.setItemUseCooldown(var1, 4);
         }
      }
   }

   private CombatUtil.BlockTarget findPlacementAt(MinecraftClient var1, BlockPos var2) {
      BlockHitResult var3 = this.getCrosshairBlock(var1);
      if (var3 == null || var2 == null || var1 == null || var1.world == null) {
         return null;
      } else if (!this.isPassable(var1.world.getBlockState(var2))) {
         return null;
      } else {
         BlockPos var4 = var3.getBlockPos();
         BlockPos var5 = var4.offset(var3.getSide());
         if (var2.equals(var5) && this.isSolidBlock(var1, var4)) {
            CombatUtil.BlockTarget var6 = new CombatUtil.BlockTarget(var2.toImmutable(), var3.getPos(), var3);
            return this.isReachable(var1, var6) ? var6 : null;
         } else {
            return null;
         }
      }
   }

   private boolean isPlaceableSlot(MinecraftClient var1, int var2) {
      if (var1 != null && var1.player != null && var2 >= 0 && var2 < 9) {
         ItemStack var3 = var1.player.getInventory().getStack(var2);
         return var3 != null && !var3.isEmpty() && (var3.isOf(Items.OBSIDIAN) || var3.isOf(Items.CRYING_OBSIDIAN) || var3.isOf(Items.GLOWSTONE));
      } else {
         return false;
      }
   }

   public void tickWithoutCleanup(MinecraftClient var1) {
      if (this.isDisabled(var1)) {
         this.resetTargetState(var1);
      } else if (config != null
         && config.safeAnchorEnabled
         && this.canAct(var1)
         && !CombatUtil.RotationCalculator.isRotationBlocked()
         && !CombatUtil.hasOtherActiveTarget(this)) {
         if (this.pendingTarget != null) {
            this.updatePendingTarget(var1);
         } else if (this.placePos != null) {
            this.updateActiveAnchor();
         } else if (this.pendingPlacePos != null) {
            this.updatePendingPlacement(var1);
         } else if (Boolean.valueOf(config.safeAnchorAutoTarget)
            && System.currentTimeMillis() - this.lastTargetScanTime >= Math.max(this.getExtraDelayMs(), 75L)) {
            this.updateAutoTarget(var1);
         }
      }
   }

   static boolean isSweptBoxColliding(Box var0, Box var1, Vec3d var2) {
      return var1.stretch(var2).intersects(var0);
   }

   private boolean isPassable(BlockState var1) {
      return var1 != null
         && (
            var1.isAir()
               || var1.isReplaceable()
               || CombatUtil.isReplaceable(var1)
               || var1.isOf(Blocks.FIRE)
               || var1.isOf(Blocks.SOUL_FIRE)
               || var1.isOf(Blocks.SNOW)
         );
   }

   private int getAnchorCharges(MinecraftClient var1, BlockPos var2) {
      if (var1 != null && var1.world != null && var2 != null) {
         BlockState var3 = var1.world.getBlockState(var2);
         return var3.isOf(Blocks.RESPAWN_ANCHOR) ? (Integer)var3.get(RespawnAnchorBlock.CHARGES) : 0;
      } else {
         return 0;
      }
   }

   private int selectBlockSlot(MinecraftClient var1) {
      int var2 = this.findObsidianSlot(var1);
      int var3 = this.findGlowstoneSlot(var1);
      CombatUtil.SlotMode var4 = CombatUtil.SlotMode.values()[config.safeAnchorSafeBlock];
      if (var4 == CombatUtil.SlotMode.OBSIDIAN) {
         return var2 >= 0 ? var2 : var3;
      } else if (var4 == CombatUtil.SlotMode.GLOWSTONE) {
         return var3 >= 0 ? var3 : var2;
      } else if (var2 >= 0 && var3 >= 0) {
         return ThreadLocalRandom.current().nextBoolean() ? var2 : var3;
      } else {
         return var2 >= 0 ? var2 : var3;
      }
   }

   private SafeAnchorMacro() {
      this.blockCooldowns = new HashMap<>();
      this.visibleAnchors = new HashSet<>();
      this.rotationSmoother = new CombatUtil.RotationSmoother();
      this.placeClickAge = this.anchorExpiryAge = this.lastActionAge = this.useWindowEndAge = this.placedBlockExpiryAge = this.chargeDeadlineAge = this.lastAutoPlaceAge = Integer.MIN_VALUE;
      this.targetSlot = this.previousSlot = this.pendingSlot = this.lastChargeCount = -1;
      this.nextActionTime = this.lastSlotChangeCounter = this.lastInteractionCounter = Long.MIN_VALUE;
   }

   public void clearPendingPlace() {
      this.placeClickAge = Integer.MIN_VALUE;
      this.pendingPlacePos = null;
   }

   private CombatUtil.BlockTarget findAnchorTargetFor(MinecraftClient var1, PlayerEntity var2) {
      if (var1 != null && var1.world != null && var1.player != null && var2 != null) {
         double var3 = Math.max(0.0, var1.player.getBlockInteractionRange() - 0.1);
         double var5 = var3 * var3;
         Vec3d var7 = var1.player.getEyePos();
         BlockPos var8 = var2.getBlockPos();
         CombatUtil.BlockTarget var9 = null;
         float var10 = Float.NEGATIVE_INFINITY;

         for (int var11 = -3; var11 <= 3; var11++) {
            for (int var12 = -2; var12 <= 2; var12++) {
               for (int var13 = -3; var13 <= 3; var13++) {
                  BlockPos var14 = var8.add(var11, var12, var13);
                  if (!(var7.squaredDistanceTo(Vec3d.ofCenter(var14)) > var5)
                     && this.isPassable(var1.world.getBlockState(var14))
                     && !this.isBlockOccupied(var1, var14)
                     && !this.isBlockIntersectingPlayer(var1, var14, CombatUtil.getEntityPos(var1.player))) {
                     CombatUtil.BlockTarget var15 = this.findPlacementTarget(var1, var14);
                     if (var15 != null && this.isReachable(var1, var15)) {
                        float var16 = CombatUtil.DamageCalculator.calculateDamage(var2, var14, null, CombatUtil.getEntityPos(var2));
                        if (!(var16 * 2.0F <= var10)
                           && (!Boolean.valueOf(config.safeAnchorEnforceMinDamage) || !(var16 < Double.valueOf(config.safeAnchorMinDamage).floatValue()))) {
                           CombatUtil.BlockTarget var17 = this.findPlacementCandidates(var1, var14);
                           float var18 = var17 != null
                              ? CombatUtil.DamageCalculator.calculateDamage(var1.player, var14, var17.getBlockPos(), this.predictPosition(var1))
                              : CombatUtil.DamageCalculator.calculateDamage(var1.player, var14, null, this.predictPosition(var1));
                           if ((var17 != null || Boolean.valueOf(config.safeAnchorExplodeUnsafe))
                              && (!(var18 >= var16) || Boolean.valueOf(config.safeAnchorExplodeUnsafe))) {
                              float var19 = var16 * 2.0F - var18;
                              if (var19 > var10) {
                                 var10 = var19;
                                 var9 = var15;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return var9;
      } else {
         return null;
      }
   }

   private void updateActiveAnchor() {
      MinecraftClient var1 = MinecraftClient.getInstance();
      if (config != null && config.safeAnchorEnabled && this.canAct(var1)) {
         if (config.anchorEnabled && AnchorMacro.isActive()) {
            return;
         }

         if (System.currentTimeMillis() >= this.nextActionTime) {
            if (this.placeStartTime > 0L && System.currentTimeMillis() - this.placeStartTime > 3000L) {
               if (this.targetPos != null) {
                  this.addBlockCooldown(this.targetPos);
               }

               this.resetTarget(var1);
            } else if (!this.isChargingInProgress(var1)) {
               boolean var2 = this.exploding || (this.chargeMode ? this.isGlowstoneSlot(var1, this.targetSlot) : this.isPlaceableSlot(var1, this.targetSlot));
               if (var2) {
                  if (CombatUtil.SwingMode.values()[config.safeAnchorRotationMode] == CombatUtil.SwingMode.NORMAL && !this.awaitingRotation) {
                     this.awaitingRotation = true;
                     this.swingStartTime = System.currentTimeMillis();
                  }

                  if (this.awaitingRotation) {
                     CombatUtil.BlockTarget var3 = this.resolveTarget(var1);
                     if (var3 == null) {
                        this.rotationSmoother.reset();
                        if (!this.isAnchorMissing(var1)) {
                           if (Boolean.valueOf(config.safeAnchorExplodeUnsafe)
                              && Boolean.valueOf(config.safeAnchorAutoExplode)
                              && !this.chargeMode
                              && this.targetPos != null
                              && !this.exploding) {
                              this.awaitingRotation = false;
                              this.explodeAnchor(var1);
                           } else {
                              if (this.targetPos != null) {
                                 this.addBlockCooldown(this.targetPos);
                              }

                              this.clearTarget();
                           }
                        }
                     } else {
                        boolean var4 = this.isPlacementValid(var1, var3);
                        if (var4) {
                           this.awaitingRotation = false;
                           this.rotationSmoother.reset();
                           this.attackStep(var1);
                        } else {
                           float var5 = this.rotationSmoother
                              .smoothTowardsTarget(var1, var3.getHitResult(), Double.valueOf(config.safeAnchorStrength).floatValue());
                           if (!(var5 <= 1.0F) && (!(var5 <= 3.5F) || !this.isPlacementValid(var1, var3))) {
                              if (var5 == Float.MAX_VALUE) {
                                 this.awaitingRotation = false;
                                 if (Boolean.valueOf(config.safeAnchorExplodeUnsafe)
                                    && Boolean.valueOf(config.safeAnchorAutoExplode)
                                    && !this.chargeMode
                                    && this.targetPos != null
                                    && !this.exploding) {
                                    this.explodeAnchor(var1);
                                 } else {
                                    if (this.targetPos != null) {
                                       this.addBlockCooldown(this.targetPos);
                                    }

                                    this.clearTarget();
                                 }
                              } else if (System.currentTimeMillis() - this.swingStartTime >= 1500L) {
                                 this.awaitingRotation = false;
                                 if (Boolean.valueOf(config.safeAnchorExplodeUnsafe)
                                    && Boolean.valueOf(config.safeAnchorAutoExplode)
                                    && !this.chargeMode
                                    && this.targetPos != null
                                    && !this.exploding) {
                                    this.explodeAnchor(var1);
                                 } else {
                                    if (this.targetPos != null) {
                                       this.addBlockCooldown(this.targetPos);
                                    }

                                    this.clearTarget();
                                 }
                              }
                           } else {
                              this.awaitingRotation = false;
                              this.rotationSmoother.reset();
                              this.attackStep(var1);
                           }
                        }
                     }
                  } else {
                     this.attackStep(var1);
                  }
               } else if (Boolean.valueOf(config.safeAnchorExplodeUnsafe)
                  && Boolean.valueOf(config.safeAnchorAutoExplode)
                  && !this.chargeMode
                  && this.targetPos != null) {
                  this.explodeAnchor(var1);
               } else {
                  this.clearTarget();
               }
            }
         }
      } else {
         this.clearTarget();
      }
   }

   public void resetTargetState(MinecraftClient var1) {
      this.clearPendingPlace();
      this.clearTarget();
   }

   private CombatUtil.BlockTarget findPlacementTarget(MinecraftClient var1, BlockPos var2) {
      if (var1 != null && var1.world != null && var2 != null) {
         if (!this.isPassable(var1.world.getBlockState(var2))) {
            return null;
         } else if (this.isBlockOccupied(var1, var2)) {
            return null;
         } else {
            BlockHitResult var3 = CombatUtil.PlacementHelper.findSupportFace(var1.world, var1.player.getEyePos(), var2);
            if (var3 != null && this.isSolidBlock(var1, var3.getBlockPos())) {
               CombatUtil.BlockTarget var4 = this.createPlacementTarget(var1, var2, var3.getBlockPos(), var3.getSide());
               if (var4 != null && this.isReachable(var1, var4)) {
                  return var4;
               }
            }

            BlockPos var13 = var2.down();
            if (this.isSolidBlock(var1, var13)) {
               CombatUtil.BlockTarget var5 = this.createPlacementTarget(var1, var2, var13, Direction.UP);
               if (var5 != null && this.isReachable(var1, var5)) {
                  return var5;
               }
            }

            Direction var14 = this.getFacingDirection(var1, var2);
            Direction[] var6 = new Direction[]{var14, var14.getOpposite(), var14.rotateYClockwise(), var14.rotateYCounterclockwise(), Direction.DOWN};

            for (Direction var10 : var6) {
               BlockPos var11 = var2.offset(var10.getOpposite());
               if (this.isSolidBlock(var1, var11)) {
                  CombatUtil.BlockTarget var12 = this.createPlacementTarget(var1, var2, var11, var10);
                  if (var12 != null && this.isReachable(var1, var12)) {
                     return var12;
                  }
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   private int findItemSlot(PlayerEntity var1, Item var2) {
      for (int var3 = 0; var3 < 9; var3++) {
         if (var1.getInventory().getStack(var3).isOf(var2)) {
            return var3;
         }
      }

      return -1;
   }

   private boolean isRotationActionSuccessful(MinecraftClient var1, CombatUtil.BlockTarget var2) {
      if (!this.isTargetValid(var1, var2)) {
         return false;
      } else if (CombatUtil.SwingMode.values()[config.safeAnchorRotationMode] != CombatUtil.SwingMode.SILENT
         || CombatUtil.RotationCalculator.isSpoofedHitValid(var1, var2.getHitResult(), false)
         || !Boolean.valueOf(config.safeAnchorRaycast) && this.isReachable(var1, var2)) {
         this.rotating = true;

         boolean var3;
         try {
            var3 = CombatUtil.interactWithRotation(var1, var2.getHitResult(), CombatUtil.RotationMode.PLACE);
         } finally {
            this.rotating = false;
         }

         return var3;
      } else {
         return false;
      }
   }

   private boolean isTargetActionSuccessful(MinecraftClient var1, CombatUtil.BlockTarget var2, int var3) {
      if (this.isBusy(var1)) {
         this.pendingTarget = var2;
         this.pendingSlot = var3;
         this.lastTargetScanTime = System.currentTimeMillis() - this.getExtraDelayMs();
         return false;
      } else if (!this.isTargetValid(var1, var2)) {
         this.abortAction(var1, var2.getBlockPos());
         return false;
      } else if (CombatUtil.SwingMode.values()[config.safeAnchorRotationMode] != CombatUtil.SwingMode.SILENT
         || CombatUtil.RotationCalculator.isSpoofedHitValid(var1, var2.getHitResult(), false)
         || !Boolean.valueOf(config.safeAnchorRaycast) && this.isReachable(var1, var2)) {
         boolean var4 = CombatUtil.runWithActiveTarget(var1, this, var3, false, () -> this.isRotationActionSuccessful(var1, var2));
         if (var4) {
            this.setupAnchorTarget(var1, var2.getBlockPos());
            this.pendingTicks = 0;
            this.pendingTargetTime = 0L;
            this.lastTargetScanTime = System.currentTimeMillis();
            this.lastActionAge = var1.player.age;
            this.lastSlotChangeCounter = CombatUtil.getSlotChangeCount();
            this.lastInteractionCounter = CombatUtil.getInteractionCount();
            this.updateFastRotation(var1);
         } else if (this.pendingTarget == null) {
            this.abortAction(var1, var2.getBlockPos());
         }

         return var4;
      } else {
         this.abortAction(var1, var2.getBlockPos());
         return false;
      }
   }

   private boolean isBlockOccupied(MinecraftClient var1, BlockPos var2) {
      if (var1 != null && var1.world != null && var2 != null) {
         Box var3 = new Box(var2);
         if (!var1.world.getOtherEntities(null, var3, SafeAnchorMacro::isValidEntity).isEmpty()) {
            return true;
         } else {
            for (PlayerEntity var5 : var1.world.getPlayers()) {
               if (!var5.isSpectator() && !var5.isRemoved()) {
                  Box var6 = var5.getBoundingBox();
                  Vec3d var7 = CombatUtil.getEntityPos(var5).subtract(CombatUtil.getLastEntityPos(var5));
                  if (var7.lengthSquared() <= 16.0 && isSweptBoxColliding(var3, var6, var7) || isSweptBoxColliding(var3, var6, var5.getVelocity())) {
                     return true;
                  }
               }
            }

            return false;
         }
      } else {
         return true;
      }
   }

   private int rangeToTicks(CombatUtil.RangedValue var1) {
      double var2 = Math.max(0.0, Math.max(var1.getMinValue(), var1.getMaxValue()));
      return Math.max(0, (int)Math.ceil(var2 / 50.0));
   }

   private int findAnchorSlot(MinecraftClient var1) {
      if (var1 != null && var1.player != null) {
         ItemStack var2 = var1.player.getMainHandStack();
         if (var2 != null && var2.isOf(Items.RESPAWN_ANCHOR)) {
            return CombatUtil.getSelectedSlot(var1.player.getInventory());
         } else {
            for (int var3 = 0; var3 < 9; var3++) {
               ItemStack var4 = var1.player.getInventory().getStack(var3);
               if (var4 != null && var4.isOf(Items.RESPAWN_ANCHOR)) {
                  return var3;
               }
            }

            return -1;
         }
      } else {
         return -1;
      }
   }

   private boolean isSolidBlock(MinecraftClient var1, BlockPos var2) {
      if (var1 != null && var1.world != null && var2 != null) {
         BlockState var3 = var1.world.getBlockState(var2);
         return !this.isPassable(var3) && !var3.getCollisionShape(var1.world, var2).isEmpty();
      } else {
         return false;
      }
   }

   private BlockHitResult getCrosshairBlock(MinecraftClient var1) {
      if (var1 != null && var1.world != null && var1.player != null) {
         if (var1.crosshairTarget instanceof BlockHitResult var2
            && var2.getType() == Type.BLOCK
            && !CombatUtil.isReplaceable(var1.world.getBlockState(var2.getBlockPos()))) {
            return var2;
         } else {
            Vec3d var8 = var1.player.getEyePos();
            Vec3d var4 = var1.player.getRotationVec(1.0F);
            double var5 = var1.player.getBlockInteractionRange();
            BlockHitResult var7 = this.raycastBlock(var1, var8, var8.add(var4.multiply(var5)));
            return var7 != null && var7.getType() == Type.BLOCK ? var7 : null;
         }
      } else {
         return null;
      }
   }

   private boolean isReachable(MinecraftClient var1, CombatUtil.BlockTarget var2) {
      if (var1 != null && var1.player != null && var1.world != null && var2 != null) {
         double var3 = Math.max(0.0, var1.player.getBlockInteractionRange() - 0.1);
         Vec3d var5 = var1.player.getEyePos();
         if (var5.squaredDistanceTo(var2.getHitVec()) > var3 * var3) {
            return false;
         } else {
            Vec3d var6 = Vec3d.of(var2.getHitResult().getSide().getVector());
            if (var5.subtract(var2.getHitVec()).dotProduct(var6) <= 0.05) {
               return false;
            } else if (!CombatUtil.PlacementHelper.isPointOnFace(
               var5, CombatUtil.PlacementHelper.getOutlineBox(var1.world, var2.getHitResult().getBlockPos()), var2.getHitResult().getSide()
            )) {
               return false;
            } else if (!Boolean.valueOf(config.safeAnchorRaycast)) {
               BlockHitResult var9 = this.raycastBlock(var1, var5, var2.getHitVec());
               return var9 == null
                  || var9.getType() == Type.MISS
                  || var9.getBlockPos().equals(var2.getHitResult().getBlockPos())
                  || var9.getBlockPos().equals(var2.getBlockPos());
            } else {
               Vec3d var7 = var2.getHitVec().subtract(var6.multiply(0.03125));
               BlockHitResult var8 = this.raycastBlock(var1, var5, var7);
               return var8 != null
                  && var8.getType() == Type.BLOCK
                  && var8.getBlockPos().equals(var2.getHitResult().getBlockPos())
                  && var8.getSide() == var2.getHitResult().getSide();
            }
         }
      } else {
         return false;
      }
   }

   private static boolean isCooldownExpired(long var0, Entry<BlockPos, Long> var2) {
      return (Long)var2.getValue() <= var0;
   }

   public boolean hasPendingPlace() {
      return config != null && config.safeAnchorEnabled && this.pendingPlacePos != null;
   }

   private boolean isBusyWithoutSwing(MinecraftClient var1) {
      return this.isDisabled(var1) || CombatUtil.isInteractKeyPressed(var1) || CombatUtil.isUsingItem(var1) || CombatUtil.isInteracting();
   }

   public boolean isBusyRotating() {
      return this.rotating;
   }

   static RaycastContext createRaycastContext(Vec3d var0, Vec3d var1, ShapeContext var2) {
      return new CombatUtil.CustomRaycastContext(var0, var1, ShapeType.OUTLINE, FluidHandling.NONE, var2);
   }

   private CombatUtil.BlockTarget findPlacementNear(MinecraftClient var1, BlockPos var2) {
      if (var1 != null && var1.world != null && var2 != null) {
         if (!var1.world.getBlockState(var2).isReplaceable() && !this.isPassable(var1.world.getBlockState(var2))) {
            return null;
         } else if (this.isBlockOccupied(var1, var2)) {
            return null;
         } else {
            BlockHitResult var3 = CombatUtil.PlacementHelper.findSupportedFace(var1.world, var1.player.getEyePos(), var2, this.targetPos);
            if (var3 != null && this.isSolidBlock(var1, var3.getBlockPos())) {
               CombatUtil.BlockTarget var4 = this.createPlacementTarget(var1, var2, var3.getBlockPos(), var3.getSide());
               if (var4 != null && this.isReachable(var1, var4)) {
                  return var4;
               }
            }

            BlockPos var13 = var2.down();
            if (this.isSolidBlock(var1, var13) && (this.targetPos == null || !var13.equals(this.targetPos))) {
               CombatUtil.BlockTarget var5 = this.createPlacementTarget(var1, var2, var13, Direction.UP);
               if (var5 != null && this.isReachable(var1, var5)) {
                  return var5;
               }
            }

            Direction var14 = this.getFacingDirection(var1, var2);
            Direction[] var6 = new Direction[]{var14, var14.getOpposite(), var14.rotateYClockwise(), var14.rotateYCounterclockwise()};

            for (Direction var10 : var6) {
               BlockPos var11 = var2.offset(var10.getOpposite());
               if (this.isSolidBlock(var1, var11) && (this.targetPos == null || !var11.equals(this.targetPos))) {
                  CombatUtil.BlockTarget var12 = this.createPlacementTarget(var1, var2, var11, var10);
                  if (var12 != null && this.isReachable(var1, var12)) {
                     return var12;
                  }
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   public void resetAll() {
      this.clearPendingPlace();
      this.clearTarget();
      this.resetCooldownUntil = 0L;
      this.rotating = false;
      this.useWindowEndAge = Integer.MIN_VALUE;
      this.lastTargetScanTime = 0L;
      this.visibleAnchors.clear();
      this.lastAutoAnchorPos = null;
      this.lastAutoPlaceAge = Integer.MIN_VALUE;
      this.pendingTarget = null;
      this.pendingSlot = -1;
      this.pendingTicks = 0;
      this.pendingTargetTime = 0L;
      this.placeStartTime = 0L;
      this.rotationSmoother.resetTimer();
      this.blockCooldowns.clear();
      this.recentlyPlacedPos = null;
      this.placedBlockExpiryAge = Integer.MIN_VALUE;
   }

   private void updatePendingPlacement(MinecraftClient var1) {
      if (var1 != null && var1.player != null && var1.world != null && this.pendingPlacePos != null) {
         int var2 = var1.player.age - this.placeClickAge;
         if (var2 >= 0 && var2 <= 10) {
            if (!var1.world.getBlockState(this.pendingPlacePos).isOf(Blocks.RESPAWN_ANCHOR)) {
               return;
            }

            BlockPos var3 = this.pendingPlacePos.toImmutable();
            this.clearPendingPlace();
            this.clearRecentlyPlaced(var3);
            if (var1.player != null) {
               int var4 = CombatUtil.getItemUseCooldown(var1);
               if (var4 < 4) {
                  CombatUtil.setItemUseCooldown(var1, 4);
               }
            }

            if (this.isChanceRollPassed()) {
               this.setupAnchorTarget(var1, var3);
            }

            return;
         }

         this.clearPendingPlace();
      } else {
         this.clearPendingPlace();
      }
   }

   private int findPlaceableSlot(PlayerEntity var1) {
      for (int var2 = 0; var2 < 9; var2++) {
         if (this.isNotGlowstone(var1.getInventory().getStack(var2))) {
            return var2;
         }
      }

      return -1;
   }

   private int randomRangeToTicks(CombatUtil.RangedValue var1) {
      return Math.max(0, (int)Math.ceil(this.randomInRange(var1) / 50.0));
   }

   private BlockHitResult raycastBlock(MinecraftClient var1, Vec3d var2, Vec3d var3) {
      BlockHitResult var4 = CombatUtil.raycastBlocks(var1, var1.player, var2, var3);
      if (var4 == null || var4.getType() != Type.BLOCK || CombatUtil.isReplaceable(var1.world.getBlockState(var4.getBlockPos()))) {
         var4 = var1.world.raycast(createRaycastContext(var2, var3, ShapeContext.of(var1.player)));
      }

      return var4 != null && var4.getType() == Type.BLOCK ? var4 : null;
   }

   private long randomInRange(CombatUtil.RangedValue var1) {
      double var2 = Math.max(0.0, Math.min(var1.getMinValue(), var1.getMaxValue()));
      double var4 = Math.max(var2, Math.max(var1.getMinValue(), var1.getMaxValue()));
      return var2 == var4 ? Math.round(var2) : Math.round(ThreadLocalRandom.current().nextDouble(var2, var4));
   }

   private void beginTargetAction(MinecraftClient var1, CombatUtil.BlockTarget var2, int var3) {
      this.pendingTarget = null;
      this.pendingSlot = -1;
      this.awaitingRotation = false;
      this.rotationSmoother.reset();
      if (var3 >= 0 && var3 < 9 && this.isTargetValid(var1, var2)) {
         BooleanSupplier var4 = () -> this.isTargetActionSuccessful(var1, var2, var3);
         if (CombatUtil.SwingMode.values()[config.safeAnchorRotationMode] == CombatUtil.SwingMode.SILENT) {
            if (!CombatUtil.RotationCalculator.runWithSpoofedRotation(var1, this, 175, var2.getHitVec(), var4) && this.pendingTarget == null) {
               this.abortAction(var1, var2.getBlockPos());
            }
         } else {
            var4.getAsBoolean();
         }
      } else {
         this.abortAction(var1, var2 == null ? null : var2.getBlockPos());
      }
   }

   private long computeActionTime(MinecraftClient var1, int var2) {
      long var3 = System.currentTimeMillis();
      boolean var5;
      if (var1 != null && var1.player != null && var2 >= 0 && var2 < 9 && CombatUtil.getSelectedSlot(var1) != var2) {
         var5 = true;
      } else {
         var5 = false;
      }

      long var7 = var5 ? this.randomInRange(this.swapDelayRange) : 0L;
      return var3 + var7 + this.randomInRange(this.placeDelayRange);
   }

   private CombatUtil.BlockTarget resolveTarget(MinecraftClient var1) {
      if (this.chargeMode) {
         BlockHitResult var5 = BlockUtil.findAnchorHitResult(var1, this.targetPos, this.getCrosshairBlock(var1));
         return var5 == null ? null : new CombatUtil.BlockTarget(this.targetPos, var5.getPos(), var5);
      } else {
         CombatUtil.BlockTarget var2;
         if (this.exploding) {
            CombatUtil.BlockTarget var3 = this.findCrosshairTarget(var1, this.targetPos);
            var2 = var3 != null ? var3 : this.findBlockTarget(this.targetPos);
         } else {
            if (!this.isTargetValid(var1, this.cachedTarget)) {
               this.cachedTarget = this.findPlacementCandidates(var1, this.targetPos);
               if (this.cachedTarget == null) {
                  return null;
               }

               this.placePos = this.cachedTarget.getBlockPos();
            }

            CombatUtil.BlockTarget var4 = this.findCrosshairPlacement(var1, this.placePos);
            var2 = var4 != null ? var4 : this.cachedTarget;
         }

         return this.isReachable(var1, var2) ? var2 : null;
      }
   }

   private boolean isAutoChargeExplodeEnabled() {
      return Boolean.valueOf(config.safeAnchorAutoTarget) && Boolean.valueOf(config.safeAnchorChargeGlowstone) && Boolean.valueOf(config.safeAnchorAutoExplode);
   }

   private double getAngleTo(MinecraftClient var1, Entity var2) {
      if (var1 != null && var1.player != null && var2 != null) {
         Vec3d var3 = var2.getBoundingBox().getCenter();
         float[] var4 = CombatUtil.RotationCalculator.calculateAngles(var1, var3);
         if (var4 == null) {
            return 180.0;
         } else {
            float var5 = MathHelper.wrapDegrees(var4[0] - var1.player.getYaw());
            float var6 = var4[1] - var1.player.getPitch();
            return Math.hypot(var5, var6);
         }
      } else {
         return 180.0;
      }
   }

   public void tickUseKey(MinecraftClient var1) {
      if (this.shouldPressUse(var1)) {
         this.pressUseKey(var1);
      }
   }

   private void pressUseKey(MinecraftClient var1) {
      CombatUtil.drainKeyPresses(var1.options.useKey);
      var1.options.useKey.setPressed(false);
      int var2 = CombatUtil.getItemUseCooldown(var1);
      if (var2 < 4) {
         CombatUtil.setItemUseCooldown(var1, 4);
      }
   }

   public void clearTarget() {
      int var1 = -200534942;
      this.resetCooldownUntil = System.currentTimeMillis() + Math.max(this.randomInRange(this.placeDelayRange), 75L);
      MinecraftClient var2 = MinecraftClient.getInstance();
      if (this.previousSlot >= 0 && this.previousSlot < 9 && var2 != null && var2.player != null) {
         if (Boolean.valueOf(config.safeAnchorSwitchBack)) {
            CombatUtil.swapSlotAndClearTarget(var2, this, this.previousSlot);
         } else {
            CombatUtil.releaseActiveTarget(var2, this, 0);
         }
      } else if (CombatUtil.isActiveTarget(this)) {
         CombatUtil.clearActiveTarget(this);
      }

      this.targetPos = null;
      this.placePos = null;
      this.targetSlot = -1;
      this.previousSlot = -1;
      this.nextActionTime = Long.MIN_VALUE;
      this.anchorExpiryAge = Integer.MIN_VALUE;
      this.chargeMode = false;
      this.remainingCharges = 0;
      this.exploding = false;
      this.cachedTarget = null;
      this.placementTriggered = false;
      this.chargingActive = false;
      this.lastChargeCount = -1;
      this.chargeDeadlineAge = Integer.MIN_VALUE;
      this.lastActionAge = Integer.MIN_VALUE;
      this.failureCount = 0;
      this.placeStartTime = 0L;
      this.pendingTargetTime = 0L;
      this.useWindowEndAge = Integer.MIN_VALUE;
      this.pendingTarget = null;
      this.pendingSlot = -1;
      this.pendingTicks = 0;
      this.awaitingRotation = false;
      this.rotationSmoother.reset();
   }

   private void setupAnchorTarget(MinecraftClient var1, BlockPos var2) {
      if (this.placePos == null && !this.isRecentlyPlaced(var1, var2)) {
         int var3 = this.findGlowstoneSlot(var1);
         int var4 = this.selectBlockSlot(var1);
         int var5 = this.getAnchorCharges(var1, var2);
         int var6 = Math.max(0, Math.min(4, config.safeAnchorCharges) - var5);
         boolean var7 = Boolean.valueOf(config.safeAnchorChargeGlowstone) && var6 > 0 && this.canChargeAnchor(var1, var2);
         if (var7 && var3 < 0) {
            if (var5 <= 0) {
               return;
            }

            var7 = false;
         }

         if (var3 >= 0 || var4 >= 0) {
            this.targetPos = var2.toImmutable();
            this.anchorExpiryAge = var1.player.age + 8;
            if (var7 || !this.isBehindObstacle(var1, var2)) {
               CombatUtil.BlockTarget var8 = this.findPlacementCandidates(var1, var2);
               if (var8 != null || var7) {
                  int var9 = var7 ? var3 : var4;
                  if (var9 < 0) {
                     var9 = var3;
                  }

                  this.placeStartTime = System.currentTimeMillis();
                  if (this.previousSlot < 0 && var1 != null && var1.player != null) {
                     this.previousSlot = CombatUtil.getSelectedSlot(var1.player.getInventory());
                  }

                  this.placePos = var7
                     ? var2.toImmutable()
                     : (var8 != null ? var8.getHitResult().getBlockPos().offset(var8.getHitResult().getSide()).toImmutable() : var2.toImmutable());
                  this.chargeMode = var7;
                  this.remainingCharges = var7 ? var6 : 0;
                  this.cachedTarget = var7 ? this.findBlockTarget(var2) : var8;
                  this.targetSlot = var9;
                  this.exploding = false;
                  this.nextActionTime = Math.max(var7 ? this.computeActionTime(var1, var3) : this.computeActionTime(var1, var9), this.resetCooldownUntil);
                  this.useWindowEndAge = var1.player.age + this.getDelayTicks() + 2;
               } else if (Boolean.valueOf(config.safeAnchorExplodeUnsafe) && Boolean.valueOf(config.safeAnchorAutoExplode)) {
                  if (this.previousSlot < 0 && var1 != null && var1.player != null) {
                     this.previousSlot = CombatUtil.getSelectedSlot(var1.player.getInventory());
                  }

                  this.explodeAnchor(var1);
               } else {
                  this.targetPos = null;
               }
            } else if (Boolean.valueOf(config.safeAnchorAutoExplode)) {
               if (this.previousSlot < 0 && var1 != null && var1.player != null) {
                  this.previousSlot = CombatUtil.getSelectedSlot(var1.player.getInventory());
               }

               this.explodeAnchor(var1);
            } else {
               this.targetPos = null;
            }
         } else if (Boolean.valueOf(config.safeAnchorExplodeUnsafe) && Boolean.valueOf(config.safeAnchorAutoExplode) && var5 > 0) {
            if (this.previousSlot < 0 && var1 != null && var1.player != null) {
               this.previousSlot = CombatUtil.getSelectedSlot(var1.player.getInventory());
            }

            this.targetPos = var2.toImmutable();
            this.explodeAnchor(var1);
         }
      }
   }

   private boolean isNotGlowstone(ItemStack var1) {
      return var1 == null || var1.isEmpty() || !var1.isOf(Items.GLOWSTONE);
   }

   private boolean isBlockingPlacement(MinecraftClient var1, BlockPos var2) {
      if (var1 != null && var1.world != null && var2 != null) {
         BlockState var3 = var1.world.getBlockState(var2);
         return var3.isOf(Blocks.GLOWSTONE) || var3.isOf(Blocks.OBSIDIAN) || var3.isOf(Blocks.CRYING_OBSIDIAN) || !var3.isAir() && !this.isPassable(var3);
      } else {
         return false;
      }
   }

   private Direction getFacingDirection(MinecraftClient var1, BlockPos var2) {
      Vec3d var3 = Vec3d.ofCenter(var2);
      Vec3d var4 = this.predictPosition(var1);
      double var5 = var4.x - var3.x;
      double var7 = var4.z - var3.z;
      if (Math.abs(var5) >= Math.abs(var7)) {
         return var5 >= 0.0 ? Direction.EAST : Direction.WEST;
      } else {
         return var7 >= 0.0 ? Direction.SOUTH : Direction.NORTH;
      }
   }

   private boolean isPlacementValid(MinecraftClient var1, CombatUtil.BlockTarget var2) {
      if (var2 == null) {
         return false;
      } else if (!this.chargeMode && !this.exploding) {
         if (var1 != null && var1.player != null && var1.world != null && this.placePos != null && var2.getHitResult() != null) {
            Vec3d var7 = var1.player.getEyePos();
            double var4 = Math.max(0.0, var1.player.getBlockInteractionRange() - 0.05);
            BlockHitResult var6 = CombatUtil.raycastBlocks(var1, var1.player, var7, var7.add(var1.player.getRotationVec(1.0F).multiply(var4)));
            return var6 != null
               && var6.getType() == Type.BLOCK
               && var6.getBlockPos().equals(var2.getHitResult().getBlockPos())
               && this.placePos.equals(var6.getBlockPos().offset(var6.getSide()))
               && this.isTargetValid(var1, var2);
         } else {
            return false;
         }
      } else if (var1 == null || var1.player == null || var1.world == null || this.targetPos == null) {
         return false;
      } else if (this.chargeMode) {
         return BlockUtil.hasLineOfSight(var1, var2.getHitResult());
      } else {
         double var3 = Math.max(0.0, var1.player.getBlockInteractionRange() - 0.05);
         return CombatUtil.PlacementHelper.hasLineOfSight(var1.world, this.targetPos, var1.player.getEyePos(), var1.player.getRotationVec(1.0F), var3);
      }
   }
}
