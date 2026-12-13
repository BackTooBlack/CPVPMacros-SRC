package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.BlockUtil;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class CobwebMacro {
   private static long lastPlaceTime = 0L;
   private static boolean keyWasPressed = false;
   private static boolean useWasPressed = false;
   private static Object cachedPlayer = null;
   private static Object cachedWorld = null;

   private CobwebMacro() {
   }

   public static void reset() {
      lastPlaceTime = 0L;
      keyWasPressed = false;
      useWasPressed = false;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0.player != cachedPlayer || var0.world != cachedWorld) {
         reset();
         cachedPlayer = var0.player;
         cachedWorld = var0.world;
      }

      if (var1 == null || !var1.cobwebPlaceEnabled) {
         reset();
      } else if (var0.player != null && var0.world != null && var0.interactionManager != null) {
         if (var0.player.isDead() || var0.player.getHealth() <= 0.0F || var0.player.isSpectator()) {
            reset();
         } else if (!InputUtil.isNoScreenOpen(var0)) {
            keyWasPressed = var1.cobwebPlaceKey >= 0 && InputUtil.isKeyDown(var0, var1.cobwebPlaceKey);
            useWasPressed = var0.options.useKey.isPressed();
         } else {
            boolean var2 = var1.cobwebPlaceKey >= 0 && InputUtil.isKeyDown(var0, var1.cobwebPlaceKey);
            boolean var3 = var0.options.useKey.isPressed();
            boolean var4 = var1.cobwebPlaceKey >= 0 && var2 && !keyWasPressed
               || var1.cobwebSwordRightClick
                  && var3
                  && !useWasPressed
                  && !var0.player.isUsingItem()
                  && var0.player.getMainHandStack().isIn(ItemTags.SWORDS)
                  && var0.crosshairTarget instanceof BlockHitResult var5
                  && var5.getType() == Type.BLOCK;
            keyWasPressed = var2;
            useWasPressed = var3;
            if (var4) {
               long var13 = System.currentTimeMillis();
               if (var13 - lastPlaceTime >= var1.cobwebPlaceDelay) {
                  int var7 = InventoryUtil.findItemSlot(var0, Items.COBWEB);
                  if (var7 != -1) {
                     if (var0.crosshairTarget instanceof BlockHitResult var8 && var8.getType() == Type.BLOCK) {
                        BlockPos var14 = var8.getBlockPos().offset(var8.getSide());
                        if (!var0.world.getBlockState(var14).isOf(Blocks.COBWEB) && BlockUtil.isReplaceable(var0, var14)) {
                           int var10 = InventoryUtil.getSelectedSlot(var0);
                           InventoryUtil.selectSlot(var0, var7);
                           boolean var11 = BlockUtil.placeBlock(var0, Hand.MAIN_HAND, var8, Blocks.COBWEB).isAccepted();
                           int var12 = var11 && var1.cobwebReturnSlot >= 1 && var1.cobwebReturnSlot <= 9 ? var1.cobwebReturnSlot - 1 : var10;
                           InventoryUtil.selectSlot(var0, var12);
                           if (var11) {
                              lastPlaceTime = var13;
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         reset();
         cachedPlayer = null;
         cachedWorld = null;
      }
   }

   public static boolean placeWebOnTarget(MinecraftClient var0, MacroConfig var1, LivingEntity var2) {
      if (var1 == null || !var1.cobwebPlaceEnabled) {
         return false;
      } else if (var0.player == null || var0.world == null || var0.interactionManager == null) {
         return false;
      } else if (var2 != null && var2.isAlive() && var2 != var0.player) {
         long var3 = System.currentTimeMillis();
         if (var3 - lastPlaceTime < var1.cobwebPlaceDelay) {
            return false;
         } else {
            if (var1.hitWebOnlyFacing) {
               Vec3d var5 = Vec3d.fromPolar(0.0F, var2.getYaw());
               double var6 = var0.player.getX() - var2.getX();
               double var8 = var0.player.getZ() - var2.getZ();
               if (var5.x * var6 + var5.z * var8 <= 0.0) {
                  return false;
               }
            }

            int var13 = InventoryUtil.findItemSlot(var0, Items.COBWEB);
            if (var13 == -1) {
               return false;
            } else {
               BlockPos var14 = var2.getBlockPos();
               if (var0.world.getBlockState(var14).isOf(Blocks.COBWEB)) {
                  BlockPos var7 = var14.up();
                  if (var0.world.getBlockState(var7).isOf(Blocks.COBWEB)) {
                     return false;
                  }

                  var14 = var7;
               }

               RaycastContext var15 = new RaycastContext(
                  var0.player.getEyePos(),
                  new Vec3d(var14.getX() + 0.5, var14.getY() + 0.5, var14.getZ() + 0.5),
                  ShapeType.OUTLINE,
                  FluidHandling.NONE,
                  var0.player
               );
               BlockHitResult var16 = var0.world.raycast(var15);
               if (var16 != null && var16.getType() == Type.BLOCK) {
                  BlockPos var9 = var16.getBlockPos();
                  if (!var9.equals(var14) && !var9.equals(var14.down())) {
                     return false;
                  }
               }

               if (var0.world.getBlockState(var14.down()).getOutlineShape(var0.world, var14.down()).isEmpty()) {
                  return false;
               } else if (!BlockUtil.isReplaceable(var0, var14)) {
                  return false;
               } else {
                  int var17 = InventoryUtil.getSelectedSlot(var0);
                  InventoryUtil.selectSlot(var0, var13);
                  BlockHitResult var10 = new BlockHitResult(new Vec3d(var14.getX() + 0.5, var14.getY(), var14.getZ() + 0.5), Direction.UP, var14.down(), false);
                  boolean var11 = BlockUtil.placeBlockWithoutValidation(var0, Hand.MAIN_HAND, var10, Blocks.COBWEB).isAccepted();
                  int var12 = var11 && var1.cobwebReturnSlot >= 1 && var1.cobwebReturnSlot <= 9 ? var1.cobwebReturnSlot - 1 : var17;
                  InventoryUtil.selectSlot(var0, var12);
                  if (var11) {
                     lastPlaceTime = var3;
                  }

                  return var11;
               }
            }
         }
      } else {
         return false;
      }
   }
}
