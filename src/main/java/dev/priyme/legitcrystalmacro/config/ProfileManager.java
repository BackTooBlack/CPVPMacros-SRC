package dev.priyme.legitcrystalmacro.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public final class ProfileManager {
   private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private static final long maxFileSize = 1048576L;

   private ProfileManager() {
   }

   public static Path profilesDirectory() {
      return MacroConfig.configPath().toAbsolutePath().getParent().resolve("legitcrystalmacro/profiles");
   }

   public static Path exportsDirectory() {
      return profilesDirectory().getParent().resolve("exports");
   }

   public static List<String> listProfiles() throws IOException {
      Path var0 = profilesDirectory();
      Files.createDirectories(var0);

      List<String> var2;
      try (Stream<Path> var1 = Files.list(var0)) {
         var2 = var1.filter(var0x -> Files.isRegularFile(var0x, LinkOption.NOFOLLOW_LINKS))
            .map(var0x -> var0x.getFileName().toString())
            .filter(var0x -> var0x.endsWith(".json"))
            .map(var0x -> var0x.substring(0, var0x.length() - 5))
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .toList();
      }

      return var2;
   }

   public static String validateProfileName(String var0) {
      String var1 = var0 == null ? "" : var0.strip();
      if (var1.isEmpty()
         || var1.codePointCount(0, var1.length()) > 48
         || !var1.codePoints().allMatch(var0x -> Character.isLetterOrDigit(var0x) || var0x == 32 || var0x == 95 || var0x == 45)) {
         throw new IllegalArgumentException("Use 1-48 letters, numbers, spaces, _ or -.");
      } else if (var1.matches("(?i)CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9]")) {
         throw new IllegalArgumentException("This name is reserved by Windows.");
      } else {
         return var1;
      }
   }

   private static Path profilePath(String var0) {
      return profilesDirectory().resolve(validateProfileName(var0) + ".json");
   }

   private static void requireRegularFile(Path var0) throws IOException {
      if (Files.isSymbolicLink(var0) || Files.exists(var0) && !Files.isRegularFile(var0)) {
         throw new IOException("Expected a regular file: " + var0.getFileName());
      }
   }

   private static Path resolveExistingProfile(String var0) throws IOException {
      String var1 = validateProfileName(var0);

      for (String var3 : listProfiles()) {
         if (var3.equalsIgnoreCase(var1)) {
            return profilePath(var3);
         }
      }

      throw new NoSuchFileException("Profile not found: " + var1);
   }

   public static String toJson(MacroConfig var0) {
      MacroConfig var1 = (MacroConfig)gson.fromJson(gson.toJson(var0), MacroConfig.class);
      var1.sanitize();
      return gson.toJson(var1);
   }

   public static MacroConfig readConfig(Path var0) throws IOException {
      requireRegularFile(var0);
      if (Files.size(var0) > 1048576L) {
         throw new IOException("Config exceeds 1 MB.");
      } else {
         try {
            MacroConfig var6;
            try (BufferedReader var1 = Files.newBufferedReader(var0, StandardCharsets.UTF_8)) {
               JsonElement var2 = JsonParser.parseReader(var1);
               if (!var2.isJsonObject()) {
                  throw new IllegalArgumentException("Expected a JSON config object.");
               }

               JsonObject var3 = var2.getAsJsonObject();
               boolean var4 = Arrays.stream(MacroConfig.class.getFields())
                  .filter(var0x -> !Modifier.isStatic(var0x.getModifiers()))
                  .anyMatch(var1x -> var3.has(var1x.getName()));
               if (!var4) {
                  throw new IllegalArgumentException("No CPvP Macros settings found in this file.");
               }

               MacroConfig var5 = (MacroConfig)gson.fromJson(var3, MacroConfig.class);
               var5.sanitize();
               gson.toJson(var5);
               var6 = var5;
            }

            return var6;
         } catch (RuntimeException var9) {
            throw new IOException("Invalid config: " + var9.getMessage(), var9);
         }
      }
   }

   public static MacroConfig loadProfile(String var0) throws IOException {
      return readConfig(resolveExistingProfile(var0));
   }

   public static void saveNewProfile(String var0, String var1) throws IOException {
      String var2 = validateProfileName(var0);
      if (listProfiles().stream().anyMatch(var1x -> var1x.equalsIgnoreCase(var2))) {
         throw new FileAlreadyExistsException("A profile with this name already exists.");
      } else {
         writeProfileFile(profilePath(var2), var1, false);
      }
   }

   public static void overwriteProfile(String var0, String var1) throws IOException {
      writeProfileFile(resolveExistingProfile(var0), var1, true);
   }

   public static void renameProfile(String var0, String var1) throws IOException {
      Path var2 = resolveExistingProfile(var0);
      String var3 = validateProfileName(var1);
      if (var0.equalsIgnoreCase(var3)) {
         if (!var2.getFileName().toString().equals(var3 + ".json")) {
            throw new IOException("Use a different name; letter case alone does not rename a profile.");
         }
      } else if (listProfiles().stream().anyMatch(var1x -> var1x.equalsIgnoreCase(var3))) {
         throw new FileAlreadyExistsException("A profile with this name already exists.");
      } else {
         Files.move(var2, profilePath(var3));
      }
   }

   public static void deleteProfile(String var0) throws IOException {
      Path var1 = resolveExistingProfile(var0);
      backupFile(var1);
      Files.delete(var1);
   }

   public static Path exportTo(Path var0, String var1, boolean var2) throws IOException {
      Path var3 = var0.toAbsolutePath().normalize();
      if (!var3.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json")) {
         var3 = var3.resolveSibling(var3.getFileName() + ".json");
      }

      if (var3.equals(MacroConfig.configPath().toAbsolutePath().normalize())) {
         throw new IOException("Choose a separate export file, not the active config.");
      } else {
         writeProfileFile(var3, var1, var2);
         return var3;
      }
   }

   private static void backupFile(Path var0) throws IOException {
      Path var1 = var0.resolveSibling(var0.getFileName() + ".bak");
      requireRegularFile(var0);
      requireRegularFile(var1);
      writeAtomically(var1, Files.readString(var0, StandardCharsets.UTF_8), true);
   }

   private static void writeProfileFile(Path var0, String var1, boolean var2) throws IOException {
      requireRegularFile(var0);
      Files.createDirectories(var0.toAbsolutePath().getParent());
      if (Files.exists(var0)) {
         if (!var2) {
            throw new FileAlreadyExistsException(var0.toString());
         }

         backupFile(var0);
      }

      writeAtomically(var0, var1, var2);
   }

   private static void writeAtomically(Path var0, String var1, boolean var2) throws IOException {
      Path var3 = Files.createTempFile(var0.toAbsolutePath().getParent(), "cpvp-config-", ".tmp");

      try {
         Files.writeString(var3, var1, StandardCharsets.UTF_8);
         if (!var2) {
            Files.move(var3, var0);
         } else {
            try {
               Files.move(var3, var0, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException var8) {
               Files.move(var3, var0, StandardCopyOption.REPLACE_EXISTING);
            }
         }
      } finally {
         Files.deleteIfExists(var3);
      }
   }
}
