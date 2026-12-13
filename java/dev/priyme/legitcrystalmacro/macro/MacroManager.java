package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.combat.CombatUtil;
import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.feature.BreachSwapFeature;
import dev.priyme.legitcrystalmacro.feature.PearlCatchFeature;
import dev.priyme.legitcrystalmacro.feature.StunSlamFeature;
import dev.priyme.legitcrystalmacro.feature.WindChargeHitFeature;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.MotionTracker;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import dev.priyme.legitcrystalmacro.util.ServerSyncUtil;
import java.util.HashSet;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.MinecraftClient;

public final class MacroManager {
   private final Set<Integer> activeKeybinds = new HashSet<>();
   private static Object lastWorld = null;
   private static Object lastPlayer = null;
   private static boolean wasAlive = false;

   public static void resetAll() {
      RotationUtil.reset();
      SpeedBridgeMacro.reset();
      SafeAnchorMacro.reset();
      CombatUtil.reset();
      DoubleAnchorMacro.reset();
      AnchorMacro.reset();
      CrystalMacro.reset();
      JumpResetMacro.reset();
      SprintResetMacro.finishReset();
      MotionTracker.reset();
      HoverTotemMacro.reset();
      HoverPotionMacro.reset();
      AutoPotMacro.reset();
      PressureWebMacro.reset();
      CobwebMacro.reset();
      ShieldBreakerMacro.reset();
      AutoMaceMacro.reset();
      SpearReachMacro.reset();
      TriggerBotMacro.reset();
      PearlCatchFeature.reset();
      BreachSwapFeature.reset();
      KeyPearlMacro.reset();
      PanicMacro.reset();
      SpearLungeMacro.reset();
      LungeMacro.reset();
      StunSlamFeature.resetState();
      NoSlowMacro.reset();
      MaceSwapMacro.reset();
      WindChargeHitFeature.reset();
      ShieldPopperMacro.reset();
      PerfectWindChargeMacro.reset();
      TrajectoryPredictor.clearCache();
      FastXpMacro.reset();
      ServerSyncUtil.reset();
      InputUtil.resetKeyStates();
   }

   public static void reset() {
      resetAll();
   }

   public void resetState() {
      this.activeKeybinds.clear();
      lastWorld = null;
      lastPlayer = null;
      wasAlive = false;
      resetAll();
   }

   public static void resetForWorld(Object var0) {
      lastWorld = null;
      lastPlayer = null;
      wasAlive = false;
      resetAll();
   }

   public void tick(MinecraftClient var1, MacroConfig var2) {
      boolean var3 = var1 != null && var1.player != null && var1.player.isAlive();
      if (var1 != null && var1.player != null && var1.world != null && var1.interactionManager != null) {
         if (var1.player == lastPlayer && var1.world == lastWorld && (!wasAlive || var3)) {
            lastPlayer = var1.player;
            lastWorld = var1.world;
            wasAlive = var3;
            if (InputUtil.isNoScreenOpen(var1) && var2 != null && var2.moduleKeybinds != null) {
               this.handleModuleKeybinds(var1, var2);
            }

            MotionTracker.update(
               var1.player,
               var1.player.getY(),
               var1.player.getVelocity().y,
               var1.player.isOnGround()
                  || var1.player.getAbilities().flying
                  || var1.player.isTouchingWater()
                  || var1.player.isClimbing()
                  || var1.player.hasVehicle()
            );
            CrystalMacro.tick(var1, var2);
            AnchorMacro.tick(var1, var2);
            DoubleAnchorMacro.tick(var1, var2);
            SafeAnchorMacro.tick(var1, var2);
            HoverTotemMacro.tick(var1, var2);
            HoverPotionMacro.tick(var1, var2);
            CobwebMacro.tick(var1, var2);
            PressureWebMacro.tick(var1, var2);
            CrystalTweaks.tick(var1, var2);
            AimAssistMacro.applyAimAssist(var1, var2);
            SprintResetMacro.update(var1, var2);
            KeyPearlMacro.tick(var1, var2);
            PearlCatchFeature.tick(var1, var2);
            PerfectWindChargeMacro.tick(var1, var2);
            StunSlamFeature.tick(var1, var2);
            BreachSwapFeature.tick(var1, var2);
            MaceSwapMacro.tick(var1, var2);
            WindChargeHitFeature.tick(var1, var2);
            ShieldPopperMacro.tick(var1, var2);
            AutoMaceMacro.tick(var1, var2);
            TriggerBotMacro.tick(var1, var2);
            SpearReachMacro.tick(var1, var2);
            SpeedBridgeMacro.tick(var1, var2);
            PanicMacro.tick(var1, var2);
            FastXpMacro.tick(var1, var2);
            ShieldBreakerMacro.tick(var1, var2);
            LungeMacro.tick(var1, var2);
            SpearLungeMacro.tick(var1, var2);
            AutoPotMacro.tick(var1, var2);
            if (var2 != null
               && var2.movementAutoSprintEnabled
               && !SprintResetMacro.isActive()
               && InputUtil.isNoScreenOpen(var1)
               && !var1.player.isSpectator()
               && !var1.player.isUsingItem()
               && !var1.player.isSneaking()
               && (var1.player.isCreative() || var1.player.getHungerManager().getFoodLevel() > 6)
               && !var1.player.isSprinting()
               && var1.player.input.hasForwardMovement()) {
               var1.player.setSprinting(true);
            }
         } else {
            resetAll();
            lastPlayer = var1.player;
            lastWorld = var1.world;
            wasAlive = var3;
         }
      } else {
         lastWorld = null;
         lastPlayer = null;
         wasAlive = false;
         resetAll();
         this.activeKeybinds.clear();
      }
   }

   private void handleModuleKeybinds(MinecraftClient var1, MacroConfig var2) {
      HashSet var3 = new HashSet();

      for (int var5 : var2.moduleKeybinds.values()) {
         if (var5 >= 0 && InputUtil.isKeyDown(var1, var5)) {
            var3.add(var5);
         }
      }

      boolean var7 = false;

      for (Entry var6 : var2.moduleKeybinds.entrySet()) {
         if (var3.contains(var6.getValue()) && !this.activeKeybinds.contains(var6.getValue())) {
            toggleModule(var2, (String)var6.getKey());
            var7 = true;
         }
      }

      this.activeKeybinds.clear();
      this.activeKeybinds.addAll(var3);
      if (var7) {
         var2.save();
      }
   }

   public static void toggleModule(MacroConfig var0, String var1) {
      if (var1 != null && var0 != null) {
         switch (var1) {
            case "Update Checker":
               var0.checkUpdates = !var0.checkUpdates;
               break;
            case "Trajectories":
               var0.trajectoriesEnabled = !var0.trajectoriesEnabled;
               break;
            case "NoInteract":
               var0.noInteractEnabled = !var0.noInteractEnabled;
               break;
            case "Jump Reset":
               var0.jumpResetEnabled = !var0.jumpResetEnabled;
               break;
            case "Crystal Macro":
               var0.crystalEnabled = !var0.crystalEnabled;
               break;
            case "Anchor Macro":
               var0.anchorEnabled = !var0.anchorEnabled;
               break;
            case "Double Anchor":
               var0.doubleAnchorEnabled = !var0.doubleAnchorEnabled;
               break;
            case "Safe Anchor":
               var0.safeAnchorEnabled = !var0.safeAnchorEnabled;
               break;
            case "Hover Totem":
               var0.hoverTotemEnabled = !var0.hoverTotemEnabled;
               break;
            case "Cobweb Placer":
               var0.cobwebPlaceEnabled = !var0.cobwebPlaceEnabled;
               break;
            case "Crystal Tweaks":
               var0.crystalTweaksEnabled = !var0.crystalTweaksEnabled;
               break;
            case "STab Sprint Reset":
               var0.sTabSprintResetEnabled = !var0.sTabSprintResetEnabled;
               break;
            case "Tap Reset":
               var0.tapResetEnabled = !var0.tapResetEnabled;
               break;
            case "Aim Assist":
               var0.aimAssistEnabled = !var0.aimAssistEnabled;
               break;
            case "TriggerBot":
               var0.triggerBotEnabled = !var0.triggerBotEnabled;
               break;
            case "Key Pearl":
               var0.keyPearlEnabled = !var0.keyPearlEnabled;
               break;
            case "Pearl Catch":
               var0.sattelaPearlCatchEnabled = !var0.sattelaPearlCatchEnabled;
               break;
            case "Stun Slam":
               var0.sattelaStunSlamEnabled = !var0.sattelaStunSlamEnabled;
               break;
            case "Breach Swap":
               var0.sattelaBreachSwapEnabled = !var0.sattelaBreachSwapEnabled;
               break;
            case "Mace Swap":
               var0.maceSwapEnabled = !var0.maceSwapEnabled;
               break;
            case "Wind Charge Hit":
               var0.windChargeHitEnabled = !var0.windChargeHitEnabled;
               break;
            case "Auto Mace":
               var0.autoMaceEnabled = !var0.autoMaceEnabled;
               break;
            case "Spear Reach":
               var0.spearReachEnabled = !var0.spearReachEnabled;
               break;
            case "Key WindCharge":
               var0.keyWindChargeEnabled = !var0.keyWindChargeEnabled;
               break;
            case "Perfect Windcharge":
               var0.perfectWindChargeEnabled = !var0.perfectWindChargeEnabled;
               break;
            case "Lunge Macro":
               var0.lungeMacroEnabled = !var0.lungeMacroEnabled;
               break;
            case "Auto Sprint":
               var0.movementAutoSprintEnabled = !var0.movementAutoSprintEnabled;
               break;
            case "Speed Bridge":
               var0.movementSpeedBridgeEnabled = !var0.movementSpeedBridgeEnabled;
               break;
            case "Panic Disconnect":
               var0.playerPanicEnabled = !var0.playerPanicEnabled;
               break;
            case "Name Protect":
               var0.playerNameProtectEnabled = !var0.playerNameProtectEnabled;
               break;
            case "Fast XP":
               var0.fastXpEnabled = !var0.fastXpEnabled;
               break;
            case "Shield Breaker":
               var0.shieldBreakerEnabled = !var0.shieldBreakerEnabled;
               break;
            case "Delay Randomizer":
               var0.randomizeDelays = !var0.randomizeDelays;
               break;
            case "Hover Potion":
               var0.hoverPotionEnabled = !var0.hoverPotionEnabled;
               break;
            case "Auto Pot":
               var0.autoPotEnabled = !var0.autoPotEnabled;
               break;
            case "NoSlow":
               var0.noSlowEnabled = !var0.noSlowEnabled;
               break;
            case "Pressure Web":
            case "Plate Web":
               var0.plateWebEnabled = !var0.plateWebEnabled;
               break;
            case "Spear Lunge":
               var0.spearLungeEnabled = !var0.spearLungeEnabled;
               break;
            case "Shield Popper":
               var0.shieldPopperEnabled = !var0.shieldPopperEnabled;
         }
      }
   }
}
