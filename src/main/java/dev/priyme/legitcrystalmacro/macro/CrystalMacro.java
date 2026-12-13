package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.BlockUtil;
import dev.priyme.legitcrystalmacro.util.DelayUtil;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import dev.priyme.legitcrystalmacro.util.TargetFilter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class CrystalMacro {
   private static final double defaultRadius = 10.0;
   private static final Random random = new Random();
   private static int placeCooldown;
   private static int breakCooldown;
   private static int obsidianSwitchDelay;
   private static int obsidianCooldown;
   private static long tickCounter;
   private static boolean awaitingObsidianPlace;
   private static BlockHitResult pendingObsidianHit;
   private static int obsidianSlot;
   private static BlockPos pendingCrystalPos;
   private static int crystalPlaceExpiryAge;
   private static boolean inputDelayed;
   private static int lastDelayedPlaceAge = -1;
   private static long nextPlaceNanos;
   private static Object cachedPlayer;
   private static Object cachedWorld;
   private static boolean attackKeyHeld;
   private static long stopUntilTime;
   private static final Set<Integer> killedEntityIds = new HashSet<>();
   private static final Map<BlockPos, Long> pendingCrystalSpawns = new HashMap<>();

   private CrystalMacro() {
   }

   public static void reset() {
      placeCooldown = 0;
      breakCooldown = 0;
      obsidianSwitchDelay = 0;
      obsidianCooldown = 0;
      tickCounter = 0L;
      awaitingObsidianPlace = false;
      pendingObsidianHit = null;
      attackKeyHeld = false;
      stopUntilTime = 0L;
      killedEntityIds.clear();
      pendingCrystalSpawns.clear();
      pendingCrystalPos = null;
      lastDelayedPlaceAge = -1;
      nextPlaceNanos = System.nanoTime();
      cachedPlayer = null;
      cachedWorld = null;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0.player != cachedPlayer || var0.world != cachedWorld) {
         reset();
         cachedPlayer = var0.player;
         cachedWorld = var0.world;
      }

      if (var1 != null && (var1.crystalMacroEnabled || var1.crystalEnabled)) {
         if (var0.player == null || var0.world == null || var0.interactionManager == null || var0.getWindow() == null) {
            reset();
         } else if (!RotationUtil.canInteract(var0)) {
            pendingObsidianHit = null;
            pendingCrystalPos = null;
            awaitingObsidianPlace = false;
            attackKeyHeld = false;
         } else {
            decrementCooldowns();
            inputDelayed = isStandingOnObsidian(var0);
            if (var1.crystalStopOnKill) {
               checkStopOnKill(var0, var1);
               if (System.currentTimeMillis() < stopUntilTime) {
                  return;
               }
            }

            if (!var0.player.isUsingItem()) {
               boolean var2;
               if (var1.crystalKeyMode == 1) {
                  var2 = var1.crystalActivateKey >= 0 && InputUtil.isKeyDown(var0, var1.crystalActivateKey);
               } else if (var1.crystalKeyMode == 2) {
                  var2 = var0.options.useKey.isPressed() || var1.crystalActivateKey >= 0 && InputUtil.isKeyDown(var0, var1.crystalActivateKey);
               } else {
                  var2 = var0.options.useKey.isPressed();
               }

               if (!var2) {
                  pendingObsidianHit = null;
                  pendingCrystalPos = null;
                  awaitingObsidianPlace = false;
                  attackKeyHeld = false;
                  obsidianCooldown = 0;
               } else {
                  if (!attackKeyHeld) {
                     attackKeyHeld = true;
                     obsidianCooldown = 0;
                  }

                  if (awaitingObsidianPlace && obsidianSwitchDelay <= 0 && pendingObsidianHit != null) {
                     finishObsidianPlace(var0, var1);
                  } else {
                     Hand var3 = findCrystalHand(var0, var1);
                     if (pendingCrystalPos != null) {
                        if (var0.player.age <= crystalPlaceExpiryAge
                           && var3 != null
                           && BlockUtil.validateHitResult(var0, createPlacementHit(pendingCrystalPos)) != null) {
                           if (placeCrystal(var0, var1, createPlacementHit(pendingCrystalPos), var3)) {
                              pendingCrystalPos = null;
                           }

                           return;
                        }

                        pendingCrystalPos = null;
                     }

                     if (var3 == null) {
                        if (var1.crystalPlaceObsidian
                           && obsidianCooldown <= 0
                           && !awaitingObsidianPlace
                           && InventoryUtil.findItemSlot(var0, Items.END_CRYSTAL) != -1
                           && var0.crosshairTarget instanceof BlockHitResult var12) {
                           handleBlockTarget(var0, var1, var12, Hand.MAIN_HAND);
                        }
                     } else {
                        double var4 = Math.max(1.0, (double)var1.crystalMaxCps);
                        int var6;
                        if (var4 <= 20.0) {
                           int var7 = Math.max(1, (int)Math.round(20.0 / var4));
                           if (tickCounter % var7 != 0L) {
                              return;
                           }

                           var6 = 1;
                        } else {
                           double var13 = var4 / 20.0;
                           int var9 = (int)Math.floor(var13);
                           double var10 = var13 - var9;
                           var6 = var9 + (random.nextDouble() < var10 ? 1 : 0);
                        }

                        for (int var14 = 0; var14 < var6; var14++) {
                           handleCrosshair(var0, var1, var3);
                        }
                     }
                  }
               }
            }
         }
      } else {
         reset();
      }
   }

   private static void handleCrosshair(MinecraftClient var0, MacroConfig var1, Hand var2) {
      HitResult var3 = var0.crosshairTarget;
      if (var3 instanceof BlockHitResult var4) {
         handleBlockTarget(var0, var1, var4, var2);
      } else if (var3 instanceof EntityHitResult var5) {
         handleEntityTarget(var0, var1, var5);
      }
   }

   private static Hand findCrystalHand(MinecraftClient var0, MacroConfig var1) {
      if (var0.player == null) {
         return null;
      } else if (var0.player.getMainHandStack().isOf(Items.END_CRYSTAL)) {
         return Hand.MAIN_HAND;
      } else {
         return var0.player.getOffHandStack().isOf(Items.END_CRYSTAL) ? Hand.OFF_HAND : null;
      }
   }

   private static void decrementCooldowns() {
      if (placeCooldown > 0) {
         placeCooldown--;
      }

      if (breakCooldown > 0) {
         breakCooldown--;
      }

      if (obsidianSwitchDelay > 0) {
         obsidianSwitchDelay--;
      }

      if (obsidianCooldown > 0) {
         obsidianCooldown--;
      }

      tickCounter++;
   }

   private static void checkStopOnKill(MinecraftClient var0, MacroConfig var1) {
      if (var0.world != null && var0.player != null) {
         double var2 = var1.crystalStopRange;
         Box var4 = new Box(
            var0.player.getX() - var2,
            var0.player.getY() - var2,
            var0.player.getZ() - var2,
            var0.player.getX() + var2,
            var0.player.getY() + var2,
            var0.player.getZ() + var2
         );

         for (Entity var6 : var0.world.getOtherEntities(var0.player, var4)) {
            if (var6 instanceof LivingEntity var7
               && var7 != var0.player
               && TargetFilter.isValidTargetIncludingDead(var0, var7, var1)
               && (var7.isDead() || var7.getHealth() <= 0.0F)
               && killedEntityIds.add(var7.getId())) {
               stopUntilTime = Math.max(stopUntilTime, System.currentTimeMillis() + (long)(var1.crystalStopTime * 1000.0));
               break;
            }
         }

         killedEntityIds.removeIf(var1x -> var0.world.getEntityById(var1x) == null);
      }
   }

   private static void handleBlockTarget(MinecraftClient var0, MacroConfig var1, BlockHitResult var2, Hand var3) {
      if (var2.getType() == Type.BLOCK && !awaitingObsidianPlace) {
         BlockPos var4 = var2.getBlockPos();
         boolean var5 = BlockUtil.isBlockAt(var0, var4, Blocks.OBSIDIAN) || BlockUtil.isBlockAt(var0, var4, Blocks.BEDROCK);
         if (!var5) {
            if (var1.crystalPlaceObsidian && obsidianCooldown <= 0) {
               beginObsidianPlace(var0, var1, var2);
            }
         } else {
            EndCrystalEntity var6 = findCrystalAt(var0, var4);
            if (var6 != null && !hasDroppedItemsNearby(var0, var4.up())) {
               attackEntity(var0, var1, var6);
            }

            placeCrystal(var0, var1, var2, var3);
         }
      }
   }

   private static void beginObsidianPlace(MinecraftClient var0, MacroConfig var1, BlockHitResult var2) {
      if (BlockUtil.validateHitResult(var0, var2) != null) {
         int var3 = InventoryUtil.findItemSlot(var0, Items.OBSIDIAN);
         if (var3 >= 0) {
            if (InventoryUtil.getSelectedSlot(var0) != var3) {
               InventoryUtil.selectSlot(var0, var3);
            }

            awaitingObsidianPlace = true;
            pendingObsidianHit = var2;
            obsidianSlot = var3;
            obsidianSwitchDelay = DelayUtil.randomizeDelay(var1.crystalObsidianSwitchDelay, var1);
            if (obsidianSwitchDelay == 0) {
               finishObsidianPlace(var0, var1);
            }
         }
      }
   }

   private static void finishObsidianPlace(MinecraftClient var0, MacroConfig var1) {
      BlockHitResult var2 = pendingObsidianHit;
      awaitingObsidianPlace = false;
      pendingObsidianHit = null;
      if (var1.crystalPlaceObsidian && InventoryUtil.getSelectedSlot(var0) == obsidianSlot && var2 != null) {
         BlockHitResult var3 = var0.crosshairTarget instanceof BlockHitResult var4 && var4.getType() == Type.BLOCK ? var4 : null;
         BlockHitResult var9 = var3 != null && var3.getBlockPos().equals(var2.getBlockPos()) ? var3 : var2;
         BlockHitResult var10 = BlockUtil.validateHitResult(var0, var9);
         if (var10 == null) {
            var10 = BlockUtil.validateHitResult(var0, var2);
         }

         if (var10 != null && BlockUtil.canPlaceHeldBlock(var0, Hand.MAIN_HAND, var10, Blocks.OBSIDIAN)) {
            BlockPos var6 = new ItemPlacementContext(var0.player, Hand.MAIN_HAND, var0.player.getMainHandStack(), var10).getBlockPos();
            if (BlockUtil.placeBlock(var0, Hand.MAIN_HAND, var10, Blocks.OBSIDIAN).isAccepted()) {
               obsidianCooldown = (int)(var1.crystalObsidianCooldown * 20.0);
               int var7 = InventoryUtil.findItemSlot(var0, Items.END_CRYSTAL);
               if (var7 >= 0 && InventoryUtil.getSelectedSlot(var0) != var7) {
                  InventoryUtil.selectSlot(var0, var7);
               }

               pendingCrystalPos = var6;
               crystalPlaceExpiryAge = var0.player.age + 20;
               BlockHitResult var8 = createPlacementHit(pendingCrystalPos);
               if (placeCrystal(var0, var1, var8, findCrystalHand(var0, var1))) {
                  pendingCrystalPos = null;
               }
            }
         }
      }
   }

   private static BlockHitResult createPlacementHit(BlockPos var0) {
      return new BlockHitResult(new Vec3d(var0.getX() + 0.5, var0.getY() + 1.0, var0.getZ() + 0.5), Direction.UP, var0, false);
   }

   private static void handleEntityTarget(MinecraftClient var0, MacroConfig var1, EntityHitResult var2) {
      Entity var3 = var2.getEntity();
      if (var3 instanceof EndCrystalEntity || var3.getType() == EntityType.SLIME) {
         if (!hasDroppedItemsNearby(var0, var3.getBlockPos())) {
            attackEntity(var0, var1, var3);
         }
      }
   }

   private static void attackEntity(MinecraftClient var0, MacroConfig var1, Entity var2) {
      if (breakCooldown <= 0 && RotationUtil.attackEntityOnce(var0, var2, Double.MAX_VALUE)) {
         breakCooldown = DelayUtil.randomizeDelay(var1.crystalBreakDelay, var1);
      }
   }

   private static boolean placeCrystal(MinecraftClient var0, MacroConfig var1, BlockHitResult var2, Hand var3) {
      if (var3 != null && var0.player.getStackInHand(var3).isOf(Items.END_CRYSTAL) && placeCooldown <= 0 && isPlaceReady(var0)) {
         BlockPos var4 = var2.getBlockPos();
         if ((BlockUtil.isBlockAt(var0, var4, Blocks.OBSIDIAN) || BlockUtil.isBlockAt(var0, var4, Blocks.BEDROCK))
            && canPlaceCrystalAt(var0, var4)
            && !hasDroppedItemsNearby(var0, var4.up())) {
            BlockHitResult var5 = BlockUtil.validateHitResult(var0, var2);
            if (var5 == null) {
               return false;
            } else {
               applyPlaceDelay(var0, var1);
               if (!BlockUtil.interactBlock(var0, var3, var5).isAccepted()) {
                  return false;
               } else {
                  pendingCrystalSpawns.put(var4.up(), System.currentTimeMillis() + 1000L);
                  if (!inputDelayed) {
                     InputUtil.setItemUseCooldown(var0, 0);
                  }

                  placeCooldown = DelayUtil.randomizeDelay(var1.crystalPlaceDelay, var1);
                  return true;
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isPlaceReady(MinecraftClient var0) {
      return !inputDelayed || lastDelayedPlaceAge != var0.player.age && System.nanoTime() - nextPlaceNanos >= 0L;
   }

   private static void applyPlaceDelay(MinecraftClient var0, MacroConfig var1) {
      lastDelayedPlaceAge = var0.player.age;
      if (inputDelayed) {
         int var2 = Math.max(70, Math.min(500, var1.crystalRoofDelayMs));
         int var3 = ThreadLocalRandom.current().nextInt(-20, 21);
         nextPlaceNanos = System.nanoTime() + (var2 + var3) * 1000000L;
         InputUtil.setItemUseCooldown(var0, Math.max(4, (var2 + var3 + 49) / 50));
      }
   }

   public static boolean isStandingOnObsidian(MinecraftClient var0) {
      if (var0.player != null && var0.world != null) {
         Box var1 = var0.player.getBoundingBox();
         BlockPos var2 = BlockPos.ofFloored(var1.minX, var1.maxY, var1.minZ);
         BlockPos var3 = BlockPos.ofFloored(var1.maxX - 1.0E-6, var1.maxY + 1.0 - 1.0E-6, var1.maxZ - 1.0E-6);

         for (BlockPos var5 : BlockPos.iterate(var2, var3)) {
            BlockState var6 = var0.world.getBlockState(var5);
            if (var6.isOf(Blocks.OBSIDIAN) || var6.isOf(Blocks.CRYING_OBSIDIAN)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static EndCrystalEntity findCrystalAt(MinecraftClient var0, BlockPos var1) {
      if (var0.world != null && var0.player != null) {
         BlockPos var2 = var1.up();
         Box var3 = new Box(var2.getX() - 0.1, var2.getY(), var2.getZ() - 0.1, var2.getX() + 1.1, var2.getY() + 2.0, var2.getZ() + 1.1);
         pendingCrystalSpawns.entrySet().removeIf(var0x -> System.currentTimeMillis() > var0x.getValue());
         EndCrystalEntity var4 = null;

         for (Entity var6 : var0.world.getOtherEntities(var0.player, var3)) {
            if (var6 instanceof EndCrystalEntity var7 && var7.isAlive() && !var7.isRemoved()) {
               if (pendingCrystalSpawns.containsKey(var2)) {
                  return var7;
               }

               if (var4 == null) {
                  var4 = var7;
               }
            }
         }

         return var4;
      } else {
         return null;
      }
   }

   private static boolean canPlaceCrystalAt(MinecraftClient var0, BlockPos var1) {
      if (var0.world == null) {
         return false;
      } else {
         BlockPos var2 = var1.up();
         if (!BlockUtil.isReplaceable(var0, var2)) {
            return false;
         } else {
            int var3 = var2.getX();
            int var4 = var2.getY();
            int var5 = var2.getZ();

            for (Entity var7 : var0.world.getOtherEntities(null, new Box(var3, var4, var5, var3 + 1.0, var4 + 2.0, var5 + 1.0))) {
               if (var7 instanceof EndCrystalEntity || var7 instanceof LivingEntity) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   private static boolean hasDroppedItemsNearby(MinecraftClient var0, BlockPos var1) {
      if (var0.world != null && var1 != null) {
         Box var2 = new Box(var1.getX() - 10.0, var1.getY() - 10.0, var1.getZ() - 10.0, var1.getX() + 10.0, var1.getY() + 10.0, var1.getZ() + 10.0);

         for (Entity var4 : var0.world.getOtherEntities(null, var2)) {
            if (var4 instanceof ItemEntity var5 && isLootItem(var5.getStack())) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isLootItem(ItemStack var0) {
      if (var0 == null || var0.isEmpty()) {
         return false;
      } else {
         return !var0.isOf(Items.ELYTRA) && !var0.isIn(ItemTags.SWORDS)
            ? var0.isIn(ItemTags.HEAD_ARMOR) || var0.isIn(ItemTags.CHEST_ARMOR) || var0.isIn(ItemTags.LEG_ARMOR) || var0.isIn(ItemTags.FOOT_ARMOR)
            : true;
      }
   }
}
