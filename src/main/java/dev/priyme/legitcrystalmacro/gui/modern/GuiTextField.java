package dev.priyme.legitcrystalmacro.gui.modern;

import dev.priyme.legitcrystalmacro.ui.ModuleCategory;
import dev.priyme.legitcrystalmacro.ui.RenderContext;

final class GuiTextField {
   String text = "";
   boolean focused;
   private int cursor;
   private int selectionAnchor;
   private final int maxLength;

   GuiTextField(int var1) {
      this.maxLength = var1;
   }

   void setText(String var1) {
      this.text = var1;
      this.cursor = this.selectionAnchor = var1.length();
   }

   private void insert(String var1) {
      var1 = var1.replaceAll("[\\p{Cntrl}]", "");
      int var2 = Math.min(this.cursor, this.selectionAnchor);
      int var3 = Math.max(this.cursor, this.selectionAnchor);
      int var4 = Math.min(var1.length(), Math.max(0, this.maxLength - (this.text.length() - var3 + var2)));
      if (var4 > 0 && var4 < var1.length() && Character.isHighSurrogate(var1.charAt(var4 - 1))) {
         var4--;
      }

      this.text = this.text.substring(0, var2) + var1.substring(0, var4) + this.text.substring(var3);
      this.cursor = this.selectionAnchor = var2 + var4;
   }

   boolean charTyped(char var1) {
      if (this.focused && var1 >= ' ' && var1 != 127) {
         this.insert(String.valueOf(var1));
         return true;
      } else {
         return false;
      }
   }

   boolean keyPressed(int var1, int var2, RenderContext var3) {
      if (!this.focused) {
         return false;
      } else {
         boolean var4 = (var2 & 2) != 0;
         boolean var5 = (var2 & 1) != 0;
         int var6 = Math.min(this.cursor, this.selectionAnchor);
         int var7 = Math.max(this.cursor, this.selectionAnchor);
         if (var4 && var1 == 65) {
            this.selectionAnchor = 0;
            this.cursor = this.text.length();
            return true;
         } else if (!var4 || var1 != 67 && var1 != 88) {
            if (var4 && var1 == 86) {
               this.insert(var3.getClipboard());
               return true;
            } else if (var1 != 259 && var1 != 261) {
               if (var1 == 268) {
                  this.cursor = 0;
               } else if (var1 == 269) {
                  this.cursor = this.text.length();
               } else if (var1 == 263) {
                  this.cursor = !var5 && var6 != var7 ? var6 : this.text.offsetByCodePoints(this.cursor, this.cursor > 0 ? -1 : 0);
               } else {
                  if (var1 != 262) {
                     return false;
                  }

                  this.cursor = !var5 && var6 != var7 ? var7 : this.text.offsetByCodePoints(this.cursor, this.cursor < this.text.length() ? 1 : 0);
               }

               if (!var5) {
                  this.selectionAnchor = this.cursor;
               }

               return true;
            } else {
               if (var6 == var7) {
                  if (var1 == 259 && var6 > 0) {
                     this.selectionAnchor = this.text.offsetByCodePoints(var6, -1);
                  }

                  if (var1 == 261 && var7 < this.text.length()) {
                     this.selectionAnchor = this.text.offsetByCodePoints(var7, 1);
                  }
               }

               this.insert("");
               return true;
            }
         } else {
            var3.setClipboard(this.text.substring(var6, var7));
            if (var1 == 88) {
               this.insert("");
            }

            return true;
         }
      }
   }

   void render(GuiRenderer var1, int var2, int var3, int var4, String var5) {
      this.renderWithIcon(var1, var2, var3, var4, var5, false);
   }

   void renderWithIcon(GuiRenderer var1, int var2, int var3, int var4, String var5, boolean var6) {
      var1.drawRoundedRect(var2, var3, var4, 25, 7, 150994943);
      var1.drawRoundedRectBorder(var2, var3, var4, 25, 7, this.focused ? -2131476642 : 352321535);
      int var7 = var6 ? 26 : 8;
      if (var6) {
         var1.drawCategoryIcon(ModuleCategory.COMBAT, var2 + 9, var3 + 8, 11, -9342598);
      }

      int var8 = 0;

      while (var8 < this.cursor && var1.getTextWidth(this.text.substring(var8, this.cursor), 11, false) > var4 - var7 - 10) {
         var8 = this.text.offsetByCodePoints(var8, 1);
      }

      String var9 = this.text.substring(var8);
      var1.drawTextTruncated(
         this.text.isEmpty() ? var5 : var9,
         var2 + var7,
         GuiRenderer.centerBaselineY(var3, 25, 11),
         11,
         this.text.isEmpty() ? -9342598 : -1776409,
         var4 - var7 - 8,
         false
      );
      if (this.focused && System.nanoTime() / 500000000L % 2L == 0L) {
         var1.context.fill(var2 + var7 + var1.getTextWidth(this.text.substring(var8, this.cursor), 11, false), var3 + 6, 1, 13, -1776409);
      }
   }
}
