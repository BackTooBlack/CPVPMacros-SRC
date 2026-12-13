package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.BlockUtil;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class AnchorMacro {
   private static long lastChargeTime = 0L;
   private static long lastExplodeTime = 0L;
   private static long lastSwapTime = 0L;
   private static int previousSlot = -1;
   private static int swappedSlot = -1;
   private static int pendingReleaseTicks = 0;
   private static BlockPos pendingAnchorPos = null;
   private static Object cachedPlayer = null;
   private static Object cachedWorld = null;

   private AnchorMacro() {
   }

   public static boolean isActive() {
      return previousSlot != -1 || pendingReleaseTicks > 0 || pendingAnchorPos != null;
   }

   public static void reset() {
      previousSlot = -1;
      swappedSlot = -1;
      pendingReleaseTicks = 0;
      pendingAnchorPos = null;
      lastChargeTime = 0L;
      lastExplodeTime = 0L;
      lastSwapTime = 0L;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0.player != cachedPlayer || var0.world != cachedWorld) {
         reset();
         cachedPlayer = var0.player;
         cachedWorld = var0.world;
      }

      if (var1 != null && (var1.anchorMacroEnabled || var1.anchorEnabled)) {
         if (var0.player == null || var0.world == null || var0.interactionManager == null || !var0.player.isAlive()) {
            reset();
            cachedPlayer = null;
            cachedWorld = null;
         } else if (var0.currentScreen != null) {
            switchBackIfNeeded(var0, var1);
            reset();
         } else {
            if (pendingAnchorPos != null) {
               if (var0.world.getBlockState(pendingAnchorPos).isOf(Blocks.RESPAWN_ANCHOR) && System.currentTimeMillis() - lastExplodeTime <= 400L) {
                  InputUtil.setItemUseCooldown(var0, 4);
                  return;
               }

               pendingAnchorPos = null;
            }

            if (pendingReleaseTicks > 0) {
               pendingReleaseTicks--;
               if (pendingReleaseTicks == 0 && var1.anchorSwitchBack && previousSlot != -1) {
                  if (InventoryUtil.getSelectedSlot(var0) == swappedSlot) {
                     InventoryUtil.selectSlot(var0, previousSlot);
                  }

                  previousSlot = -1;
                  swappedSlot = -1;
                  InputUtil.setItemUseCooldown(var0, 4);
                  return;
               }
            }

            boolean var2;
            if (var1.anchorKeyMode == 1) {
               var2 = var1.anchorActivateKey >= 0 && InputUtil.isKeyDown(var0, var1.anchorActivateKey);
            } else if (var1.anchorKeyMode == 2) {
               var2 = var0.options.useKey.isPressed() || var1.anchorActivateKey >= 0 && InputUtil.isKeyDown(var0, var1.anchorActivateKey);
            } else {
               var2 = var0.options.useKey.isPressed();
            }

            if (!var2) {
               if (var1.anchorSwitchBack && previousSlot != -1 && InventoryUtil.getSelectedSlot(var0) == swappedSlot) {
                  InventoryUtil.selectSlot(var0, previousSlot);
               }

               previousSlot = -1;
               swappedSlot = -1;
               pendingAnchorPos = null;
               pendingReleaseTicks = 0;
            } else if (var1.anchorWhileUse || !var0.player.isUsingItem()) {
               if (!var1.anchorLootProtect || !isLootNearby(var0, 10.0)) {
                  if (var0.crosshairTarget != null && var0.crosshairTarget.getType() == Type.BLOCK) {
                     BlockHitResult var3 = (BlockHitResult)var0.crosshairTarget;
                     BlockPos var4 = var3.getBlockPos();
                     BlockState var5 = var0.world.getBlockState(var4);
                     if (var5.isOf(Blocks.RESPAWN_ANCHOR)) {
                        long var6 = System.currentTimeMillis();
                        int var8 = (Integer)var5.get(RespawnAnchorBlock.CHARGES);
                        int var9 = var1.anchorExplodeSlot == 0 && var1.anchorExplodeWith == 1 ? 4 : Math.max(1, Math.min(4, var1.anchorCharges));
                        if (var8 < var9) {
                           if (var6 - lastExplodeTime < Math.max(100, var1.anchorExplodeDelay)) {
                              return;
                           }

                           int var10 = InventoryUtil.findItemSlot(var0, Items.GLOWSTONE);
                           if (var10 == -1) {
                              return;
                           }

                           int var11 = InventoryUtil.getSelectedSlot(var0);
                           if (var11 != var10) {
                              if (previousSlot == -1) {
                                 previousSlot = var11;
                              }

                              swappedSlot = var10;
                              InventoryUtil.selectSlot(var0, var10);
                              lastSwapTime = var6;
                              return;
                           }

                           if (var6 - lastSwapTime < var1.anchorSwapDelay) {
                              return;
                           }

                           if (var6 - lastChargeTime < var1.anchorChargeDelay) {
                              return;
                           }

                           if (!BlockUtil.chargeAnchor(var0, Hand.MAIN_HAND, var3).isAccepted()) {
                              return;
                           }

                           InputUtil.setItemUseCooldown(var0, 4);
                           lastChargeTime = var6;
                        } else {
                           if (var1.anchorOnlyCharge) {
                              return;
                           }

                           int var12 = findExplodeSlot(var0, var1, var8);
                           if (var12 == -1) {
                              var12 = InventoryUtil.getSelectedSlot(var0);
                           }

                           int var13 = InventoryUtil.getSelectedSlot(var0);
                           if (var13 != var12) {
                              if (previousSlot == -1) {
                                 previousSlot = var13;
                              }

                              swappedSlot = var12;
                              InventoryUtil.selectSlot(var0, var12);
                              lastSwapTime = var6;
                              return;
                           }

                           if (var6 - lastSwapTime < var1.anchorSwapDelay) {
                              return;
                           }

                           if (var6 - lastExplodeTime < var1.anchorExplodeDelay) {
                              return;
                           }

                           if (!BlockUtil.interactBlock(var0, Hand.MAIN_HAND, var3).isAccepted()) {
                              return;
                           }

                           lastExplodeTime = var6;
                           if (var8 >= 4 || !var0.player.getMainHandStack().isOf(Items.GLOWSTONE)) {
                              pendingAnchorPos = var4;
                              pendingReleaseTicks = 2;
                           }

                           InputUtil.setItemUseCooldown(var0, 4);
                        }
                     }
                  }
               }
            }
         }
      } else {
         switchBackIfNeeded(var0, var1);
         reset();
      }
   }

   private static int findExplodeSlot(MinecraftClient var0, MacroConfig var1, int var2) {
      int var3 = -1;
      if (var1.anchorExplodeSlot > 0 && var1.anchorExplodeSlot <= 9) {
         var3 = var1.anchorExplodeSlot - 1;
      } else if (var1.anchorExplodeWith == 0) {
         var3 = InventoryUtil.findItemSlot(var0, Items.TOTEM_OF_UNDYING);
      } else if (var1.anchorExplodeWith == 1) {
         var3 = InventoryUtil.findItemSlot(var0, Items.GLOWSTONE);
      } else if (var1.anchorExplodeWith == 2) {
         var3 = previousSlot >= 0 ? previousSlot : InventoryUtil.getSelectedSlot(var0);
      }

      if (var3 == -1 || var2 < 4 && var0.player.getInventory().getStack(var3).isOf(Items.GLOWSTONE)) {
         int var4 = findNonGlowstoneSlot(var0);
         return var4 != -1 ? var4 : InventoryUtil.getSelectedSlot(var0);
      } else {
         return var3;
      }
   }

   private static int findNonGlowstoneSlot(MinecraftClient var0) {
      if (var0.player == null) {
         return -1;
      } else {
         PlayerInventory var1 = var0.player.getInventory();

         for (int var2 = 0; var2 < 9; var2++) {
            if (!var1.getStack(var2).isOf(Items.GLOWSTONE)) {
               return var2;
            }
         }

         return -1;
      }
   }

   private static void switchBackIfNeeded(MinecraftClient var0, MacroConfig var1) {
      if (var1 != null && var1.anchorSwitchBack && previousSlot != -1 && var0.player != null && InventoryUtil.getSelectedSlot(var0) == swappedSlot) {
         InventoryUtil.selectSlot(var0, previousSlot);
      }
   }

   private static boolean isLootNearby(MinecraftClient var0, double var1) {
      if (var0.player != null && var0.world != null) {
         Box var3 = var0.player.getBoundingBox().expand(var1);
         return !var0.world.getEntitiesByClass(ItemEntity.class, var3, var0x -> CrystalMacro.isLootItem(var0x.getStack())).isEmpty();
      } else {
         return false;
      }
   }
}
