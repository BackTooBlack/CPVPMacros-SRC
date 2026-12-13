package dev.priyme.legitcrystalmacro.util;

import com.mojang.authlib.GameProfile;
import dev.priyme.legitcrystalmacro.config.MacroConfig;
import java.lang.reflect.Method;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public final class NameProtectUtil {
   private NameProtectUtil() {
   }

   public static String protectName(String var0) {
      MacroConfig var1 = MacroConfig.get();
      if (var1 != null && var1.playerNameProtectEnabled) {
         return var1.playerNameProtectFakeName != null && !var1.playerNameProtectFakeName.trim().isEmpty() ? var1.playerNameProtectFakeName.trim() : "⚡「 幽霊 」⚡";
      } else {
         return var0 != null ? var0 : "⚡「 幽霊 」⚡";
      }
   }

   public static String getProfileName(GameProfile var0) {
      if (var0 == null) {
         return null;
      } else {
         try {
            Method var1 = var0.getClass().getMethod("name");
            return (String)var1.invoke(var0);
         } catch (Throwable var4) {
            try {
               Method var2 = var0.getClass().getMethod("getName");
               return (String)var2.invoke(var0);
            } catch (Throwable var3) {
               return null;
            }
         }
      }
   }

   public static UUID getProfileId(GameProfile var0) {
      if (var0 == null) {
         return null;
      } else {
         try {
            Method var1 = var0.getClass().getMethod("id");
            return (UUID)var1.invoke(var0);
         } catch (Throwable var4) {
            try {
               Method var2 = var0.getClass().getMethod("getId");
               return (UUID)var2.invoke(var0);
            } catch (Throwable var3) {
               return null;
            }
         }
      }
   }

   public static boolean isLocalPlayer(PlayerEntity var0, GameProfile var1, MinecraftClient var2) {
      if (var2 == null) {
         return false;
      } else {
         if (var0 != null && var2.player != null) {
            if (var0 == var2.player) {
               return true;
            }

            if (var0.getUuid() != null && var0.getUuid().equals(var2.player.getUuid())) {
               return true;
            }
         }

         if (var1 != null) {
            UUID var3 = getProfileId(var1);
            if (var2.player != null && var3 != null && var3.equals(var2.player.getUuid())) {
               return true;
            }

            String var4 = getProfileName(var1);
            if (var2.getSession() != null && var4 != null && var4.equalsIgnoreCase(var2.getSession().getUsername())) {
               return true;
            }
         }

         return false;
      }
   }

   public static String getPlayerName(PlayerEntity var0, GameProfile var1, MinecraftClient var2) {
      if (var1 != null) {
         String var3 = getProfileName(var1);
         if (var3 != null && !var3.isEmpty()) {
            return var3;
         }
      }

      if (var2 != null && var2.getSession() != null && var2.getSession().getUsername() != null) {
         return var2.getSession().getUsername();
      } else {
         return var0 != null ? var0.getNameForScoreboard() : "";
      }
   }

   public static Text protectText(Text var0, String var1, String var2) {
      if (var0 == null) {
         return null;
      } else {
         if (var2 == null) {
            var2 = "⚡「 幽霊 」⚡";
         }

         Text var3 = replaceInText(var0, var1, var2);
         MacroConfig var4 = MacroConfig.get();
         if (var4 != null && var4.playerNameProtectOriginalName != null) {
            String var5 = var4.playerNameProtectOriginalName.trim();
            if (!var5.isEmpty() && !var5.equals(var1) && !var2.contains(var5)) {
               var3 = replaceInText(var3, var5, var2);
            }
         }

         return var3;
      }
   }

   private static Text replaceInText(Text var0, String var1, String var2) {
      if (var0 == null) {
         return null;
      } else {
         String var3 = var0.getString();
         if (var3 != null && !var3.isEmpty()) {
            if (var1 == null || var1.isEmpty()) {
               MinecraftClient var4 = MinecraftClient.getInstance();
               if (var4 != null && var4.getSession() != null) {
                  var1 = var4.getSession().getUsername();
               }
            }

            if (var1 == null || var1.isEmpty() || !var3.contains(var1)) {
               return var0;
            } else if (var0.getSiblings().isEmpty()) {
               return Text.literal(var3.replace(var1, var2)).setStyle(var0.getStyle());
            } else {
               MutableText var8 = var0.copyContentOnly();
               String var5 = var8.getString();
               if (var5 != null && var5.contains(var1)) {
                  var8 = Text.literal(var5.replace(var1, var2)).setStyle(var0.getStyle());
               } else {
                  var8.setStyle(var0.getStyle());
               }

               for (Text var7 : var0.getSiblings()) {
                  var8.append(replaceInText(var7, var1, var2));
               }

               return var8;
            }
         } else {
            return var0;
         }
      }
   }

   public static String protectString(String var0) {
      if (var0 == null) {
         return null;
      } else {
         MacroConfig var1 = MacroConfig.get();
         if (var1 != null && var1.playerNameProtectEnabled) {
            String var2 = var1.playerNameProtectFakeName != null && !var1.playerNameProtectFakeName.trim().isEmpty()
               ? var1.playerNameProtectFakeName.trim()
               : "⚡「 幽霊 」⚡";
            if (var1.playerNameProtectOriginalName != null && !var1.playerNameProtectOriginalName.trim().isEmpty()) {
               var0 = var0.replace(var1.playerNameProtectOriginalName.trim(), var2);
            }

            try {
               MinecraftClient var3 = MinecraftClient.getInstance();
               if (var3 != null && var3.getSession() != null && var3.getSession().getUsername() != null) {
                  var0 = var0.replace(var3.getSession().getUsername(), var2);
               }
            } catch (Throwable var4) {
            }
         }

         return var0;
      }
   }
}
