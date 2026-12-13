package dev.priyme.legitcrystalmacro.ui;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

public final class SettingSearch {
   private SettingSearch() {
   }

   public static String getCategoryName(ModuleRegistry.Module var0) {
      return var0.category != null && !var0.category.isBlank() && !var0.category.equals("All") ? var0.category : "Other";
   }

   public static List<String> getCategoryTabs(List<ModuleRegistry.Module> var0) {
      LinkedHashSet<String> var1 = new LinkedHashSet<>();

      for (ModuleRegistry.Module var3 : var0) {
         var1.add(getCategoryName(var3));
      }

      ArrayList<String> var5 = new ArrayList<>();
      var5.add("All");
      if (var1.size() > 5) {
         for (String var4 : var1) {
            if (!var4.equals("Other") && var5.size() < 5) {
               var5.add(var4);
            }
         }

         var5.add("Other");
      } else {
         var5.addAll(var1);
      }

      return List.copyOf(var5);
   }

   public static boolean matchesCategory(ModuleRegistry.Module var0, List<String> var1, String var2) {
      String var3 = getCategoryName(var0);
      return var2.equals("All") || var2.equals(var1.contains(var3) ? var3 : "Other");
   }

   public static boolean matchesSearch(ModuleRegistry.Module var0, String var1) {
      return var0.name.toLowerCase(Locale.ROOT).contains(var1) || var0.description.toLowerCase(Locale.ROOT).contains(var1);
   }
}
