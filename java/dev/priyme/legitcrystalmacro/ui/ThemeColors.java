package dev.priyme.legitcrystalmacro.ui;

public final class ThemeColors {
   public static final Theme theme = Theme.DARK;
   public static final int accent;
   public static final int accentAlt;
   public static final int selection;
   public static final int accentTint;
   public static final int scrim = 1140850688;
   public static final int background;
   public static final int shadow;
   public static final int shadowSoft = 402653184;
   public static final int panel;
   public static final int panelAlt;
   public static final int borderMuted;
   public static final int divider;
   public static final int accentSoft;
   public static final int scrimAlt = 1140850688;
   public static final int card;
   public static final int cardHover;
   public static final int inputBackground;
   public static final int inputAlt;
   public static final int control;
   public static final int accentDeep;
   public static final int white = -1;
   public static final int iconTint = -1;
   public static final int text;
   public static final int textMuted;
   public static final int textPlaceholder;
   public static final int textDisabled;
   public static final int textFaint = theme.textFaint;
   public static final int border = theme.border;
   public static final int overlay = theme.overlay;
   public static final int shadowAlt;
   public static final int radiusPanel = 14;
   public static final int radiusCard = 9;
   public static final int radiusControl = 7;
   public static final int radiusSmall = 6;
   public static final int spacingSmall = 7;
   public static final int spacingMedium = 8;
   public static final int spacingLarge = 10;
   public static final int panelWidth = 640;
   public static final int panelHeight = 384;
   public static final int sidebarWidth = 164;
   public static final int panelPadding = 12;
   public static final int itemGap = 8;
   public static final int headerHeight = 44;
   public static final int rowHeight = 28;
   public static final int dialogWidth = 224;
   private static final int lutSteps = 32;
   private static final int lutDepth = 16;
   private static final int[] colorLut = new int[16384];
   public static final int[] accentRamp;
   public static final int[] panelRamp;
   public static final int[] whiteRamp;
   public static final int[] trackRamp;
   public static final int[] knobRamp;
   public static final int[] accentAlphaRamp;
   public static final int[] secondaryRamp;
   public static final int[] secondaryAccentRamp;
   public static final int[] whiteAccentRamp;

   private ThemeColors() {
   }

   public static int rampColor(int[] var0, float var1) {
      return var0[Math.round(Math.max(0.0F, Math.min(1.0F, var1)) * (var0.length - 1))];
   }

   public static int packRgb(float var0, float var1, float var2) {
      int var3 = Math.round(Math.max(0.0F, Math.min(1.0F, var0)) * 31.0F);
      int var4 = Math.round(Math.max(0.0F, Math.min(1.0F, var1)) * 31.0F);
      int var5 = Math.round(Math.max(0.0F, Math.min(1.0F, var2)) * 15.0F);
      return colorLut[(var3 * 32 + var4) * 16 + var5];
   }

   private static int[] buildRamp(int var0, int var1) {
      int[] var2 = new int[32];

      for (int var3 = 0; var3 < 32; var3++) {
         var2[var3] = lerpColor(var0, var1, var3 / 31.0F);
      }

      return var2;
   }

   private static int lerpColor(int var0, int var1, float var2) {
      int var3 = 0;

      for (byte var4 = 0; var4 <= 24; var4 += 8) {
         int var5 = var0 >>> var4 & 0xFF;
         int var6 = var1 >>> var4 & 0xFF;
         var3 |= Math.round(var5 + (var6 - var5) * var2) << var4;
      }

      return var3;
   }

   static {
      accent = theme.accent;
      accentAlt = theme.accentAlt;
      selection = theme.selection;
      accentTint = theme.accent;
      background = theme.background;
      shadow = theme.shadow;
      panel = theme.panel;
      panelAlt = theme.panelAlt;
      borderMuted = theme.borderMuted;
      divider = theme.divider;
      accentSoft = theme.accentAlt;
      card = theme.card;
      cardHover = theme.panelAlt;
      inputBackground = theme.panel;
      inputAlt = theme.panelAlt;
      control = theme.card;
      accentDeep = theme.accent;
      text = theme.text;
      textMuted = theme.textMuted;
      textPlaceholder = theme.textMuted;
      textDisabled = theme.textDisabled;
      shadowAlt = theme.shadow;
      accentRamp = buildRamp(text, accentAlt);
      panelRamp = buildRamp(card, accent);
      whiteRamp = buildRamp(textPlaceholder, iconTint);
      trackRamp = buildRamp(control, accentDeep);
      knobRamp = buildRamp(textPlaceholder, iconTint);
      accentAlphaRamp = buildRamp(accent & 16777215, accent);
      secondaryRamp = buildRamp(panel, accent);
      secondaryAccentRamp = buildRamp(panel, selection);
      whiteAccentRamp = buildRamp(textPlaceholder, accentAlt);

      for (int var0 = 0; var0 < 32; var0++) {
         for (int var1 = 0; var1 < 32; var1++) {
            int var2 = lerpColor(lerpColor(panel, panelAlt, var1 / 31.0F), lerpColor(borderMuted, divider, var1 / 31.0F), var0 / 31.0F);

            for (int var3 = 0; var3 < 16; var3++) {
               colorLut[(var0 * 32 + var1) * 16 + var3] = lerpColor(var2, -16777216, 0.12F * var3 / 15.0F);
            }
         }
      }
   }
}
