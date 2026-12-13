package dev.priyme.legitcrystalmacro.ui;

final class TextField {
   String text = "";
   boolean focused;
   private int cursor;
   private int anchor;
   private int scrollOffset;
   private final int maxLength;

   TextField(int var1) {
      this.maxLength = var1;
   }

   void setText(String var1) {
      this.text = var1;
      this.cursor = this.anchor = var1.length();
      this.scrollOffset = 0;
   }

   void selectAll() {
      this.anchor = 0;
      this.cursor = this.text.length();
   }

   private void insert(String var1) {
      String var2 = var1.replaceAll("[\\p{Cntrl}]", "");
      int var3 = Math.min(this.cursor, this.anchor);
      int var4 = Math.max(this.cursor, this.anchor);
      int var5 = Math.max(0, this.maxLength - (this.text.length() - var4 + var3));
      int var6 = Math.min(var2.length(), var5);
      if (var6 > 0 && var6 < var2.length() && Character.isHighSurrogate(var2.charAt(var6 - 1))) {
         var6--;
      }

      this.text = this.text.substring(0, var3) + var2.substring(0, var6) + this.text.substring(var4);
      this.cursor = this.anchor = var3 + var6;
   }

   boolean charTyped(char var1) {
      if (this.focused && var1 >= ' ' && var1 != 127) {
         this.insert(Character.toString(var1));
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
         int var6 = Math.min(this.cursor, this.anchor);
         int var7 = Math.max(this.cursor, this.anchor);
         if (var4 && var1 == 65) {
            this.selectAll();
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
                  this.anchor = this.cursor;
               }

               return true;
            } else {
               if (var6 == var7) {
                  if (var1 == 259 && var6 > 0) {
                     this.anchor = this.text.offsetByCodePoints(var6, -1);
                  }

                  if (var1 == 261 && var7 < this.text.length()) {
                     this.anchor = this.text.offsetByCodePoints(var7, 1);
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

   void render(RenderContext var1, int var2, int var3, int var4, String var5) {
      var1.drawSprite(TextureSprite.RECT_R10, var2, var3, var4, 26, ThemeColors.inputBackground);
      if (this.focused) {
         var1.drawSprite(TextureSprite.BORDER_R10, var2, var3, var4, 26, ThemeColors.accent);
      }

      this.scrollOffset = Math.min(this.scrollOffset, this.cursor);

      while (this.scrollOffset < this.cursor && var1.smallWidth(this.text.substring(this.scrollOffset, this.cursor)) > var4 - 20) {
         this.scrollOffset = this.text.offsetByCodePoints(this.scrollOffset, 1);
      }

      var1.enableScissor(var2 + 7, var3 + 3, var4 - 14, 21);
      if (this.focused && this.cursor != this.anchor) {
         int var6 = Math.max(this.scrollOffset, Math.min(this.cursor, this.anchor));
         int var7 = Math.max(this.scrollOffset, Math.max(this.cursor, this.anchor));
         int var8 = var1.smallWidth(this.text.substring(this.scrollOffset, var6));
         var1.fill(var2 + 8 + var8, var3 + 5, var1.smallWidth(this.text.substring(var6, var7)), 16, ThemeColors.selection);
      }

      var1.drawSmall(
         this.text.isEmpty() ? var5 : this.text.substring(this.scrollOffset),
         var2 + 8,
         var3 + 8,
         this.text.isEmpty() ? ThemeColors.textPlaceholder : ThemeColors.text,
         false
      );
      if (this.focused && System.nanoTime() / 500000000L % 2L == 0L) {
         var1.fill(var2 + 8 + var1.smallWidth(this.text.substring(this.scrollOffset, this.cursor)), var3 + 6, 1, 14, ThemeColors.text);
      }

      var1.disableScissor();
   }
}
