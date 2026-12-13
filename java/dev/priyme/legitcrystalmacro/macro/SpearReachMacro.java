package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.feature.BreachSwapFeature;
import dev.priyme.legitcrystalmacro.feature.StunSlamFeature;
import dev.priyme.legitcrystalmacro.mixin.MinecraftClientAccessor;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.InventoryUtil;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import dev.priyme.legitcrystalmacro.util.TargetFilter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttackRangeComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class SpearReachMacro {
   private static boolean reaching;
   private static boolean spearEquipped;
   private static boolean swinging;
   private static int previousSlot = -1;
   private static int spearSlot = -1;
   private static int swordSlot = -1;
   private static int idleTicks;
   private static int lastAttackAge = -1;
   private static long lastAttackTime;
   private static Object lastPlayer;
   private static Object lastWorld;

   private SpearReachMacro() {
   }

   public static boolean isActive() {
      return reaching;
   }

   public static boolean isSwinging() {
      return swinging;
   }

   public static void reset() {
      reaching = false;
      spearEquipped = false;
      swinging = false;
      swordSlot = -1;
      spearSlot = -1;
      previousSlot = -1;
      idleTicks = 0;
      lastAttackAge = -1;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0.player != lastPlayer || var0.world != lastWorld) {
         reset();
         lastPlayer = var0.player;
         lastWorld = var0.world;
      }

      if (var0.player == null || var0.world == null || var0.interactionManager == null || !var0.player.isAlive() || var0.player.isSpectator()) {
         reset();
      } else if (var1 == null || !var1.spearReachEnabled || !InputUtil.isNoScreenOpen(var0) || var0.player.isUsingItem()) {
         finish(var0, var1 != null && var1.spearReachSwitchBack);
      } else if (reaching) {
         if (InventoryUtil.getSelectedSlot(var0) != spearSlot) {
            reset();
         } else if (spearEquipped) {
            ItemStack var10 = var0.player.getMainHandStack();
            boolean var11 = false;
            var11 = var10.isIn(ItemTags.SPEARS);
            if (!var11 || var0.player.age - lastAttackAge > 40) {
               finish(var0, var1.spearReachSwitchBack);
               return;
            }

            if (var0.player.age <= lastAttackAge || var0.player.getAttackCooldownProgress(0.0F) < 1.0F) {
               return;
            }

            if (findTargetInRange(var0, var1, var10) == null || !(var0 instanceof MinecraftClientAccessor var13) || !RotationUtil.beginAttack(var0)) {
               finish(var0, var1.spearReachSwitchBack);
               return;
            }

            boolean var5 = false;
            swinging = true;

            try {
               var5 = var13.invokeDoAttack();
            } finally {
               swinging = false;
            }

            if (var5) {
               spearEquipped = false;
               idleTicks = 0;
               lastAttackTime = System.currentTimeMillis();
            } else {
               finish(var0, var1.spearReachSwitchBack);
            }
         } else if (++idleTicks >= 2) {
            finish(var0, var1.spearReachSwitchBack);
         }
      } else if (!StunSlamFeature.isActive()
         && !AutoMaceMacro.isSwapping()
         && !MaceSwapMacro.isSwapActive()
         && !ShieldBreakerMacro.isActive()
         && !ShieldPopperMacro.isActive()
         && !BreachSwapFeature.isActive()
         && !LungeMacro.isLunging()) {
         int var2 = InventoryUtil.getSelectedSlot(var0);
         if (!var0.player.getMainHandStack().isIn(ItemTags.SWORDS)) {
            swordSlot = -1;
         } else if (swordSlot != var2) {
            swordSlot = var2;
         } else {
            boolean var3 = var1.spearReachAuto
               || (
                  var1.spearReachKey >= 0
                     ? InputUtil.isKeyDown(var0, var1.spearReachKey)
                     : InputUtil.isKeyDown(var0, 0) || InputUtil.isKeyBindingDown(var0, var0.options.attackKey)
               );
            if (var3 && !(var0.player.getAttackCooldownProgress(0.0F) < 1.0F)) {
               long var4 = System.currentTimeMillis();
               if (var4 < lastAttackTime || var4 - lastAttackTime >= var1.spearReachDelay) {
                  int var6 = findSpearSlot(var0);
                  if (var6 >= 0) {
                     ItemStack var7 = var0.player.getInventory().getStack(var6);
                     if (findTargetInRange(var0, var1, var7) != null && var0 instanceof MinecraftClientAccessor) {
                        previousSlot = var2;
                        spearSlot = var6;
                        idleTicks = 0;
                        lastAttackAge = var0.player.age;
                        reaching = true;
                        spearEquipped = true;
                        InventoryUtil.selectSlot(var0, var6);
                     }
                  }
               }
            }
         }
      }
   }

   private static void finish(MinecraftClient var0, boolean var1) {
      if (var1 && reaching && previousSlot >= 0 && InventoryUtil.getSelectedSlot(var0) == spearSlot) {
         InventoryUtil.selectSlot(var0, previousSlot);
      }

      reset();
   }

   public static double getDistance(PlayerEntity var0, Entity var1, int var2) {
      if (var0 == null || var1 == null) {
         return Double.MAX_VALUE;
      } else if (var2 == 0) {
         double var7 = var0.getX() - var1.getX();
         double var5 = var0.getZ() - var1.getZ();
         return Math.sqrt(var7 * var7 + var5 * var5);
      } else if (var2 == 1) {
         return var0.getEyePos().distanceTo(var1.getEyePos());
      } else {
         Vec3d var3 = var0.getEyePos();
         Box var4 = var1.getBoundingBox();
         return var3.distanceTo(
            new Vec3d(
               Math.max(var4.minX, Math.min(var3.x, var4.maxX)),
               Math.max(var4.minY, Math.min(var3.y, var4.maxY)),
               Math.max(var4.minZ, Math.min(var3.z, var4.maxZ))
            )
         );
      }
   }

   private static LivingEntity findTargetInRange(MinecraftClient var0, MacroConfig var1, ItemStack var2) {
      AttackRangeComponent var3 = (AttackRangeComponent)var2.get(DataComponentTypes.ATTACK_RANGE);
      if (var3 == null) {
         return null;
      } else if (!(
         var3.getHitResult(
               var0.player,
               1.0F,
               var1x -> var1x instanceof LivingEntity var2x && var2x.isAlive() && !var2x.isRemoved() && !var2x.isSpectator() && var1x != var0.player
            ) instanceof EntityHitResult var5
            && var5.getEntity() instanceof LivingEntity var6
      )) {
         return null;
      } else if (!TargetFilter.isValidTarget(var0, var6, var1)) {
         return null;
      } else if (!RotationUtil.canSeeEntity(var0, var6, var3.getEffectiveMaxRange(var0.player))) {
         return null;
      } else {
         return getDistance(var0.player, var6, var1.spearReachDistanceMode) <= var1.spearReachDistance ? var6 : null;
      }
   }

   private static int findSpearSlot(MinecraftClient var0) {
      for (int var1 = 0; var1 < 9; var1++) {
         if (var0.player.getInventory().getStack(var1).isIn(ItemTags.SPEARS)) {
            return var1;
         }
      }

      return -1;
   }
}
