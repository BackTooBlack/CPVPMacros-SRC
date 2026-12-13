package dev.priyme.legitcrystalmacro.ui;

public final class GuiLayout {
   public final float originX;
   public final float originY;
   public final float scale;
   public final boolean expanded;

   private GuiLayout(float var1, float var2, float var3, boolean var4) {
      this.originX = var1;
      this.originY = var2;
      this.scale = var3;
      this.expanded = var4;
   }

   public static float easeOutCubic(float var0) {
      float var1 = Math.max(0.0F, Math.min(1.0F, var0));
      return 1.0F - (1.0F - var1) * (1.0F - var1) * (1.0F - var1);
   }

   public static GuiLayout create(int var0, int var1, boolean var2, float var3) {
      return createScaled(var0, var1, var2 ? 1.0F : 0.0F, var3);
   }

   public static GuiLayout createScaled(int var0, int var1, float var2, float var3) {
      float var4 = Math.min(1.0F, Math.min(Math.max(1, var0 - 16) / 640.0F, Math.max(1, var1 - 16) / 384.0F));
      short var5 = 872;
      boolean var6 = var2 > 0.0F && var5 * var4 <= var0 - 16;
      float var7 = 640.0F + (var6 ? 232.0F * easeOutCubic(var2) : 0.0F);
      float var8 = var4 * var3;
      return new GuiLayout(Math.round((var0 - var7 * var8) / 2.0F), Math.round((var1 - 384.0F * var8) / 2.0F), var8, var6);
   }

   public double toLocalX(double var1) {
      return (var1 - this.originX) / this.scale;
   }

   public double toLocalY(double var1) {
      return (var1 - this.originY) / this.scale;
   }

   public int panelOffsetX(float var1) {
      return (this.expanded ? 648 : 416) + Math.round((1.0F - easeOutCubic(var1)) * 24.0F);
   }
}
