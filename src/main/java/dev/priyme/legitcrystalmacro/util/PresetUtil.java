package dev.priyme.legitcrystalmacro.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.priyme.legitcrystalmacro.config.MacroConfig;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class PresetUtil {
   private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

   private PresetUtil() {
   }

   public static void runOnClientThread(Runnable var0) {
      MinecraftClient.getInstance().execute(var0);
   }

   public static void applyPreset(String var0) {
      applyPreset(var0, null);
   }

   public static void applyPreset(String var0, Runnable var1) {
      try {
         loadAndApplyPreset(var0);
         sendMessage("Successfully applied preset: " + var0);
         if (var1 != null) {
            runOnClientThread(var1);
         }
      } catch (Exception var3) {
         sendMessage("Failed to apply preset: " + var3.getMessage());
      }
   }

   public static void loadAndApplyPreset(String var0) throws IOException {
      String var2 = var0.toLowerCase(Locale.ROOT);

      String var1 = switch (var2) {
         case "sword config" -> "sword_config.json";
         case "spear config" -> "spear_config.json";
         default -> throw new IOException("Unknown preset: " + var0);
      };

      MacroConfig var8;
      try (InputStream var9 = PresetUtil.class.getResourceAsStream("/assets/legitcrystalmacro/presets/" + var1)) {
         if (var9 == null) {
            throw new IOException("Preset resource not found: " + var0);
         }

         var8 = (MacroConfig)gson.fromJson(new InputStreamReader(var9, StandardCharsets.UTF_8), MacroConfig.class);
      }

      if (var8 == null) {
         throw new IOException("Invalid preset: " + var0);
      } else {
         MacroConfig var10 = MacroConfig.get();
         if (var10 == null) {
            throw new IOException("Configuration is not initialized");
         } else {
            var8.playerNameProtectEnabled = var10.playerNameProtectEnabled;
            var8.playerNameProtectFakeName = var10.playerNameProtectFakeName;
            var8.playerNameProtectOriginalName = var10.playerNameProtectOriginalName;
            var8.playerPanicEnabled = var10.playerPanicEnabled;
            var8.playerPanicKey = var10.playerPanicKey;
            var8.playerPanicHealth = var10.playerPanicHealth;
            var8.playerPingSpoofEnabled = var10.playerPingSpoofEnabled;
            var8.checkUpdates = var10.checkUpdates;
            if (var10.spearLungeKey >= 0) {
               var8.spearLungeKey = var10.spearLungeKey;
            }

            var8.customCrosshairEnabled = var10.customCrosshairEnabled;
            var8.crosshairStyle = var10.crosshairStyle;
            var8.crosshairSize = var10.crosshairSize;
            var8.crosshairGap = var10.crosshairGap;
            var8.crosshairColor = var10.crosshairColor;
            var8.capesOrbitEnabled = var10.capesOrbitEnabled;
            var8.orbitSpeed = var10.orbitSpeed;
            var8.orbitRadius = var10.orbitRadius;
            var8.orbitCount = var10.orbitCount;
            var8.moduleKeybinds = new HashMap<>(var10.moduleKeybinds);
            var10.replaceAndSave(var8);
         }
      }
   }

   public static void resetToDefaults() {
      try {
         MacroConfig.get().resetToDefaults();
         sendMessage("Default configuration restored; previous settings backed up.");
      } catch (Exception var1) {
         sendMessage("Failed to reset config: " + var1.getMessage());
      }
   }

   private static void sendMessage(String var0) {
      runOnClientThread(() -> {
         MinecraftClient var1 = MinecraftClient.getInstance();
         if (var1.player != null) {
            var1.player.sendMessage(Text.literal("§7[§dCPvP§7] " + var0), false);
         }
      });
   }
}
