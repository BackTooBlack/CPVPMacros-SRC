package dev.priyme.legitcrystalmacro.ui;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ModuleRegistry {
   private final Map<String, List<ModuleRegistry.Module>> categories = new LinkedHashMap<>();

   public ModuleRegistry() {
      this.registerModules();
   }

   public Map<String, List<ModuleRegistry.Module>> getCategories() {
      return this.categories;
   }

   private void registerModules() {
      MacroConfig var1 = MacroConfig.get();
      if (var1 != null) {
         ArrayList var2 = new ArrayList();
         ModuleRegistry.Module var3 = new ModuleRegistry.Module("Crystal Macro", "Places and breaks end crystals.", () -> var1.crystalEnabled, var1x -> {
            var1.crystalEnabled = var1x;
            var1.save();
         });
         var3.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.crystalActivateKey, var1x -> {
            var1.crystalActivateKey = (Integer)var1x;
            var1.save();
         }));
         var3.addSetting(new ModuleRegistry.Setting("Key Mode", ModuleRegistry.OptionType.MODE, () -> var1.crystalKeyMode, var1x -> {
            var1.crystalKeyMode = (Integer)var1x;
            var1.save();
         }, new String[]{"Use", "Cust", "Both"}));
         var3.addSetting(new ModuleRegistry.Setting("Crystals / Sec (CPS)", ModuleRegistry.OptionType.NUMBER, () -> var1.crystalMaxCps, var1x -> {
            var1.crystalMaxCps = (Integer)var1x;
            var1.crystalMinCps = Math.min(var1.crystalMinCps, (Integer)var1x);
            var1.save();
         }, 1, 50));
         var3.addSetting(new ModuleRegistry.Setting("Place Delay (ticks)", ModuleRegistry.OptionType.NUMBER, () -> var1.crystalPlaceDelay, var1x -> {
            var1.crystalPlaceDelay = (Integer)var1x;
            var1.save();
         }, 0, 10));
         var3.addSetting(new ModuleRegistry.Setting("Break Delay (ticks)", ModuleRegistry.OptionType.NUMBER, () -> var1.crystalBreakDelay, var1x -> {
            var1.crystalBreakDelay = (Integer)var1x;
            var1.save();
         }, 0, 10));
         var3.addSetting(new ModuleRegistry.Setting("Place Obsidian", ModuleRegistry.OptionType.BOOLEAN, () -> var1.crystalPlaceObsidian, var1x -> {
            var1.crystalPlaceObsidian = (Boolean)var1x;
            var1.save();
         }));
         var3.addSetting(
            new ModuleRegistry.Setting("Obsidian Switch Delay", ModuleRegistry.OptionType.NUMBER, () -> var1.crystalObsidianSwitchDelay, var1x -> {
               var1.crystalObsidianSwitchDelay = (Integer)var1x;
               var1.save();
            }, 0, 20)
         );
         var3.addSetting(
            new ModuleRegistry.Setting("Obsidian Cooldown (s)", ModuleRegistry.OptionType.NUMBER, () -> (int)var1.crystalObsidianCooldown, var1x -> {
               var1.crystalObsidianCooldown = ((Number)var1x).doubleValue();
               var1.save();
            }, 0, 10)
         );
         var3.addSetting(new ModuleRegistry.Setting("Overhead Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.crystalRoofDelayMs, var1x -> {
            var1.crystalRoofDelayMs = (Integer)var1x;
            var1.save();
         }, 70, 500));
         var2.add(var3);
         ModuleRegistry.Module var4 = new ModuleRegistry.Module("Anchor Macro", "Charges and detonates respawn anchors.", () -> var1.anchorEnabled, var1x -> {
            var1.anchorEnabled = var1x;
            var1.save();
         });
         var4.addSetting(new ModuleRegistry.Setting("Key Mode", ModuleRegistry.OptionType.MODE, () -> var1.anchorKeyMode, var1x -> {
            var1.anchorKeyMode = (Integer)var1x;
            var1.save();
         }, new String[]{"Use", "Cust", "Both"}));
         var4.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.anchorActivateKey, var1x -> {
            var1.anchorActivateKey = (Integer)var1x;
            var1.save();
         }));
         var4.addSetting(new ModuleRegistry.Setting("Charges", ModuleRegistry.OptionType.NUMBER, () -> var1.anchorCharges, var1x -> {
            var1.anchorCharges = (Integer)var1x;
            var1.save();
         }, 1, 4));
         var4.addSetting(new ModuleRegistry.Setting("Explode With", ModuleRegistry.OptionType.MODE, () -> var1.anchorExplodeWith, var1x -> {
            var1.anchorExplodeWith = (Integer)var1x;
            var1.save();
         }, new String[]{"Totem", "Glowstone", "Current"}));
         var4.addSetting(new ModuleRegistry.Setting("Explode Slot", ModuleRegistry.OptionType.NUMBER, () -> var1.anchorExplodeSlot, var1x -> {
            var1.anchorExplodeSlot = (Integer)var1x;
            var1.save();
         }, 0, 9));
         var4.addSetting(new ModuleRegistry.Setting("Swap Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.anchorSwapDelay, var1x -> {
            var1.anchorSwapDelay = (Integer)var1x;
            var1.save();
         }, 0, 300));
         var4.addSetting(new ModuleRegistry.Setting("Charge Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.anchorChargeDelay, var1x -> {
            var1.anchorChargeDelay = (Integer)var1x;
            var1.save();
         }, 0, 300));
         var4.addSetting(new ModuleRegistry.Setting("Explode Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.anchorExplodeDelay, var1x -> {
            var1.anchorExplodeDelay = (Integer)var1x;
            var1.save();
         }, 0, 300));
         var4.addSetting(new ModuleRegistry.Setting("Only Charge", ModuleRegistry.OptionType.BOOLEAN, () -> var1.anchorOnlyCharge, var1x -> {
            var1.anchorOnlyCharge = (Boolean)var1x;
            var1.save();
         }));
         var4.addSetting(new ModuleRegistry.Setting("Switch Back", ModuleRegistry.OptionType.BOOLEAN, () -> var1.anchorSwitchBack, var1x -> {
            var1.anchorSwitchBack = (Boolean)var1x;
            var1.save();
         }));
         var2.add(var4);
         ModuleRegistry.Module var5 = new ModuleRegistry.Module(
            "Safe Anchor",
            "Places and shields anchors; safe detonation requires stable footing and survivable damage.",
            () -> var1.safeAnchorEnabled,
            var1x -> {
               var1.safeAnchorEnabled = var1x;
               var1.save();
            }
         );
         var5.addSetting(new ModuleRegistry.Setting("Auto Target", ModuleRegistry.OptionType.BOOLEAN, () -> var1.safeAnchorAutoTarget, var1x -> {
            var1.safeAnchorAutoTarget = (Boolean)var1x;
            var1.save();
         }));
         var5.addSetting(new ModuleRegistry.Setting("Target Mode", ModuleRegistry.OptionType.MODE, () -> var1.safeAnchorTargetMode, var1x -> {
            var1.safeAnchorTargetMode = (Integer)var1x;
            var1.save();
         }, new String[]{"FOV", "Health", "Distance"}));
         var5.addSetting(new ModuleRegistry.Setting("Target Range", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.safeAnchorTargetRange * 2.0), var1x -> {
            var1.safeAnchorTargetRange = ((Number)var1x).doubleValue() / 2.0;
            var1.save();
         }, 4, 30, 0.5));
         var5.addSetting(new ModuleRegistry.Setting("FOV", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.safeAnchorFov / 5.0), var1x -> {
            var1.safeAnchorFov = ((Number)var1x).doubleValue() * 5.0;
            var1.save();
         }, 2, 36, 5.0));
         var5.addSetting(new ModuleRegistry.Setting("Chance", ModuleRegistry.OptionType.NUMBER, () -> (int)var1.safeAnchorChance, var1x -> {
            var1.safeAnchorChance = ((Number)var1x).doubleValue();
            var1.save();
         }, 0, 100));
         var5.addSetting(new ModuleRegistry.Setting("Rotation Mode", ModuleRegistry.OptionType.MODE, () -> var1.safeAnchorRotationMode, var1x -> {
            var1.safeAnchorRotationMode = (Integer)var1x;
            var1.save();
         }, new String[]{"Silent", "Legit"}));
         var5.addSetting(new ModuleRegistry.Setting("Strength", ModuleRegistry.OptionType.NUMBER, () -> (int)var1.safeAnchorStrength, var1x -> {
            var1.safeAnchorStrength = ((Number)var1x).doubleValue();
            var1.save();
         }, 1, 100));
         var5.addSetting(new ModuleRegistry.Setting("Raycast", ModuleRegistry.OptionType.BOOLEAN, () -> var1.safeAnchorRaycast, var1x -> {
            var1.safeAnchorRaycast = (Boolean)var1x;
            var1.save();
         }));
         var5.addSetting(new ModuleRegistry.Setting("Charge Glowstone", ModuleRegistry.OptionType.BOOLEAN, () -> var1.safeAnchorChargeGlowstone, var1x -> {
            var1.safeAnchorChargeGlowstone = (Boolean)var1x;
            var1.save();
         }));
         var5.addSetting(new ModuleRegistry.Setting("Charges", ModuleRegistry.OptionType.NUMBER, () -> var1.safeAnchorCharges, var1x -> {
            var1.safeAnchorCharges = (Integer)var1x;
            var1.save();
         }, 1, 4));
         var5.addSetting(new ModuleRegistry.Setting("Auto Explode", ModuleRegistry.OptionType.BOOLEAN, () -> var1.safeAnchorAutoExplode, var1x -> {
            var1.safeAnchorAutoExplode = (Boolean)var1x;
            var1.save();
         }));
         var5.addSetting(new ModuleRegistry.Setting("Explode unsafe", ModuleRegistry.OptionType.BOOLEAN, () -> var1.safeAnchorExplodeUnsafe, var1x -> {
            var1.safeAnchorExplodeUnsafe = (Boolean)var1x;
            var1.save();
         }));
         var5.addSetting(new ModuleRegistry.Setting("Enforce Min Damage", ModuleRegistry.OptionType.BOOLEAN, () -> var1.safeAnchorEnforceMinDamage, var1x -> {
            var1.safeAnchorEnforceMinDamage = (Boolean)var1x;
            var1.save();
         }));
         var5.addSetting(new ModuleRegistry.Setting("Min Damage", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.safeAnchorMinDamage * 2.0), var1x -> {
            var1.safeAnchorMinDamage = ((Number)var1x).doubleValue() / 2.0;
            var1.save();
         }, 1, 40, 0.5));
         var5.addSetting(new ModuleRegistry.Setting("Safe Block", ModuleRegistry.OptionType.MODE, () -> var1.safeAnchorSafeBlock, var1x -> {
            var1.safeAnchorSafeBlock = (Integer)var1x;
            var1.save();
         }, new String[]{"Glowstone", "Obsidian", "Random"}));
         var5.addSetting(new ModuleRegistry.Setting("Safety Placement", ModuleRegistry.OptionType.MODE, () -> var1.safeAnchorSafetyPlacement, var1x -> {
            var1.safeAnchorSafetyPlacement = (Integer)var1x;
            var1.save();
         }, new String[]{"Adaptive", "Adjacent"}));
         var5.addSetting(new ModuleRegistry.Setting("Swap Delay Min (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.safeAnchorSwapDelayMin, var1x -> {
            var1.safeAnchorSwapDelayMin = (Integer)var1x;
            var1.save();
         }, 0, 300));
         var5.addSetting(new ModuleRegistry.Setting("Swap Delay Max (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.safeAnchorSwapDelayMax, var1x -> {
            var1.safeAnchorSwapDelayMax = (Integer)var1x;
            var1.save();
         }, 0, 300));
         var5.addSetting(new ModuleRegistry.Setting("Place Delay Min (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.safeAnchorPlaceDelayMin, var1x -> {
            var1.safeAnchorPlaceDelayMin = (Integer)var1x;
            var1.save();
         }, 0, 500));
         var5.addSetting(new ModuleRegistry.Setting("Place Delay Max (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.safeAnchorPlaceDelayMax, var1x -> {
            var1.safeAnchorPlaceDelayMax = (Integer)var1x;
            var1.save();
         }, 0, 500));
         var5.addSetting(new ModuleRegistry.Setting("Switch Back", ModuleRegistry.OptionType.BOOLEAN, () -> var1.safeAnchorSwitchBack, var1x -> {
            var1.safeAnchorSwitchBack = (Boolean)var1x;
            var1.save();
         }));
         var5.addSetting(new ModuleRegistry.Setting("Auto Pearl", ModuleRegistry.OptionType.BOOLEAN, () -> var1.safeAnchorAutoPearl, var1x -> {
            var1.safeAnchorAutoPearl = (Boolean)var1x;
            var1.save();
         }));
         var5.addSetting(new ModuleRegistry.Setting("Pearl Chance", ModuleRegistry.OptionType.NUMBER, () -> var1.safeAnchorPearlChance, var1x -> {
            var1.safeAnchorPearlChance = (Integer)var1x;
            var1.save();
         }, 0, 100));
         var2.add(var5);
         ModuleRegistry.Module var6 = new ModuleRegistry.Module(
            "Double Anchor", "Hold Use or Activation Key to place and charge two anchors.", () -> var1.doubleAnchorEnabled, var1x -> {
               var1.doubleAnchorEnabled = var1x;
               var1.save();
            }
         );
         var6.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.doubleAnchorActivateKey, var1x -> {
            var1.doubleAnchorActivateKey = (Integer)var1x;
            var1.save();
         }));
         var6.addSetting(new ModuleRegistry.Setting("Switch Delay", ModuleRegistry.OptionType.NUMBER, () -> var1.doubleAnchorSwitchDelay, var1x -> {
            var1.doubleAnchorSwitchDelay = (Integer)var1x;
            var1.save();
         }, 0, 20));
         var6.addSetting(new ModuleRegistry.Setting("Totem Slot", ModuleRegistry.OptionType.NUMBER, () -> var1.doubleAnchorTotemSlot, var1x -> {
            var1.doubleAnchorTotemSlot = (Integer)var1x;
            var1.save();
         }, 1, 9));
         var2.add(var6);
         ModuleRegistry.Module var7 = new ModuleRegistry.Module(
            "Hover Totem", "Swaps hovered items to offhand or hotbar.", () -> var1.hoverTotemEnabled, var1x -> {
               var1.hoverTotemEnabled = var1x;
               var1.save();
            }
         );
         var7.addSetting(new ModuleRegistry.Setting("Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.hoverTotemDelayMs, var1x -> {
            var1.hoverTotemDelayMs = (Integer)var1x;
            var1.save();
         }, 0, 500));
         var7.addSetting(new ModuleRegistry.Setting("Hotbar Refill", ModuleRegistry.OptionType.BOOLEAN, () -> var1.hoverTotemHotbar, var1x -> {
            var1.hoverTotemHotbar = (Boolean)var1x;
            var1.save();
         }));
         var7.addSetting(new ModuleRegistry.Setting("Refill Slot", ModuleRegistry.OptionType.NUMBER, () -> var1.hoverTotemHotbarSlot, var1x -> {
            var1.hoverTotemHotbarSlot = (Integer)var1x;
            var1.save();
         }, 1, 9));

         for (int var8 = 0; var8 <= 9; var8++) {
            int var9 = 1 << var8;
            String var10 = var8 == 9 ? "Allow Offhand" : "Allow Hotbar Slot " + (var8 + 1);
            var7.addSetting(new ModuleRegistry.Setting(var10, ModuleRegistry.OptionType.BOOLEAN, () -> (var1.getHoverTotemTargetMask() & var9) != 0, var2x -> {
               int var3x = var1.getHoverTotemTargetMask();
               var1.hoverTotemTargetMask = (Boolean)var2x ? var3x | var9 : var3x & ~var9;
               var1.save();
            }));
         }

         var7.addSetting(new ModuleRegistry.Setting("Custom Totem Slots", ModuleRegistry.OptionType.BOOLEAN, () -> var1.hoverTotemTargetMask != -1, var1x -> {
            var1.hoverTotemTargetMask = (Boolean)var1x ? var1.getHoverTotemTargetMask() : -1;
            var1.save();
         }));
         var2.add(var7);
         ModuleRegistry.Module var54 = new ModuleRegistry.Module(
            "Crystal Tweaks", "Adjusts crystal timing and cooldown.", () -> var1.crystalTweaksEnabled, var1x -> {
               var1.crystalTweaksEnabled = var1x;
               var1.save();
            }
         );
         var54.addSetting(new ModuleRegistry.Setting("Zero Delay", ModuleRegistry.OptionType.BOOLEAN, () -> var1.crystalTweaksZeroDelay, var1x -> {
            var1.crystalTweaksZeroDelay = (Boolean)var1x;
            var1.save();
         }));
         var2.add(var54);
         ModuleRegistry.Module var55 = new ModuleRegistry.Module(
            "NoInteract", "Prevents opening chests and storage blocks.", () -> var1.noInteractEnabled, var1x -> {
               var1.noInteractEnabled = var1x;
               var1.save();
            }
         );
         var2.add(var55);
         var3.category = var54.category = "Crystal";
         var4.category = var5.category = var6.category = "Anchor";
         var7.category = "Totem";
         this.categories.put("CPvP", var2);
         ArrayList var56 = new ArrayList();
         ModuleRegistry.Module var11 = new ModuleRegistry.Module(
            "Cobweb Placer", "Places a cobweb on block right-click with sword or key at feet.", () -> var1.cobwebPlaceEnabled, var1x -> {
               var1.cobwebPlaceEnabled = var1x;
               var1.save();
            }
         );
         var11.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.cobwebPlaceKey, var1x -> {
            var1.cobwebPlaceKey = (Integer)var1x;
            var1.save();
         }));
         var11.addSetting(new ModuleRegistry.Setting("Sword Right Click", ModuleRegistry.OptionType.BOOLEAN, () -> var1.cobwebSwordRightClick, var1x -> {
            var1.cobwebSwordRightClick = (Boolean)var1x;
            var1.save();
         }));
         var11.addSetting(new ModuleRegistry.Setting("Web Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.cobwebPlaceDelay, var1x -> {
            var1.cobwebPlaceDelay = (Integer)var1x;
            var1.save();
         }, 0, 500));
         var11.addSetting(new ModuleRegistry.Setting("Return Slot (0=Previous)", ModuleRegistry.OptionType.NUMBER, () -> var1.cobwebReturnSlot, var1x -> {
            var1.cobwebReturnSlot = (Integer)var1x;
            var1.save();
         }, 0, 9));
         var56.add(var11);
         ModuleRegistry.Module var12 = new ModuleRegistry.Module(
            "Pressure Web", "Places a cobweb directly above pressure plates upon placement.", () -> var1.plateWebEnabled, var1x -> {
               var1.plateWebEnabled = var1x;
               var1.save();
            }
         );
         var12.addSetting(new ModuleRegistry.Setting("Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.plateWebDelay, var1x -> {
            var1.plateWebDelay = (Integer)var1x;
            var1.save();
         }, 0, 500));
         var12.addSetting(new ModuleRegistry.Setting("Return Slot", ModuleRegistry.OptionType.NUMBER, () -> var1.plateWebReturnSlot, var1x -> {
            var1.plateWebReturnSlot = (Integer)var1x;
            var1.save();
         }, 0, 9));
         var12.addSetting(new ModuleRegistry.Setting("Arm on Plates", ModuleRegistry.OptionType.BOOLEAN, () -> var1.plateWebArmPlates, var1x -> {
            var1.plateWebArmPlates = (Boolean)var1x;
            var1.save();
         }));
         var12.addSetting(new ModuleRegistry.Setting("Arm on Buttons", ModuleRegistry.OptionType.BOOLEAN, () -> var1.plateWebArmButtons, var1x -> {
            var1.plateWebArmButtons = (Boolean)var1x;
            var1.save();
         }));
         var12.addSetting(new ModuleRegistry.Setting("Arm on Levers", ModuleRegistry.OptionType.BOOLEAN, () -> var1.plateWebArmLevers, var1x -> {
            var1.plateWebArmLevers = (Boolean)var1x;
            var1.save();
         }));
         var56.add(var12);
         ModuleRegistry.Module var13 = new ModuleRegistry.Module(
            "STab Sprint Reset", "Resets sprint state on hit (S-Tap) to maximize knockback dealt to opponents.", () -> var1.sTabSprintResetEnabled, var1x -> {
               var1.sTabSprintResetEnabled = var1x;
               var1.save();
            }
         );
         var56.add(var13);
         ModuleRegistry.Module var14 = new ModuleRegistry.Module(
            "Tap Reset", "Hit sprint reset macro. Performs S-Tap or W-Tap timing upon hitting opponents.", () -> var1.tapResetEnabled, var1x -> {
               var1.tapResetEnabled = var1x;
               var1.save();
            }
         );
         var14.addSetting(new ModuleRegistry.Setting("Tap Mode", ModuleRegistry.OptionType.MODE, () -> var1.tapResetWTap ? 1 : 0, var1x -> {
            int var2x = (Integer)var1x;
            var1.tapResetSTap = var2x == 0;
            var1.tapResetWTap = var2x == 1;
            var1.save();
         }, new String[]{"S-Tap", "W-Tap"}));
         var14.addSetting(new ModuleRegistry.Setting("Tap Duration (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.tapResetDuration, var1x -> {
            var1.tapResetDuration = (Integer)var1x;
            var1.save();
         }, 20, 500));
         var56.add(var14);
         ModuleRegistry.Module var15 = new ModuleRegistry.Module(
            "Aim Assist", "Smooth target aim assist. Gently locks crosshair onto nearby enemies.", () -> var1.aimAssistEnabled, var1x -> {
               var1.aimAssistEnabled = var1x;
               var1.save();
            }
         );
         var15.addSetting(new ModuleRegistry.Setting("Target Mode", ModuleRegistry.OptionType.MODE, () -> var1.aimAssistTargetMode, var1x -> {
            var1.aimAssistTargetMode = (Integer)var1x;
            var1.save();
         }, new String[]{"Players", "Mobs", "All"}));
         var15.addSetting(new ModuleRegistry.Setting("Bone Mode", ModuleRegistry.OptionType.MODE, () -> var1.aimAssistBoneMode, var1x -> {
            var1.aimAssistBoneMode = (Integer)var1x;
            var1.save();
         }, new String[]{"Closest", "Head", "Chest"}));
         var15.addSetting(new ModuleRegistry.Setting("Range", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.aimAssistRange * 10.0), var1x -> {
            var1.aimAssistRange = ((Number)var1x).doubleValue() / 10.0;
            var1.save();
         }, 20, 120));
         var15.addSetting(new ModuleRegistry.Setting("FOV", ModuleRegistry.OptionType.NUMBER, () -> (int)var1.aimAssistFov, var1x -> {
            var1.aimAssistFov = ((Number)var1x).doubleValue();
            var1.save();
         }, 1, 35));
         var15.addSetting(
            new ModuleRegistry.Setting("Smoothing", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.aimAssistSmoothingSpeed * 100.0), var1x -> {
               var1.aimAssistSmoothingSpeed = ((Number)var1x).doubleValue() / 100.0;
               var1.save();
            }, 10, 100)
         );
         var15.addSetting(new ModuleRegistry.Setting("GCD Smoothing", ModuleRegistry.OptionType.BOOLEAN, () -> var1.aimAssistGcdSmoothing, var1x -> {
            var1.aimAssistGcdSmoothing = (Boolean)var1x;
            var1.save();
         }));
         var15.addSetting(
            new ModuleRegistry.Setting("Tracking Scale", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.aimAssistTrackingScale * 100.0), var1x -> {
               var1.aimAssistTrackingScale = ((Number)var1x).doubleValue() / 100.0;
               var1.save();
            }, 50, 150)
         );
         var15.addSetting(
            new ModuleRegistry.Setting("Pitch Weight", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.aimAssistPitchWeight * 100.0), var1x -> {
               var1.aimAssistPitchWeight = ((Number)var1x).doubleValue() / 100.0;
               var1.save();
            }, 50, 150)
         );
         var15.addSetting(new ModuleRegistry.Setting("Deadzone", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.aimAssistDeadzone * 100.0), var1x -> {
            var1.aimAssistDeadzone = ((Number)var1x).doubleValue() / 100.0;
            var1.save();
         }, 0, 50));
         var15.addSetting(
            new ModuleRegistry.Setting("Micro Adjust", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.aimAssistMicroAdjustment * 100.0), var1x -> {
               var1.aimAssistMicroAdjustment = ((Number)var1x).doubleValue() / 100.0;
               var1.save();
            }, 5, 60)
         );
         var15.addSetting(new ModuleRegistry.Setting("Only While Moving", ModuleRegistry.OptionType.BOOLEAN, () -> var1.aimAssistOnlyWhileMoving, var1x -> {
            var1.aimAssistOnlyWhileMoving = (Boolean)var1x;
            var1.save();
         }));
         var56.add(var15);
         ModuleRegistry.Module var16 = new ModuleRegistry.Module(
            "TriggerBot", "Triggerbot. Automatically attacks targets when crosshair hovers over enemy player.", () -> var1.triggerBotEnabled, var1x -> {
               var1.triggerBotEnabled = var1x;
               var1.save();
            }
         );
         var16.addSetting(new ModuleRegistry.Setting("Min CPS", ModuleRegistry.OptionType.NUMBER, () -> var1.triggerBotMinCps, var1x -> {
            var1.triggerBotMinCps = (Integer)var1x;
            var1.save();
         }, 1, 20));
         var16.addSetting(new ModuleRegistry.Setting("Max CPS", ModuleRegistry.OptionType.NUMBER, () -> var1.triggerBotMaxCps, var1x -> {
            var1.triggerBotMaxCps = (Integer)var1x;
            var1.save();
         }, 1, 20));
         var16.addSetting(new ModuleRegistry.Setting("Attack Delay", ModuleRegistry.OptionType.NUMBER, () -> var1.triggerBotDelay, var1x -> {
            var1.triggerBotDelay = (Integer)var1x;
            var1.save();
         }, 0, 1000));
         var16.addSetting(new ModuleRegistry.Setting("Random Delay", ModuleRegistry.OptionType.NUMBER, () -> var1.triggerBotRandomDelay, var1x -> {
            var1.triggerBotRandomDelay = (Integer)var1x;
            var1.save();
         }, 0, 500));
         var16.addSetting(new ModuleRegistry.Setting("Hit Chance (%)", ModuleRegistry.OptionType.NUMBER, () -> var1.triggerBotHitChance, var1x -> {
            var1.triggerBotHitChance = (Integer)var1x;
            var1.save();
         }, 1, 100));
         var16.addSetting(new ModuleRegistry.Setting("Crits Only", ModuleRegistry.OptionType.BOOLEAN, () -> var1.triggerBotCritOnly, var1x -> {
            var1.triggerBotCritOnly = (Boolean)var1x;
            var1.save();
         }));
         var16.addSetting(new ModuleRegistry.Setting("Weapons Only", ModuleRegistry.OptionType.BOOLEAN, () -> var1.triggerBotWeaponsOnly, var1x -> {
            var1.triggerBotWeaponsOnly = (Boolean)var1x;
            var1.save();
         }));
         var16.addSetting(new ModuleRegistry.Setting("Reach", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.triggerBotReach * 10.0), var1x -> {
            var1.triggerBotReach = ((Number)var1x).doubleValue() / 10.0;
            var1.save();
         }, 10, 60, 0.1));
         var16.addSetting(new ModuleRegistry.Setting("Players Only", ModuleRegistry.OptionType.BOOLEAN, () -> var1.triggerBotPlayersOnly, var1x -> {
            var1.triggerBotPlayersOnly = (Boolean)var1x;
            var1.save();
         }));
         var16.addSetting(new ModuleRegistry.Setting("Reaction Time (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.triggerBotReactionTimeMs, var1x -> {
            var1.triggerBotReactionTimeMs = (Integer)var1x;
            var1.save();
         }, 0, 500));
         var16.addSetting(new ModuleRegistry.Setting("Non-Weapon Delay", ModuleRegistry.OptionType.BOOLEAN, () -> var1.triggerBotNonWeaponDelay, var1x -> {
            var1.triggerBotNonWeaponDelay = (Boolean)var1x;
            var1.save();
         }));
         var16.addSetting(
            new ModuleRegistry.Setting("Non-Weapon Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.triggerBotNonWeaponDelayMs, var1x -> {
               var1.triggerBotNonWeaponDelayMs = (Integer)var1x;
               var1.save();
            }, 50, 1000)
         );
         var56.add(var16);
         this.categories.put("UHC", var56);
         ArrayList var17 = new ArrayList();
         ModuleRegistry.Module var18 = new ModuleRegistry.Module(
            "Key Pearl", "Instant key pearl. Throws Ender Pearls instantly when hotkey is pressed.", () -> var1.keyPearlEnabled, var1x -> {
               var1.keyPearlEnabled = var1x;
               var1.save();
            }
         );
         var18.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.keyPearlKey, var1x -> {
            var1.keyPearlKey = (Integer)var1x;
            var1.save();
         }));
         var18.addSetting(new ModuleRegistry.Setting("Throw Delay", ModuleRegistry.OptionType.NUMBER, () -> var1.keyPearlDelay, var1x -> {
            var1.keyPearlDelay = (Integer)var1x;
            var1.save();
         }, 0, 1000));
         var18.addSetting(new ModuleRegistry.Setting("Switch Back", ModuleRegistry.OptionType.BOOLEAN, () -> var1.keyPearlSwitchBack, var1x -> {
            var1.keyPearlSwitchBack = (Boolean)var1x;
            var1.save();
         }));
         var17.add(var18);
         ModuleRegistry.Module var19 = new ModuleRegistry.Module(
            "Pearl Catch", "Intercepts thrown Ender Pearls by tracking trajectory and counter-throwing pearl.", () -> var1.sattelaPearlCatchEnabled, var1x -> {
               var1.sattelaPearlCatchEnabled = var1x;
               var1.save();
            }
         );
         var19.addSetting(new ModuleRegistry.Setting("Auto Trigger", ModuleRegistry.OptionType.BOOLEAN, () -> !var1.sattelaPearlCatchUseKeybind, var1x -> {
            var1.sattelaPearlCatchUseKeybind = !(Boolean)var1x;
            var1.save();
         }));
         var19.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.sattelaPearlCatchKey, var1x -> {
            var1.sattelaPearlCatchKey = (Integer)var1x;
            var1.save();
         }));
         var19.addSetting(new ModuleRegistry.Setting("Combo Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.sattelaPearlCatchDelay, var1x -> {
            var1.sattelaPearlCatchDelay = (Integer)var1x;
            var1.save();
         }, 0, 2000));
         var19.addSetting(new ModuleRegistry.Setting("Search Range", ModuleRegistry.OptionType.NUMBER, () -> (int)var1.pearlCatchSearchRange, var1x -> {
            var1.pearlCatchSearchRange = ((Number)var1x).doubleValue();
            var1.save();
         }, 10, 100));
         var19.addSetting(new ModuleRegistry.Setting("Health Check", ModuleRegistry.OptionType.BOOLEAN, () -> var1.pearlCatchHealthCheck, var1x -> {
            var1.pearlCatchHealthCheck = (Boolean)var1x;
            var1.save();
         }));
         var19.addSetting(new ModuleRegistry.Setting("Restore Rotation", ModuleRegistry.OptionType.BOOLEAN, () -> var1.pearlCatchRestoreRotation, var1x -> {
            var1.pearlCatchRestoreRotation = (Boolean)var1x;
            var1.save();
         }));
         var19.addSetting(new ModuleRegistry.Setting("Far Catch", ModuleRegistry.OptionType.BOOLEAN, () -> var1.pearlCatchFarCatch, var1x -> {
            var1.pearlCatchFarCatch = (Boolean)var1x;
            var1.save();
         }));
         var17.add(var19);
         ModuleRegistry.Module var20 = new ModuleRegistry.Module(
            "Stun Slam", "Disables opponent's shield mid-air with Axe and hits with Mace (Sattela combo).", () -> var1.sattelaStunSlamEnabled, var1x -> {
               var1.sattelaStunSlamEnabled = var1x;
               var1.save();
            }
         );
         var20.addSetting(new ModuleRegistry.Setting("StunSlam Mode", ModuleRegistry.OptionType.MODE, () -> var1.stunSlamMode, var1x -> {
            var1.stunSlamMode = (Integer)var1x;
            var1.save();
         }, new String[]{"Instant", "Human", "Constant", "Strict"}));
         var20.addSetting(new ModuleRegistry.Setting("Auto Trigger", ModuleRegistry.OptionType.BOOLEAN, () -> var1.sattelaStunSlamAuto, var1x -> {
            var1.sattelaStunSlamAuto = (Boolean)var1x;
            var1.save();
         }));
         var20.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.sattelaStunSlamKey, var1x -> {
            var1.sattelaStunSlamKey = (Integer)var1x;
            var1.save();
         }));
         var20.addSetting(new ModuleRegistry.Setting("Combo Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.sattelaStunSlamDelay, var1x -> {
            var1.sattelaStunSlamDelay = (Integer)var1x;
            var1.save();
         }, 0, 300));
         var20.addSetting(new ModuleRegistry.Setting("Reach", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.sattelaStunSlamReach * 10.0), var1x -> {
            var1.sattelaStunSlamReach = ((Number)var1x).doubleValue() / 10.0;
            var1.save();
         }, 20, 60));
         var20.addSetting(new ModuleRegistry.Setting("Shield Only", ModuleRegistry.OptionType.BOOLEAN, () -> var1.sattelaStunSlamShieldOnly, var1x -> {
            var1.sattelaStunSlamShieldOnly = (Boolean)var1x;
            var1.save();
         }));
         var17.add(var20);
         ModuleRegistry.Module var21 = new ModuleRegistry.Module(
            "Breach Swap",
            "Hits target with weapon and switches to Breach Mace in same tick for massive damage (Sattela combo).",
            () -> var1.sattelaBreachSwapEnabled,
            var1x -> {
               var1.sattelaBreachSwapEnabled = var1x;
               var1.save();
            }
         );
         var21.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.sattelaBreachSwapKey, var1x -> {
            var1.sattelaBreachSwapKey = (Integer)var1x;
            var1.save();
         }));
         var21.addSetting(new ModuleRegistry.Setting("Combo Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.sattelaBreachSwapDelay, var1x -> {
            var1.sattelaBreachSwapDelay = (Integer)var1x;
            var1.save();
         }, 0, 500));
         var17.add(var21);
         ModuleRegistry.Module var22 = new ModuleRegistry.Module(
            "Mace Swap", "Automatically swaps to best Mace upon landing smash attacks or airborne hits.", () -> var1.maceSwapEnabled, var1x -> {
               var1.maceSwapEnabled = var1x;
               var1.save();
            }
         );
         var22.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.maceSwapKey, var1x -> {
            var1.maceSwapKey = (Integer)var1x;
            var1.save();
         }));
         var22.addSetting(new ModuleRegistry.Setting("Auto Trigger", ModuleRegistry.OptionType.BOOLEAN, () -> var1.maceSwapAuto, var1x -> {
            var1.maceSwapAuto = (Boolean)var1x;
            var1.save();
         }));
         var22.addSetting(
            new ModuleRegistry.Setting("Min Fall Distance", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.maceSwapMinFallDistance * 10.0), var1x -> {
               var1.maceSwapMinFallDistance = ((Number)var1x).doubleValue() / 10.0;
               var1.save();
            }, 5, 50)
         );
         var22.addSetting(new ModuleRegistry.Setting("Reach", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.maceSwapReach * 10.0), var1x -> {
            var1.maceSwapReach = ((Number)var1x).doubleValue() / 10.0;
            var1.save();
         }, 20, 60));
         var22.addSetting(new ModuleRegistry.Setting("Switch Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.maceSwapSwitchDelay, var1x -> {
            var1.maceSwapSwitchDelay = (Integer)var1x;
            var1.save();
         }, 0, 500));
         var22.addSetting(new ModuleRegistry.Setting("Breach Priority", ModuleRegistry.OptionType.BOOLEAN, () -> var1.maceSwapBreachPriority, var1x -> {
            var1.maceSwapBreachPriority = (Boolean)var1x;
            var1.save();
         }));
         var22.addSetting(new ModuleRegistry.Setting("Shield Stun Slam", ModuleRegistry.OptionType.BOOLEAN, () -> var1.maceSwapStunSlam, var1x -> {
            var1.maceSwapStunSlam = (Boolean)var1x;
            var1.save();
         }));
         var22.addSetting(new ModuleRegistry.Setting("Swap Back", ModuleRegistry.OptionType.BOOLEAN, () -> var1.maceSwapSwitchBack, var1x -> {
            var1.maceSwapSwitchBack = (Boolean)var1x;
            var1.save();
         }));
         var22.addSetting(new ModuleRegistry.Setting("Trigger Bot", ModuleRegistry.OptionType.BOOLEAN, () -> var1.maceSwapTriggerBot, var1x -> {
            var1.maceSwapTriggerBot = (Boolean)var1x;
            var1.save();
         }));
         var22.addSetting(
            new ModuleRegistry.Setting(
               "Trigger Min Speed (b/s)", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.maceSwapTriggerMinSpeed * 10.0), var1x -> {
                  var1.maceSwapTriggerMinSpeed = ((Number)var1x).doubleValue() / 10.0;
                  var1.save();
               }, 10, 500
            )
         );
         var22.addSetting(new ModuleRegistry.Setting("Any Entity", ModuleRegistry.OptionType.BOOLEAN, () -> var1.maceSwapAnyEntity, var1x -> {
            var1.maceSwapAnyEntity = (Boolean)var1x;
            var1.save();
         }));
         var17.add(var22);
         ModuleRegistry.Module var23 = new ModuleRegistry.Module(
            "Wind Charge Hit", "Turns toward enemy wind charges within 7 blocks and smacks them away.", () -> var1.windChargeHitEnabled, var1x -> {
               var1.windChargeHitEnabled = var1x;
               var1.save();
            }
         );
         var23.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.windChargeHitKey, var1x -> {
            var1.windChargeHitKey = (Integer)var1x;
            var1.save();
         }));
         var23.addSetting(new ModuleRegistry.Setting("Turn Speed (deg/s)", ModuleRegistry.OptionType.NUMBER, () -> var1.windChargeHitTurnSpeed, var1x -> {
            var1.windChargeHitTurnSpeed = (Integer)var1x;
            var1.save();
         }, 100, 5000));
         var23.addSetting(new ModuleRegistry.Setting("FOV", ModuleRegistry.OptionType.NUMBER, () -> var1.windChargeHitFov, var1x -> {
            var1.windChargeHitFov = (Integer)var1x;
            var1.save();
         }, 10, 360));
         var17.add(var23);
         ModuleRegistry.Module var24 = new ModuleRegistry.Module(
            "Auto Mace", "Detects airborne falling states and automatically executes smash attacks.", () -> var1.autoMaceEnabled, var1x -> {
               var1.autoMaceEnabled = var1x;
               var1.save();
            }
         );
         var24.addSetting(
            new ModuleRegistry.Setting("Min Fall Distance", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.autoMaceMinFallDistance * 10.0), var1x -> {
               var1.autoMaceMinFallDistance = ((Number)var1x).doubleValue() / 10.0;
               var1.save();
            }, 5, 50)
         );
         var24.addSetting(new ModuleRegistry.Setting("Max Reach", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.autoMaceReach * 10.0), var1x -> {
            var1.autoMaceReach = ((Number)var1x).doubleValue() / 10.0;
            var1.save();
         }, 20, 60));
         var24.addSetting(new ModuleRegistry.Setting("Max FOV", ModuleRegistry.OptionType.NUMBER, () -> (int)var1.autoMaceFov, var1x -> {
            var1.autoMaceFov = ((Number)var1x).doubleValue();
            var1.save();
         }, 10, 360));
         var24.addSetting(new ModuleRegistry.Setting("Cooldown", ModuleRegistry.OptionType.NUMBER, () -> var1.autoMaceCooldown, var1x -> {
            var1.autoMaceCooldown = (Integer)var1x;
            var1.save();
         }, 0, 1000));
         var24.addSetting(new ModuleRegistry.Setting("Switch Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.autoMaceSwitchDelay, var1x -> {
            var1.autoMaceSwitchDelay = (Integer)var1x;
            var1.save();
         }, 0, 500));
         var24.addSetting(new ModuleRegistry.Setting("Swap Back", ModuleRegistry.OptionType.BOOLEAN, () -> var1.autoMaceSwitchBack, var1x -> {
            var1.autoMaceSwitchBack = (Boolean)var1x;
            var1.save();
         }));
         var24.addSetting(new ModuleRegistry.Setting("StunSlam", ModuleRegistry.OptionType.BOOLEAN, () -> var1.autoMaceStunSlam, var1x -> {
            var1.autoMaceStunSlam = (Boolean)var1x;
            var1.save();
         }));
         var24.addSetting(new ModuleRegistry.Setting("Aim Shake", ModuleRegistry.OptionType.NUMBER, () -> var1.autoMaceAimShake, var1x -> {
            var1.autoMaceAimShake = (Integer)var1x;
            var1.save();
         }, 0, 100));
         var17.add(var24);
         ModuleRegistry.Module var25 = new ModuleRegistry.Module(
            "Shield Popper", "Drains a raised shield with falling mace hits before the smash lands.", () -> var1.shieldPopperEnabled, var1x -> {
               var1.shieldPopperEnabled = var1x;
               var1.save();
            }
         );
         var25.addSetting(new ModuleRegistry.Setting("Pop Mode", ModuleRegistry.OptionType.MODE, () -> var1.shieldPopperPopMode, var1x -> {
            var1.shieldPopperPopMode = (Integer)var1x;
            var1.save();
         }, new String[]{"Instant", "Spread", "Smart"}));
         var25.addSetting(new ModuleRegistry.Setting("Hits Mode", ModuleRegistry.OptionType.MODE, () -> var1.shieldPopperHitsMode, var1x -> {
            var1.shieldPopperHitsMode = (Integer)var1x;
            var1.save();
         }, new String[]{"Auto", "Fixed"}));
         var25.addSetting(new ModuleRegistry.Setting("Fixed Hits", ModuleRegistry.OptionType.NUMBER, () -> var1.shieldPopperFixedHits, var1x -> {
            var1.shieldPopperFixedHits = (Integer)var1x;
            var1.save();
         }, 1, 100));
         var25.addSetting(new ModuleRegistry.Setting("Max Hits", ModuleRegistry.OptionType.NUMBER, () -> var1.shieldPopperMaxHits, var1x -> {
            var1.shieldPopperMaxHits = (Integer)var1x;
            var1.save();
         }, 1, 300));
         var25.addSetting(new ModuleRegistry.Setting("Extra Hits", ModuleRegistry.OptionType.NUMBER, () -> var1.shieldPopperExtraHits, var1x -> {
            var1.shieldPopperExtraHits = (Integer)var1x;
            var1.save();
         }, 0, 25));
         var25.addSetting(
            new ModuleRegistry.Setting(
               "Min Fall Distance", ModuleRegistry.OptionType.NUMBER, () -> (int)Math.round(var1.shieldPopperMinFallDistance * 10.0), var1x -> {
                  var1.shieldPopperMinFallDistance = ((Number)var1x).doubleValue() / 10.0;
                  var1.save();
               }, 15, 250, 0.1
            )
         );
         var25.addSetting(new ModuleRegistry.Setting("AutoMace", ModuleRegistry.OptionType.BOOLEAN, () -> var1.shieldPopperAutoMace, var1x -> {
            var1.shieldPopperAutoMace = (Boolean)var1x;
            var1.save();
         }));
         var25.addSetting(new ModuleRegistry.Setting("MaceSwap", ModuleRegistry.OptionType.BOOLEAN, () -> var1.shieldPopperMaceSwap, var1x -> {
            var1.shieldPopperMaceSwap = (Boolean)var1x;
            var1.save();
         }));
         var25.addSetting(new ModuleRegistry.Setting("TriggerBot", ModuleRegistry.OptionType.BOOLEAN, () -> var1.shieldPopperTriggerBot, var1x -> {
            var1.shieldPopperTriggerBot = (Boolean)var1x;
            var1.save();
         }));
         var25.addSetting(new ModuleRegistry.Setting("Manual Hits", ModuleRegistry.OptionType.BOOLEAN, () -> var1.shieldPopperManual, var1x -> {
            var1.shieldPopperManual = (Boolean)var1x;
            var1.save();
         }));
         var25.addSetting(new ModuleRegistry.Setting("Swap To Mace", ModuleRegistry.OptionType.BOOLEAN, () -> var1.shieldPopperSwapToMace, var1x -> {
            var1.shieldPopperSwapToMace = (Boolean)var1x;
            var1.save();
         }));
         var25.addSetting(new ModuleRegistry.Setting("Only Blocking", ModuleRegistry.OptionType.BOOLEAN, () -> var1.shieldPopperOnlyBlocking, var1x -> {
            var1.shieldPopperOnlyBlocking = (Boolean)var1x;
            var1.save();
         }));
         var17.add(var25);
         ModuleRegistry.Module var26 = new ModuleRegistry.Module(
            "Spear Reach",
            "Swaps a held sword to a spear for sword attributes at spear range, then optionally swaps back.",
            () -> var1.spearReachEnabled,
            var1x -> {
               var1.spearReachEnabled = var1x;
               var1.save();
            }
         );
         var26.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.spearReachKey, var1x -> {
            var1.spearReachKey = (Integer)var1x;
            var1.save();
         }));
         var26.addSetting(new ModuleRegistry.Setting("Auto Trigger", ModuleRegistry.OptionType.BOOLEAN, () -> var1.spearReachAuto, var1x -> {
            var1.spearReachAuto = (Boolean)var1x;
            var1.save();
         }));
         var26.addSetting(new ModuleRegistry.Setting("Max Reach", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.spearReachDistance * 10.0), var1x -> {
            var1.spearReachDistance = ((Number)var1x).doubleValue() / 10.0;
            var1.save();
         }, 20, 70));
         var26.addSetting(new ModuleRegistry.Setting("Distance Mode", ModuleRegistry.OptionType.MODE, () -> var1.spearReachDistanceMode, var1x -> {
            var1.spearReachDistanceMode = (Integer)var1x;
            var1.save();
         }, new String[]{"2D", "3D", "Box"}));
         var26.addSetting(new ModuleRegistry.Setting("Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.spearReachDelay, var1x -> {
            var1.spearReachDelay = (Integer)var1x;
            var1.save();
         }, 0, 500));
         var26.addSetting(new ModuleRegistry.Setting("Swap Back", ModuleRegistry.OptionType.BOOLEAN, () -> var1.spearReachSwitchBack, var1x -> {
            var1.spearReachSwitchBack = (Boolean)var1x;
            var1.save();
         }));
         var17.add(var26);
         ModuleRegistry.Module var27 = new ModuleRegistry.Module(
            "Lunge Macro", "Hold the activation key to ready a Lunge spear, jab, and optionally swap back.", () -> var1.lungeMacroEnabled, var1x -> {
               var1.lungeMacroEnabled = var1x;
               var1.save();
            }
         );
         var27.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.lungeMacroKey, var1x -> {
            var1.lungeMacroKey = (Integer)var1x;
            var1.save();
         }));
         var27.addSetting(new ModuleRegistry.Setting("Continuous", ModuleRegistry.OptionType.BOOLEAN, () -> var1.lungeContinuous, var1x -> {
            var1.lungeContinuous = (Boolean)var1x;
            var1.save();
         }));
         var27.addSetting(new ModuleRegistry.Setting("Auto Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.lungeContinuousDelay, var1x -> {
            var1.lungeContinuousDelay = (Integer)var1x;
            var1.save();
         }, 0, 2000));
         var27.addSetting(new ModuleRegistry.Setting("Swap Back", ModuleRegistry.OptionType.BOOLEAN, () -> var1.lungeSwapBack, var1x -> {
            var1.lungeSwapBack = (Boolean)var1x;
            var1.save();
         }));
         var27.addSetting(new ModuleRegistry.Setting("Swap Delay", ModuleRegistry.OptionType.NUMBER, () -> var1.lungeSwapBackDelay, var1x -> {
            var1.lungeSwapBackDelay = (Integer)var1x;
            var1.save();
         }, 0, 10));
         var27.addSetting(new ModuleRegistry.Setting("Randomize", ModuleRegistry.OptionType.BOOLEAN, () -> var1.lungeRandomize, var1x -> {
            var1.lungeRandomize = (Boolean)var1x;
            var1.save();
         }));
         var17.add(var27);
         ModuleRegistry.Module var28 = new ModuleRegistry.Module(
            "Spear Lunge", "Use a ready Lunge spear or release a charged Riptide trident.", () -> var1.spearLungeEnabled, var1x -> {
               var1.spearLungeEnabled = var1x;
               var1.save();
            }
         );
         var28.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.spearLungeKey, var1x -> {
            var1.spearLungeKey = (Integer)var1x;
            var1.save();
         }));
         var28.addSetting(new ModuleRegistry.Setting("Min Hunger", ModuleRegistry.OptionType.NUMBER, () -> (int)var1.spearLungeMinHunger, var1x -> {
            var1.spearLungeMinHunger = ((Number)var1x).doubleValue();
            var1.save();
         }, 0, 20));
         var28.addSetting(new ModuleRegistry.Setting("Cooldown (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.spearLungeCooldown, var1x -> {
            var1.spearLungeCooldown = (Integer)var1x;
            var1.save();
         }, 0, 2000));
         var17.add(var28);
         this.categories.put("Mace", var17);
         ArrayList var29 = new ArrayList();
         ModuleRegistry.Module var30 = new ModuleRegistry.Module(
            "Auto Sprint", "Automatically keeps sprint active during combat and movement", () -> var1.movementAutoSprintEnabled, var1x -> {
               var1.movementAutoSprintEnabled = var1x;
               var1.save();
            }
         );
         var29.add(var30);
         ModuleRegistry.Module var31 = new ModuleRegistry.Module(
            "Speed Bridge", "Auto sneaks at edge of blocks for fast bridging", () -> var1.movementSpeedBridgeEnabled, var1x -> {
               var1.movementSpeedBridgeEnabled = var1x;
               var1.save();
            }
         );
         var31.addSetting(new ModuleRegistry.Setting("Sneak Delay", ModuleRegistry.OptionType.NUMBER, () -> var1.movementSpeedBridgeDelay, var1x -> {
            var1.movementSpeedBridgeDelay = (Integer)var1x;
            var1.save();
         }, 10, 200));
         var31.addSetting(new ModuleRegistry.Setting("Backwards Only", ModuleRegistry.OptionType.BOOLEAN, () -> var1.speedBridgeBackwardsOnly, var1x -> {
            var1.speedBridgeBackwardsOnly = (Boolean)var1x;
            var1.save();
         }));
         var29.add(var31);
         ModuleRegistry.Module var32 = new ModuleRegistry.Module(
            "Key WindCharge", "Automates quick 90 degree downward wind charge burst and jump boost.", () -> var1.keyWindChargeEnabled, var1x -> {
               var1.keyWindChargeEnabled = var1x;
               var1.save();
            }
         );
         var32.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.keyWindChargeKey, var1x -> {
            var1.keyWindChargeKey = (Integer)var1x;
            var1.save();
         }));
         var32.addSetting(new ModuleRegistry.Setting("Cooldown (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.keyWindChargeCooldown, var1x -> {
            var1.keyWindChargeCooldown = (Integer)var1x;
            var1.save();
         }, 0, 2000));
         var32.addSetting(new ModuleRegistry.Setting("Jump Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.keyWindChargeJumpDelay, var1x -> {
            var1.keyWindChargeJumpDelay = (Integer)var1x;
            var1.save();
         }, 0, 500));
         var32.addSetting(new ModuleRegistry.Setting("Restore Pitch", ModuleRegistry.OptionType.BOOLEAN, () -> var1.keyWindChargeRestorePitch, var1x -> {
            var1.keyWindChargeRestorePitch = (Boolean)var1x;
            var1.save();
         }));
         var32.addSetting(new ModuleRegistry.Setting("Switch Back", ModuleRegistry.OptionType.BOOLEAN, () -> var1.keyWindChargeSwitchBack, var1x -> {
            var1.keyWindChargeSwitchBack = (Boolean)var1x;
            var1.save();
         }));
         var29.add(var32);
         ModuleRegistry.Module var33 = new ModuleRegistry.Module(
            "Perfect Windcharge",
            "Detects incoming or active wind charge at feet and automatically triggers perfect jump boost.",
            () -> var1.perfectWindChargeEnabled,
            var1x -> {
               var1.perfectWindChargeEnabled = var1x;
               var1.save();
            }
         );
         var33.addSetting(
            new ModuleRegistry.Setting("Trigger Range", ModuleRegistry.OptionType.NUMBER, () -> (int)(var1.perfectWindChargeTriggerRange * 10.0), var1x -> {
               var1.perfectWindChargeTriggerRange = ((Number)var1x).doubleValue() / 10.0;
               var1.save();
            }, 5, 50)
         );
         var29.add(var33);
         ModuleRegistry.Module var34 = new ModuleRegistry.Module(
            "Jump Reset", "Jumps after a hit to reduce knockback.", () -> var1.jumpResetEnabled, var1x -> {
               var1.jumpResetEnabled = var1x;
               var1.save();
            }
         );
         var34.addSetting(new ModuleRegistry.Setting("Mode", ModuleRegistry.OptionType.MODE, () -> var1.jumpResetMode, var1x -> {
            var1.jumpResetMode = (Integer)var1x;
            var1.save();
         }, new String[]{"Immediate", "Next Tick"}));
         var34.addSetting(new ModuleRegistry.Setting("Players Only", ModuleRegistry.OptionType.BOOLEAN, () -> var1.jumpResetPlayersOnly, var1x -> {
            var1.jumpResetPlayersOnly = (Boolean)var1x;
            var1.save();
         }));
         var34.addSetting(new ModuleRegistry.Setting("Only Facing Target", ModuleRegistry.OptionType.BOOLEAN, () -> var1.jumpResetFacingOnly, var1x -> {
            var1.jumpResetFacingOnly = (Boolean)var1x;
            var1.save();
         }));
         var34.addSetting(new ModuleRegistry.Setting("Chance (%)", ModuleRegistry.OptionType.NUMBER, () -> var1.jumpResetChance, var1x -> {
            var1.jumpResetChance = (Integer)var1x;
            var1.save();
         }, 0, 100));
         var34.addSetting(new ModuleRegistry.Setting("Cooldown (ticks)", ModuleRegistry.OptionType.NUMBER, () -> var1.jumpResetCooldown, var1x -> {
            var1.jumpResetCooldown = (Integer)var1x;
            var1.save();
         }, 0, 20));
         var29.add(var34);
         ModuleRegistry.Module var35 = new ModuleRegistry.Module(
            "NoSlow", "Maintains full movement speed while consuming items or interacting.", () -> var1.noSlowEnabled, var1x -> {
               var1.noSlowEnabled = var1x;
               var1.save();
            }
         );
         var35.addSetting(new ModuleRegistry.Setting("Mode", ModuleRegistry.OptionType.MODE, () -> var1.noSlowMode, var1x -> {
            var1.noSlowMode = (Integer)var1x;
            var1.save();
         }, new String[]{"Vanilla", "Grim"}));
         var29.add(var35);
         this.categories.put("Movement", var29);
         ArrayList var36 = new ArrayList();
         ModuleRegistry.Module var37 = new ModuleRegistry.Module(
            "Panic Disconnect", "Disconnects immediately from server when pressing panic key", () -> var1.playerPanicEnabled, var1x -> {
               var1.playerPanicEnabled = var1x;
               var1.save();
            }
         );
         var37.addSetting(new ModuleRegistry.Setting("Activation Key", ModuleRegistry.OptionType.KEYBIND, () -> var1.playerPanicKey, var1x -> {
            var1.playerPanicKey = (Integer)var1x;
            var1.save();
         }));
         var36.add(var37);
         ModuleRegistry.Module var38 = new ModuleRegistry.Module(
            "Name Protect", "Hides your username in chat, TAB list and overhead", () -> var1.playerNameProtectEnabled, var1x -> {
               var1.playerNameProtectEnabled = var1x;
               var1.save();
            }
         );
         var36.add(var38);
         ModuleRegistry.Module var39 = new ModuleRegistry.Module(
            "Hover Potion",
            "Automatically swaps hovered potions into designated hotbar slot inside inventory screens.",
            () -> var1.hoverPotionEnabled,
            var1x -> {
               var1.hoverPotionEnabled = var1x;
               var1.save();
            }
         );
         var39.addSetting(new ModuleRegistry.Setting("Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.hoverPotionDelay, var1x -> {
            var1.hoverPotionDelay = (Integer)var1x;
            var1.save();
         }, 0, 500));
         var39.addSetting(new ModuleRegistry.Setting("Target Slot", ModuleRegistry.OptionType.NUMBER, () -> var1.hoverPotionTargetSlot, var1x -> {
            var1.hoverPotionTargetSlot = (Integer)var1x;
            var1.save();
         }, 1, 9));
         var36.add(var39);
         ModuleRegistry.Module var40 = new ModuleRegistry.Module(
            "Auto Pot", "Throws useful splash potions at your feet.", () -> var1.autoPotEnabled, var1x -> {
               var1.autoPotEnabled = var1x;
               var1.save();
            }
         );
         var40.addSetting(new ModuleRegistry.Setting("Healing Threshold (HP)", ModuleRegistry.OptionType.NUMBER, () -> var1.autoPotHealthThreshold, var1x -> {
            var1.autoPotHealthThreshold = (Integer)var1x;
            var1.save();
         }, 0, 40));
         var40.addSetting(new ModuleRegistry.Setting("Swiftness", ModuleRegistry.OptionType.BOOLEAN, () -> var1.autoPotSpeed, var1x -> {
            var1.autoPotSpeed = (Boolean)var1x;
            var1.save();
         }));
         var40.addSetting(new ModuleRegistry.Setting("Fire Resistance", ModuleRegistry.OptionType.BOOLEAN, () -> var1.autoPotFireResistance, var1x -> {
            var1.autoPotFireResistance = (Boolean)var1x;
            var1.save();
         }));
         var40.addSetting(new ModuleRegistry.Setting("Cooldown (ticks)", ModuleRegistry.OptionType.NUMBER, () -> var1.autoPotCooldownTicks, var1x -> {
            var1.autoPotCooldownTicks = (Integer)var1x;
            var1.save();
         }, 10, 100));
         var40.addSetting(new ModuleRegistry.Setting("Silent Pitch", ModuleRegistry.OptionType.BOOLEAN, () -> var1.autoPotSilentPitch, var1x -> {
            var1.autoPotSilentPitch = (Boolean)var1x;
            var1.save();
         }));
         var36.add(var40);
         this.categories.put("Player", var36);
         ArrayList var41 = new ArrayList();
         ModuleRegistry.Module var42 = new ModuleRegistry.Module(
            "Fast XP", "Rapid Experience Bottle thrower. Continuously throws XP bottles at maximum server speed.", () -> var1.fastXpEnabled, var1x -> {
               var1.fastXpEnabled = var1x;
               var1.save();
            }
         );
         var42.addSetting(new ModuleRegistry.Setting("Throw Delay", ModuleRegistry.OptionType.NUMBER, () -> var1.fastXpDelay, var1x -> {
            var1.fastXpDelay = (Integer)var1x;
            var1.save();
         }, 1, 4));
         var42.addSetting(new ModuleRegistry.Setting("Switch Delay (ms)", ModuleRegistry.OptionType.NUMBER, () -> var1.fastXpSwitchDelay, var1x -> {
            var1.fastXpSwitchDelay = (Integer)var1x;
            var1.save();
         }, 0, 300));
         var41.add(var42);
         ModuleRegistry.Module var43 = new ModuleRegistry.Module(
            "Shield Breaker",
            "Automated shield breaker. Automatically switches to axe and breaks enemy blocking shields, then returns.",
            () -> var1.shieldBreakerEnabled,
            var1x -> {
               var1.shieldBreakerEnabled = var1x;
               var1.save();
            }
         );
         var43.addSetting(new ModuleRegistry.Setting("Auto Swap Back", ModuleRegistry.OptionType.BOOLEAN, () -> var1.shieldBreakerAutoSwapBack, var1x -> {
            var1.shieldBreakerAutoSwapBack = (Boolean)var1x;
            var1.save();
         }));
         var43.addSetting(new ModuleRegistry.Setting("Kill Switch", ModuleRegistry.OptionType.BOOLEAN, () -> var1.shieldBreakerKillSwitch, var1x -> {
            var1.shieldBreakerKillSwitch = (Boolean)var1x;
            var1.save();
         }));
         var43.addSetting(new ModuleRegistry.Setting("Axe Delay", ModuleRegistry.OptionType.NUMBER, () -> var1.shieldBreakerAxeSwitchDelay, var1x -> {
            var1.shieldBreakerAxeSwitchDelay = (Integer)var1x;
            var1.save();
         }, 0, 10));
         var43.addSetting(new ModuleRegistry.Setting("Weapon Delay", ModuleRegistry.OptionType.NUMBER, () -> var1.shieldBreakerWeaponSwitchDelay, var1x -> {
            var1.shieldBreakerWeaponSwitchDelay = (Integer)var1x;
            var1.save();
         }, 0, 10));
         var43.addSetting(new ModuleRegistry.Setting("Cooldown", ModuleRegistry.OptionType.NUMBER, () -> var1.shieldBreakerCycleCooldown, var1x -> {
            var1.shieldBreakerCycleCooldown = (Integer)var1x;
            var1.save();
         }, 0, 20));
         var43.addSetting(new ModuleRegistry.Setting("Facing Cone Only", ModuleRegistry.OptionType.BOOLEAN, () -> var1.shieldBreakerFacingCone, var1x -> {
            var1.shieldBreakerFacingCone = (Boolean)var1x;
            var1.save();
         }));
         var41.add(var43);
         ModuleRegistry.Module var44 = new ModuleRegistry.Module(
            "Delay Randomizer",
            "Humanizes macro click delays with Gaussian statistical variation to bypass anti-cheat checks.",
            () -> var1.randomizeDelays,
            var1x -> {
               var1.randomizeDelays = var1x;
               var1.save();
            }
         );
         var44.addSetting(new ModuleRegistry.Setting("Range", ModuleRegistry.OptionType.NUMBER, () -> var1.randomizationRange, var1x -> {
            var1.randomizationRange = (Integer)var1x;
            var1.save();
         }, 1, 5));
         var44.addSetting(new ModuleRegistry.Setting("Gaussian", ModuleRegistry.OptionType.BOOLEAN, () -> var1.humanizerGaussian, var1x -> {
            var1.humanizerGaussian = (Boolean)var1x;
            var1.save();
         }));
         var44.addSetting(new ModuleRegistry.Setting("Server Sync", ModuleRegistry.OptionType.BOOLEAN, () -> var1.serverSync, var1x -> {
            var1.serverSync = (Boolean)var1x;
            var1.save();
         }));
         var44.addSetting(new ModuleRegistry.Setting("Target Players", ModuleRegistry.OptionType.BOOLEAN, () -> var1.targetPlayers, var1x -> {
            var1.targetPlayers = (Boolean)var1x;
            var1.save();
         }));
         var44.addSetting(new ModuleRegistry.Setting("Target Hostiles", ModuleRegistry.OptionType.BOOLEAN, () -> var1.targetHostiles, var1x -> {
            var1.targetHostiles = (Boolean)var1x;
            var1.save();
         }));
         var44.addSetting(new ModuleRegistry.Setting("Target Passives", ModuleRegistry.OptionType.BOOLEAN, () -> var1.targetPassives, var1x -> {
            var1.targetPassives = (Boolean)var1x;
            var1.save();
         }));
         var44.addSetting(new ModuleRegistry.Setting("Target Invisible", ModuleRegistry.OptionType.BOOLEAN, () -> var1.targetInvisible, var1x -> {
            var1.targetInvisible = (Boolean)var1x;
            var1.save();
         }));
         var44.addSetting(new ModuleRegistry.Setting("Target Teams", ModuleRegistry.OptionType.BOOLEAN, () -> var1.targetTeams, var1x -> {
            var1.targetTeams = (Boolean)var1x;
            var1.save();
         }));
         var44.addSetting(new ModuleRegistry.Setting("Anti Bot", ModuleRegistry.OptionType.BOOLEAN, () -> var1.targetAntiBot, var1x -> {
            var1.targetAntiBot = (Boolean)var1x;
            var1.save();
         }));
         var41.add(var44);
         ModuleRegistry.Module var45 = new ModuleRegistry.Module(
            "Trajectories", "Shows projectile flight paths, landing points and targets.", () -> var1.trajectoriesEnabled, var1x -> {
               var1.trajectoriesEnabled = var1x;
               var1.save();
            }
         );
         var45.addSetting(new ModuleRegistry.Setting("Max Ticks", ModuleRegistry.OptionType.NUMBER, () -> var1.trajectoriesMaxTicks, var1x -> {
            var1.trajectoriesMaxTicks = (Integer)var1x;
            var1.save();
         }, 30, 300));
         var45.addSetting(new ModuleRegistry.Setting("Show Landing", ModuleRegistry.OptionType.BOOLEAN, () -> var1.trajectoriesShowLanding, var1x -> {
            var1.trajectoriesShowLanding = (Boolean)var1x;
            var1.save();
         }));
         var45.addSetting(new ModuleRegistry.Setting("In-Flight", ModuleRegistry.OptionType.BOOLEAN, () -> var1.trajectoriesInFlight, var1x -> {
            var1.trajectoriesInFlight = (Boolean)var1x;
            var1.save();
         }));
         String[] var46 = new String[]{"Red", "Green", "Blue", "Opacity"};
         int[] var47 = new int[]{16, 8, 0, 24};

         for (int var48 = 0; var48 < 2; var48++) {
            boolean var49 = var48 == 1;

            for (int var50 = 0; var50 < 4; var50++) {
               int var51 = var47[var50];
               var45.addSetting(
                  new ModuleRegistry.Setting(
                     (var49 ? "Flight " : "Held ") + var46[var50],
                     ModuleRegistry.OptionType.NUMBER,
                     () -> (var49 ? var1.trajectoriesInFlightColor : var1.trajectoriesColor) >>> var51 & 0xFF,
                     var3x -> {
                        int var4x = var49 ? var1.trajectoriesInFlightColor : var1.trajectoriesColor;
                        var4x = var4x & ~(255 << var51) | ((Integer)var3x & 0xFF) << var51;
                        if (var49) {
                           var1.trajectoriesInFlightColor = var4x;
                        } else {
                           var1.trajectoriesColor = var4x;
                        }

                        var1.save();
                     },
                     0,
                     255
                  )
               );
            }
         }

         var41.add(var45);
         ModuleRegistry.Module var57 = new ModuleRegistry.Module(
            "Update Checker", "Checks for new CPvP Macros updates on startup and notifies on the start screen.", () -> var1.checkUpdates, var1x -> {
               var1.checkUpdates = var1x;
               var1.save();
            }
         );
         var41.add(var57);
         this.categories.put("Other", var41);
         String[] var58 = new String[]{"Configs"};

         for (String var53 : var58) {
            this.categories.put(var53, new ArrayList<>());
         }
      }
   }

   public static class Module {
      public String name;
      public String description;
      public String category = "Other";
      public Supplier<Boolean> enabledGetter;
      public Consumer<Boolean> enabledSetter;
      public Supplier<Integer> keyGetter;
      public Consumer<Integer> keySetter;
      public boolean enabled = false;
      public List<ModuleRegistry.Setting> settings = new ArrayList<>();

      public Module(String var1, String var2) {
         this.name = var1;
         this.description = var2;
         this.enabledGetter = () -> this.enabled;
         this.enabledSetter = var1x -> this.enabled = var1x;
         MacroConfig var3 = MacroConfig.get();
         this.keyGetter = () -> var3 != null ? var3.getModuleKey(var1) : -1;
         this.keySetter = var2x -> {
            if (var3 != null) {
               var3.setModuleKey(var1, var2x);
               var3.save();
            }
         };
      }

      public Module(String var1, String var2, Supplier<Boolean> var3, Consumer<Boolean> var4) {
         this.name = var1;
         this.description = var2;
         this.enabledGetter = var3;
         this.enabledSetter = var4;
         MacroConfig var5 = MacroConfig.get();
         this.keyGetter = () -> var5 != null ? var5.getModuleKey(var1) : -1;
         this.keySetter = var2x -> {
            if (var5 != null) {
               var5.setModuleKey(var1, var2x);
               var5.save();
            }
         };
      }

      public boolean isEnabled() {
         return this.enabledGetter != null ? this.enabledGetter.get() : this.enabled;
      }

      public void toggle() {
         if (this.enabledSetter != null) {
            this.enabledSetter.accept(!this.isEnabled());
         } else {
            this.enabled = !this.enabled;
         }
      }

      public void addSetting(ModuleRegistry.Setting var1) {
         this.settings.add(var1);
      }
   }

   public static enum OptionType {
      BOOLEAN,
      NUMBER,
      KEYBIND,
      MODE;
   }

   public static class Setting {
      public String name;
      public ModuleRegistry.OptionType type;
      public Supplier<Object> valueGetter;
      public Consumer<Object> valueSetter;
      public int min;
      public int max;
      public double step = 1.0;
      public String[] options;

      public Setting(String var1, ModuleRegistry.OptionType var2, Supplier<Object> var3, Consumer<Object> var4) {
         this.name = var1;
         this.type = var2;
         this.valueGetter = var3;
         this.valueSetter = var4;
      }

      public Setting(String var1, ModuleRegistry.OptionType var2, Supplier<Object> var3, Consumer<Object> var4, int var5, int var6) {
         this(var1, var2, var3, var4);
         this.min = var5;
         this.max = var6;
      }

      public Setting(String var1, ModuleRegistry.OptionType var2, Supplier<Object> var3, Consumer<Object> var4, int var5, int var6, double var7) {
         this(var1, var2, var3, var4, var5, var6);
         this.step = var7;
      }

      public Setting(String var1, ModuleRegistry.OptionType var2, Supplier<Object> var3, Consumer<Object> var4, String[] var5) {
         this(var1, var2, var3, var4);
         this.options = var5;
         this.min = 0;
         this.max = var5 != null ? var5.length - 1 : 0;
      }
   }
}
