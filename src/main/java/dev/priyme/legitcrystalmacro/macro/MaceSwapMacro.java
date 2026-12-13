package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.feature.BreachSwapFeature;
import dev.priyme.legitcrystalmacro.feature.StunSlamFeature;
import dev.priyme.legitcrystalmacro.util.FriendUtil;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.MotionTracker;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import dev.priyme.legitcrystalmacro.util.TargetFilter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;

public final class MaceSwapMacro {
   private static boolean swapActive = false;
   private static int previousSlot = -1;
   private static int maceSlot = -1;
   private static Object lastPlayer;
   private static Object lastWorld;
   private static long swapStartTime = 0L;
   private static boolean wasTriggerPressed = false;
   private static final long triggerCooldownMs = 400L;
   private static long lastTriggerTime = 0L;

   private MaceSwapMacro() {
   }

   public static void reset() {
      swapActive = false;
      previousSlot = -1;
      maceSlot = -1;
      swapStartTime = 0L;
      wasTriggerPressed = false;
      lastTriggerTime = 0L;
      lastWorld = null;
      lastPlayer = null;
   }

   public static boolean isSwapActive() {
      return swapActive;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0.player != lastPlayer || var0.world != lastWorld) {
         reset();
         lastPlayer = var0.player;
         lastWorld = var0.world;
      }

      if (var1 != null && var1.maceSwapEnabled) {
         if (var0.player == null || var0.world == null || var0.interactionManager == null) {
            reset();
         } else if (!InputUtil.isNoScreenOpen(var0)) {
            if (swapActive && var1.maceSwapSwitchBack && previousSlot != -1 && InventoryUtil.getSelectedSlot(var0) == maceSlot) {
               InventoryUtil.selectSlot(var0, previousSlot);
            }

            reset();
         } else {
            long var2 = System.currentTimeMillis();
            if (swapActive) {
               if (InventoryUtil.getSelectedSlot(var0) != maceSlot) {
                  RotationUtil.invalidateSlotCache();
                  swapActive = false;
                  maceSlot = -1;
                  previousSlot = -1;
               } else {
                  if (var2 - swapStartTime >= var1.maceSwapSwitchDelay) {
                     if (var1.maceSwapSwitchBack && previousSlot != -1 && InventoryUtil.getSelectedSlot(var0) == maceSlot) {
                        InventoryUtil.selectSlot(var0, previousSlot);
                     }

                     RotationUtil.invalidateSlotCache();
                     swapActive = false;
                     previousSlot = -1;
                     maceSlot = -1;
                  }
               }
            } else if (!RotationUtil.isGliding(var0)) {
               if (var1.maceSwapTriggerBot
                  && var2 - lastTriggerTime >= 400L
                  && RotationUtil.canInteract(var0)
                  && !var0.player.isUsingItem()
                  && !StunSlamFeature.isActive()
                  && !AutoMaceMacro.isSwapping()
                  && !ShieldBreakerMacro.isActive()
                  && !ShieldPopperMacro.isActive()
                  && !BreachSwapFeature.isActive()
                  && var0.crosshairTarget instanceof EntityHitResult var4
                  && var4.getEntity() instanceof LivingEntity var5
                  && isValidTarget(var0, var1, var5)
                  && var0.player.getVelocity().y <= 0.0
                  && var0.player.getVelocity().length() * 20.0 >= var1.maceSwapTriggerMinSpeed
                  && RotationUtil.canReachEntity(var0, var5, var1.maceSwapReach)) {
                  int var15 = findMaceSlot(var0, var1, var5);
                  if (var15 != -1) {
                     LungeMacro.swapBack(var0, var1);
                     int var17 = RotationUtil.getCachedSelectedSlot(var0);
                     int var18 = InventoryUtil.getSelectedSlot(var0);
                     if (var18 != var15) {
                        InventoryUtil.selectSlot(var0, var15);
                     }

                     boolean var19 = RotationUtil.attackEntityOnce(var0, var5, var1.maceSwapReach);
                     if (var19) {
                        RotationUtil.holdRotation(100L);
                        lastTriggerTime = var2;
                     }

                     if (var18 != var15) {
                        if (!var19) {
                           InventoryUtil.selectSlot(var0, var18);
                           RotationUtil.invalidateSlotCache();
                        } else {
                           previousSlot = var17;
                           maceSlot = var15;
                           swapActive = true;
                           swapStartTime = var2;
                        }
                     } else {
                        RotationUtil.invalidateSlotCache();
                     }

                     return;
                  }
               }

               boolean var12 = var1.maceSwapAuto
                  || var1.maceSwapKey >= 0 && InputUtil.isKeyDown(var0, var1.maceSwapKey)
                  || InputUtil.isKeyDown(var0, 0)
                  || InputUtil.isKeyBindingDown(var0, var0.options.attackKey);
               boolean var13 = var12 && !wasTriggerPressed;
               wasTriggerPressed = var12;
               boolean var16 = var1.maceSwapAuto ? var12 : var13;
               if (var16
                  && RotationUtil.canInteract(var0)
                  && !var0.player.isUsingItem()
                  && !StunSlamFeature.isActive()
                  && !AutoMaceMacro.isSwapping()
                  && !ShieldBreakerMacro.isActive()
                  && !ShieldPopperMacro.isActive()
                  && !BreachSwapFeature.isActive()
                  && (!var1.maceSwapAuto || !(var0.player.getAttackCooldownProgress(0.5F) < 1.0F))) {
                  if (!(var1.maceSwapMinFallDistance > 0.0) || !(MotionTracker.getFallDistance(var0.player.fallDistance) < var1.maceSwapMinFallDistance)) {
                     LivingEntity var7 = findTarget(var0, var1, var1.maceSwapReach);
                     if (var7 != null && var7.isAlive() && var7 != var0.player) {
                        if (!FriendUtil.isFriend(var7.getName().getString())) {
                           int var8 = findMaceSlot(var0, var1, var7);
                           if (var8 != -1) {
                              if (!ShieldPopperMacro.isPopStarted(var0, var1, var7, var1.maceSwapReach, ShieldPopperMacro.Mode.MACE_SWAP)) {
                                 if (!var1.maceSwapStunSlam || !ShieldBreakerMacro.isBlocking(var7) || !StunSlamFeature.startMaceSwap(var0, var1, var7, var8)) {
                                    LungeMacro.swapBack(var0, var1);
                                    int var9 = RotationUtil.getCachedSelectedSlot(var0);
                                    int var10 = InventoryUtil.getSelectedSlot(var0);
                                    if (var10 != var8) {
                                       InventoryUtil.selectSlot(var0, var8);
                                    }

                                    boolean var11 = RotationUtil.attackEntityOnce(var0, var7, var1.maceSwapReach);
                                    if (var11) {
                                       RotationUtil.holdRotation(100L);
                                    }

                                    if (var10 == var8) {
                                       RotationUtil.invalidateSlotCache();
                                    } else if (!var11) {
                                       InventoryUtil.selectSlot(var0, var10);
                                       RotationUtil.invalidateSlotCache();
                                    } else {
                                       previousSlot = var9;
                                       maceSlot = var8;
                                       swapActive = true;
                                       swapStartTime = var2;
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
      } else {
         if (var0.player != null
            && swapActive
            && var1 != null
            && var1.maceSwapSwitchBack
            && previousSlot != -1
            && InventoryUtil.getSelectedSlot(var0) == maceSlot) {
            InventoryUtil.selectSlot(var0, previousSlot);
         }

         reset();
      }
   }

   private static boolean isValidTarget(MinecraftClient var0, MacroConfig var1, LivingEntity var2) {
      if (var2 == null || !var2.isAlive() || var2 == var0.player) {
         return false;
      } else if (var2 instanceof ArmorStandEntity) {
         return false;
      } else {
         return var2 instanceof PlayerEntity
            ? TargetFilter.isValidTarget(var0, var2, var1)
            : var1.maceSwapAnyEntity || TargetFilter.isValidTarget(var0, var2, var1);
      }
   }

   private static LivingEntity findTarget(MinecraftClient var0, MacroConfig var1, double var2) {
      if (var0.crosshairTarget instanceof EntityHitResult var4
         && var4.getEntity() instanceof LivingEntity var5
         && TargetFilter.isValidTarget(var0, var5, var1)
         && RotationUtil.canReachEntity(var0, var5, var2)) {
         return var5;
      } else {
         double var10 = RotationUtil.clampEntityRange(var0, var2);
         Box var12 = var0.player.getBoundingBox().expand(var10);

         for (Entity var8 : var0.world.getOtherEntities(var0.player, var12)) {
            if (var8 instanceof LivingEntity var9
               && var9.isAlive()
               && var9 != var0.player
               && TargetFilter.isValidTarget(var0, var9, var1)
               && RotationUtil.canReachEntity(var0, var9, var2)) {
               return var9;
            }
         }

         return null;
      }
   }

   private static int findMaceSlot(MinecraftClient var0, MacroConfig var1, LivingEntity var2) {
      if (var0.player == null) {
         return -1;
      } else {
         int var3 = -1;
         byte var4 = -1;

         for (int var5 = 0; var5 < 9; var5++) {
            ItemStack var6 = var0.player.getInventory().getStack(var5);
            if (var6 != null && !var6.isEmpty() && isMaceItem(var6)) {
               byte var7 = 1;
               if (var1.maceSwapBreachPriority && var2 != null && hasBreachEnchant(var6)) {
                  var7 += 10;
               }

               if (hasDensityEnchant(var6)) {
                  var7 += 5;
               }

               if (var7 > var4) {
                  var4 = var7;
                  var3 = var5;
               }
            }
         }

         return var3;
      }
   }

   private static boolean isMaceItem(ItemStack var0) {
      if (var0 == null || var0.isEmpty()) {
         return false;
      } else if (var0.isOf(Items.MACE)) {
         return true;
      } else {
         String var1 = var0.getItem().toString().toLowerCase();
         return var1.contains("mace");
      }
   }

   private static boolean hasBreachEnchant(ItemStack var0) {
      try {
         ItemEnchantmentsComponent var1 = (ItemEnchantmentsComponent)var0.get(DataComponentTypes.ENCHANTMENTS);
         if (var1 == null) {
            return false;
         }

         for (RegistryEntry var3 : var1.getEnchantments()) {
            String var4 = var3.getIdAsString().toLowerCase();
            if (var4.contains("breach")) {
               return true;
            }
         }
      } catch (Throwable var5) {
      }

      return false;
   }

   private static boolean hasDensityEnchant(ItemStack var0) {
      try {
         ItemEnchantmentsComponent var1 = (ItemEnchantmentsComponent)var0.get(DataComponentTypes.ENCHANTMENTS);
         if (var1 == null) {
            return false;
         }

         for (RegistryEntry var3 : var1.getEnchantments()) {
            String var4 = var3.getIdAsString().toLowerCase();
            if (var4.contains("density")) {
               return true;
            }
         }
      } catch (Throwable var5) {
      }

      return false;
   }
}
