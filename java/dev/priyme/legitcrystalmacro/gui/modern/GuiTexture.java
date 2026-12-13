package dev.priyme.legitcrystalmacro.gui.modern;

public interface GuiTexture {
   void drawTexture(GuiTexture.Region var1, int var2, int var3, int var4, int var5, int var6);

   void drawLine(float var1, float var2, float var3, float var4, int var5);

   public static enum Region {
      SHADOW(0, 0, 256, 256),
      CIRCLE(256, 0, 64, 64),
      LINE(320, 0, 8, 8),
      PANEL_WIDE(384, 0, 582, 176),
      PANEL_NARROW(966, 0, 460, 176),
      CARD_FILL_WIDE(0, 256, 760, 296),
      CARD_FILL_NARROW(760, 256, 600, 296),
      CARD_BORDER_WIDE(0, 552, 760, 296),
      CARD_BORDER_NARROW(760, 552, 600, 296),
      CARD_SHADOW_WIDE(0, 848, 760, 296),
      CARD_SHADOW_NARROW(760, 848, 600, 296);

      public final int u;
      public final int v;
      public final int width;
      public final int height;

      private Region(int var3, int var4, int var5, int var6) {
         this.u = var3;
         this.v = var4;
         this.width = var5;
         this.height = var6;
      }
   }
}
