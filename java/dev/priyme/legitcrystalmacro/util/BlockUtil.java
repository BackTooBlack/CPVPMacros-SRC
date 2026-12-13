package dev.priyme.legitcrystalmacro.util;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult.Success;
import net.minecraft.util.ActionResult.SwingSource;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class BlockUtil {
   private BlockUtil() {
   }

   public static boolean isBlockAt(MinecraftClient var0, BlockPos var1, Block var2) {
      return var0.world != null && var0.world.getBlockState(var1).isOf(var2);
   }

   public static boolean isReplaceable(MinecraftClient var0, BlockPos var1) {
      if (var0 != null && var0.world != null && var1 != null) {
         BlockState var2 = var0.world.getBlockState(var1);
         return var2.isAir() || var2.isReplaceable() || var2.isOf(Blocks.FIRE) || var2.isOf(Blocks.SOUL_FIRE);
      } else {
         return false;
      }
   }

   public static boolean hasCharges(MinecraftClient var0, BlockPos var1) {
      return getChargeCount(var0, var1) > 0;
   }

   public static boolean isEmptyAnchor(MinecraftClient var0, BlockPos var1) {
      return isBlockAt(var0, var1, Blocks.RESPAWN_ANCHOR) && getChargeCount(var0, var1) == 0;
   }

   public static int getChargeCount(MinecraftClient var0, BlockPos var1) {
      return !isBlockAt(var0, var1, Blocks.RESPAWN_ANCHOR) ? 0 : (Integer)var0.world.getBlockState(var1).get(RespawnAnchorBlock.CHARGES);
   }

   public static BlockHitResult validateHitResult(MinecraftClient var0, BlockHitResult var1) {
      return validateHitResult(var0, var1, true);
   }

   public static BlockHitResult validateHitResult(MinecraftClient var0, BlockHitResult var1, boolean var2) {
      if (RotationUtil.canInteract(var0) && var1 != null && var1.getType() == Type.BLOCK && !var1.isInsideBlock()) {
         Vec3d var3 = var0.player.getEyePos();
         Vec3d var4 = var1.getPos();
         Vec3d var5 = Vec3d.of(var1.getSide().getVector());
         if (!(var3.subtract(var4).dotProduct(var5) <= 0.0) && (!var2 || RotationUtil.isWithinFov(var0, var4))) {
            Vec3d var6 = var4.subtract(var5.multiply(0.01));
            BlockHitResult var7 = var0.world.raycast(new RaycastContext(var3, var6, ShapeType.OUTLINE, FluidHandling.NONE, var0.player));
            double var8 = var0.player.getBlockInteractionRange();
            if (var7.getType() == Type.BLOCK
               && !var7.isInsideBlock()
               && var7.getBlockPos().equals(var1.getBlockPos())
               && var7.getSide() == var1.getSide()
               && !(var3.squaredDistanceTo(var7.getPos()) > var8 * var8)) {
               BlockHitResult var10 = var0.world.raycast(new RaycastContext(var3, var6, ShapeType.COLLIDER, FluidHandling.NONE, var0.player));
               return var10.getType() == Type.BLOCK
                     && !var10.getBlockPos().equals(var7.getBlockPos())
                     && var3.squaredDistanceTo(var10.getPos()) <= var3.squaredDistanceTo(var7.getPos())
                  ? null
                  : var7;
            } else {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static boolean hasLineOfSight(MinecraftClient var0, BlockHitResult var1) {
      if (validateHitResult(var0, var1) == null) {
         return false;
      } else {
         Vec3d var2 = var0.player.getEyePos();
         Vec3d var3 = var2.add(var0.player.getRotationVec(1.0F).multiply(var0.player.getBlockInteractionRange()));
         BlockHitResult var4 = var0.world.raycast(new RaycastContext(var2, var3, ShapeType.OUTLINE, FluidHandling.NONE, var0.player));
         return var4.getType() == Type.BLOCK && var4.getBlockPos().equals(var1.getBlockPos()) && var4.getSide() == var1.getSide();
      }
   }

   public static BlockHitResult findAnchorHitResult(MinecraftClient var0, BlockPos var1, BlockHitResult var2) {
      if (RotationUtil.canInteract(var0) && var1 != null && isBlockAt(var0, var1, Blocks.RESPAWN_ANCHOR)) {
         if (var2 != null && var2.getBlockPos().equals(var1)) {
            BlockHitResult var3 = validateHitResult(var0, var2);
            if (var3 != null) {
               return var3;
            }
         }

         for (Direction var6 : Direction.values()) {
            Vec3d var7 = Vec3d.of(var6.getVector());
            Vec3d var8 = Vec3d.ofCenter(var1).add(var7.multiply(0.5));
            BlockHitResult var9 = validateHitResult(var0, new BlockHitResult(var8, var6, var1, false));
            if (var9 != null) {
               return var9;
            }

            Vec3d var10 = var7.x != 0.0 ? new Vec3d(0.0, 0.25, 0.0) : new Vec3d(0.25, 0.0, 0.0);
            Vec3d var11 = var7.z != 0.0 ? new Vec3d(0.0, 0.25, 0.0) : new Vec3d(0.0, 0.0, 0.25);

            for (byte var12 = -1; var12 <= 1; var12 += 2) {
               for (byte var13 = -1; var13 <= 1; var13 += 2) {
                  Vec3d var14 = var8.add(var10.multiply(var12)).add(var11.multiply(var13));
                  var9 = validateHitResult(var0, new BlockHitResult(var14, var6, var1, false));
                  if (var9 != null) {
                     return var9;
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static boolean canPlaceHeldBlock(MinecraftClient var0, Hand var1, BlockHitResult var2, Block var3) {
      return var0 != null && var0.player != null && canPlaceStack(var0, var1, var0.player.getStackInHand(var1), var2, var3);
   }

   public static boolean canPlaceStack(MinecraftClient var0, Hand var1, ItemStack var2, BlockHitResult var3, Block var4) {
      if (var3 != null && RotationUtil.canInteract(var0) && var2 != null && var2.isOf(var4.asItem())) {
         ItemPlacementContext var5 = new ItemPlacementContext(var0.player, var1, var2, var3);
         BlockPos var6 = var5.getBlockPos();
         BlockState var7 = var4.getDefaultState();
         return var5.canPlace()
            && var0.world.getWorldBorder().contains(var6)
            && var7.canPlaceAt(var0.world, var6)
            && var0.world.canPlace(var7, var6, ShapeContext.of(var0.player));
      } else {
         return false;
      }
   }

   public static ActionResult placeBlock(MinecraftClient var0, Hand var1, BlockHitResult var2, Block var3) {
      return placeBlockInternal(var0, var1, var2, var3, true);
   }

   public static ActionResult placeBlockWithoutValidation(MinecraftClient var0, Hand var1, BlockHitResult var2, Block var3) {
      return placeBlockInternal(var0, var1, var2, var3, false);
   }

   private static ActionResult placeBlockInternal(MinecraftClient var0, Hand var1, BlockHitResult var2, Block var3, boolean var4) {
      BlockHitResult var5 = validateHitResult(var0, var2, var4);
      if (var5 != null && isBlockAt(var0, var5.getBlockPos(), Blocks.RESPAWN_ANCHOR) && !var0.player.shouldCancelInteraction()) {
         return ActionResult.FAIL;
      } else {
         return (ActionResult)(canPlaceHeldBlock(var0, var1, var5, var3) ? performBlockInteraction(var0, var1, var5) : ActionResult.FAIL);
      }
   }

   public static ActionResult chargeAnchor(MinecraftClient var0, Hand var1, BlockHitResult var2) {
      BlockHitResult var3 = validateHitResult(var0, var2);
      return (ActionResult)(var3 != null
            && isBlockAt(var0, var3.getBlockPos(), Blocks.RESPAWN_ANCHOR)
            && getChargeCount(var0, var3.getBlockPos()) < 4
            && !var0.player.shouldCancelInteraction()
            && var0.player.getStackInHand(var1).isOf(Items.GLOWSTONE)
         ? performBlockInteraction(var0, var1, var3)
         : ActionResult.FAIL);
   }

   public static ActionResult interactBlock(MinecraftClient var0, Hand var1, BlockHitResult var2) {
      BlockHitResult var3 = validateHitResult(var0, var2);
      return (ActionResult)(var3 == null ? ActionResult.FAIL : performBlockInteraction(var0, var1, var3));
   }

   private static ActionResult performBlockInteraction(MinecraftClient var0, Hand var1, BlockHitResult var2) {
      ActionResult var3 = var0.interactionManager.interactBlock(var0.player, var1, var2);
      swingIfClientAction(var0, var1, var3);
      return var3;
   }

   public static ActionResult useItem(MinecraftClient var0, Hand var1) {
      if (!RotationUtil.canInteract(var0)) {
         return ActionResult.FAIL;
      } else {
         ActionResult var2 = var0.interactionManager.interactItem(var0.player, var1);
         swingIfClientAction(var0, var1, var2);
         return var2;
      }
   }

   private static void swingIfClientAction(MinecraftClient var0, Hand var1, ActionResult var2) {
      if (var2 instanceof Success var3 && var3.swingSource() == SwingSource.CLIENT) {
         var0.player.swingHand(var1);
      }
   }
}
