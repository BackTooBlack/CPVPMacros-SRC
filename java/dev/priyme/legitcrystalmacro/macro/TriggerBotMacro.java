package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.feature.BreachSwapFeature;
import dev.priyme.legitcrystalmacro.feature.StunSlamFeature;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.MotionTracker;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import dev.priyme.legitcrystalmacro.util.TargetFilter;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class TriggerBotMacro {
   private static final Random random = new Random();
   private static long lastAttackTime = 0L;
   private static long attackDelay = 0L;
   private static int hurtStartAge = -1;
   private static int lastHurtTime = 0;
   private static Object lastPlayer = null;
   private static Object lastWorld = null;
   private static long targetAcquiredTime = 0L;
   private static int lastTargetId = -1;
   private static long lastSeenTime = 0L;
   private static TriggerBotMacro.State state = TriggerBotMacro.State.IDLE;

   private TriggerBotMacro() {
   }

   private static void releaseUseKey(MinecraftClient var0) {
      if (state == TriggerBotMacro.State.SHIELD_DROPPED || state == TriggerBotMacro.State.POPPING) {
         state = TriggerBotMacro.State.IDLE;
         if (var0 != null && var0.options != null && InputUtil.isNoScreenOpen(var0)) {
            KeyBinding.updatePressedStates();
            var0.options.useKey.setPressed(InputUtil.isKeyBindingDown(var0, var0.options.useKey));
         }
      }
   }

   public static void reset() {
      lastAttackTime = 0L;
      attackDelay = 0L;
      hurtStartAge = -1;
      lastHurtTime = 0;
      targetAcquiredTime = 0L;
      lastTargetId = -1;
      lastSeenTime = 0L;
      state = TriggerBotMacro.State.IDLE;
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0.player != lastPlayer || var0.world != lastWorld) {
         reset();
         lastPlayer = var0.player;
         lastWorld = var0.world;
      }

      if (var1 == null || !var1.triggerBotEnabled) {
         releaseUseKey(var0);
         reset();
      } else if (var0.player != null && var0.world != null && var0.interactionManager != null) {
         if (var0.player.isDead() || var0.player.getHealth() <= 0.0F || var0.player.isSpectator()) {
            releaseUseKey(var0);
            reset();
         } else if (!InputUtil.isNoScreenOpen(var0)) {
            state = TriggerBotMacro.State.IDLE;
         } else {
            int var2 = var0.player.hurtTime;
            if (var2 > lastHurtTime && var2 >= var0.player.maxHurtTime - 1) {
               hurtStartAge = var0.player.age;
            }

            lastHurtTime = var2;
            if (var1.triggerBotWeaponsOnly && !isWeapon(var0.player.getMainHandStack())) {
               releaseUseKey(var0);
            } else if (!ShieldBreakerMacro.isActive()
               && !AutoMaceMacro.isSwapping()
               && !MaceSwapMacro.isSwapActive()
               && !ShieldPopperMacro.isActive()
               && !BreachSwapFeature.isActive()
               && !StunSlamFeature.isActive()
               && !SpearReachMacro.isActive()
               && !LungeMacro.isLunging()) {
               if (state == TriggerBotMacro.State.POPPING) {
                  releaseUseKey(var0);
               }

               if (var0.player.isUsingItem() && !var0.player.getActiveItem().isOf(Items.SHIELD)) {
                  state = TriggerBotMacro.State.IDLE;
               } else {
                  float var3 = MathHelper.clamp(var1.triggerBotCooldownThreshold, 0.1F, 1.0F);
                  if (var0.player.getAttackCooldownProgress(0.5F) < var3) {
                     releaseUseKey(var0);
                  } else if (var1.triggerBotCritOnly && !canCrit(var0.player)) {
                     releaseUseKey(var0);
                  } else {
                     double var4 = Double.isFinite(var1.triggerBotReach) ? var1.triggerBotReach : 3.0;
                     LivingEntity var6 = findTargetAtCrosshair(var0, var4);
                     if (var6 != null
                        && var6.isAlive()
                        && var6 != var0.player
                        && TargetFilter.isValidTarget(var0, var6, var1)
                        && (!var1.triggerBotPlayersOnly || var6 instanceof PlayerEntity)) {
                        long var7 = System.currentTimeMillis();
                        if (var6.getId() == lastTargetId) {
                           lastSeenTime = var7;
                        } else if (var7 - lastSeenTime > 150L) {
                           targetAcquiredTime = var7;
                           lastTargetId = var6.getId();
                           lastSeenTime = var7;
                        }

                        if (var1.triggerBotReactionTimeMs > 0 && var7 - targetAcquiredTime < var1.triggerBotReactionTimeMs) {
                           releaseUseKey(var0);
                        } else {
                           boolean var9 = var1.triggerBotCounterHit
                              && hurtStartAge >= 0
                              && var0.player.age >= hurtStartAge
                              && var0.player.age - hurtStartAge <= 10;
                           if (var1.triggerBotHitSelectMode == 1) {
                              if (var6.hurtTime > 1 && !var9) {
                                 releaseUseKey(var0);
                                 return;
                              }
                           } else if (var1.triggerBotHitSelectMode == 2) {
                              if (var6.hurtTime > 1 && !var9) {
                                 releaseUseKey(var0);
                                 return;
                              }

                              double var10 = var6.getX() - var0.player.getX();
                              double var12 = var6.getZ() - var0.player.getZ();
                              double var14 = Math.sqrt(var10 * var10 + var12 * var12);
                              Vec3d var16 = var0.player.getVelocity();
                              double var17 = (var10 * var16.x + var12 * var16.z) / Math.max(1.0E-4, var14);
                              boolean var19 = var17 > 0.005;
                              if (!var19 && !var9) {
                                 releaseUseKey(var0);
                                 return;
                              }
                           }

                           if (var7 - lastAttackTime < attackDelay) {
                              releaseUseKey(var0);
                           } else {
                              if (var1.triggerBotHitChance < 100) {
                                 int var20 = random.nextInt(100);
                                 if (var20 >= var1.triggerBotHitChance) {
                                    updateAttackDelay(var0, var1);
                                    lastAttackTime = var7;
                                    releaseUseKey(var0);
                                    return;
                                 }
                              }

                              if (var0.player.isUsingItem()) {
                                 if (var0.player.getActiveItem().isOf(Items.SHIELD) && state == TriggerBotMacro.State.IDLE) {
                                    var0.options.useKey.setPressed(false);
                                    state = TriggerBotMacro.State.SHIELD_DROPPED;
                                 }
                              } else if (ShieldPopperMacro.isPopStarted(var0, var1, var6, var4, ShieldPopperMacro.Mode.TRIGGER_BOT)) {
                                 markAttack(var0, var1);
                                 if (ShieldPopperMacro.isActive()) {
                                    if (state == TriggerBotMacro.State.SHIELD_DROPPED) {
                                       state = TriggerBotMacro.State.POPPING;
                                    }
                                 } else {
                                    releaseUseKey(var0);
                                 }
                              } else if (ShieldBreakerMacro.isBlocking(var6) && ShieldBreakerMacro.canStartBreak(var0, var6, var4)) {
                                 if (state == TriggerBotMacro.State.SHIELD_DROPPED) {
                                    state = TriggerBotMacro.State.POPPING;
                                 }
                              } else {
                                 if (RotationUtil.attackEntityOnce(var0, var6, var4)) {
                                    markAttack(var0, var1);
                                 }

                                 releaseUseKey(var0);
                              }
                           }
                        }
                     } else {
                        releaseUseKey(var0);
                     }
                  }
               }
            }
         }
      } else {
         reset();
         lastPlayer = null;
         lastWorld = null;
      }
   }

   static void markAttackNow(MacroConfig var0) {
      markAttack(null, var0);
   }

   static void markAttack(MinecraftClient var0, MacroConfig var1) {
      lastAttackTime = System.currentTimeMillis();
      hurtStartAge = -1;
      updateAttackDelay(var0, var1);
   }

   private static void updateAttackDelay(MinecraftClient var0, MacroConfig var1) {
      int var2 = Math.max(1, var1.triggerBotMinCps);
      int var3 = Math.max(var2, var1.triggerBotMaxCps);
      int var4 = var2 + random.nextInt(var3 - var2 + 1);
      attackDelay = Math.max((long)Math.max(0, var1.triggerBotDelay), 1000L / var4);
      if (var1.triggerBotRandomDelay > 0) {
         attackDelay = attackDelay + (random.nextInt(var1.triggerBotRandomDelay) - var1.triggerBotRandomDelay / 2L);
      }

      if (var1.triggerBotNonWeaponDelay && var0 != null && var0.player != null && !isWeapon(var0.player.getMainHandStack())) {
         attackDelay = Math.max(attackDelay, (long)var1.triggerBotNonWeaponDelayMs);
      }

      if (attackDelay < 10L) {
         attackDelay = 10L;
      }
   }

   private static boolean canCrit(PlayerEntity var0) {
      return var0.getAttackCooldownProgress(0.5F) > 0.9F
         && MotionTracker.getFallDistance(var0.fallDistance) > 0.0
         && !var0.isSprinting()
         && var0.getVelocity().y < 0.0
         && !var0.isOnGround()
         && !var0.isClimbing()
         && !var0.isTouchingWater()
         && !var0.hasStatusEffect(StatusEffects.BLINDNESS)
         && !var0.hasVehicle();
   }

   private static boolean isWeapon(ItemStack var0) {
      if (var0 == null || var0.isEmpty()) {
         return false;
      } else if (var0.isIn(ItemTags.SWORDS) || var0.isIn(ItemTags.AXES)) {
         return true;
      } else if (!var0.isOf(Items.MACE) && !var0.isOf(Items.TRIDENT)) {
         String var1 = var0.getItem().toString().toLowerCase();
         return var1.contains("sword")
            || var1.contains("axe") && !var1.contains("pickaxe")
            || var1.contains("mace")
            || var1.contains("trident")
            || var1.contains("spear");
      } else {
         return true;
      }
   }

   private static LivingEntity findTargetAtCrosshair(MinecraftClient var0, double var1) {
      return var0.crosshairTarget instanceof EntityHitResult var3
            && var3.getEntity() instanceof LivingEntity var4
            && RotationUtil.canReachEntity(var0, var4, var1)
         ? var4
         : null;
   }

   private static enum State {
      IDLE,
      SHIELD_DROPPED,
      POPPING;
   }
}
