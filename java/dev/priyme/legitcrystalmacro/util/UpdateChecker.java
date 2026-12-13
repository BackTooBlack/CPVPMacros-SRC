package dev.priyme.legitcrystalmacro.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.priyme.legitcrystalmacro.LegitCrystalMacroClient;
import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.ui.UpdateScreen;
import java.awt.Desktop;
import java.awt.Desktop.Action;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

public final class UpdateChecker {
   public static final String versionApiUrl = "https://api.modrinth.com/v2/project/cpvp-macros/version";
   public static final String modrinthUrl = "https://modrinth.com/mod/cpvp-macros";
   private static volatile String latestVersion = null;
   private static volatile boolean checked = false;
   private static volatile boolean updateAvailable = false;
   private static volatile boolean checkFailed = false;
   private static volatile boolean notified = false;

   private UpdateChecker() {
   }

   public static void checkForUpdates() {
      MacroConfig var0 = MacroConfig.get();
      if (var0 != null && var0.checkUpdates) {
         checked = false;
         checkFailed = false;
         updateAvailable = false;
         latestVersion = null;
         CompletableFuture.runAsync(() -> {
            try {
               URL var0x = new URI("https://api.modrinth.com/v2/project/cpvp-macros/version").toURL();
               HttpURLConnection var1 = (HttpURLConnection)var0x.openConnection();
               var1.setRequestMethod("GET");
               var1.setConnectTimeout(4000);
               var1.setReadTimeout(4000);
               var1.setRequestProperty("User-Agent", "CPvP-Macros/3.7");
               if (var1.getResponseCode() == 200) {
                  try (BufferedReader var2 = new BufferedReader(new InputStreamReader(var1.getInputStream(), StandardCharsets.UTF_8))) {
                     JsonArray var3 = JsonParser.parseReader(var2).getAsJsonArray();
                     if (var3 != null && var3.size() > 0) {
                        String var4 = null;

                        for (int var5 = 0; var5 < var3.size(); var5++) {
                           JsonObject var6 = var3.get(var5).getAsJsonObject();
                           if (var6.has("version_number")) {
                              String var7 = var6.get("version_number").getAsString();
                              if (var4 == null || isNewerVersion(var4, var7)) {
                                 var4 = var7;
                              }
                           }
                        }

                        if (var4 != null) {
                           latestVersion = var4;
                           updateAvailable = isNewerVersion("3.7", var4);
                        }
                     }
                  }
               } else {
                  checkFailed = true;
               }
            } catch (Throwable var15) {
               checkFailed = true;
            } finally {
               if (Boolean.getBoolean("cpvp.testUpdate")) {
                  updateAvailable = true;
                  if (latestVersion == null) {
                     latestVersion = "3.7";
                  }
               }

               checked = true;
            }
         });
      }
   }

   public static boolean hasChecked() {
      return checked;
   }

   public static boolean hasFailed() {
      return checkFailed;
   }

   public static boolean isUpdateAvailable() {
      return checked && updateAvailable || Boolean.getBoolean("cpvp.testUpdate");
   }

   public static String getLatestVersion() {
      return latestVersion != null ? latestVersion : "3.7";
   }

   public static boolean hasNotified() {
      return notified;
   }

   public static void markNotified() {
      notified = true;
   }

   public static void showUpdateScreenIfAvailable(Object var0, Object var1) {
      if (!notified) {
         MacroConfig var2 = LegitCrystalMacroClient.config;
         if (var2 == null || var2.checkUpdates) {
            if (checked) {
               if (isUpdateAvailable()) {
                  notified = true;
                  InputUtil.setScreenIfClient(var0, new UpdateScreen(var1));
               }
            }
         }
      }
   }

   public static void openModrinthPage() {
      openUrl("https://modrinth.com/mod/cpvp-macros");
   }

   public static void openUrl(String var0) {
      try {
         if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Action.BROWSE)) {
            Desktop.getDesktop().browse(new URI(var0));
            return;
         }
      } catch (Throwable var3) {
      }

      try {
         String var1 = System.getProperty("os.name", "").toLowerCase();
         if (var1.contains("win")) {
            new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", var0).start();
         } else if (var1.contains("mac")) {
            new ProcessBuilder("open", var0).start();
         } else {
            new ProcessBuilder("xdg-open", var0).start();
         }
      } catch (Throwable var2) {
      }
   }

   public static boolean isNewerVersion(String var0, String var1) {
      if (var0 != null && var1 != null) {
         String var2 = var0.split("-")[0].trim();
         String var3 = var1.split("-")[0].trim();
         String[] var4 = var2.split("\\.");
         String[] var5 = var3.split("\\.");
         int var6 = Math.max(var4.length, var5.length);

         for (int var7 = 0; var7 < var6; var7++) {
            int var8 = var7 < var4.length ? parseVersionNumber(var4[var7]) : 0;
            int var9 = var7 < var5.length ? parseVersionNumber(var5[var7]) : 0;
            if (var9 > var8) {
               return true;
            }

            if (var9 < var8) {
               return false;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static int parseVersionNumber(String var0) {
      try {
         return Integer.parseInt(var0.replaceAll("[^\\d]", ""));
      } catch (NumberFormatException var2) {
         return 0;
      }
   }
}
