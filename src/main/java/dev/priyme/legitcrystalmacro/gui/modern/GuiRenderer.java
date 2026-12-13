package dev.priyme.legitcrystalmacro.gui.modern;

import dev.priyme.legitcrystalmacro.ui.ModuleCategory;
import dev.priyme.legitcrystalmacro.ui.RenderContext;
import dev.priyme.legitcrystalmacro.ui.TextureSprite;
import java.util.HashMap;
import java.util.Map;

final class GuiRenderer {
   static final int panelBackground = -234157297;
   static final int panelSurface = -233828074;
   static final int accentColor = -770210;
   static final int accentDark = -2024120;
   static final int white = -1;
   static final int textPrimary = -1776409;
   static final int textSecondary = -6184534;
   static final int textMuted = -9342598;
   static final int onlineColor = -15681151;
   static final int borderSubtle = 352321535;
   static final int fillSubtle = 100663295;
   static final int fillOverlay = 201326591;
   static final int accentGlow = 569655134;
   static final int accentOverlay = 1945386846;
   private final Map<GuiRenderer.TextRun, String> textRunCache = new HashMap<>();
   private final Map<String, Integer> textWidthCache = new HashMap<>();
   private final GuiTexture guiTexture;
   private static final int[] shadowAlphaTable = new int[256];
   final RenderContext context;

   GuiRenderer(RenderContext var1) {
      this(var1, var1 instanceof GuiTexture var2 ? var2 : null);
   }

   GuiRenderer(RenderContext var1, GuiTexture var2) {
      this.context = var1;
      this.guiTexture = var2;
   }

   private void drawTextureRegion(GuiTexture.Region var1, int var2, int var3, int var4, int var5, int var6) {
      this.guiTexture.drawTexture(var1, var2, var3, var4, var5, withAlpha(var6, this.context.getOpacity()));
   }

   static int withAlpha(int var0, float var1) {
      return var0 & 16777215 | Math.round((var0 >>> 24) * Math.clamp(var1, 0.0F, 1.0F)) << 24;
   }

   static int blendColors(int var0, int var1, float var2) {
      var2 = Math.clamp(var2, 0.0F, 1.0F);
      int var3 = 0;

      for (byte var4 = 0; var4 <= 24; var4 += 8) {
         var3 |= Math.round((var0 >>> var4 & 0xFF) * (1.0F - var2) + (var1 >>> var4 & 0xFF) * var2) << var4;
      }

      return var3;
   }

   void drawRoundedRect(int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var3 > 0 && var4 > 0 && !((var6 >>> 24) * this.context.getOpacity() < 1.0F)) {
         if (this.guiTexture == null || var4 != 74 || var5 != 12 || var3 != 150 && var3 != 190) {
            TextureSprite var7 = var5 >= 12
               ? TextureSprite.RECT_R14
               : (var5 >= 8 ? TextureSprite.RECT_R9 : (var5 >= 6 ? TextureSprite.RECT_R7 : (var5 >= 4 ? TextureSprite.RECT_R5 : TextureSprite.RECT_R2)));
            float var8 = (float)var5 / var7.cornerRadius;
            this.context.pushMatrix();
            this.context.translate(var1, var2);
            this.context.scale(var8, var8);
            this.context.drawSprite(var7, 0, 0, Math.round(var3 / var8), Math.round(var4 / var8), var6);
            this.context.popMatrix();
         } else {
            this.drawTextureRegion(var3 == 150 ? GuiTexture.Region.CARD_FILL_NARROW : GuiTexture.Region.CARD_FILL_WIDE, var1, var2, var3, var4, var6);
         }
      }
   }

   void drawRoundedRectBorder(int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var3 > 0 && var4 > 0 && !((var6 >>> 24) * this.context.getOpacity() < 1.0F)) {
         if (this.guiTexture == null || var4 != 74 || var5 != 12 || var3 != 150 && var3 != 190) {
            TextureSprite var7 = var5 >= 12 ? TextureSprite.BORDER_R14 : (var5 >= 8 ? TextureSprite.BORDER_R9 : TextureSprite.BORDER_R7);
            float var8 = (float)var5 / var7.cornerRadius;
            this.context.pushMatrix();
            this.context.translate(var1, var2);
            this.context.scale(var8, var8);
            this.context.drawSprite(var7, 0, 0, Math.round(var3 / var8), Math.round(var4 / var8), var6);
            this.context.popMatrix();
         } else {
            this.drawTextureRegion(var3 == 150 ? GuiTexture.Region.CARD_BORDER_NARROW : GuiTexture.Region.CARD_BORDER_WIDE, var1, var2, var3, var4, var6);
         }
      }
   }

   void drawCircle(int var1, int var2, int var3, int var4) {
      if (var3 > 0 && !((var4 >>> 24) * this.context.getOpacity() < 1.0F)) {
         if (this.guiTexture != null) {
            this.drawTextureRegion(GuiTexture.Region.CIRCLE, var1, var2, var3, var3, var4);
         } else {
            this.context.drawSprite(TextureSprite.RECT_R14_ALT, var1, var2, var3, var3, var4);
         }
      }
   }

   void drawShadow(int var1, int var2, int var3, int var4) {
      if (this.guiTexture != null) {
         this.drawTextureRegion(GuiTexture.Region.SHADOW, var1 - var3, var2 - var3, var3 * 2, var3 * 2, var4 & 16777215 | shadowAlphaTable[var4 >>> 24] << 24);
      } else {
         for (int var5 = 20; var5 >= 1; var5--) {
            int var6 = Math.max(1, var3 * var5 / 20);
            this.drawCircle(var1 - var6, var2 - var6, var6 * 2, withAlpha(var4, 0.025F));
         }
      }
   }

   int getTextWidth(String var1, int var2, boolean var3) {
      if (this.textWidthCache.size() > 4096) {
         this.textWidthCache.clear();
      }

      String var4 = var2 + ":" + var3 + ":" + var1;
      return this.textWidthCache
         .computeIfAbsent(var4, var4x -> Math.round((var3 ? this.context.smallBoldWidth(var1) : this.context.smallWidth(var1)) * var2 / 11.0F));
   }

   void drawText(String var1, int var2, int var3, int var4, int var5, boolean var6) {
      if (!((var5 >>> 24) * this.context.getOpacity() < 4.0F)) {
         this.context.pushMatrix();
         this.context.translate(var2, var3);
         float var7 = var4 / 11.0F;
         this.context.scale(var7, var7);
         if (var6) {
            this.context.drawSmallBold(var1, 0, -3, var5, false);
         } else {
            this.context.drawSmall(var1, 0, -3, var5, false);
         }

         this.context.popMatrix();
      }
   }

   static int centerBaselineY(int var0, int var1, int var2) {
      return var0 + Math.round(var1 / 2.0F - var2 * 3 / 11.0F);
   }

   void drawTextVerticallyCentered(String var1, int var2, int var3, int var4, int var5, int var6, boolean var7) {
      this.drawText(var1, var2, centerBaselineY(var3, var4, var5), var5, var6, var7);
   }

   void drawTextCentered(String var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
      this.drawTextVerticallyCentered(var1, var2 + (var4 - this.getTextWidth(var1, var6, var8)) / 2, var3, var5, var6, var7, var8);
   }

   void drawTextTruncated(String var1, int var2, int var3, int var4, int var5, int var6, boolean var7) {
      GuiRenderer.TextRun var8 = new GuiRenderer.TextRun(var4 + "\u0000" + var1, var6, var7);
      if (this.textRunCache.size() > 2048) {
         this.textRunCache.clear();
      }

      String var9 = this.textRunCache.computeIfAbsent(var8, var5x -> {
         if (this.getTextWidth(var1, var4, var7) <= var6) {
            return var1;
         } else {
            int var6x = var1.length();

            while (var6x > 0 && this.getTextWidth(var1.substring(0, var6x) + "...", var4, var7) > var6) {
               var6x = var1.offsetByCodePoints(var6x, -1);
            }

            return var6x > 0 ? var1.substring(0, var6x) + "..." : "";
         }
      });
      this.drawText(var9, var2, var3, var4, var5, var7);
   }

   int getMonospaceWidth(String var1, int var2) {
      return var1.codePointCount(0, var1.length()) * this.getTextWidth("W", var2, false);
   }

   void drawMonospaceText(String var1, int var2, int var3, int var4, int var5, int var6) {
      int var7 = Math.max(1, this.getTextWidth("W", var4, false));
      int var8 = Math.max(0, var6 / var7);
      int var9 = var1.codePointCount(0, var1.length());
      if (var9 > var8) {
         var1 = var8 <= 3 ? ".".repeat(var8) : var1.substring(0, var1.offsetByCodePoints(0, var8 - 3)) + "...";
      }

      int var10 = 0;

      for (int var11 = 0; var10 < var1.length(); var11++) {
         int var12 = var1.codePointAt(var10);
         String var13 = new String(Character.toChars(var12));
         var10 += Character.charCount(var12);
         int var14 = this.getTextWidth(var13, var4, false);
         this.drawText(var13, var2 + var11 * var7 + Math.max(0, (var7 - var14) / 2), var3, var4, var5, false);
      }
   }

   void drawCategoryIcon(ModuleCategory var1, int var2, int var3, int var4, int var5) {
      if ((var5 >>> 24) * this.context.getOpacity() >= 1.0F) {
         this.context.drawCategoryIcon(var1, var2, var3, var4, var5);
      }
   }

   void drawRoundedShadow(int var1, int var2, int var3, int var4, int var5, float var6) {
      if (this.guiTexture != null) {
         GuiTexture.Region var16 = var4 == 88
            ? (var3 < 260 ? GuiTexture.Region.PANEL_NARROW : GuiTexture.Region.PANEL_WIDE)
            : (var3 < 170 ? GuiTexture.Region.CARD_SHADOW_NARROW : GuiTexture.Region.CARD_SHADOW_WIDE);
         this.drawTextureRegion(var16, var1, var2, var3, var4, withAlpha(569655134, var6));
      } else {
         for (int var7 = 0; var7 < 8; var7++) {
            int var8 = Math.max(1, var7 * var4 / 8);
            int var9 = Math.min(var4 - 1, (var7 + 1) * var4 / 8);
            int var10 = Math.min(var8, var4 - var9);
            int var11 = 1;
            if (var10 < var5) {
               var11 = Math.max(1, (int)Math.ceil(var5 - Math.sqrt(var5 * var5 - (var5 - var10) * (var5 - var10))));
            }

            for (int var12 = 0; var12 < 8; var12++) {
               int var13 = Math.max(var11, var12 * var3 / 8);
               int var14 = Math.min(var3 - var11, (var12 + 1) * var3 / 8);
               int var15 = withAlpha(569655134, var6 * (1.0F - (var7 + var12 + 1) / 16.0F));
               if (var14 > var13 && var9 > var8 && (var15 >>> 24) * this.context.getOpacity() >= 1.0F) {
                  this.context.fill(var1 + var13, var2 + var8, var14 - var13, var9 - var8, var15);
               }
            }
         }
      }
   }

   void drawLine(float var1, float var2, float var3, float var4, int var5) {
      if (!((var5 >>> 24) * this.context.getOpacity() < 1.0F)) {
         if (this.guiTexture != null) {
            this.guiTexture.drawLine(var1, var2, var3, var4, withAlpha(var5, this.context.getOpacity()));
         } else {
            boolean var6 = Math.abs(var4 - var2) > Math.abs(var3 - var1);
            if (var6) {
               float var7 = var1;
               var1 = var2;
               var2 = var7;
               var7 = var3;
               var3 = var4;
               var4 = var7;
            }

            int var16 = Math.max(1, (int)Math.ceil(Math.abs(var3 - var1)));
            int var8 = Math.round(var1);
            int var9 = var8;
            int var10 = Math.round(var2);

            for (int var11 = 1; var11 <= var16; var11++) {
               float var12 = (float)var11 / var16;
               int var13 = Math.round(var1 + (var3 - var1) * var12);
               int var14 = Math.round(var2 + (var4 - var2) * var12);
               if (var14 != var10) {
                  if (var6) {
                     this.context.fill(var10, Math.min(var8, var9), 1, Math.abs(var9 - var8) + 1, var5);
                  } else {
                     this.context.fill(Math.min(var8, var9), var10, Math.abs(var9 - var8) + 1, 1, var5);
                  }

                  var8 = var13;
                  var10 = var14;
               }

               var9 = var13;
            }

            if (var6) {
               this.context.fill(var10, Math.min(var8, var9), 1, Math.abs(var9 - var8) + 1, var5);
            } else {
               this.context.fill(Math.min(var8, var9), var10, Math.abs(var9 - var8) + 1, 1, var5);
            }
         }
      }
   }

   static {
      for (int var0 = 0; var0 < 256; var0++) {
         shadowAlphaTable[var0] = Math.round(255.0F * (1.0F - (float)Math.pow(1.0F - Math.round(var0 * 0.025F) / 255.0F, 20.0)));
      }
   }

   private record TextRun(String textKey, int maxWidth, boolean bold) {
   }
}
