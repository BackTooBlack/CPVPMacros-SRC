package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.BlockUtil;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class AutoPotMacro {
   private static final float lookDownPitch = 89.0F;
   private static AutoPotMacro.Mode mode = AutoPotMacro.Mode.IDLE;
   private static Object cachedPlayer;
   private static Object cachedWorld;
   private static int nextUseAge;
   private static int swappedSlot;
   private static float savedPitch;
   private static float lastYaw;
   private static float lastPitch;

   private AutoPotMacro() {
   }

   public static void reset() {
      mode = AutoPotMacro.Mode.IDLE;
      cachedPlayer = null;
      cachedWorld = null;
      nextUseAge = 0;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (cachedPlayer != var0.player || cachedWorld != var0.world) {
         reset();
         cachedPlayer = var0.player;
         cachedWorld = var0.world;
      }

      if (var0.player != null && var0.player.isAlive()) {
         float var2 = ((var0.player.getYaw() - lastYaw) % 360.0F + 540.0F) % 360.0F - 180.0F;
         if (mode == AutoPotMacro.Mode.IDLE || !(Math.abs(var2) > 5.0F) && !(Math.abs(var0.player.getPitch() - lastPitch) > 5.0F)) {
            if (var1 != null && var1.autoPotEnabled && RotationUtil.canInteract(var0)) {
               boolean var3 = var0.options.useKey.isPressed() || var0.options.attackKey.isPressed();
               boolean var4 = var1 != null
                  && var1.autoPotEnabled
                  && RotationUtil.canInteract(var0)
                  && var0.player.isOnGround()
                  && !var0.player.isUsingItem()
                  && !PerfectWindChargeMacro.isWindChargeActive(var0);
               if (mode == AutoPotMacro.Mode.THROWN
                  || mode == AutoPotMacro.Mode.ROTATING && (!var4 || var3 || InventoryUtil.getSelectedSlot(var0) != swappedSlot)) {
                  boolean var11 = RotationUtil.rotateTo(var0, var0.player.getYaw(), savedPitch);
                  captureRotation(var0);
                  mode = var11 ? AutoPotMacro.Mode.IDLE : AutoPotMacro.Mode.THROWN;
               } else if (var4 && !var3 && var0.player.age >= nextUseAge) {
                  int var5 = findPotionSlot(var0, var1);
                  if (var5 >= 0 && canPlacePotion(var0)) {
                     if (mode == AutoPotMacro.Mode.IDLE && var1.autoPotSilentPitch) {
                        float var12 = var0.player.getYaw();
                        float var7 = var0.player.getPitch();

                        try {
                           RotationUtil.setRotation(var0, var12, 89.0F);
                           throwPotion(var0, var1, var5);
                        } finally {
                           RotationUtil.setRotation(var0, var12, var7);
                           RotationUtil.sendLookPacket(var0);
                        }
                     } else {
                        if (mode == AutoPotMacro.Mode.IDLE) {
                           swappedSlot = InventoryUtil.getSelectedSlot(var0);
                           savedPitch = var0.player.getPitch();
                           mode = AutoPotMacro.Mode.ROTATING;
                        }

                        boolean var6 = RotationUtil.rotateTo(var0, var0.player.getYaw(), 89.0F);
                        captureRotation(var0);
                        if (var6) {
                           mode = AutoPotMacro.Mode.THROWN;
                           throwPotion(var0, var1, var5);
                        }
                     }
                  } else {
                     if (mode == AutoPotMacro.Mode.ROTATING) {
                        mode = AutoPotMacro.Mode.THROWN;
                     }
                  }
               }
            } else {
               mode = AutoPotMacro.Mode.IDLE;
            }
         } else {
            mode = AutoPotMacro.Mode.IDLE;
         }
      } else {
         reset();
      }
   }

   private static void captureRotation(MinecraftClient var0) {
      lastYaw = var0.player.getYaw();
      lastPitch = var0.player.getPitch();
   }

   private static boolean canPlacePotion(MinecraftClient var0) {
      Vec3d var1 = var0.player.getEyePos();
      Vec3d var2 = var1.add(Vec3d.fromPolar(89.0F, var0.player.getYaw()).multiply(2.5));
      BlockHitResult var3 = var0.world.raycast(new RaycastContext(var1, var2, ShapeType.COLLIDER, FluidHandling.NONE, var0.player));
      return var3.getType() == Type.BLOCK && !var3.isInsideBlock() && var3.getSide() == Direction.UP && var3.getPos().y <= var0.player.getY() + 0.25;
   }

   private static void throwPotion(MinecraftClient var0, MacroConfig var1, int var2) {
      int var3 = InventoryUtil.getSelectedSlot(var0);
      if (var3 != var2) {
         InventoryUtil.selectSlot(var0, var2);
      }

      try {
         RotationUtil.sendLookPacket(var0);
         InputUtil.setItemUseCooldown(var0, 0);
         if (BlockUtil.useItem(var0, Hand.MAIN_HAND).isAccepted()) {
            nextUseAge = var0.player.age + Math.max(10, var1.autoPotCooldownTicks);
         }
      } finally {
         if (var3 != var2 && InventoryUtil.getSelectedSlot(var0) == var2) {
            InventoryUtil.selectSlot(var0, var3);
         }
      }
   }

   private static int findPotionSlot(MinecraftClient var0, MacroConfig var1) {
      boolean var2 = var0.player.getHealth() < var1.autoPotHealthThreshold;
      boolean var3 = var1.autoPotSpeed && !var0.player.hasStatusEffect(StatusEffects.SPEED);
      boolean var4 = var1.autoPotFireResistance && !var0.player.hasStatusEffect(StatusEffects.FIRE_RESISTANCE);
      int var5 = -1;
      byte var6 = 3;

      for (int var7 = 0; var7 < 9; var7++) {
         ItemStack var8 = var0.player.getInventory().getStack(var7);
         if (var8.isOf(Items.SPLASH_POTION) && !isOnCooldown(var0, var8)) {
            PotionContentsComponent var9 = (PotionContentsComponent)var8.get(DataComponentTypes.POTION_CONTENTS);
            if (var9 != null && var9.customEffects().isEmpty()) {
               if (var2 && (var9.matches(Potions.HEALING) || var9.matches(Potions.STRONG_HEALING))) {
                  return var7;
               }

               if (!var3 || var6 <= 1 || !var9.matches(Potions.SWIFTNESS) && !var9.matches(Potions.LONG_SWIFTNESS) && !var9.matches(Potions.STRONG_SWIFTNESS)) {
                  if (var4 && var6 > 2 && (var9.matches(Potions.FIRE_RESISTANCE) || var9.matches(Potions.LONG_FIRE_RESISTANCE))) {
                     var5 = var7;
                     var6 = 2;
                  }
               } else {
                  var5 = var7;
                  var6 = 1;
               }
            }
         }
      }

      return var5;
   }

   private static boolean isOnCooldown(MinecraftClient var0, ItemStack var1) {
      return var0.player.getItemCooldownManager().isCoolingDown(var1);
   }

   private static enum Mode {
      IDLE,
      ROTATING,
      THROWN;
   }
}
