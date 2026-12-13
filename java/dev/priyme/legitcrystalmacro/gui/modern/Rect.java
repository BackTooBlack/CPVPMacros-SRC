package dev.priyme.legitcrystalmacro.gui.modern;

public record Rect(float x, float y, float scale, float sidebarWidth) {
   public static final int panelWidth = 680;
   public static final int panelHeight = 410;
   public static final int cardHeight = 74;
   public static final int cardGap = 10;

   public static Rect createPanelRect(int var0, int var1, float var2, float var3, float var4) {
      float var5 = Math.max(0.05F, Math.min((var0 - 20.0F) / 680.0F, (var1 - 20.0F) / 410.0F));
      float var6 = Math.min(var2, var5) * (0.92F + 0.08F * var4);
      return new Rect((var0 - 680.0F * var6) / 2.0F, (var1 - 410.0F * var6) / 2.0F, var6, var3);
   }

   public double snapGridX(double var1) {
      double var3 = (var1 - this.x) / this.scale;
      double var5 = Math.rint(var3);
      return Math.abs(var3 - var5) * this.scale <= 0.51 && Math.abs(var1 - Math.rint(var1)) < 1.0E-4 ? var5 : var3;
   }

   public double snapGridY(double var1) {
      double var3 = (var1 - this.y) / this.scale;
      double var5 = Math.rint(var3);
      return Math.abs(var3 - var5) * this.scale <= 0.51 && Math.abs(var1 - Math.rint(var1)) < 1.0E-4 ? var5 : var3;
   }

   public int contentLeft() {
      return Math.round(this.sidebarWidth) + 16;
   }

   public int contentWidth() {
      return 680 - this.contentLeft() - 16;
   }

   public int cardWidth() {
      return (this.contentWidth() - 20) / 3;
   }

   public int computeScrollMax(int var1, int var2, int var3) {
      return Math.max(0, (var1 + var2 - 1) / var2 * (var3 + 10) - 10 - 302);
   }

   public static boolean isInside(double var0, double var2, double var4, double var6, double var8, double var10) {
      return var0 >= var4 && var0 < var4 + var8 && var2 >= var6 && var2 < var6 + var10;
   }

   public int[] toScreenRect(int var1, int var2, int var3, int var4) {
      int var5 = (int)Math.floor(this.x + var1 * this.scale);
      int var6 = (int)Math.floor(this.y + var2 * this.scale);
      int var7 = (int)Math.ceil(this.x + (var1 + var3) * this.scale);
      int var8 = (int)Math.ceil(this.y + (var2 + var4) * this.scale);
      return new int[]{var5, var6, Math.max(0, var7 - var5), Math.max(0, var8 - var6)};
   }
}
