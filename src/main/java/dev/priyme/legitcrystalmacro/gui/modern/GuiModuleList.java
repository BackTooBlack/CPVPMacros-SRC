package dev.priyme.legitcrystalmacro.gui.modern;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.ui.ModuleRegistry;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;

public final class GuiModuleList {
   public final Map<String, List<ModuleRegistry.Module>> categories;
   private final Map<String, List<Object>> defaultSettings = new HashMap<>();
   private final Map<String, Integer> defaultKeys = new HashMap<>();

   public GuiModuleList() {
      MacroConfig var1 = Objects.requireNonNull(MacroConfig.get(), "Config must be initialized before opening the GUI");
      this.categories = loadCategories();

      try {
         MacroConfig.setInstance(new MacroConfig());
         loadCategories().values().forEach(var1x -> var1x.forEach(var1xx -> {
            this.defaultSettings.put(var1xx.name, var1xx.settings.stream().map(var0 -> var0.valueGetter.get()).toList());
            this.defaultKeys.put(var1xx.name, var1xx.keyGetter.get());
         }));
      } finally {
         MacroConfig.setInstance(var1);
      }
   }

   private static Map<String, List<ModuleRegistry.Module>> loadCategories() {
      LinkedHashMap var0 = new LinkedHashMap();
      new ModuleRegistry().getCategories().forEach((var1, var2) -> var0.put(var1, List.copyOf(var2)));
      return Collections.unmodifiableMap(var0);
   }

   public List<ModuleRegistry.Module> getAllModules() {
      return this.categories.values().stream().flatMap(Collection::stream).toList();
   }

   public long getActiveModuleCount() {
      return this.categories.values().stream().flatMap(Collection::stream).filter(ModuleRegistry.Module::isEnabled).count();
   }

   public String getCategoryName(ModuleRegistry.Module var1) {
      return this.categories.entrySet().stream().filter(var1x -> var1x.getValue().contains(var1)).map(Entry::getKey).findFirst().orElse("");
   }

   public List<ModuleRegistry.Module> filterModules(String var1, boolean var2, String var3) {
      String var4 = var3.strip().toLowerCase(Locale.ROOT);
      List<ModuleRegistry.Module> var5 = var4.isEmpty() ? this.categories.getOrDefault(var1, List.of()) : this.getAllModules();
      return var5.stream()
         .filter(var1x -> !var2 || var1x.isEnabled())
         .filter(var1x -> var4.isEmpty() || (var1x.name + " " + var1x.description).toLowerCase(Locale.ROOT).contains(var4))
         .toList();
   }

   public void resetToDefaults(ModuleRegistry.Module var1) {
      List var2 = this.defaultSettings.get(var1.name);
      if (var2 != null && var2.size() == var1.settings.size()) {
         for (int var3 = 0; var3 < var2.size(); var3++) {
            var1.settings.get(var3).valueSetter.accept(var2.get(var3));
         }

         var1.keySetter.accept(this.defaultKeys.get(var1.name));
         MacroConfig.get().save();
      } else {
         throw new IllegalStateException("Default settings do not match module " + var1.name);
      }
   }

   public static int getSettingHeight(ModuleRegistry.Setting var0) {
      return switch (var0.type) {
         case BOOLEAN -> 29;
         case NUMBER -> 46;
         case MODE, KEYBIND -> 48;
      };
   }
}
