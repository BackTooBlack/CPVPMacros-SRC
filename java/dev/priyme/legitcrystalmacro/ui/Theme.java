package dev.priyme.legitcrystalmacro.ui;

public enum Theme {
   DARK(
      -16053491,
      -15461353,
      -14869214,
      -14540248,
      -1250064,
      -7500394,
      -7697773,
      -10329493,
      -8618875,
      -2024120,
      -154449,
      -12972007,
      -13298401,
      -12773855,
      -15658732,
      -14737627
   );

   public final int background;
   public final int panel;
   public final int panelAlt;
   public final int card;
   public final int text;
   public final int textMuted;
   public final int textDisabled;
   public final int textFaint;
   public final int border;
   public final int accent;
   public final int accentAlt;
   public final int selection;
   public final int borderMuted;
   public final int divider;
   public final int overlay;
   public final int shadow;
   public final int white = -1;
   public final int black = -16777216;
   public final int scrim = 1140850688;
   public final int shadowSoft = 402653184;

   private Theme(
      int var3,
      int var4,
      int var5,
      int var6,
      int var7,
      int var8,
      int var9,
      int var10,
      int var11,
      int var12,
      int var13,
      int var14,
      int var15,
      int var16,
      int var17,
      int var18
   ) {
      this.background = var3;
      this.panel = var4;
      this.panelAlt = var5;
      this.card = var6;
      this.text = var7;
      this.textMuted = var8;
      this.textDisabled = var9;
      this.textFaint = var10;
      this.border = var11;
      this.accent = var12;
      this.accentAlt = var13;
      this.selection = var14;
      this.borderMuted = var15;
      this.divider = var16;
      this.overlay = var17;
      this.shadow = var18;
   }
}
