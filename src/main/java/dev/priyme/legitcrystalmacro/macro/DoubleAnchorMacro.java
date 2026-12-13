package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.BlockUtil;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class DoubleAnchorMacro {
   private static long lastActionTime;
   private static Object cachedWorld;
   private static Object cachedPlayer;
   private static BlockPos firstAnchorPos;
   private static BlockPos secondAnchorPos;
   private static int step;
   private static boolean positionsInitialized;
   private static int previousSlot = -1;
   private static int swappedSlot = -1;

   public static void reset() {
      firstAnchorPos = null;
      secondAnchorPos = null;
      step = 0;
      positionsInitialized = false;
      lastActionTime = 0L;
      cachedWorld = null;
      cachedPlayer = null;
      previousSlot = -1;
      swappedSlot = -1;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0 != null && (cachedWorld != var0.world || cachedPlayer != var0.player)) {
         reset();
         if (var0.world != null) {
            cachedWorld = var0.world;
         }

         if (var0.player != null) {
            cachedPlayer = var0.player;
         }
      }

      if (var1 != null
         && var1.doubleAnchorEnabled
         && var0 != null
         && var0.player != null
         && var0.world != null
         && var0.interactionManager != null
         && var0.player.isAlive()
         && InputUtil.isNoScreenOpen(var0)) {
         boolean var2 = var0.options.useKey.isPressed() || var1.doubleAnchorActivateKey >= 0 && InputUtil.isKeyDown(var0, var1.doubleAnchorActivateKey);
         if (!var2) {
            if (previousSlot != -1 && InventoryUtil.getSelectedSlot(var0) == swappedSlot) {
               InventoryUtil.selectSlot(var0, previousSlot);
            }

            firstAnchorPos = null;
            secondAnchorPos = null;
            step = 0;
            positionsInitialized = false;
            previousSlot = -1;
            swappedSlot = -1;
         } else {
            long var3 = System.currentTimeMillis();
            if (var3 - lastActionTime >= var1.doubleAnchorSwitchDelay * 50L) {
               if (firstAnchorPos == null) {
                  if (!(var0.crosshairTarget instanceof BlockHitResult var5) || var5.getType() != Type.BLOCK) {
                     return;
                  }

                  BlockPos var13 = var5.getBlockPos();
                  if (var0.world.getBlockState(var13).isOf(Blocks.RESPAWN_ANCHOR)) {
                     if (chargeOrDetonateAnchor(var0, var1, var5)) {
                        lastActionTime = var3;
                     }

                     return;
                  }

                  if (positionsInitialized) {
                     return;
                  }

                  firstAnchorPos = var13.offset(var5.getSide()).toImmutable();
                  secondAnchorPos = firstAnchorPos.offset(var0.player.getHorizontalFacing().rotateYClockwise()).toImmutable();
                  if (!canPlaceAt(var0, firstAnchorPos) || !canPlaceAt(var0, secondAnchorPos)) {
                     firstAnchorPos = null;
                     secondAnchorPos = null;
                     return;
                  }

                  step = 0;
                  positionsInitialized = true;
               }

               if (step < 2) {
                  BlockPos var10 = step == 0 ? firstAnchorPos : secondAnchorPos;
                  int var14 = InventoryUtil.findItemSlot(var0, Items.RESPAWN_ANCHOR);
                  if (var14 < 0 || !canPlaceAt(var0, var10)) {
                     return;
                  }

                  BlockPos var7 = var10.down();
                  int var8 = InventoryUtil.getSelectedSlot(var0);
                  if (previousSlot == -1) {
                     previousSlot = var8;
                  }

                  if (var8 != var14) {
                     InventoryUtil.selectSlot(var0, var14);
                     swappedSlot = var14;
                     if (var1.doubleAnchorSwitchDelay > 0) {
                        lastActionTime = var3;
                        return;
                     }
                  }

                  BlockHitResult var9 = new BlockHitResult(Vec3d.ofCenter(var7).add(0.0, 0.5, 0.0), Direction.UP, var7, false);
                  if (BlockUtil.placeBlock(var0, Hand.MAIN_HAND, var9, Blocks.RESPAWN_ANCHOR).isAccepted()) {
                     step++;
                  }
               } else if (step < 4) {
                  BlockPos var11 = step == 2 ? firstAnchorPos : secondAnchorPos;
                  BlockHitResult var15 = new BlockHitResult(Vec3d.ofCenter(var11).add(0.0, 0.5, 0.0), Direction.UP, var11, false);
                  if (chargeOrDetonateAnchor(var0, var1, var15)) {
                     step++;
                  }
               } else {
                  int var12 = Math.max(0, Math.min(8, var1.doubleAnchorTotemSlot - 1));
                  if (var0.player.getInventory().getStack(var12).isOf(Items.TOTEM_OF_UNDYING)) {
                     InventoryUtil.selectSlot(var0, var12);
                     swappedSlot = -1;
                     previousSlot = -1;
                  }
               }

               lastActionTime = var3;
            }
         }
      } else {
         if (var0 != null && var0.player != null && previousSlot != -1 && InventoryUtil.getSelectedSlot(var0) == swappedSlot) {
            InventoryUtil.selectSlot(var0, previousSlot);
         }

         reset();
      }
   }

   private static boolean canPlaceAt(MinecraftClient var0, BlockPos var1) {
      BlockState var2 = var0.world.getBlockState(var1);
      return (var2.isReplaceable() || var2.isOf(Blocks.FIRE) || var2.isOf(Blocks.SOUL_FIRE))
         && !var0.world.getBlockState(var1.down()).isAir()
         && var0.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(var1)) <= 20.25;
   }

   private static boolean chargeOrDetonateAnchor(MinecraftClient var0, MacroConfig var1, BlockHitResult var2) {
      BlockPos var3 = var2.getBlockPos();
      BlockState var4 = var0.world.getBlockState(var3);
      if (!var4.isOf(Blocks.RESPAWN_ANCHOR)) {
         return false;
      } else if ((Integer)var4.get(RespawnAnchorBlock.CHARGES) > 0) {
         return true;
      } else {
         int var5 = InventoryUtil.findItemSlot(var0, Items.GLOWSTONE);
         if (var5 < 0) {
            return false;
         } else {
            int var6 = InventoryUtil.getSelectedSlot(var0);
            if (previousSlot == -1) {
               previousSlot = var6;
            }

            if (var6 != var5) {
               InventoryUtil.selectSlot(var0, var5);
               swappedSlot = var5;
               return false;
            } else {
               return BlockUtil.chargeAnchor(var0, Hand.MAIN_HAND, BlockUtil.findAnchorHitResult(var0, var3, var2)).isAccepted();
            }
         }
      }
   }
}
