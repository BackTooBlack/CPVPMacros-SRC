package dev.priyme.legitcrystalmacro.ui;

public enum TextureSprite {
   RECT_R8("rect_r8", 32, 4, 68, 8),
   RECT_R10("rect_r10", 40, 4, 84, 10),
   RECT_R6("rect_r6", 24, 4, 52, 6),
   BORDER_R10("border_r10", 40, 4, 84, 10),
   BORDER_R6("border_r6", 24, 4, 52, 6),
   BORDER_R14("border_r14", 56, 4, 116, 14),
   RECT_R14("rect_r14", 56, 4, 116, 14),
   RECT_R9("rect_r9", 36, 4, 76, 9),
   RECT_R7("rect_r7", 28, 4, 60, 7),
   RECT_R5("rect_r5", 20, 4, 44, 5),
   RECT_R3("rect_r3", 12, 4, 28, 3),
   RECT_R2("rect_r2", 8, 4, 20, 2),
   RECT_R14_ALT("rect_r14", 56, 4, 116, 14),
   BORDER_R9("border_r9", 36, 4, 76, 9),
   BORDER_R7("border_r7", 28, 4, 60, 7),
   SHADOW_PANEL("shadow_panel", 112, 4, 228, 14),
   RECT_R3_ALT("rect_r3", 12, 4, 28, 3);

   public final String spriteName;
   public final int u;
   public final int v;
   public final int size;
   public final int cornerRadius;

   private TextureSprite(String var3, int var4, int var5, int var6, int var7) {
      this.spriteName = var3;
      this.u = var4;
      this.v = var5;
      this.size = var6;
      this.cornerRadius = var7;
   }
}
