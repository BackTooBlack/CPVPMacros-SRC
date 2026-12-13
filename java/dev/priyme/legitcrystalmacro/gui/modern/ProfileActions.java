package dev.priyme.legitcrystalmacro.gui.modern;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.config.ProfileManager;
import dev.priyme.legitcrystalmacro.util.PresetUtil;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

final class ProfileActions {
   private static final ExecutorService executor = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "CPvP-Modern-Profiles");
      var1.setDaemon(true);
      return var1;
   });
   List<ProfileActions.ProfileInfo> profiles = List.of();
   String selectedProfile = "";
   String activeProfile = "";
   String statusMessage = "Profiles are stored locally.";
   String pendingDelete = "";
   boolean busy;

   private static List<ProfileActions.ProfileInfo> loadProfiles() throws Exception {
      ArrayList var0 = new ArrayList();

      for (String var2 : ProfileManager.listProfiles()) {
         FileTime var3 = Files.getLastModifiedTime(ProfileManager.profilesDirectory().resolve(var2 + ".json"));
         String var4 = DateTimeFormatter.ofPattern("dd MMM HH:mm", Locale.ROOT).format(var3.toInstant().atZone(ZoneId.systemDefault()));
         var0.add(new ProfileActions.ProfileInfo(var2, var4));
      }

      return List.copyOf(var0);
   }

   private <T> void runAsync(ProfileActions.ProfileAction<T> var1, Consumer<T> var2) {
      if (!this.busy) {
         this.busy = true;
         executor.execute(() -> {
            try {
               T var3 = var1.run();
               PresetUtil.runOnClientThread(() -> {
                  this.busy = false;

                  try {
                     var2.accept(var3);
                  } catch (Exception var4x) {
                     this.handleError(var4x);
                  }
               });
            } catch (Exception var4) {
               PresetUtil.runOnClientThread(() -> {
                  this.busy = false;
                  this.handleError(var4);
               });
            }
         });
      }
   }

   private void handleError(Exception var1) {
      this.busy = false;
      this.statusMessage = var1.getMessage() == null ? var1.getClass().getSimpleName() : var1.getMessage();
   }

   void refreshProfiles() {
      this.runAsync(ProfileActions::loadProfiles, var1 -> this.profiles = var1);
   }

   void createProfile(String var1) {
      try {
         String var2 = ProfileManager.validateProfileName(var1);
         String var3 = ProfileManager.toJson(MacroConfig.get());
         this.runAsync(() -> {
            ProfileManager.saveNewProfile(var2, var3);
            return loadProfiles();
         }, var2x -> {
            this.profiles = var2x;
            this.activeProfile = this.selectedProfile = var2;
            this.statusMessage = "Created " + var2;
         });
      } catch (Exception var4) {
         this.handleError(var4);
      }
   }

   void loadProfile(String var1) {
      this.selectedProfile = var1;
      this.runAsync(() -> ProfileManager.loadProfile(var1), var2 -> {
         try {
            MacroConfig.get().replaceAndSave(var2);
            this.activeProfile = var1;
            this.statusMessage = "Loaded " + var1;
         } catch (Exception var4) {
            this.handleError(var4);
         }
      });
   }

   void updateProfile() {
      if (!this.selectedProfile.isBlank()) {
         String var1 = this.selectedProfile;
         String var2 = ProfileManager.toJson(MacroConfig.get());
         this.runAsync(() -> {
            ProfileManager.overwriteProfile(var1, var2);
            return loadProfiles();
         }, var2x -> {
            this.profiles = var2x;
            this.activeProfile = var1;
            this.statusMessage = "Updated " + var1 + "; backup saved.";
         });
      }
   }

   void renameProfile(String var1) {
      if (!this.selectedProfile.isBlank()) {
         String var2 = this.selectedProfile;

         try {
            String var3 = ProfileManager.validateProfileName(var1);
            this.runAsync(() -> {
               ProfileManager.renameProfile(var2, var3);
               return loadProfiles();
            }, var3x -> {
               this.profiles = var3x;
               this.selectedProfile = var3;
               if (this.activeProfile.equals(var2)) {
                  this.activeProfile = var3;
               }

               this.statusMessage = "Renamed to " + var3;
            });
         } catch (Exception var4) {
            this.handleError(var4);
         }
      }
   }

   void copyProfile(String var1) {
      if (!this.selectedProfile.isBlank()) {
         String var2 = this.selectedProfile;

         try {
            String var3 = ProfileManager.validateProfileName(var1);
            this.runAsync(() -> {
               ProfileManager.saveNewProfile(var3, ProfileManager.toJson(ProfileManager.loadProfile(var2)));
               return loadProfiles();
            }, var2x -> {
               this.profiles = var2x;
               this.selectedProfile = var3;
               this.statusMessage = "Copied to " + var3;
            });
         } catch (Exception var4) {
            this.handleError(var4);
         }
      }
   }

   void deleteProfile(String var1) {
      if (!this.pendingDelete.equals(var1)) {
         this.pendingDelete = var1;
         this.statusMessage = "Click Delete again to remove " + var1 + " (backup retained).";
      } else {
         this.pendingDelete = "";
         this.runAsync(() -> {
            ProfileManager.deleteProfile(var1);
            return loadProfiles();
         }, var2 -> {
            this.profiles = var2;
            if (this.activeProfile.equals(var1)) {
               this.activeProfile = "";
            }

            if (this.selectedProfile.equals(var1)) {
               this.selectedProfile = "";
            }

            this.statusMessage = "Deleted " + var1 + "; backup retained.";
         });
      }
   }

   void importJson(String var1) {
      if (var1.getBytes(StandardCharsets.UTF_8).length > 1048576) {
         this.statusMessage = "Config exceeds 1 MB.";
      } else {
         this.runAsync(() -> {
            Files.createDirectories(ProfileManager.exportsDirectory());
            Path var1x = Files.createTempFile(ProfileManager.exportsDirectory(), "clipboard-", ".json");

            MacroConfig var2;
            try {
               Files.writeString(var1x, var1, StandardCharsets.UTF_8);
               var2 = ProfileManager.readConfig(var1x);
            } finally {
               Files.deleteIfExists(var1x);
            }

            return var2;
         }, var1x -> {
            try {
               MacroConfig.get().replaceAndSave(var1x);
               this.activeProfile = "";
               this.statusMessage = "Imported JSON from clipboard; previous config backed up.";
            } catch (Exception var3) {
               this.handleError(var3);
            }
         });
      }
   }

   @FunctionalInterface
   interface ProfileAction<T> {
      T run() throws Exception;
   }

   record ProfileInfo(String name, String modifiedAt) {
   }
}
