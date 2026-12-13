package dev.priyme.legitcrystalmacro.ui;

public enum ModuleCategory {
   CPVP,
   UHC,
   MACE,
   MOVEMENT,
   PLAYER,
   OTHER,
   CONFIGS,
   COMBAT,
   CRYSTAL,
   ANCHOR,
   SURVIVAL,
   UTILITY,
   UNKNOWN,
   CHECKMARK,
   PANIC;

   public int iconOffsetU() {
      return this.ordinal() % 4 * 64;
   }

   public int iconOffsetV() {
      return this.ordinal() / 4 * 64;
   }

   public static ModuleCategory byLabel(String var0) {
      return switch (var0) {
         case "CPvP" -> CPVP;
         case "UHC" -> UHC;
         case "Mace" -> MACE;
         case "Movement" -> MOVEMENT;
         case "Player" -> PLAYER;
         case "Configs" -> CONFIGS;
         default -> OTHER;
      };
   }

   public static ModuleCategory forModuleName(String var0) {
      return switch (var0) {
         case "Crystal Macro" -> CRYSTAL;
         case "Anchor Macro", "Double Anchor", "Cobweb Placer", "Pressure Web", "Plate Web" -> ANCHOR;
         case "Safe Anchor", "NoInteract", "Shield Breaker" -> UHC;
         case "Hover Totem", "Jump Reset", "Hover Potion" -> SURVIVAL;
         case "Crystal Tweaks", "Fast XP", "Key WindCharge", "Perfect Windcharge" -> UTILITY;
         case "NoSlow", "STab Sprint Reset", "Tap Reset", "Auto Sprint", "Speed Bridge", "Trajectories" -> MOVEMENT;
         case "Aim Assist", "Pearl Catch" -> COMBAT;
         case "TriggerBot", "Spear Reach", "Lunge Macro", "Spear Lunge" -> CPVP;
         case "Key Pearl" -> CRYSTAL;
         case "Stun Slam", "Breach Swap", "Mace Swap", "Auto Mace" -> MACE;
         case "Panic Disconnect" -> PANIC;
         case "Name Protect" -> PLAYER;
         case "Delay Randomizer" -> OTHER;
         default -> UNKNOWN;
      };
   }
}
