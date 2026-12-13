package dev.priyme.legitcrystalmacro.ui;

import java.util.ArrayList;
import java.util.List;

public interface RenderContext {
   default String getClipboard() {
      return "";
   }

   default void setClipboard(String var1) {
   }

   void drawTitle(String var1, int var2, int var3, int var4);

   int titleWidth(String var1);

   void setOpacity(float var1);

   float getOpacity();

   int getFps();

   boolean isDebugHudVisible();

   void fill(int var1, int var2, int var3, int var4, int var5);

   void drawHeading(String var1, int var2, int var3, int var4, boolean var5);

   void drawHeadingBold(String var1, int var2, int var3, int var4, boolean var5);

   void drawHeadingMedium(String var1, int var2, int var3, int var4, boolean var5);

   void drawSmall(String var1, int var2, int var3, int var4, boolean var5);

   void drawSmallBold(String var1, int var2, int var3, int var4, boolean var5);

   int headingWidth(String var1);

   int headingBoldWidth(String var1);

   int headingMediumWidth(String var1);

   int smallWidth(String var1);

   int smallBoldWidth(String var1);

   List<String> wrapText(String var1, int var2);

   default List<String> wrapLines(String var1, int var2) {
      ArrayList var3 = new ArrayList();
      StringBuilder var4 = new StringBuilder();

      for (String var8 : var1.split(" ")) {
         String var9 = var4.isEmpty() ? var8 : var4 + " " + var8;
         if (!var4.isEmpty() && this.smallWidth(var9) > var2) {
            var3.add(var4.toString());
            var4.setLength(0);
         }

         if (!var4.isEmpty()) {
            var4.append(' ');
         }

         var4.append(var8);
      }

      if (!var4.isEmpty()) {
         var3.add(var4.toString());
      }

      return List.copyOf(var3);
   }

   default String trimToHeadingWidth(String var1, int var2) {
      if (var1 != null && var2 > 0) {
         if (this.headingWidth(var1) <= var2) {
            return var1;
         } else {
            int var3 = 0;
            int var4 = var1.length();
            int var5 = 0;

            while (var3 <= var4) {
               int var6 = var3 + var4 >>> 1;
               if (this.headingWidth(var1.substring(0, var6)) <= var2) {
                  var5 = var6;
                  var3 = var6 + 1;
               } else {
                  var4 = var6 - 1;
               }
            }

            return var1.substring(0, var5);
         }
      } else {
         return "";
      }
   }

   default String trimToSmallWidth(String var1, int var2) {
      if (var1 != null && var2 > 0) {
         if (this.smallWidth(var1) <= var2) {
            return var1;
         } else {
            int var3 = 0;
            int var4 = var1.length();
            int var5 = 0;

            while (var3 <= var4) {
               int var6 = var3 + var4 >>> 1;
               if (this.smallWidth(var1.substring(0, var6)) <= var2) {
                  var5 = var6;
                  var3 = var6 + 1;
               } else {
                  var4 = var6 - 1;
               }
            }

            return var1.substring(0, var5);
         }
      } else {
         return "";
      }
   }

   void enableScissor(int var1, int var2, int var3, int var4);

   void disableScissor();

   void pushMatrix();

   void scale(float var1, float var2);

   void translate(float var1, float var2);

   void popMatrix();

   default void newRootLayer() {
   }

   float getScaleFactor();

   void drawSprite(TextureSprite var1, int var2, int var3, int var4, int var5, int var6);

   void drawCategoryIcon(ModuleCategory var1, int var2, int var3, int var4, int var5);

   void drawIconText(String var1, int var2, int var3, int var4);

   void drawLogo(int var1, int var2, int var3);

   boolean drawAvatar(int var1, int var2, int var3);

   String getUsername();

   int getFillCount();

   int getTextureCount();

   int getTextCount();

   int getTransformDepth();

   void resetStats();
}
