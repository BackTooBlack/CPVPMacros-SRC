package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.BlockUtil;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import net.minecraft.block.AbstractPressurePlateBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class PressureWebMacro {
   private static BlockPos lastWebPos = null;
   private static long lastAttemptTime = 0L;
   private static int failureCount = 0;
   private static Object lastPlayer = null;
   private static Object lastWorld = null;

   private PressureWebMacro() {
   }

   public static void reset() {
      lastWebPos = null;
      lastAttemptTime = 0L;
      failureCount = 0;
   }

   private static boolean isArmableBlock(BlockState var0, MacroConfig var1) {
      if (var0 == null || var1 == null) {
         return false;
      } else if (var1.plateWebArmPlates && var0.getBlock() instanceof AbstractPressurePlateBlock) {
         return true;
      } else {
         return var1.plateWebArmButtons && var0.getBlock() instanceof ButtonBlock ? true : var1.plateWebArmLevers && var0.getBlock() instanceof LeverBlock;
      }
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0.player != lastPlayer || var0.world != lastWorld) {
         reset();
         lastPlayer = var0.player;
         lastWorld = var0.world;
      }

      if (var1 == null || !var1.plateWebEnabled) {
         reset();
      } else if (var0.player != null && var0.world != null && var0.interactionManager != null) {
         if (var0.player.isDead() || var0.player.getHealth() <= 0.0F || var0.player.isSpectator()) {
            reset();
         } else if (InputUtil.isNoScreenOpen(var0)) {
            BlockPos var2 = var0.player.getBlockPos();
            BlockPos var3 = null;
            if (isArmableBlock(var0.world.getBlockState(var2), var1)) {
               var3 = var2;
            } else if (isArmableBlock(var0.world.getBlockState(var2.down()), var1)) {
               var3 = var2.down();
            }

            if (var3 != null) {
               BlockState var4 = var0.world.getBlockState(var3);
               BlockPos var5 = var3.equals(var2) ? var2.up() : var2;
               BlockState var6 = var0.world.getBlockState(var5);
               if (var6.isOf(Blocks.COBWEB)) {
                  lastWebPos = var3;
                  failureCount = 0;
                  return;
               }

               if (BlockUtil.isReplaceable(var0, var5)) {
                  VoxelShape var7 = var4.getOutlineShape(var0.world, var3);
                  double var8 = var3.getX() + 0.5;
                  double var10 = var3.getZ() + 0.5;
                  double var12 = 0.0;
                  double var14 = 0.1;
                  if (!var7.isEmpty()) {
                     Box var16 = var7.getBoundingBox();
                     var8 = var3.getX() + (var16.minX + var16.maxX) * 0.5;
                     var10 = var3.getZ() + (var16.minZ + var16.maxZ) * 0.5;
                     var12 = var16.minY;
                     var14 = var16.maxY;
                  }

                  RaycastContext var29 = new RaycastContext(
                     var0.player.getEyePos(), new Vec3d(var8, var3.getY() + (var12 + var14) * 0.5, var10), ShapeType.OUTLINE, FluidHandling.NONE, var0.player
                  );
                  BlockHitResult var17 = var0.world.raycast(var29);
                  if (var17 != null && var17.getType() == Type.BLOCK && !var17.getBlockPos().equals(var3) && !var17.getBlockPos().equals(var5)) {
                     return;
                  }

                  long var18 = System.currentTimeMillis();
                  if (var3.equals(lastWebPos) && var18 - lastAttemptTime >= Math.max(500L, (long)var1.plateWebDelay)) {
                     lastWebPos = null;
                     failureCount = Math.max(1, failureCount);
                  }

                  long var20 = Math.max((long)var1.plateWebDelay, failureCount >= 3 ? 1000L : (failureCount > 0 ? 250L : 0L));
                  if (!var3.equals(lastWebPos) && var18 - lastAttemptTime >= var20) {
                     int var22 = InventoryUtil.findItemSlot(var0, Items.COBWEB);
                     if (var22 != -1) {
                        BlockHitResult var23 = new BlockHitResult(new Vec3d(var8, var3.getY() + Math.max(0.001, var14), var10), Direction.UP, var3, false);
                        BlockHitResult var24 = BlockUtil.validateHitResult(var0, var23, false);
                        if (var24 == null || !BlockUtil.canPlaceStack(var0, Hand.MAIN_HAND, var0.player.getInventory().getStack(var22), var24, Blocks.COBWEB)) {
                           failureCount = Math.min(3, failureCount + 1);
                           lastAttemptTime = var18;
                           return;
                        }

                        int var25 = InventoryUtil.getSelectedSlot(var0);
                        InventoryUtil.selectSlot(var0, var22);
                        boolean var26 = (var4.getBlock() instanceof ButtonBlock || var4.getBlock() instanceof LeverBlock) && !var0.player.isSneaking();
                        ActionResult var27 = placeWeb(var0, var24, var26);
                        int var28 = var1.plateWebReturnSlot >= 1 && var1.plateWebReturnSlot <= 9 ? var1.plateWebReturnSlot - 1 : var25;
                        InventoryUtil.selectSlot(var0, var28);
                        lastAttemptTime = var18;
                        if (var27.isAccepted()) {
                           lastWebPos = var3;
                           failureCount = 0;
                        } else {
                           failureCount = Math.min(3, failureCount + 1);
                        }
                     }
                  }
               }
            } else {
               lastWebPos = null;
               failureCount = 0;
            }
         }
      } else {
         reset();
         lastPlayer = null;
         lastWorld = null;
      }
   }

   private static ActionResult placeWeb(MinecraftClient var0, BlockHitResult var1, boolean var2) {
      if (var2 && var0.getNetworkHandler() != null) {
         var0.player.setSneaking(true);
         Input var3 = var0.player.input;
         PlayerInput var4 = var3 != null ? var3.playerInput : PlayerInput.DEFAULT;
         PlayerInput var5 = new PlayerInput(var4.forward(), var4.backward(), var4.left(), var4.right(), var4.jump(), true, var4.sprint());
         if (var3 != null) {
            var3.playerInput = var5;
         }

         sendPlayerInput(var0, var5, !var4.sneak(), true);

         ActionResult var6;
         try {
            var6 = BlockUtil.placeBlockWithoutValidation(var0, Hand.MAIN_HAND, var1, Blocks.COBWEB);
         } finally {
            var0.player.setSneaking(var4.sneak());
            if (var3 != null) {
               var3.playerInput = var4;
            }

            sendPlayerInput(var0, var4, !var4.sneak(), false);
         }

         return var6;
      } else {
         return BlockUtil.placeBlockWithoutValidation(var0, Hand.MAIN_HAND, var1, Blocks.COBWEB);
      }
   }

   private static void sendPlayerInput(MinecraftClient var0, PlayerInput var1, boolean var2, boolean var3) {
      var0.getNetworkHandler().sendPacket(new PlayerInputC2SPacket(var1));
   }
}
