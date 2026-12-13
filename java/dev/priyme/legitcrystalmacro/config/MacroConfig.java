package dev.priyme.legitcrystalmacro.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.priyme.legitcrystalmacro.LegitCrystalMacroClient;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.CRC32;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

public final class MacroConfig {
   private static final int MAX_DELAY_TICKS = 20;
   private static final int MIN_HOTBAR_SLOT = 1;
   private static final int MAX_HOTBAR_SLOT = 9;
   private static final int MIN_RANDOMIZATION_RANGE = 1;
   private static final int MAX_RANDOMIZATION_RANGE = 5;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final ExecutorService CONFIG_IO = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "CPvP-Config-IO");
      var1.setDaemon(true);
      return var1;
   });
   public boolean crystalEnabled = false;
   public boolean crystalMacroEnabled = false;
   public int crystalActivateKey = 1;
   public int crystalKeyMode = 0;
   public int crystalPlaceDelay = 0;
   public int crystalRoofDelayMs = 125;
   public int crystalBreakDelay = 0;
   public boolean crystalZeroDelay = true;
   public int crystalMinCps = 15;
   public int crystalMaxCps = 25;
   public boolean crystalStopOnKill = true;
   public int crystalStopTime = 3;
   public int crystalStopRange = 18;
   public boolean crystalPlaceObsidian = false;
   public int crystalObsidianSwitchDelay = 0;
   public double crystalObsidianCooldown = 1.0;
   public boolean crystalPlaceObsidianIfMissing = true;
   public boolean crystalTweaksEnabled = false;
   public boolean crystalTweaksZeroDelay = true;
   public boolean anchorEnabled = false;
   public boolean anchorMacroEnabled = false;
   public int anchorActivateKey = 1;
   public int anchorKeyMode = 0;
   public int anchorCharges = 1;
   public int anchorExplodeWith = 0;
   public int anchorSwapDelay = 0;
   public int anchorChargeDelay = 0;
   public int anchorExplodeDelay = 0;
   public int anchorExplodeSlot = 0;
   public boolean anchorOnlyCharge = false;
   public boolean anchorOwnAnchors = true;
   public boolean anchorSwitchBack = true;
   public boolean anchorLootProtect = false;
   public boolean anchorWhileUse = false;
   public int anchorTotemSlot = 1;
   public boolean safeAnchorEnabled = false;
   public boolean safeAnchorAutoTarget = false;
   public int safeAnchorTargetMode = 0;
   public double safeAnchorTargetRange = 8.0;
   public double safeAnchorFov = 180.0;
   public double safeAnchorChance = 100.0;
   public int safeAnchorRotationMode = 0;
   public double safeAnchorStrength = 72.0;
   public boolean safeAnchorRaycast = true;
   public boolean safeAnchorChargeGlowstone = true;
   public int safeAnchorCharges = 1;
   public boolean safeAnchorAutoExplode = true;
   public boolean safeAnchorExplodeUnsafe = true;
   public boolean safeAnchorEnforceMinDamage = false;
   public double safeAnchorMinDamage = 6.0;
   public int safeAnchorSafeBlock = 0;
   public int safeAnchorSafetyPlacement = 0;
   public int safeAnchorSwapDelayMin = 0;
   public int safeAnchorSwapDelayMax = 0;
   public int safeAnchorPlaceDelayMin = 0;
   public int safeAnchorPlaceDelayMax = 0;
   public boolean safeAnchorSwitchBack = true;
   public boolean safeAnchorAutoPearl = false;
   public int safeAnchorPearlChance = 100;
   public boolean doubleAnchorEnabled = false;
   public int doubleAnchorActivateKey = -2;
   public int doubleAnchorSwitchDelay = 0;
   public int doubleAnchorTotemSlot = 1;
   public boolean hoverTotemEnabled = false;
   public int hoverTotemTickDelay = 0;
   public int hoverTotemDelayMs = 0;
   public boolean hoverTotemHotbar = true;
   public int hoverTotemHotbarSlot = 1;
   public int hoverTotemTargetMask = -1;
   public boolean hoverTotemAutoSwitch = false;
   public boolean hoverTotemAutoInvOpen = false;
   public boolean hoverTotemPopRefill = true;
   public int hoverTotemHealth = 8;
   public boolean shieldBreakerEnabled = false;
   public boolean shieldBreakerAutoActivate = true;
   public int shieldBreakerAxeSlot = 1;
   public int shieldBreakerReturnSlot = 1;
   public boolean shieldBreakerAutoSwapBack = true;
   public int shieldBreakerAxeSwitchDelay = 0;
   public int shieldBreakerAttackDelay = 0;
   public int shieldBreakerWeaponSwitchDelay = 0;
   public int shieldBreakerKillDelay = 1;
   public int shieldBreakerCycleCooldown = 4;
   public boolean shieldBreakerOnlyPlayers = true;
   public boolean shieldBreakerKillSwitch = true;
   public boolean shieldBreakerFacingCone = true;
   public boolean lungeMacroEnabled = false;
   public int lungeMacroKey = -1;
   public boolean lungeContinuous = false;
   public int lungeContinuousDelay = 450;
   public boolean lungeSwapBack = true;
   public int lungeSwapBackDelay = 1;
   public boolean lungeRandomize = false;
   public boolean keyPearlEnabled = false;
   public int keyPearlKey = 82;
   public int keyPearlDelay = 400;
   public boolean keyPearlSwitchBack = true;
   public boolean fastXpEnabled = false;
   public int fastXpDelay = 1;
   public int fastXpSwitchDelay = 55;
   public boolean swordPlaceObsidianEnabled = false;
   public boolean sTabSprintResetEnabled = false;
   public boolean crystalSprintReset = true;
   public boolean autoObsidianEnabled = false;
   public boolean autoObsidianFeetTrap = true;
   public boolean autoObsidianBaseRepair = true;
   public boolean aimAssistEnabled = false;
   public int aimAssistTargetMode = 0;
   public double aimAssistRange = 6.0;
   public double aimAssistFov = 15.0;
   public double aimAssistSmoothingSpeed = 0.5;
   public double aimAssistTrackingScale = 1.0;
   public double aimAssistPitchWeight = 1.0;
   public double aimAssistDeadzone = 0.1;
   public double aimAssistMicroAdjustment = 0.1;
   public boolean aimAssistOnlyWhileMoving = false;
   public boolean antiTrapEnabled = false;
   public boolean antiTrapHead = true;
   public boolean antiTrapFeet = true;
   public int antiTrapBreakDelay = 50;
   public boolean elytraSwapEnabled = false;
   public int elytraSwapMode = 0;
   public int elytraSwapKey = 73;
   public int elytraSwapEquipDelay = 1;
   public boolean elytraSwapRestoreSlot = true;
   public int elytraSwapFallDistance = 3;
   public boolean elytraSwapAutoSwapBack = true;
   public boolean triggerBotEnabled = false;
   public int triggerBotDelay = 0;
   public int triggerBotRandomDelay = 50;
   public boolean triggerBotCritOnly = false;
   public boolean triggerBotSwords = true;
   public boolean triggerBotAxes = true;
   public int triggerBotMinCps = 8;
   public int triggerBotMaxCps = 12;
   public float triggerBotCooldownThreshold = 1.0F;
   public boolean triggerBotWeaponsOnly = true;
   public int triggerBotHitChance = 100;
   public double triggerBotReach = 3.0;
   public boolean triggerBotPlayersOnly = true;
   public int triggerBotHitSelectMode = 0;
   public boolean triggerBotCounterHit = true;
   public int triggerBotReactionTimeMs = 0;
   public boolean triggerBotNonWeaponDelay = false;
   public int triggerBotNonWeaponDelayMs = 100;
   public boolean cobwebPlaceEnabled = false;
   public int cobwebPlaceKey = -1;
   public int cobwebPlaceDelay = 200;
   public int cobwebReturnSlot = 0;
   public boolean hitWebOnlyFacing = true;
   public boolean cobwebSwordRightClick = true;
   public boolean tapResetEnabled = false;
   public boolean tapResetSTap = true;
   public boolean tapResetWTap = false;
   public int tapResetDuration = 100;
   public boolean capesOrbitEnabled = false;
   public int orbitSpeed = 5;
   public int orbitRadius = 2;
   public int orbitCount = 4;
   public boolean customCrosshairEnabled = false;
   public int crosshairStyle = 0;
   public int crosshairSize = 6;
   public int crosshairGap = 3;
   public int crosshairColor = -16711936;
   public float modernGuiScale = 0.8F;
   public boolean modernGuiAnimations = true;
   public boolean randomizeDelays = false;
   public int randomizationRange = 1;
   public boolean humanizerGaussian = true;
   public boolean sattelaPearlCatchEnabled = false;
   public boolean sattelaPearlCatchUseKeybind = false;
   public int sattelaPearlCatchKey = -1;
   public int sattelaPearlCatchDelay = 50;
   public double pearlCatchSearchRange = 32.0;
   public boolean pearlCatchHealthCheck = false;
   public boolean pearlCatchRestoreRotation = true;
   public boolean pearlCatchFarCatch = true;
   public boolean sattelaStunSlamEnabled = false;
   public boolean sattelaStunSlamAuto = true;
   public boolean sattelaStunSlamUseKeybind = false;
   public int sattelaStunSlamKey = -1;
   public int sattelaStunSlamDelay = 55;
   public double sattelaStunSlamReach = 4.2;
   public boolean sattelaStunSlamShieldOnly = false;
   public boolean sattelaStunSlamAutoReturn = true;
   public boolean sattelaBreachSwapEnabled = false;
   public boolean sattelaBreachSwapUseKeybind = false;
   public int sattelaBreachSwapKey = -1;
   public int sattelaBreachSwapDelay = 50;
   public boolean maceSwapEnabled = false;
   public int maceSwapKey = -1;
   public boolean maceSwapAuto = true;
   public double maceSwapMinFallDistance = 1.0;
   public double maceSwapReach = 4.2;
   public int maceSwapSwitchDelay = 50;
   public boolean maceSwapSwitchBack = true;
   public boolean maceSwapBreachPriority = true;
   public boolean maceSwapStunSlam = true;
   public boolean maceSwapTriggerBot = false;
   public double maceSwapTriggerMinSpeed = 15.0;
   public boolean maceSwapAnyEntity = false;
   public boolean windChargeHitEnabled = false;
   public int windChargeHitKey = 82;
   public int windChargeHitTurnSpeed = 2000;
   public int windChargeHitFov = 180;
   public boolean autoMaceEnabled = false;
   public double autoMaceMinFallDistance = 1.5;
   public double autoMaceReach = 4.2;
   public double autoMaceFov = 360.0;
   public int autoMaceCooldown = 200;
   public float autoMaceCooldownThreshold = 0.9F;
   public int autoMaceSwitchDelay = 50;
   public boolean autoMaceSwitchBack = true;
   public boolean autoMaceIgnoreElytra = true;
   public boolean autoMaceAimSteadier = true;
   public boolean autoMaceConnectWhileMoving = true;
   public boolean autoMaceStunSlam = false;
   public int autoMaceAimShake = 20;
   public int stunSlamMode = 1;
   public boolean shieldPopperEnabled = false;
   public int shieldPopperPopMode = 0;
   public int shieldPopperHitsMode = 0;
   public int shieldPopperFixedHits = 20;
   public int shieldPopperMaxHits = 180;
   public int shieldPopperExtraHits = 4;
   public double shieldPopperMinFallDistance = 1.5;
   public boolean shieldPopperAutoMace = true;
   public boolean shieldPopperMaceSwap = true;
   public boolean shieldPopperTriggerBot = true;
   public boolean shieldPopperManual = true;
   public boolean shieldPopperSwapToMace = true;
   public boolean shieldPopperOnlyBlocking = true;
   public boolean spearReachEnabled = false;
   public int spearReachKey = -1;
   public boolean spearReachAuto = true;
   public double spearReachDistance = 4.2;
   public int spearReachDistanceMode = 0;
   public int spearReachDelay = 50;
   public boolean spearReachSwitchBack = true;
   public boolean keyWindChargeEnabled = false;
   public int keyWindChargeKey = -1;
   public int keyWindChargeCooldown = 500;
   public int keyWindChargeJumpDelay = 50;
   public boolean keyWindChargeRestorePitch = true;
   public boolean keyWindChargeSwitchBack = true;
   public boolean perfectWindChargeEnabled = false;
   public double perfectWindChargeTriggerRange = 2.0;
   public boolean trajectoriesEnabled = false;
   public int trajectoriesMaxTicks = 120;
   public boolean trajectoriesShowLanding = true;
   public boolean trajectoriesInFlight = true;
   public int trajectoriesColor = -932919041;
   public int trajectoriesInFlightColor = -1258315696;
   public boolean noInteractEnabled = false;
   public boolean jumpResetEnabled = false;
   public int jumpResetMode = 0;
   public boolean jumpResetPlayersOnly = true;
   public boolean jumpResetFacingOnly = true;
   public int jumpResetChance = 100;
   public int jumpResetCooldown = 10;
   public boolean hoverPotionEnabled = false;
   public int hoverPotionDelay = 75;
   public boolean autoPotEnabled = false;
   public int autoPotHealthThreshold = 12;
   public boolean autoPotSpeed = false;
   public boolean autoPotFireResistance = false;
   public int autoPotCooldownTicks = 20;
   public boolean autoPotSilentPitch = false;
   public int hoverPotionTargetSlot = 2;
   public boolean noSlowEnabled = false;
   public int noSlowMode = 0;
   public boolean plateWebEnabled = false;
   public int plateWebDelay = 50;
   public int plateWebReturnSlot = 0;
   public boolean plateWebArmPlates = true;
   public boolean plateWebArmButtons = true;
   public boolean plateWebArmLevers = true;
   public boolean spearLungeEnabled = false;
   public int spearLungeKey = -1;
   public double spearLungeMinHunger = 7.0;
   public int spearLungeCooldown = 500;
   public double spearLungePower = 1.45;
   public double spearLungeUpwardPower = 0.25;
   public int aimAssistBoneMode = 0;
   public boolean aimAssistGcdSmoothing = true;
   public Map<String, Integer> moduleKeybinds = new HashMap<>();
   public boolean movementWindJumpEnabled = false;
   public int movementWindJumpReturnSlot = 1;
   public int movementWindJumpBoost = 5;
   public boolean movementAutoSprintEnabled = false;
   public boolean movementSpeedBridgeEnabled = false;
   public int movementSpeedBridgeDelay = 50;
   public boolean speedBridgeBackwardsOnly = true;
   public boolean playerPanicEnabled = false;
   public int playerPanicKey = -1;
   public int playerPanicHealth = 6;
   public boolean playerNameProtectEnabled = false;
   public String playerNameProtectFakeName = "⚡「 幽霊 」⚡";
   public String playerNameProtectOriginalName = "";
   public boolean playerPingSpoofEnabled = false;
   public boolean checkUpdates = true;
   public boolean visualsStorageEspEnabled = false;
   public boolean visualsLightEspEnabled = false;
   public boolean visualsEntityEspEnabled = false;
   public boolean autoMineEnabled = false;
   public boolean shopBuyerEnabled = false;
   public boolean treeFarmerEnabled = false;
   public boolean serverSync = true;
   public boolean targetPlayers = true;
   public boolean targetHostiles = true;
   public boolean targetPassives = false;
   public boolean targetInvisible = true;
   public boolean targetTeams = false;
   public boolean targetAntiBot = false;
   private static final AtomicInteger PENDING_WRITES = new AtomicInteger(0);
   private static volatile String lastKnownFileStamp = "";

   public static MacroConfig get() {
      return LegitCrystalMacroClient.config;
   }

   public static void setInstance(MacroConfig var0) {
      LegitCrystalMacroClient.config = var0;
   }

   public static Path configPath() {
      String var0 = System.getProperty("cpvp.configDir");
      if (var0 != null && !var0.isEmpty()) {
         return Path.of(var0, "legitcrystalmacro.json");
      } else {
         try {
            if (FabricLoader.getInstance() != null && FabricLoader.getInstance().getConfigDir() != null) {
               return FabricLoader.getInstance().getConfigDir().resolve("legitcrystalmacro.json");
            }
         } catch (Throwable var2) {
         }

         return Path.of("config", "legitcrystalmacro.json");
      }
   }

   public int getModuleKey(String var1) {
      if (this.moduleKeybinds == null) {
         this.moduleKeybinds = new HashMap<>();
      }

      if ("Pressure Web".equals(var1) && !this.moduleKeybinds.containsKey("Pressure Web") && this.moduleKeybinds.containsKey("Plate Web")) {
         return this.moduleKeybinds.get("Plate Web");
      } else {
         return "Plate Web".equals(var1) && !this.moduleKeybinds.containsKey("Plate Web")
            ? this.moduleKeybinds.getOrDefault("Pressure Web", -1)
            : this.moduleKeybinds.getOrDefault(var1, -1);
      }
   }

   public void setModuleKey(String var1, int var2) {
      if (this.moduleKeybinds == null) {
         this.moduleKeybinds = new HashMap<>();
      }

      if ("Plate Web".equals(var1)) {
         var1 = "Pressure Web";
      }

      if ("Pressure Web".equals(var1)) {
         this.moduleKeybinds.remove("Plate Web");
      }

      if (var2 < 0) {
         this.moduleKeybinds.remove(var1);
      } else {
         this.moduleKeybinds.put(var1, var2);
      }
   }

   private static String computeFileStamp(Path var0) {
      try {
         if (!Files.exists(var0)) {
            return "MISSING";
         } else {
            byte[] var1 = Files.readAllBytes(var0);
            CRC32 var2 = new CRC32();
            var2.update(var1);
            return Files.getLastModifiedTime(var0).toMillis() + ":" + var1.length + ":" + var2.getValue();
         }
      } catch (IOException var3) {
         return "ERR";
      }
   }

   public static void reloadIfExternallyModified() {
      if (PENDING_WRITES.get() <= 0) {
         Path var0 = configPath();
         String var1 = computeFileStamp(var0);
         if (!var1.equals(lastKnownFileStamp)) {
            MacroConfig var2 = load();
            LegitCrystalMacroClient.config = var2;
         }
      }
   }

   public static MacroConfig load() {
      Path var0 = configPath();
      if (!Files.exists(var0)) {
         MacroConfig var9 = new MacroConfig();
         var9.save();

         try {
            flushPendingSaves();
         } catch (IOException var6) {
         }

         lastKnownFileStamp = computeFileStamp(var0);
         return var9;
      } else {
         try {
            MacroConfig var3;
            try (BufferedReader var1 = Files.newBufferedReader(var0)) {
               MacroConfig var10 = (MacroConfig)GSON.fromJson(var1, MacroConfig.class);
               if (var10 == null) {
                  var10 = new MacroConfig();
               }

               var10.sanitize();
               lastKnownFileStamp = computeFileStamp(var0);
               var3 = var10;
            }

            return var3;
         } catch (Exception var8) {
            MacroConfig var2 = new MacroConfig();
            var2.save();

            try {
               flushPendingSaves();
            } catch (IOException var4) {
            }

            lastKnownFileStamp = computeFileStamp(var0);
            return var2;
         }
      }
   }

   public void save() {
      String var1;
      try {
         var1 = GSON.toJson(this);
      } catch (RuntimeException var3) {
         LoggerFactory.getLogger(MacroConfig.class).error("Could not serialize configuration", var3);
         return;
      }

      Path var2 = configPath();
      PENDING_WRITES.incrementAndGet();
      CompletableFuture.runAsync(() -> {
         try {
            writeAtomically(var2, var1);
         } catch (IOException var6) {
            LoggerFactory.getLogger(MacroConfig.class).error("Could not save configuration", var6);
         } finally {
            PENDING_WRITES.decrementAndGet();
         }
      }, CONFIG_IO);
   }

   private static void writeAtomically(Path var0, String var1) throws IOException {
      Path var2 = var0.toAbsolutePath();
      Files.createDirectories(var2.getParent());
      Path var3 = Files.createTempFile(var2.getParent(), var2.getFileName().toString(), ".tmp");

      try {
         Files.writeString(var3, var1);
         Files.move(var3, var2, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         lastKnownFileStamp = computeFileStamp(var2);
      } finally {
         Files.deleteIfExists(var3);
      }
   }

   public static void flushPendingSaves() throws IOException {
      awaitWrite(CONFIG_IO.submit(() -> {}));
   }

   private static void awaitWrite(Future<?> var0) throws IOException {
      boolean var1 = false;

      try {
         while (true) {
            try {
               var0.get();
               return;
            } catch (InterruptedException var9) {
               var1 = true;
            }
         }
      } catch (ExecutionException var10) {
         if (var10.getCause() instanceof IOException var3) {
            throw var3;
         } else {
            throw new IOException("Could not save configuration", var10.getCause());
         }
      } finally {
         if (var1) {
            Thread.currentThread().interrupt();
         }
      }
   }

   public void replaceAndSave(MacroConfig var1) throws IOException {
      MacroConfig var2 = (MacroConfig)GSON.fromJson(GSON.toJson(var1), MacroConfig.class);
      if (var2 == null) {
         throw new IOException("Invalid configuration");
      } else {
         var2.sanitize();
         String var3 = GSON.toJson(this);
         String var4 = GSON.toJson(var2);
         Path var5 = configPath();
         awaitWrite(CONFIG_IO.submit(() -> {
            writeAtomically(var5.resolveSibling(var5.getFileName() + ".bak"), var3);
            writeAtomically(var5, var4);
            return null;
         }));
         this.applyFrom(var2);
      }
   }

   public void copyFrom(MacroConfig var1) {
      if (var1 != null) {
         String var2 = GSON.toJson(var1);
         MacroConfig var3 = (MacroConfig)GSON.fromJson(var2, MacroConfig.class);
         if (var3 != null) {
            var3.sanitize();
            this.applyFrom(var3);
         }
      }
   }

   private void applyFrom(MacroConfig var1) {
      this.trajectoriesEnabled = var1.trajectoriesEnabled;
      this.trajectoriesMaxTicks = var1.trajectoriesMaxTicks;
      this.trajectoriesShowLanding = var1.trajectoriesShowLanding;
      this.trajectoriesInFlight = var1.trajectoriesInFlight;
      this.trajectoriesColor = var1.trajectoriesColor;
      this.trajectoriesInFlightColor = var1.trajectoriesInFlightColor;
      this.noInteractEnabled = var1.noInteractEnabled;
      this.jumpResetEnabled = var1.jumpResetEnabled;
      this.jumpResetMode = var1.jumpResetMode;
      this.jumpResetPlayersOnly = var1.jumpResetPlayersOnly;
      this.jumpResetFacingOnly = var1.jumpResetFacingOnly;
      this.jumpResetChance = var1.jumpResetChance;
      this.jumpResetCooldown = var1.jumpResetCooldown;
      this.crystalEnabled = var1.crystalEnabled;
      this.crystalMacroEnabled = var1.crystalMacroEnabled;
      this.crystalActivateKey = var1.crystalActivateKey;
      this.crystalKeyMode = var1.crystalKeyMode;
      this.crystalPlaceDelay = var1.crystalPlaceDelay;
      this.crystalRoofDelayMs = var1.crystalRoofDelayMs;
      this.crystalBreakDelay = var1.crystalBreakDelay;
      this.crystalZeroDelay = var1.crystalZeroDelay;
      this.crystalMinCps = var1.crystalMinCps;
      this.crystalMaxCps = var1.crystalMaxCps;
      this.crystalStopOnKill = var1.crystalStopOnKill;
      this.crystalStopTime = var1.crystalStopTime;
      this.crystalStopRange = var1.crystalStopRange;
      this.crystalPlaceObsidian = var1.crystalPlaceObsidian;
      this.crystalObsidianSwitchDelay = var1.crystalObsidianSwitchDelay;
      this.crystalObsidianCooldown = var1.crystalObsidianCooldown;
      this.crystalPlaceObsidianIfMissing = var1.crystalPlaceObsidianIfMissing;
      this.crystalTweaksEnabled = var1.crystalTweaksEnabled;
      this.crystalTweaksZeroDelay = var1.crystalTweaksZeroDelay;
      this.anchorEnabled = var1.anchorEnabled;
      this.anchorMacroEnabled = var1.anchorMacroEnabled;
      this.anchorActivateKey = var1.anchorActivateKey;
      this.anchorKeyMode = var1.anchorKeyMode;
      this.anchorCharges = var1.anchorCharges;
      this.anchorExplodeWith = var1.anchorExplodeWith;
      this.anchorSwapDelay = var1.anchorSwapDelay;
      this.anchorChargeDelay = var1.anchorChargeDelay;
      this.anchorExplodeDelay = var1.anchorExplodeDelay;
      this.anchorExplodeSlot = var1.anchorExplodeSlot;
      this.anchorOnlyCharge = var1.anchorOnlyCharge;
      this.anchorOwnAnchors = var1.anchorOwnAnchors;
      this.anchorSwitchBack = var1.anchorSwitchBack;
      this.anchorLootProtect = var1.anchorLootProtect;
      this.anchorWhileUse = var1.anchorWhileUse;
      this.anchorTotemSlot = var1.anchorTotemSlot;
      this.safeAnchorEnabled = var1.safeAnchorEnabled;
      this.safeAnchorAutoTarget = var1.safeAnchorAutoTarget;
      this.safeAnchorTargetMode = var1.safeAnchorTargetMode;
      this.safeAnchorTargetRange = var1.safeAnchorTargetRange;
      this.safeAnchorFov = var1.safeAnchorFov;
      this.safeAnchorChance = var1.safeAnchorChance;
      this.safeAnchorRotationMode = var1.safeAnchorRotationMode;
      this.safeAnchorStrength = var1.safeAnchorStrength;
      this.safeAnchorRaycast = var1.safeAnchorRaycast;
      this.safeAnchorChargeGlowstone = var1.safeAnchorChargeGlowstone;
      this.safeAnchorCharges = var1.safeAnchorCharges;
      this.safeAnchorAutoExplode = var1.safeAnchorAutoExplode;
      this.safeAnchorExplodeUnsafe = var1.safeAnchorExplodeUnsafe;
      this.safeAnchorEnforceMinDamage = var1.safeAnchorEnforceMinDamage;
      this.safeAnchorMinDamage = var1.safeAnchorMinDamage;
      this.safeAnchorSafeBlock = var1.safeAnchorSafeBlock;
      this.safeAnchorSafetyPlacement = var1.safeAnchorSafetyPlacement;
      this.safeAnchorSwapDelayMin = var1.safeAnchorSwapDelayMin;
      this.safeAnchorSwapDelayMax = var1.safeAnchorSwapDelayMax;
      this.safeAnchorPlaceDelayMin = var1.safeAnchorPlaceDelayMin;
      this.safeAnchorPlaceDelayMax = var1.safeAnchorPlaceDelayMax;
      this.safeAnchorSwitchBack = var1.safeAnchorSwitchBack;
      this.safeAnchorAutoPearl = var1.safeAnchorAutoPearl;
      this.safeAnchorPearlChance = var1.safeAnchorPearlChance;
      this.doubleAnchorEnabled = var1.doubleAnchorEnabled;
      this.doubleAnchorActivateKey = var1.doubleAnchorActivateKey;
      this.doubleAnchorSwitchDelay = var1.doubleAnchorSwitchDelay;
      this.doubleAnchorTotemSlot = var1.doubleAnchorTotemSlot;
      this.hoverTotemEnabled = var1.hoverTotemEnabled;
      this.hoverTotemTickDelay = var1.hoverTotemTickDelay;
      this.hoverTotemDelayMs = var1.hoverTotemDelayMs;
      this.hoverTotemHotbar = var1.hoverTotemHotbar;
      this.hoverTotemHotbarSlot = var1.hoverTotemHotbarSlot;
      this.hoverTotemTargetMask = var1.hoverTotemTargetMask;
      this.hoverTotemAutoSwitch = var1.hoverTotemAutoSwitch;
      this.hoverTotemAutoInvOpen = var1.hoverTotemAutoInvOpen;
      this.hoverTotemPopRefill = var1.hoverTotemPopRefill;
      this.hoverTotemHealth = var1.hoverTotemHealth;
      this.shieldBreakerEnabled = var1.shieldBreakerEnabled;
      this.shieldBreakerAutoActivate = var1.shieldBreakerAutoActivate;
      this.shieldBreakerAxeSlot = var1.shieldBreakerAxeSlot;
      this.shieldBreakerReturnSlot = var1.shieldBreakerReturnSlot;
      this.shieldBreakerAutoSwapBack = var1.shieldBreakerAutoSwapBack;
      this.shieldBreakerAxeSwitchDelay = var1.shieldBreakerAxeSwitchDelay;
      this.shieldBreakerAttackDelay = var1.shieldBreakerAttackDelay;
      this.shieldBreakerWeaponSwitchDelay = var1.shieldBreakerWeaponSwitchDelay;
      this.shieldBreakerKillDelay = var1.shieldBreakerKillDelay;
      this.shieldBreakerCycleCooldown = var1.shieldBreakerCycleCooldown;
      this.shieldBreakerOnlyPlayers = var1.shieldBreakerOnlyPlayers;
      this.shieldBreakerKillSwitch = var1.shieldBreakerKillSwitch;
      this.shieldBreakerFacingCone = var1.shieldBreakerFacingCone;
      this.lungeMacroEnabled = var1.lungeMacroEnabled;
      this.lungeMacroKey = var1.lungeMacroKey;
      this.lungeContinuous = var1.lungeContinuous;
      this.lungeContinuousDelay = var1.lungeContinuousDelay;
      this.lungeSwapBack = var1.lungeSwapBack;
      this.lungeSwapBackDelay = var1.lungeSwapBackDelay;
      this.lungeRandomize = var1.lungeRandomize;
      this.keyPearlEnabled = var1.keyPearlEnabled;
      this.keyPearlKey = var1.keyPearlKey;
      this.keyPearlDelay = var1.keyPearlDelay;
      this.keyPearlSwitchBack = var1.keyPearlSwitchBack;
      this.fastXpEnabled = var1.fastXpEnabled;
      this.fastXpDelay = var1.fastXpDelay;
      this.fastXpSwitchDelay = var1.fastXpSwitchDelay;
      this.swordPlaceObsidianEnabled = var1.swordPlaceObsidianEnabled;
      this.sTabSprintResetEnabled = var1.sTabSprintResetEnabled;
      this.crystalSprintReset = var1.crystalSprintReset;
      this.autoObsidianEnabled = var1.autoObsidianEnabled;
      this.autoObsidianFeetTrap = var1.autoObsidianFeetTrap;
      this.autoObsidianBaseRepair = var1.autoObsidianBaseRepair;
      this.aimAssistEnabled = var1.aimAssistEnabled;
      this.aimAssistTargetMode = var1.aimAssistTargetMode;
      this.aimAssistRange = var1.aimAssistRange;
      this.aimAssistFov = var1.aimAssistFov;
      this.aimAssistSmoothingSpeed = var1.aimAssistSmoothingSpeed;
      this.aimAssistTrackingScale = var1.aimAssistTrackingScale;
      this.aimAssistPitchWeight = var1.aimAssistPitchWeight;
      this.aimAssistDeadzone = var1.aimAssistDeadzone;
      this.aimAssistMicroAdjustment = var1.aimAssistMicroAdjustment;
      this.aimAssistOnlyWhileMoving = var1.aimAssistOnlyWhileMoving;
      this.antiTrapEnabled = var1.antiTrapEnabled;
      this.antiTrapHead = var1.antiTrapHead;
      this.antiTrapFeet = var1.antiTrapFeet;
      this.antiTrapBreakDelay = var1.antiTrapBreakDelay;
      this.elytraSwapEnabled = var1.elytraSwapEnabled;
      this.elytraSwapMode = var1.elytraSwapMode;
      this.elytraSwapKey = var1.elytraSwapKey;
      this.elytraSwapEquipDelay = var1.elytraSwapEquipDelay;
      this.elytraSwapRestoreSlot = var1.elytraSwapRestoreSlot;
      this.elytraSwapFallDistance = var1.elytraSwapFallDistance;
      this.elytraSwapAutoSwapBack = var1.elytraSwapAutoSwapBack;
      this.triggerBotEnabled = var1.triggerBotEnabled;
      this.triggerBotDelay = var1.triggerBotDelay;
      this.triggerBotRandomDelay = var1.triggerBotRandomDelay;
      this.triggerBotCritOnly = var1.triggerBotCritOnly;
      this.triggerBotSwords = var1.triggerBotSwords;
      this.triggerBotAxes = var1.triggerBotAxes;
      this.triggerBotMinCps = var1.triggerBotMinCps;
      this.triggerBotMaxCps = var1.triggerBotMaxCps;
      this.triggerBotCooldownThreshold = var1.triggerBotCooldownThreshold;
      this.triggerBotWeaponsOnly = var1.triggerBotWeaponsOnly;
      this.triggerBotHitChance = var1.triggerBotHitChance;
      this.triggerBotReach = var1.triggerBotReach;
      this.triggerBotPlayersOnly = var1.triggerBotPlayersOnly;
      this.triggerBotHitSelectMode = var1.triggerBotHitSelectMode;
      this.triggerBotCounterHit = var1.triggerBotCounterHit;
      this.triggerBotReactionTimeMs = var1.triggerBotReactionTimeMs;
      this.triggerBotNonWeaponDelay = var1.triggerBotNonWeaponDelay;
      this.triggerBotNonWeaponDelayMs = var1.triggerBotNonWeaponDelayMs;
      this.cobwebPlaceEnabled = var1.cobwebPlaceEnabled;
      this.cobwebPlaceKey = var1.cobwebPlaceKey;
      this.cobwebPlaceDelay = var1.cobwebPlaceDelay;
      this.cobwebReturnSlot = var1.cobwebReturnSlot;
      this.hitWebOnlyFacing = var1.hitWebOnlyFacing;
      this.cobwebSwordRightClick = var1.cobwebSwordRightClick;
      this.tapResetEnabled = var1.tapResetEnabled;
      this.tapResetSTap = var1.tapResetSTap;
      this.tapResetWTap = var1.tapResetWTap;
      this.tapResetDuration = var1.tapResetDuration;
      this.capesOrbitEnabled = var1.capesOrbitEnabled;
      this.orbitSpeed = var1.orbitSpeed;
      this.orbitRadius = var1.orbitRadius;
      this.orbitCount = var1.orbitCount;
      this.customCrosshairEnabled = var1.customCrosshairEnabled;
      this.crosshairStyle = var1.crosshairStyle;
      this.crosshairSize = var1.crosshairSize;
      this.crosshairGap = var1.crosshairGap;
      this.crosshairColor = var1.crosshairColor;
      this.modernGuiScale = var1.modernGuiScale;
      this.modernGuiAnimations = var1.modernGuiAnimations;
      this.randomizeDelays = var1.randomizeDelays;
      this.randomizationRange = var1.randomizationRange;
      this.humanizerGaussian = var1.humanizerGaussian;
      this.sattelaPearlCatchEnabled = var1.sattelaPearlCatchEnabled;
      this.sattelaPearlCatchUseKeybind = var1.sattelaPearlCatchUseKeybind;
      this.sattelaPearlCatchKey = var1.sattelaPearlCatchKey;
      this.sattelaPearlCatchDelay = var1.sattelaPearlCatchDelay;
      this.pearlCatchSearchRange = var1.pearlCatchSearchRange;
      this.pearlCatchHealthCheck = var1.pearlCatchHealthCheck;
      this.pearlCatchRestoreRotation = var1.pearlCatchRestoreRotation;
      this.pearlCatchFarCatch = var1.pearlCatchFarCatch;
      this.sattelaStunSlamEnabled = var1.sattelaStunSlamEnabled;
      this.sattelaStunSlamAuto = var1.sattelaStunSlamAuto;
      this.sattelaStunSlamUseKeybind = var1.sattelaStunSlamUseKeybind;
      this.sattelaStunSlamKey = var1.sattelaStunSlamKey;
      this.sattelaStunSlamDelay = var1.sattelaStunSlamDelay;
      this.sattelaStunSlamReach = var1.sattelaStunSlamReach;
      this.sattelaStunSlamShieldOnly = var1.sattelaStunSlamShieldOnly;
      this.sattelaStunSlamAutoReturn = var1.sattelaStunSlamAutoReturn;
      this.sattelaBreachSwapEnabled = var1.sattelaBreachSwapEnabled;
      this.sattelaBreachSwapUseKeybind = var1.sattelaBreachSwapUseKeybind;
      this.sattelaBreachSwapKey = var1.sattelaBreachSwapKey;
      this.sattelaBreachSwapDelay = var1.sattelaBreachSwapDelay;
      this.maceSwapEnabled = var1.maceSwapEnabled;
      this.maceSwapKey = var1.maceSwapKey;
      this.maceSwapAuto = var1.maceSwapAuto;
      this.maceSwapMinFallDistance = var1.maceSwapMinFallDistance;
      this.maceSwapReach = var1.maceSwapReach;
      this.maceSwapSwitchDelay = var1.maceSwapSwitchDelay;
      this.maceSwapSwitchBack = var1.maceSwapSwitchBack;
      this.maceSwapBreachPriority = var1.maceSwapBreachPriority;
      this.maceSwapStunSlam = var1.maceSwapStunSlam;
      this.maceSwapTriggerBot = var1.maceSwapTriggerBot;
      this.maceSwapTriggerMinSpeed = var1.maceSwapTriggerMinSpeed;
      this.maceSwapAnyEntity = var1.maceSwapAnyEntity;
      this.windChargeHitEnabled = var1.windChargeHitEnabled;
      this.windChargeHitKey = var1.windChargeHitKey;
      this.windChargeHitTurnSpeed = var1.windChargeHitTurnSpeed;
      this.windChargeHitFov = var1.windChargeHitFov;
      this.autoMaceEnabled = var1.autoMaceEnabled;
      this.autoMaceMinFallDistance = var1.autoMaceMinFallDistance;
      this.autoMaceReach = var1.autoMaceReach;
      this.autoMaceFov = var1.autoMaceFov;
      this.autoMaceCooldown = var1.autoMaceCooldown;
      this.autoMaceCooldownThreshold = var1.autoMaceCooldownThreshold;
      this.autoMaceSwitchDelay = var1.autoMaceSwitchDelay;
      this.autoMaceSwitchBack = var1.autoMaceSwitchBack;
      this.autoMaceIgnoreElytra = var1.autoMaceIgnoreElytra;
      this.autoMaceAimSteadier = var1.autoMaceAimSteadier;
      this.autoMaceConnectWhileMoving = var1.autoMaceConnectWhileMoving;
      this.autoMaceStunSlam = var1.autoMaceStunSlam;
      this.autoMaceAimShake = var1.autoMaceAimShake;
      this.stunSlamMode = var1.stunSlamMode;
      this.shieldPopperEnabled = var1.shieldPopperEnabled;
      this.shieldPopperPopMode = var1.shieldPopperPopMode;
      this.shieldPopperHitsMode = var1.shieldPopperHitsMode;
      this.shieldPopperFixedHits = var1.shieldPopperFixedHits;
      this.shieldPopperMaxHits = var1.shieldPopperMaxHits;
      this.shieldPopperExtraHits = var1.shieldPopperExtraHits;
      this.shieldPopperMinFallDistance = var1.shieldPopperMinFallDistance;
      this.shieldPopperAutoMace = var1.shieldPopperAutoMace;
      this.shieldPopperMaceSwap = var1.shieldPopperMaceSwap;
      this.shieldPopperTriggerBot = var1.shieldPopperTriggerBot;
      this.shieldPopperManual = var1.shieldPopperManual;
      this.shieldPopperSwapToMace = var1.shieldPopperSwapToMace;
      this.shieldPopperOnlyBlocking = var1.shieldPopperOnlyBlocking;
      this.spearReachEnabled = var1.spearReachEnabled;
      this.spearReachKey = var1.spearReachKey;
      this.spearReachAuto = var1.spearReachAuto;
      this.spearReachDistance = var1.spearReachDistance;
      this.spearReachDistanceMode = var1.spearReachDistanceMode;
      this.spearReachDelay = var1.spearReachDelay;
      this.spearReachSwitchBack = var1.spearReachSwitchBack;
      this.keyWindChargeEnabled = var1.keyWindChargeEnabled;
      this.keyWindChargeKey = var1.keyWindChargeKey;
      this.keyWindChargeCooldown = var1.keyWindChargeCooldown;
      this.keyWindChargeJumpDelay = var1.keyWindChargeJumpDelay;
      this.keyWindChargeRestorePitch = var1.keyWindChargeRestorePitch;
      this.keyWindChargeSwitchBack = var1.keyWindChargeSwitchBack;
      this.perfectWindChargeEnabled = var1.perfectWindChargeEnabled;
      this.perfectWindChargeTriggerRange = var1.perfectWindChargeTriggerRange;
      if (var1.moduleKeybinds != null) {
         this.moduleKeybinds = new HashMap<>(var1.moduleKeybinds);
      }

      this.movementWindJumpEnabled = var1.movementWindJumpEnabled;
      this.movementWindJumpReturnSlot = var1.movementWindJumpReturnSlot;
      this.movementWindJumpBoost = var1.movementWindJumpBoost;
      this.movementAutoSprintEnabled = var1.movementAutoSprintEnabled;
      this.movementSpeedBridgeEnabled = var1.movementSpeedBridgeEnabled;
      this.movementSpeedBridgeDelay = var1.movementSpeedBridgeDelay;
      this.speedBridgeBackwardsOnly = var1.speedBridgeBackwardsOnly;
      this.playerPanicEnabled = var1.playerPanicEnabled;
      this.playerPanicKey = var1.playerPanicKey;
      this.playerPanicHealth = var1.playerPanicHealth;
      this.playerNameProtectEnabled = var1.playerNameProtectEnabled;
      this.playerNameProtectFakeName = var1.playerNameProtectFakeName;
      this.playerNameProtectOriginalName = var1.playerNameProtectOriginalName;
      this.playerPingSpoofEnabled = var1.playerPingSpoofEnabled;
      this.checkUpdates = var1.checkUpdates;
      this.visualsStorageEspEnabled = var1.visualsStorageEspEnabled;
      this.visualsLightEspEnabled = var1.visualsLightEspEnabled;
      this.visualsEntityEspEnabled = var1.visualsEntityEspEnabled;
      this.autoMineEnabled = var1.autoMineEnabled;
      this.shopBuyerEnabled = var1.shopBuyerEnabled;
      this.treeFarmerEnabled = var1.treeFarmerEnabled;
      this.hoverPotionEnabled = var1.hoverPotionEnabled;
      this.hoverPotionDelay = var1.hoverPotionDelay;
      this.autoPotEnabled = var1.autoPotEnabled;
      this.autoPotHealthThreshold = var1.autoPotHealthThreshold;
      this.autoPotSpeed = var1.autoPotSpeed;
      this.autoPotFireResistance = var1.autoPotFireResistance;
      this.autoPotCooldownTicks = var1.autoPotCooldownTicks;
      this.autoPotSilentPitch = var1.autoPotSilentPitch;
      this.hoverPotionTargetSlot = var1.hoverPotionTargetSlot;
      this.noSlowEnabled = var1.noSlowEnabled;
      this.noSlowMode = var1.noSlowMode;
      this.plateWebEnabled = var1.plateWebEnabled;
      this.plateWebDelay = var1.plateWebDelay;
      this.plateWebReturnSlot = var1.plateWebReturnSlot;
      this.plateWebArmPlates = var1.plateWebArmPlates;
      this.plateWebArmButtons = var1.plateWebArmButtons;
      this.plateWebArmLevers = var1.plateWebArmLevers;
      this.spearLungeEnabled = var1.spearLungeEnabled;
      this.spearLungeKey = var1.spearLungeKey;
      this.spearLungeMinHunger = var1.spearLungeMinHunger;
      this.spearLungeCooldown = var1.spearLungeCooldown;
      this.spearLungePower = var1.spearLungePower;
      this.spearLungeUpwardPower = var1.spearLungeUpwardPower;
      this.aimAssistBoneMode = var1.aimAssistBoneMode;
      this.aimAssistGcdSmoothing = var1.aimAssistGcdSmoothing;
      this.serverSync = var1.serverSync;
      this.targetPlayers = var1.targetPlayers;
      this.targetHostiles = var1.targetHostiles;
      this.targetPassives = var1.targetPassives;
      this.targetInvisible = var1.targetInvisible;
      this.targetTeams = var1.targetTeams;
      this.targetAntiBot = var1.targetAntiBot;
   }

   public void resetToDefaults() {
      try {
         this.replaceAndSave(new MacroConfig());
      } catch (IOException var2) {
         throw new UncheckedIOException(var2);
      }
   }

   public int getHoverTotemTargetMask() {
      if (this.hoverTotemTargetMask != -1) {
         return this.hoverTotemTargetMask;
      } else {
         int var1 = clamp(this.hoverTotemHotbarSlot, 1, 9) - 1;
         return 512 | (this.hoverTotemHotbar ? 1 << var1 : 0);
      }
   }

   public void sanitize() {
      if (this.moduleKeybinds == null) {
         this.moduleKeybinds = new HashMap<>();
      }

      if (this.moduleKeybinds.containsKey("Plate Web")) {
         Integer var1 = this.moduleKeybinds.remove("Plate Web");
         if (var1 != null && !this.moduleKeybinds.containsKey("Pressure Web")) {
            this.moduleKeybinds.put("Pressure Web", var1);
         }
      }

      this.trajectoriesMaxTicks = clamp(this.trajectoriesMaxTicks, 30, 300);
      this.jumpResetMode = clamp(this.jumpResetMode, 0, 1);
      this.jumpResetChance = clamp(this.jumpResetChance, 0, 100);
      this.jumpResetCooldown = clamp(this.jumpResetCooldown, 0, 20);
      this.crystalPlaceDelay = clamp(this.crystalPlaceDelay, 0, 10);
      this.crystalRoofDelayMs = clamp(this.crystalRoofDelayMs, 70, 500);
      this.crystalBreakDelay = clamp(this.crystalBreakDelay, 0, 10);
      this.crystalMinCps = clamp(this.crystalMinCps, 1, 50);
      this.crystalMaxCps = clamp(this.crystalMaxCps, 1, 50);
      this.crystalStopTime = clamp(this.crystalStopTime, 0, 15);
      this.crystalStopRange = clamp(this.crystalStopRange, 4, 48);
      this.crystalObsidianSwitchDelay = clamp(this.crystalObsidianSwitchDelay, 0, 20);
      if (!Double.isFinite(this.crystalObsidianCooldown) || this.crystalObsidianCooldown < 0.0) {
         this.crystalObsidianCooldown = 0.0;
      }

      if (this.crystalObsidianCooldown > 10.0) {
         this.crystalObsidianCooldown = 10.0;
      }

      this.anchorTotemSlot = clamp(this.anchorTotemSlot, 1, 9);
      this.doubleAnchorSwitchDelay = clamp(this.doubleAnchorSwitchDelay, 0, 20);
      this.doubleAnchorTotemSlot = clamp(this.doubleAnchorTotemSlot, 1, 9);
      this.hoverTotemTickDelay = clamp(this.hoverTotemTickDelay, 0, 20);
      this.hoverTotemDelayMs = clamp(this.hoverTotemDelayMs, 0, 500);
      this.hoverTotemHotbarSlot = clamp(this.hoverTotemHotbarSlot, 1, 9);
      if (this.hoverTotemTargetMask != -1) {
         this.hoverTotemTargetMask &= 1023;
      }

      this.randomizationRange = clamp(this.randomizationRange, 1, 5);
      this.sattelaStunSlamDelay = clamp(this.sattelaStunSlamDelay, 0, 300);
      if (!Double.isFinite(this.sattelaStunSlamReach) || this.sattelaStunSlamReach < 2.0) {
         this.sattelaStunSlamReach = 2.0;
      }

      if (this.sattelaStunSlamReach > 6.0) {
         this.sattelaStunSlamReach = 6.0;
      }

      this.sattelaBreachSwapDelay = clamp(this.sattelaBreachSwapDelay, 0, 500);
      this.sattelaPearlCatchDelay = clamp(this.sattelaPearlCatchDelay, 0, 2000);
      this.shieldBreakerAxeSlot = clamp(this.shieldBreakerAxeSlot, 1, 9);
      this.shieldBreakerReturnSlot = clamp(this.shieldBreakerReturnSlot, 1, 9);
      this.shieldBreakerAxeSwitchDelay = clamp(this.shieldBreakerAxeSwitchDelay, 0, 10);
      this.shieldBreakerWeaponSwitchDelay = clamp(this.shieldBreakerWeaponSwitchDelay, 0, 10);
      this.shieldBreakerCycleCooldown = clamp(this.shieldBreakerCycleCooldown, 0, 20);
      this.cobwebPlaceDelay = clamp(this.cobwebPlaceDelay, 0, 500);
      this.cobwebReturnSlot = clamp(this.cobwebReturnSlot, 0, 9);
      this.fastXpDelay = clamp(this.fastXpDelay, 1, 4);
      this.fastXpSwitchDelay = clamp(this.fastXpSwitchDelay, 0, 300);
      this.triggerBotDelay = clamp(this.triggerBotDelay, 0, 1000);
      this.triggerBotRandomDelay = clamp(this.triggerBotRandomDelay, 0, 500);
      this.keyPearlDelay = clamp(this.keyPearlDelay, 0, 1000);
      if (!Double.isFinite(this.pearlCatchSearchRange) || this.pearlCatchSearchRange < 10.0) {
         this.pearlCatchSearchRange = 10.0;
      }

      if (this.pearlCatchSearchRange > 100.0) {
         this.pearlCatchSearchRange = 100.0;
      }

      if (!Double.isFinite(this.maceSwapMinFallDistance) || this.maceSwapMinFallDistance < 0.5) {
         this.maceSwapMinFallDistance = 0.5;
      }

      if (this.maceSwapMinFallDistance > 5.0) {
         this.maceSwapMinFallDistance = 5.0;
      }

      if (!Double.isFinite(this.autoMaceMinFallDistance) || this.autoMaceMinFallDistance < 0.5) {
         this.autoMaceMinFallDistance = 0.5;
      }

      if (this.autoMaceMinFallDistance > 5.0) {
         this.autoMaceMinFallDistance = 5.0;
      }

      this.lungeContinuousDelay = clamp(this.lungeContinuousDelay, 0, 2000);
      this.lungeSwapBackDelay = clamp(this.lungeSwapBackDelay, 0, 10);
      this.movementSpeedBridgeDelay = clamp(this.movementSpeedBridgeDelay, 10, 200);
      this.tapResetSTap = !this.tapResetWTap;
      this.tapResetDuration = clamp(this.tapResetDuration, 20, 500);
      this.aimAssistTargetMode = clamp(this.aimAssistTargetMode, 0, 2);
      this.aimAssistRange = clampDouble(this.aimAssistRange, 2.0, 12.0, 6.0);
      this.aimAssistFov = clampDouble(this.aimAssistFov, 1.0, 35.0, 15.0);
      this.aimAssistSmoothingSpeed = clampDouble(this.aimAssistSmoothingSpeed, 0.1, 1.0, 0.5);
      this.aimAssistTrackingScale = clampDouble(this.aimAssistTrackingScale, 0.5, 1.5, 1.0);
      this.aimAssistPitchWeight = clampDouble(this.aimAssistPitchWeight, 0.5, 1.5, 1.0);
      this.aimAssistDeadzone = clampDouble(this.aimAssistDeadzone, 0.0, 0.5, 0.1);
      this.aimAssistMicroAdjustment = clampDouble(this.aimAssistMicroAdjustment, 0.05, 0.6, 0.1);
      this.movementWindJumpReturnSlot = clamp(this.movementWindJumpReturnSlot, 1, 9);
      this.elytraSwapEquipDelay = clamp(this.elytraSwapEquipDelay, 0, 20);
      this.elytraSwapMode = clamp(this.elytraSwapMode, 0, 2);
      this.crystalKeyMode = clamp(this.crystalKeyMode, 0, 2);
      this.anchorKeyMode = clamp(this.anchorKeyMode, 0, 2);
      this.anchorCharges = clamp(this.anchorCharges, 1, 4);
      this.anchorExplodeWith = clamp(this.anchorExplodeWith, 0, 2);
      this.anchorSwapDelay = clamp(this.anchorSwapDelay, 0, 300);
      this.anchorChargeDelay = clamp(this.anchorChargeDelay, 0, 300);
      this.anchorExplodeDelay = clamp(this.anchorExplodeDelay, 0, 300);
      this.anchorExplodeSlot = clamp(this.anchorExplodeSlot, 0, 9);
      this.safeAnchorTargetMode = clamp(this.safeAnchorTargetMode, 0, 2);
      this.safeAnchorRotationMode = clamp(this.safeAnchorRotationMode, 0, 1);
      this.safeAnchorSafeBlock = clamp(this.safeAnchorSafeBlock, 0, 2);
      this.safeAnchorSafetyPlacement = clamp(this.safeAnchorSafetyPlacement, 0, 1);
      this.safeAnchorCharges = clamp(this.safeAnchorCharges, 1, 4);
      this.safeAnchorTargetRange = clampDouble(this.safeAnchorTargetRange, 2.0, 15.0, 8.0);
      this.safeAnchorFov = clampDouble(this.safeAnchorFov, 10.0, 180.0, 180.0);
      this.safeAnchorChance = clampDouble(this.safeAnchorChance, 0.0, 100.0, 100.0);
      this.safeAnchorStrength = clampDouble(this.safeAnchorStrength, 1.0, 100.0, 72.0);
      this.safeAnchorMinDamage = clampDouble(this.safeAnchorMinDamage, 0.5, 20.0, 6.0);
      this.safeAnchorSwapDelayMin = clamp(this.safeAnchorSwapDelayMin, 0, 300);
      this.safeAnchorSwapDelayMax = clamp(this.safeAnchorSwapDelayMax, this.safeAnchorSwapDelayMin, 300);
      this.safeAnchorPlaceDelayMin = clamp(this.safeAnchorPlaceDelayMin, 0, 500);
      this.safeAnchorPlaceDelayMax = clamp(this.safeAnchorPlaceDelayMax, this.safeAnchorPlaceDelayMin, 500);
      this.safeAnchorPearlChance = clamp(this.safeAnchorPearlChance, 0, 100);
      this.triggerBotMinCps = clamp(this.triggerBotMinCps, 1, 20);
      this.triggerBotMaxCps = clamp(this.triggerBotMaxCps, 1, 20);
      this.triggerBotCooldownThreshold = !Float.isFinite(this.triggerBotCooldownThreshold)
         ? 1.0F
         : Math.max(0.1F, Math.min(1.0F, this.triggerBotCooldownThreshold));
      this.triggerBotHitChance = clamp(this.triggerBotHitChance, 1, 100);
      this.triggerBotHitSelectMode = clamp(this.triggerBotHitSelectMode, 0, 2);
      this.triggerBotReactionTimeMs = clamp(this.triggerBotReactionTimeMs, 0, 500);
      this.triggerBotNonWeaponDelayMs = clamp(this.triggerBotNonWeaponDelayMs, 50, 1000);
      this.triggerBotReach = clampDouble(this.triggerBotReach, 1.0, 6.0, 3.0);
      this.maceSwapSwitchDelay = clamp(this.maceSwapSwitchDelay, 0, 500);
      this.maceSwapReach = clampDouble(this.maceSwapReach, 2.0, 6.0, 4.5);
      this.maceSwapTriggerMinSpeed = clampDouble(this.maceSwapTriggerMinSpeed, 1.0, 50.0, 15.0);
      this.windChargeHitTurnSpeed = clamp(this.windChargeHitTurnSpeed, 100, 5000);
      this.windChargeHitFov = clamp(this.windChargeHitFov, 10, 360);
      this.autoMaceSwitchDelay = clamp(this.autoMaceSwitchDelay, 0, 500);
      this.autoMaceCooldown = clamp(this.autoMaceCooldown, 0, 1000);
      this.autoMaceCooldownThreshold = !Float.isFinite(this.autoMaceCooldownThreshold) ? 0.9F : Math.max(0.0F, Math.min(1.0F, this.autoMaceCooldownThreshold));
      this.autoMaceReach = clampDouble(this.autoMaceReach, 2.0, 6.0, 4.5);
      this.autoMaceFov = clampDouble(this.autoMaceFov, 10.0, 360.0, 180.0);
      this.autoMaceAimShake = clamp(this.autoMaceAimShake, 0, 100);
      this.stunSlamMode = clamp(this.stunSlamMode, 0, 3);
      this.shieldPopperPopMode = clamp(this.shieldPopperPopMode, 0, 2);
      this.shieldPopperHitsMode = clamp(this.shieldPopperHitsMode, 0, 1);
      this.shieldPopperFixedHits = clamp(this.shieldPopperFixedHits, 1, 100);
      this.shieldPopperMaxHits = clamp(this.shieldPopperMaxHits, 1, 300);
      this.shieldPopperExtraHits = clamp(this.shieldPopperExtraHits, 0, 25);
      this.shieldPopperMinFallDistance = clampDouble(this.shieldPopperMinFallDistance, 1.5, 25.0, 1.5);
      if (Float.isFinite(this.modernGuiScale) && !(this.modernGuiScale <= 0.01F)) {
         if (this.modernGuiScale < 0.6F) {
            this.modernGuiScale = 0.6F;
         }

         if (this.modernGuiScale > 1.4F) {
            this.modernGuiScale = 1.4F;
         }
      } else {
         this.modernGuiScale = 0.8F;
      }

      this.spearReachDelay = clamp(this.spearReachDelay, 0, 500);
      this.spearReachDistanceMode = clamp(this.spearReachDistanceMode, 0, 2);
      this.spearReachDistance = clampDouble(this.spearReachDistance, 2.0, 7.0, 4.5);
      this.keyWindChargeCooldown = clamp(this.keyWindChargeCooldown, 0, 2000);
      this.keyWindChargeJumpDelay = clamp(this.keyWindChargeJumpDelay, 0, 500);
      this.perfectWindChargeTriggerRange = clampDouble(this.perfectWindChargeTriggerRange, 0.5, 5.0, 3.0);
      this.hoverPotionDelay = clamp(this.hoverPotionDelay, 0, 500);
      this.autoPotHealthThreshold = clamp(this.autoPotHealthThreshold, 0, 40);
      this.autoPotCooldownTicks = clamp(this.autoPotCooldownTicks, 10, 100);
      this.hoverPotionTargetSlot = clamp(this.hoverPotionTargetSlot, 1, 9);
      this.noSlowMode = clamp(this.noSlowMode, 0, 1);
      this.plateWebDelay = clamp(this.plateWebDelay, 0, 500);
      this.plateWebReturnSlot = clamp(this.plateWebReturnSlot, 0, 9);
      this.spearLungeMinHunger = clampDouble(this.spearLungeMinHunger, 0.0, 20.0, 0.0);
      this.spearLungeCooldown = clamp(this.spearLungeCooldown, 0, 2000);
      this.spearLungePower = clampDouble(this.spearLungePower, 0.1, 5.0, 1.0);
      this.spearLungeUpwardPower = clampDouble(this.spearLungeUpwardPower, 0.0, 2.0, 0.0);
      this.aimAssistBoneMode = clamp(this.aimAssistBoneMode, 0, 2);
   }

   static double clampDouble(double var0, double var2, double var4, double var6) {
      return !Double.isFinite(var0) ? var6 : Math.max(var2, Math.min(var4, var0));
   }

   static int clamp(int var0, int var1, int var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   static {
      Runtime.getRuntime().addShutdownHook(new Thread(() -> {
         try {
            flushPendingSaves();
         } catch (IOException var1) {
            LoggerFactory.getLogger(MacroConfig.class).error("Could not flush configuration", var1);
         }
      }, "CPvP-Config-Shutdown"));
   }
}
