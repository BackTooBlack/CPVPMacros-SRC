package dev.priyme.legitcrystalmacro.ui;

import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.UpdateChecker;

public class UpdateScreen extends BaseScreen {
   private final Object parent;

   public UpdateScreen(Object var1) {
      this.parent = var1;
   }

   @Override
   public void closeScreen() {
      InputUtil.setScreen(this.parent);
   }

   private static boolean isInside(double var0, double var2, int var4, int var5, int var6, int var7) {
      return var0 >= var4 && var0 <= var4 + var6 && var2 >= var5 && var2 <= var5 + var7;
   }

   @Override
   public void renderScreen(RenderContext var1, int var2, int var3, float var4) {
      int var5 = this.getScreenWidth();
      int var6 = this.getScreenHeight();
      var1.fill(0, 0, var5, var6, -1442315254);
      short var7 = 340;
      short var8 = 200;
      int var9 = (var5 - var7) / 2;
      int var10 = (var6 - var8) / 2;
      DrawUtils.shadow(var1, var9, var10, var7, var8, 12, 16);
      DrawUtils.borderedRect(var1, var9, var10, var7, var8, 12, 1, ThemeColors.accent, ThemeColors.panel);
      DrawUtils.roundedRect(var1, var9 + 2, var10 + 2, var7 - 4, 3, 2, ThemeColors.accent);
      var1.drawLogo(var9 + 16, var10 + 16, 24);
      var1.drawTitle("CPvP Macros", var9 + 46, var10 + 12, ThemeColors.text);
      int var11 = var9 + var7 - 24;
      int var12 = var10 + 14;
      boolean var13 = isInside(var2, var3, var11 - 4, var12 - 2, 20, 20);
      var1.drawHeadingBold("✕", var11, var12, var13 ? ThemeColors.accent : ThemeColors.textPlaceholder, false);
      DrawUtils.roundedRect(var1, var9 + 150, var10 + 17, 114, 16, 4, ThemeColors.selection);
      var1.drawSmallBold("UPDATE AVAILABLE", var9 + 156, var10 + 17, ThemeColors.accent, false);
      var1.drawHeadingMedium("A new version is available!", var9 + 18, var10 + 54, ThemeColors.text, false);
      DrawUtils.roundedRect(var1, var9 + 18, var10 + 74, 145, 28, 6, ThemeColors.card);
      var1.drawSmall("Installed:", var9 + 26, var10 + 76, ThemeColors.textPlaceholder, false);
      var1.drawHeadingBold("v3.7", var9 + 26, var10 + 88, ThemeColors.textMuted, false);
      DrawUtils.roundedRect(var1, var9 + 175, var10 + 74, 147, 28, 6, 858302277);
      var1.drawSmall("Latest Version:", var9 + 183, var10 + 76, -7807608, false);
      var1.drawHeadingBold("v" + UpdateChecker.getLatestVersion(), var9 + 183, var10 + 88, -12255420, false);
      var1.drawSmall("Click the button below to open Modrinth and download", var9 + 18, var10 + 112, ThemeColors.textPlaceholder, false);
      var1.drawSmall("the latest update directly in your browser.", var9 + 18, var10 + 124, ThemeColors.textPlaceholder, false);
      int var14 = var9 + 18;
      int var15 = var10 + 150;
      short var16 = 180;
      byte var17 = 30;
      boolean var18 = isInside(var2, var3, var14, var15, var16, var17);
      DrawUtils.borderedRect(var1, var14, var15, var16, var17, 8, 1, var18 ? -1 : ThemeColors.accent, var18 ? ThemeColors.accentAlt : ThemeColors.accent);
      var1.drawHeadingBold("⬇  Download on Modrinth", var14 + 12, var15 + 9, -1, false);
      int var19 = var9 + 208;
      int var20 = var10 + 150;
      byte var21 = 114;
      byte var22 = 30;
      boolean var23 = isInside(var2, var3, var19, var20, var21, var22);
      DrawUtils.borderedRect(var1, var19, var20, var21, var22, 8, 1, var23 ? ThemeColors.accent : 1157627903, var23 ? ThemeColors.cardHover : ThemeColors.card);
      var1.drawHeadingMedium("Later", var19 + 42, var20 + 9, var23 ? ThemeColors.text : ThemeColors.textMuted, false);
   }

   @Override
   public boolean onMouseClick(int var1, int var2, int var3) {
      if (var3 != 0) {
         return false;
      } else {
         int var4 = this.getScreenWidth();
         int var5 = this.getScreenHeight();
         short var6 = 340;
         short var7 = 200;
         int var8 = (var4 - var6) / 2;
         int var9 = (var5 - var7) / 2;
         int var10 = var8 + var6 - 24;
         int var11 = var9 + 14;
         if (isInside(var1, var2, var10 - 4, var11 - 2, 20, 20)) {
            this.closeScreen();
            return true;
         } else {
            int var12 = var8 + 18;
            int var13 = var9 + 150;
            short var14 = 180;
            byte var15 = 30;
            if (isInside(var1, var2, var12, var13, var14, var15)) {
               UpdateChecker.openModrinthPage();
               return true;
            } else {
               int var16 = var8 + 208;
               int var17 = var9 + 150;
               byte var18 = 114;
               byte var19 = 30;
               if (isInside(var1, var2, var16, var17, var18, var19)) {
                  this.closeScreen();
                  return true;
               } else {
                  return isInside(var1, var2, var8, var9, var6, var7);
               }
            }
         }
      }
   }

   @Override
   public boolean onMouseRelease(int var1, int var2, int var3) {
      return false;
   }

   @Override
   public boolean onMouseDrag(int var1, int var2, int var3, double var4, double var6) {
      return false;
   }

   @Override
   public boolean onMouseScroll(int var1, int var2, double var3, double var5) {
      return false;
   }

   @Override
   public boolean onKeyPress(int var1, int var2, int var3) {
      if (var1 != 256 && var1 != 257) {
         return false;
      } else {
         this.closeScreen();
         return true;
      }
   }

   @Override
   public boolean onCharTyped(char var1) {
      return false;
   }
}
