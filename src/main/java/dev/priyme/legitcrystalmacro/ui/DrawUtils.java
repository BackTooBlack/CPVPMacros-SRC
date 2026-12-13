package dev.priyme.legitcrystalmacro.ui;

public final class DrawUtils {
   private DrawUtils() {
   }

   public static void fill(RenderContext var0, int var1, int var2, int var3, int var4, int var5) {
      if (var3 > 0 && var4 > 0 && var0 != null) {
         var0.fill(var1, var2, var3, var4, var5);
      }
   }

   public static void fillWithBorder(RenderContext var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      if (var3 > 0 && var4 > 0 && var0 != null) {
         int var8 = Math.max(1, var5);
         var0.fill(var1, var2, var3, var4, var6);
         if (var3 > var8 * 2 && var4 > var8 * 2) {
            var0.fill(var1 + var8, var2 + var8, var3 - var8 * 2, var4 - var8 * 2, var7);
         }
      }
   }

   public static void roundedRect(RenderContext var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var3 > 0 && var4 > 0 && var0 != null) {
         TextureSprite var7 = spriteForRadius(var5, var4);
         var0.drawSprite(var7, var1, var2, var3, var4, var6);
      }
   }

   public static void borderedRect(RenderContext var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8) {
      if (var3 > 0 && var4 > 0 && var0 != null) {
         roundedRect(var0, var1, var2, var3, var4, var5, var8);
         TextureSprite var9 = var5 >= 8 ? TextureSprite.BORDER_R9 : TextureSprite.BORDER_R7;
         var0.drawSprite(var9, var1, var2, var3, var4, var7);
      }
   }

   public static void shadow(RenderContext var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var3 > 0 && var4 > 0 && var0 != null) {
         byte var7 = 14;
         var0.drawSprite(TextureSprite.SHADOW_PANEL, var1 - var7, var2 - var7 + 3, var3 + 2 * var7, var4 + 2 * var7, ThemeColors.shadowSoft);
      }
   }

   public static void progressBar(RenderContext var0, int var1, int var2, int var3, int var4, float var5, int var6, int var7) {
      if (var3 > 0 && var4 > 0 && var0 != null) {
         int var8 = ThemeColors.rampColor(ThemeColors.trackRamp, var5);
         var0.drawSprite(TextureSprite.RECT_R14_ALT, var1, var2, var3, var4, var8);
         int var9 = Math.max(4, var4 - 4);
         int var11 = var3 - var9 - 4;
         if (var11 < 0) {
            var11 = 0;
         }

         int var12 = var1 + 2 + Math.round(var5 * var11);
         int var13 = var2 + (var4 - var9) / 2;
         var0.drawSprite(TextureSprite.RECT_R14_ALT, var12, var13, var9, var9, ThemeColors.rampColor(ThemeColors.knobRamp, var5));
      }
   }

   private static TextureSprite spriteForRadius(int var0, int var1) {
      if (var0 >= 12) {
         return TextureSprite.RECT_R14;
      } else if (var0 == 10) {
         return TextureSprite.RECT_R10;
      } else if (var0 == 8) {
         return TextureSprite.RECT_R8;
      } else if (var0 == 6) {
         return TextureSprite.RECT_R6;
      } else if (var0 >= 8) {
         return TextureSprite.RECT_R9;
      } else if (var0 >= 6) {
         return TextureSprite.RECT_R7;
      } else if (var0 >= 4) {
         return TextureSprite.RECT_R5;
      } else if (var0 == 3) {
         return TextureSprite.RECT_R3;
      } else {
         return var0 <= 2 ? TextureSprite.RECT_R2 : TextureSprite.RECT_R3;
      }
   }
}
