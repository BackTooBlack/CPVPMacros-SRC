package dev.priyme.legitcrystalmacro.ui;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.config.ProfileManager;
import dev.priyme.legitcrystalmacro.util.PresetUtil;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.stream.Stream;

final class ProfilesScreen {
   private static final ExecutorService ioExecutor = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LCM-Profile-IO");
      var1.setDaemon(true);
      return var1;
   });
   private final Runnable onSettingsChanged;
   private final TextField nameField = new TextField(96);
   private final TextField pathField = new TextField(2048);
   private List<String> profileNames = List.of();
   private List<String> displayNames = List.of();
   private List<ProfilesScreen.ProfileEntry> entries = List.of();
   private List<String> entryLabels = List.of();
   private String selectedProfile = "";
   private String statusMessage = "Save your current settings as a named profile.";
   private String statusLines = this.statusMessage;
   private Path currentDirectory;
   private boolean busy;
   private boolean loaded;
   private boolean dialogOpen;
   private boolean exportMode;
   private boolean cacheDirty = true;
   private int profileScroll;
   private int fileScroll;
   private Runnable confirmAction;
   private String confirmMessage = "";

   ProfilesScreen(Runnable var1) {
      this.onSettingsChanged = var1;
   }

   boolean isEditingField() {
      return this.nameField.focused || this.pathField.focused;
   }

   boolean isDialogOpen() {
      return this.dialogOpen || this.confirmAction != null;
   }

   void blurFields() {
      this.nameField.focused = this.pathField.focused = false;
   }

   void closeDialog() {
      this.blurFields();
      this.dialogOpen = false;
      this.confirmAction = null;
   }

   void ensureLoaded() {
      if (!this.loaded) {
         this.loaded = true;
         this.reloadProfiles();
      }
   }

   private static boolean isInside(double var0, double var2, int var4, int var5, int var6, int var7) {
      return var0 >= var4 && var0 < var4 + var6 && var2 >= var5 && var2 < var5 + var7;
   }

   private void setStatus(String var1) {
      this.statusMessage = var1;
      this.cacheDirty = true;
   }

   private void showError(Exception var1) {
      String var2 = var1.getMessage();
      this.setStatus(var2 == null ? var1.getClass().getSimpleName() : var2);
   }

   private <T> void runAsync(ProfilesScreen.ProfileAction<T> var1, Consumer<T> var2) {
      if (!this.busy) {
         this.busy = true;
         ioExecutor.execute(() -> {
            try {
               T var3 = var1.run();
               PresetUtil.runOnClientThread(() -> {
                  this.busy = false;

                  try {
                     var2.accept(var3);
                  } catch (Exception var4x) {
                     this.showError(var4x);
                  }
               });
            } catch (Exception var4) {
               PresetUtil.runOnClientThread(() -> {
                  this.busy = false;
                  this.showError(var4);
               });
            }
         });
      }
   }

   private void reloadProfiles() {
      this.runAsync(ProfileManager::listProfiles, var1 -> {
         this.profileNames = var1;
         this.cacheDirty = true;
         if (!this.profileNames.contains(this.selectedProfile)) {
            this.selectedProfile = "";
         }

         this.profileScroll = Math.max(0, Math.min(this.profileScroll, this.profileNames.size() - 5));
      });
   }

   private void runSync(ProfilesScreen.ProfileAction<Void> var1, String var2) {
      if (!this.busy) {
         try {
            var1.run();
            this.onSettingsChanged.run();
            this.setStatus(var2);
         } catch (Exception var4) {
            this.showError(var4);
         }
      }
   }

   private void saveProfile(boolean var1) {
      if (!this.busy) {
         try {
            String var2 = var1 ? this.selectedProfile : ProfileManager.validateProfileName(this.nameField.text);
            if (var2.isEmpty()) {
               throw new IllegalArgumentException("Select a profile first.");
            }

            String var3 = ProfileManager.toJson(MacroConfig.get());
            this.runAsync(() -> {
               if (var1) {
                  ProfileManager.overwriteProfile(var2, var3);
               } else {
                  ProfileManager.saveNewProfile(var2, var3);
               }

               return ProfileManager.listProfiles();
            }, var2x -> {
               this.profileNames = var2x;
               this.selectedProfile = var2;
               this.nameField.setText(var2);
               this.setStatus("Saved profile: " + var2);
            });
         } catch (Exception var4) {
            this.showError(var4);
         }
      }
   }

   private void loadSelectedProfile() {
      if (!this.selectedProfile.isEmpty()) {
         String var1 = this.selectedProfile;
         this.runAsync(() -> ProfileManager.loadProfile(var1), var2 -> this.runSync(() -> {
            MacroConfig.get().replaceAndSave(var2);
            return null;
         }, "Loaded profile: " + var1));
      }
   }

   private void renameSelectedProfile() {
      if (!this.selectedProfile.isEmpty()) {
         try {
            String var1 = this.selectedProfile;
            String var2 = ProfileManager.validateProfileName(this.nameField.text);
            this.runAsync(() -> {
               ProfileManager.renameProfile(var1, var2);
               return ProfileManager.listProfiles();
            }, var2x -> {
               this.profileNames = var2x;
               this.selectedProfile = var2;
               this.setStatus("Renamed profile to: " + var2);
            });
         } catch (Exception var3) {
            this.showError(var3);
         }
      }
   }

   private void askConfirm(String var1, Runnable var2) {
      this.blurFields();
      this.confirmMessage = var1;
      this.confirmAction = var2;
   }

   private void deleteSelectedProfile() {
      String var1 = this.selectedProfile;
      this.askConfirm("Delete profile \"" + var1 + "\"?", () -> this.runAsync(() -> {
         ProfileManager.deleteProfile(var1);
         return ProfileManager.listProfiles();
      }, var1xx -> {
         this.profileNames = var1xx;
         this.selectedProfile = "";
         this.nameField.setText("");
         this.setStatus("Deleted profile; a .json.bak backup remains.");
      }));
   }

   private void openFileDialog(boolean var1) {
      if (!this.busy) {
         this.blurFields();
         this.exportMode = var1;
         this.dialogOpen = true;
         this.fileScroll = 0;
         Path var2 = Path.of(System.getProperty("user.home"), "Downloads");
         this.browseDirectory(var1 ? ProfileManager.exportsDirectory() : (Files.isDirectory(var2) ? var2 : var2.getParent()));
      }
   }

   private void browseDirectory(Path var1) {
      Path var2 = var1.toAbsolutePath().normalize();
      this.runAsync(
         () -> {
            if (this.exportMode) {
               Files.createDirectories(var2);
            }

            List<ProfilesScreen.ProfileEntry> var3;
            try (Stream<Path> var2x = Files.list(var2)) {
               var3 = var2x.filter(var0 -> Files.isDirectory(var0) || var0.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
                  .sorted(
                     Comparator.<Path, Boolean>comparing(var0 -> !Files.isDirectory(var0))
                        .thenComparing(var0 -> var0.getFileName().toString(), String.CASE_INSENSITIVE_ORDER)
                  )
                  .map(
                     var0 -> new ProfilesScreen.ProfileEntry(var0, Files.isDirectory(var0), (Files.isDirectory(var0) ? "[Folder] " : "") + var0.getFileName())
                  )
                  .toList();
            }

            return var3;
         },
         var2x -> {
            this.entries = var2x;
            this.currentDirectory = var2;
            this.fileScroll = 0;
            this.cacheDirty = true;
            this.pathField.setText(this.exportMode ? var2.resolve("cpvp-config.json").toString() : var2.toString());
            this.pathField.focused = true;
         }
      );
   }

   private Path resolveEnteredPath() {
      String var1 = this.pathField.text.strip();
      if (var1.startsWith("\"") && var1.endsWith("\"") && var1.length() > 1) {
         var1 = var1.substring(1, var1.length() - 1);
      }

      if (var1.startsWith("~")) {
         var1 = System.getProperty("user.home") + var1.substring(1);
      }

      if (var1.isBlank()) {
         throw new IllegalArgumentException("Enter a file or folder path.");
      } else {
         return Path.of(var1).toAbsolutePath().normalize();
      }
   }

   private void applyPathInput(boolean var1) {
      if (!this.busy) {
         try {
            Path var2 = this.resolveEnteredPath();
            if (Files.isDirectory(var2)) {
               this.browseDirectory(var2);
               return;
            }

            if (this.exportMode) {
               if (!var2.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json")) {
                  var2 = var2.resolveSibling(var2.getFileName() + ".json");
               }

               Path var3 = var2;
               if (!var1 && Files.exists(var3)) {
                  this.askConfirm("Replace this JSON file? A backup will be saved.", () -> this.exportTo(var3, true));
               } else {
                  this.exportTo(var3, var1);
               }
            } else {
               Path var5 = var2;
               this.runAsync(() -> ProfileManager.readConfig(var5), var2x -> {
                  try {
                     MacroConfig.get().replaceAndSave(var2x);
                     this.onSettingsChanged.run();
                     this.dialogOpen = false;
                     this.blurFields();
                     this.setStatus("Imported: " + var5.getFileName());
                  } catch (Exception var4x) {
                     this.showError(var4x);
                  }
               });
            }
         } catch (Exception var4) {
            this.showError(var4);
         }
      }
   }

   private void exportTo(Path var1, boolean var2) {
      try {
         String var3 = ProfileManager.toJson(MacroConfig.get());
         this.runAsync(() -> ProfileManager.exportTo(var1, var3, var2), var1x -> {
            this.dialogOpen = false;
            this.blurFields();
            this.setStatus("Exported: " + var1x);
         });
      } catch (Exception var4) {
         this.showError(var4);
      }
   }

   private static String trimLabel(RenderContext var0, String var1, int var2) {
      if (var0.smallWidth(var1) <= var2) {
         return var1;
      } else {
         int var3 = var1.length();

         while (var3 > 0 && var0.smallWidth(var1.substring(0, var3) + "…") > var2) {
            var3 = var1.offsetByCodePoints(var3, -1);
         }

         return var1.substring(0, var3) + "…";
      }
   }

   void invalidate() {
      this.cacheDirty = true;
   }

   private void refreshLabels(RenderContext var1) {
      if (this.cacheDirty) {
         this.displayNames = this.profileNames.stream().map(var1x -> trimLabel(var1, var1x, 212)).toList();
         this.entryLabels = this.entries.stream().map(var1x -> trimLabel(var1, var1x.label, 384)).toList();
         this.statusLines = trimLabel(var1, this.statusMessage.replace('\n', ' '), 448);
         this.cacheDirty = false;
      }
   }

   private void drawButton(RenderContext var1, String var2, int var3, int var4, int var5, double var6, double var8, boolean var10) {
      var1.drawSprite(TextureSprite.RECT_R7, var3, var4, var5, 26, var10 && isInside(var6, var8, var3, var4, var5, 26) ? ThemeColors.accent : ThemeColors.card);
      var1.drawSmall(var2, var3 + (var5 - var1.smallWidth(var2)) / 2, var4 + 8, var10 ? ThemeColors.text : ThemeColors.textFaint, false);
   }

   void render(RenderContext var1, double var2, double var4) {
      this.ensureLoaded();
      this.refreshLabels(var1);
      this.drawButton(var1, "Sword Config", 176, 48, 145, var2, var4, !this.busy);
      this.drawButton(var1, "Spear Config", 329, 48, 145, var2, var4, !this.busy);
      this.drawButton(var1, "Reset defaults", 482, 48, 146, var2, var4, !this.busy);
      var1.drawHeadingMedium("Saved profiles", 176, 94, ThemeColors.text, false);
      this.nameField.render(var1, 176, 116, 284, "Profile name, e.g. CPvP");
      this.drawButton(var1, "Save new", 468, 116, 160, var2, var4, !this.busy);
      var1.drawSprite(TextureSprite.RECT_R9, 176, 150, 238, 142, ThemeColors.panel);
      var1.enableScissor(182, 156, 226, 130);

      for (int var6 = this.profileScroll; var6 < Math.min(this.profileNames.size(), this.profileScroll + 5); var6++) {
         int var7 = 156 + (var6 - this.profileScroll) * 25;
         if (this.profileNames.get(var6).equals(this.selectedProfile) || isInside(var2, var4, 182, var7, 226, 24)) {
            var1.drawSprite(
               TextureSprite.RECT_R7, 182, var7, 226, 24, this.profileNames.get(var6).equals(this.selectedProfile) ? ThemeColors.selection : ThemeColors.card
            );
         }

         var1.drawSmall(this.displayNames.get(var6), 189, var7 + 7, ThemeColors.text, false);
      }

      if (this.profileNames.isEmpty()) {
         var1.drawSmall("No saved profiles yet.", 188, 168, ThemeColors.textPlaceholder, false);
      }

      var1.disableScissor();
      boolean var8 = !this.busy && !this.selectedProfile.isEmpty();
      this.drawButton(var1, "Load", 422, 150, 99, var2, var4, var8);
      this.drawButton(var1, "Update", 529, 150, 99, var2, var4, var8);
      this.drawButton(var1, "Rename", 422, 184, 99, var2, var4, var8);
      this.drawButton(var1, "Delete", 529, 184, 99, var2, var4, var8);
      var1.drawSmall("Load, edit module settings,", 422, 236, ThemeColors.textPlaceholder, false);
      var1.drawSmall("then Update to save changes.", 422, 252, ThemeColors.textPlaceholder, false);
      var1.drawSmall("Scroll for more profiles.", 422, 276, ThemeColors.textFaint, false);
      this.drawButton(var1, "Import JSON", 176, 304, 222, var2, var4, !this.busy);
      this.drawButton(var1, "Export JSON", 406, 304, 222, var2, var4, !this.busy);
      var1.drawSmall(this.busy ? "Working…" : this.statusLines, 176, 344, ThemeColors.textPlaceholder, false);
      if (this.dialogOpen) {
         this.renderFileDialog(var1, var2, var4);
      }

      if (this.confirmAction != null) {
         var1.newRootLayer();
         var1.drawSprite(TextureSprite.RECT_R14, 188, 130, 428, 112, ThemeColors.overlay);
         var1.drawSmall(trimLabel(var1, this.confirmMessage, 400), 202, 150, ThemeColors.text, false);
         this.drawButton(var1, "Cancel", 386, 196, 99, var2, var4, !this.busy);
         this.drawButton(var1, "Confirm", 493, 196, 99, var2, var4, !this.busy);
      }
   }

   private void renderFileDialog(RenderContext var1, double var2, double var4) {
      var1.newRootLayer();
      var1.drawSprite(TextureSprite.RECT_R14, 188, 68, 428, 266, ThemeColors.overlay);
      var1.drawHeadingMedium(this.exportMode ? "Export configuration" : "Import configuration", 200, 80, ThemeColors.text, false);
      this.drawButton(var1, "Up", 556, 76, 48, var2, var4, !this.busy);
      this.pathField.render(var1, 200, 108, 344, "Paste a file or folder path");
      this.drawButton(var1, "Go", 552, 108, 52, var2, var4, !this.busy);
      var1.enableScissor(200, 144, 404, 130);

      for (int var6 = this.fileScroll; var6 < Math.min(this.entries.size(), this.fileScroll + 5); var6++) {
         int var7 = 144 + (var6 - this.fileScroll) * 25;
         if (isInside(var2, var4, 200, var7, 404, 24)) {
            var1.drawSprite(TextureSprite.RECT_R7, 200, var7, 404, 24, ThemeColors.card);
         }

         var1.drawSmall(this.entryLabels.get(var6), 208, var7 + 7, this.entries.get(var6).directory ? ThemeColors.accentAlt : ThemeColors.text, false);
      }

      if (this.entries.isEmpty()) {
         var1.drawSmall("No JSON files in this folder.", 208, 152, ThemeColors.textPlaceholder, false);
      }

      var1.disableScissor();
      var1.drawSmall("Ctrl+V: paste path · Enter: open / confirm", 200, 282, ThemeColors.textPlaceholder, false);
      this.drawButton(var1, "Cancel", 390, 300, 99, var2, var4, !this.busy);
      this.drawButton(var1, this.exportMode ? "Save" : "Import", 497, 300, 107, var2, var4, !this.busy);
   }

   boolean mouseClicked(double var1, double var3, int var5) {
      if (var5 != 0 || this.busy) {
         return true;
      } else if (this.confirmAction != null) {
         if (isInside(var1, var3, 386, 196, 99, 26)) {
            this.confirmAction = null;
         } else if (isInside(var1, var3, 493, 196, 99, 26)) {
            Runnable var9 = this.confirmAction;
            this.confirmAction = null;
            var9.run();
         }

         return true;
      } else if (this.dialogOpen) {
         this.pathField.focused = isInside(var1, var3, 200, 108, 344, 26);
         if (isInside(var1, var3, 390, 300, 99, 26)) {
            this.dialogOpen = false;
            this.blurFields();
         } else if (isInside(var1, var3, 497, 300, 107, 26) || isInside(var1, var3, 552, 108, 52, 26)) {
            this.applyPathInput(false);
         } else if (isInside(var1, var3, 556, 76, 48, 26) && this.currentDirectory != null && this.currentDirectory.getParent() != null) {
            this.browseDirectory(this.currentDirectory.getParent());
         } else if (isInside(var1, var3, 200, 144, 404, 125)) {
            int var8 = this.fileScroll + (int)(var3 - 144.0) / 25;
            if (var8 < this.entries.size()) {
               ProfilesScreen.ProfileEntry var7 = this.entries.get(var8);
               if (var7.directory) {
                  this.browseDirectory(var7.path);
               } else {
                  this.pathField.setText(var7.path.toString());
                  this.pathField.focused = true;
               }
            }
         }

         return true;
      } else {
         this.nameField.focused = isInside(var1, var3, 176, 116, 284, 26);
         if (isInside(var1, var3, 176, 48, 145, 26)) {
            this.runSync(() -> {
               PresetUtil.loadAndApplyPreset("Sword Config");
               return null;
            }, "Applied Sword Config; your personal keybinds are preserved.");
         } else if (isInside(var1, var3, 329, 48, 145, 26)) {
            this.runSync(() -> {
               PresetUtil.loadAndApplyPreset("Spear Config");
               return null;
            }, "Applied Spear Config; your personal keybinds are preserved.");
         } else if (isInside(var1, var3, 482, 48, 146, 26)) {
            this.askConfirm("Reset all active settings? A backup will be saved.", () -> this.runSync(() -> {
               MacroConfig.get().resetToDefaults();
               return null;
            }, "Default settings restored."));
         } else if (isInside(var1, var3, 468, 116, 160, 26)) {
            this.saveProfile(false);
         } else if (isInside(var1, var3, 182, 156, 226, 125)) {
            int var6 = this.profileScroll + (int)(var3 - 156.0) / 25;
            if (var6 < this.profileNames.size()) {
               this.selectedProfile = this.profileNames.get(var6);
               this.nameField.setText(this.selectedProfile);
            }
         } else if (!this.selectedProfile.isEmpty() && isInside(var1, var3, 422, 150, 99, 26)) {
            this.loadSelectedProfile();
         } else if (!this.selectedProfile.isEmpty() && isInside(var1, var3, 529, 150, 99, 26)) {
            this.saveProfile(true);
         } else if (!this.selectedProfile.isEmpty() && isInside(var1, var3, 422, 184, 99, 26)) {
            this.renameSelectedProfile();
         } else if (!this.selectedProfile.isEmpty() && isInside(var1, var3, 529, 184, 99, 26)) {
            this.deleteSelectedProfile();
         } else if (isInside(var1, var3, 176, 304, 222, 26)) {
            this.openFileDialog(false);
         } else if (isInside(var1, var3, 406, 304, 222, 26)) {
            this.openFileDialog(true);
         }

         return true;
      }
   }

   boolean mouseScrolled(double var1, double var3, double var5) {
      if (this.confirmAction == null && !this.busy) {
         if (this.dialogOpen && isInside(var1, var3, 200, 144, 404, 130)) {
            this.fileScroll = Math.max(0, Math.min(Math.max(0, this.entries.size() - 5), this.fileScroll - (int)Math.signum(var5) * 3));
         } else if (!this.dialogOpen && isInside(var1, var3, 176, 150, 238, 142)) {
            this.profileScroll = Math.max(0, Math.min(Math.max(0, this.profileNames.size() - 5), this.profileScroll - (int)Math.signum(var5) * 3));
         }

         return true;
      } else {
         return true;
      }
   }

   boolean keyPressed(int var1, int var2, RenderContext var3) {
      if (var1 == 256) {
         if (this.confirmAction != null) {
            this.confirmAction = null;
            return true;
         } else if (this.dialogOpen) {
            this.dialogOpen = false;
            this.blurFields();
            return true;
         } else if (this.isEditingField()) {
            this.blurFields();
            return true;
         } else {
            return false;
         }
      } else if (this.busy) {
         return true;
      } else if (this.confirmAction != null) {
         return true;
      } else if (var1 != 257 && var1 != 335) {
         if (var1 == 258) {
            if (this.dialogOpen) {
               this.pathField.focused = !this.pathField.focused;
            } else {
               this.nameField.focused = !this.nameField.focused;
            }

            return true;
         } else {
            return this.dialogOpen ? this.pathField.keyPressed(var1, var2, var3) : this.nameField.keyPressed(var1, var2, var3);
         }
      } else {
         if (this.dialogOpen) {
            this.applyPathInput(false);
         } else if (this.nameField.focused) {
            this.saveProfile(false);
         }

         return true;
      }
   }

   boolean charTyped(char var1) {
      return !this.busy && this.confirmAction == null && (this.dialogOpen ? this.pathField.charTyped(var1) : this.nameField.charTyped(var1));
   }

   @FunctionalInterface
   private interface ProfileAction<T> {
      T run() throws Exception;
   }

   private record ProfileEntry(Path path, boolean directory, String label) {
   }
}
