package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.feature.StunSlamFeature;
import dev.priyme.legitcrystalmacro.util.BlockUtil;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.AbstractWindChargeEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class PerfectWindChargeMacro {
   private static boolean wasKeyPressed = false;
   private static int previousSlot = -1;
   private static long lastUseTime = 0L;
   private static long actionCounter = 0L;
   private static long actionToken = 0L;
   private static PerfectWindChargeMacro.State state = PerfectWindChargeMacro.State.IDLE;
   private static float targetYaw;
   private static float lastPitch;
   private static int windChargeSlot = -1;
   private static int boostEndAge = -1;
   private static boolean jumpDetected;
   private static Object lastPlayer;
   private static Object lastWorld;
   private static int lastWindChargeId = -1;

   private PerfectWindChargeMacro() {
   }

   public static void reset() {
      actionCounter++;
      wasKeyPressed = false;
      boostEndAge = -1;
      windChargeSlot = -1;
      previousSlot = -1;
      state = PerfectWindChargeMacro.State.IDLE;
      lastWindChargeId = -1;
      jumpDetected = false;
      lastUseTime = 0L;
      actionToken = 0L;
      lastWorld = null;
      lastPlayer = null;
   }

   public static boolean isWindChargeActive(MinecraftClient var0) {
      return var0.player != null
         && var0.player == lastPlayer
         && var0.world == lastWorld
         && (state == PerfectWindChargeMacro.State.AIMING || state == PerfectWindChargeMacro.State.JUMPING || var0.player.age <= boostEndAge);
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0.player != lastPlayer || var0.world != lastWorld) {
         reset();
         lastPlayer = var0.player;
         lastWorld = var0.world;
      }

      if (var0.player != null && var1 != null) {
         if (var0.player.age <= boostEndAge) {
            if (var0.player.getVelocity().y > 0.0) {
               jumpDetected = true;
            } else if (jumpDetected) {
               boostEndAge = -1;
            }
         }

         if (var1.perfectWindChargeEnabled && RotationUtil.canInteract(var0)) {
            handleNearbyWindCharge(var0, var1);
         }

         handleKeyWindCharge(var0, var1);
      }
   }

   private static void handleKeyWindCharge(MinecraftClient var0, MacroConfig var1) {
      boolean var2 = var1.keyWindChargeKey >= 0 && InputUtil.isKeyDown(var0, var1.keyWindChargeKey);
      boolean var3 = var2 && !wasKeyPressed;
      wasKeyPressed = var2;
      boolean var4 = Math.abs(var0.player.getPitch() - lastPitch) <= 5.0F;
      if (state != PerfectWindChargeMacro.State.IDLE && (!var1.keyWindChargeEnabled || !RotationUtil.canInteract(var0) || !var4)) {
         actionCounter++;
         finishAction(var0, var1);
         state = PerfectWindChargeMacro.State.IDLE;
      }

      if (state == PerfectWindChargeMacro.State.RESTORING_PITCH) {
         boolean var8 = RotationUtil.rotateTo(var0, var0.player.getYaw(), targetYaw);
         lastPitch = var0.player.getPitch();
         if (var8) {
            state = PerfectWindChargeMacro.State.IDLE;
         }
      } else if (var1.keyWindChargeEnabled && RotationUtil.canInteract(var0)) {
         long var5 = System.currentTimeMillis();
         if (state == PerfectWindChargeMacro.State.IDLE) {
            if (!var3
               || var5 - lastUseTime < var1.keyWindChargeCooldown
               || var0.player.isUsingItem()
               || StunSlamFeature.isActive()
               || AutoMaceMacro.isSwapping()
               || MaceSwapMacro.isSwapActive()
               || ShieldBreakerMacro.isActive()
               || ShieldPopperMacro.isActive()
               || LungeMacro.isLunging()) {
               return;
            }

            windChargeSlot = InventoryUtil.findItemSlot(var0, Items.WIND_CHARGE);
            if (windChargeSlot < 0) {
               return;
            }

            previousSlot = InventoryUtil.getSelectedSlot(var0);
            targetYaw = lastPitch = var0.player.getPitch();
            actionToken = ++actionCounter;
            state = PerfectWindChargeMacro.State.AIMING;
         }

         if (state == PerfectWindChargeMacro.State.AIMING) {
            if (actionToken != actionCounter
               || InventoryUtil.getSelectedSlot(var0) != previousSlot
               || !var0.player.getInventory().getStack(windChargeSlot).isOf(Items.WIND_CHARGE)) {
               actionCounter++;
               windChargeSlot = -1;
               previousSlot = -1;
               state = var1.keyWindChargeRestorePitch ? PerfectWindChargeMacro.State.RESTORING_PITCH : PerfectWindChargeMacro.State.IDLE;
               return;
            }

            boolean var7 = RotationUtil.rotateTo(var0, var0.player.getYaw(), 90.0F);
            lastPitch = var0.player.getPitch();
            if (!var7) {
               return;
            }

            if (previousSlot != windChargeSlot) {
               InventoryUtil.selectSlot(var0, windChargeSlot);
            }

            RotationUtil.sendLookPacket(var0);
            InputUtil.setItemUseCooldown(var0, 0);
            lastUseTime = var5;
            if (BlockUtil.useItem(var0, Hand.MAIN_HAND).isAccepted()) {
               startBoost(var0);
               state = PerfectWindChargeMacro.State.JUMPING;
            } else {
               state = PerfectWindChargeMacro.State.JUMPING;
               finishAction(var0, var1);
               state = var1.keyWindChargeRestorePitch ? PerfectWindChargeMacro.State.RESTORING_PITCH : PerfectWindChargeMacro.State.IDLE;
            }
         } else if (state == PerfectWindChargeMacro.State.JUMPING) {
            if (actionToken != actionCounter) {
               finishAction(var0, var1);
               state = var1.keyWindChargeRestorePitch ? PerfectWindChargeMacro.State.RESTORING_PITCH : PerfectWindChargeMacro.State.IDLE;
               return;
            }

            if (var5 - lastUseTime >= var1.keyWindChargeJumpDelay) {
               if (var0.player.isOnGround()) {
                  var0.player.jump();
               }

               finishAction(var0, var1);
               state = var1.keyWindChargeRestorePitch ? PerfectWindChargeMacro.State.RESTORING_PITCH : PerfectWindChargeMacro.State.IDLE;
            }
         }
      }
   }

   private static void finishAction(MinecraftClient var0, MacroConfig var1) {
      actionCounter++;
      if (state == PerfectWindChargeMacro.State.JUMPING
         && var1.keyWindChargeSwitchBack
         && previousSlot >= 0
         && previousSlot != windChargeSlot
         && InventoryUtil.getSelectedSlot(var0) == windChargeSlot) {
         InventoryUtil.selectSlot(var0, previousSlot);
      }

      windChargeSlot = -1;
      previousSlot = -1;
   }

   private static void startBoost(MinecraftClient var0) {
      boostEndAge = var0.player.age + 10;
      jumpDetected = false;
   }

   private static void handleNearbyWindCharge(MinecraftClient var0, MacroConfig var1) {
      double var2 = var1.perfectWindChargeTriggerRange;
      Box var4 = var0.player.getBoundingBox().expand(var2);

      for (Entity var6 : var0.world.getOtherEntities(var0.player, var4)) {
         boolean var7 = var6 instanceof AbstractWindChargeEntity || var6.getType().toString().toLowerCase().contains("wind_charge");
         if (var7 && var6.getId() != lastWindChargeId) {
            Vec3d var8 = new Vec3d(var0.player.getX(), var0.player.getY(), var0.player.getZ());
            Vec3d var9 = new Vec3d(var6.getX(), var6.getY(), var6.getZ());
            double var10 = Math.abs(var8.y - var9.y);
            double var12 = var8.squaredDistanceTo(var9);
            if (var12 <= var2 * var2 && var10 <= 1.5 && var0.player.isOnGround()) {
               var0.player.jump();
               lastWindChargeId = var6.getId();
               startBoost(var0);
               break;
            }
         }
      }
   }

   private static enum State {
      IDLE,
      AIMING,
      JUMPING,
      RESTORING_PITCH;
   }
}
