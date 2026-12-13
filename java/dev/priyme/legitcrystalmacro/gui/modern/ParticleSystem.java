package dev.priyme.legitcrystalmacro.gui.modern;

import java.util.Random;

final class ParticleSystem {
   private static final int particleCapacity = 16;
   private final float[] particleX = new float[16];
   private final float[] particleY = new float[16];
   private final int[] particleLayer = new int[16];
   private final float[] particleAlpha = new float[16];
   private final int[] particleCoreSize = new int[16];
   private final float[] particlePhase = new float[16];
   private final float[] particleDrift = new float[16];
   private final float[] particleDriftSpeed = new float[16];
   private final float[] particleTwinkleSpeed = new float[16];
   private final float[] particleFallSpeed = new float[16];
   private final float[] particleParallax = new float[16];
   int mode;
   private float time;
   private float focusX = 340.0F;
   private float focusY = 205.0F;

   ParticleSystem() {
      Random var1 = new Random(1129338448L);

      for (int var2 = 0; var2 < 16; var2++) {
         this.particleX[var2] = 24.0F + var1.nextFloat() * 632.0F;
         this.particleY[var2] = 24.0F + var1.nextFloat() * 362.0F;
         this.particlePhase[var2] = var1.nextFloat() * (float) (Math.PI * 2);
         this.particleDriftSpeed[var2] = 1.1F + var1.nextFloat() * 0.9F;
         this.particleTwinkleSpeed[var2] = 2.6F + var1.nextFloat() * 1.8F;
         if (var2 < 6) {
            this.particleLayer[var2] = 0;
            this.particleCoreSize[var2] = 2;
            this.particleAlpha[var2] = 0.14F + var1.nextFloat() * 0.08F;
            this.particleFallSpeed[var2] = 11.0F + var1.nextFloat() * 5.0F;
            this.particleDrift[var2] = 5.0F + var1.nextFloat() * 4.0F;
            this.particleParallax[var2] = 0.015F;
         } else if (var2 < 12) {
            this.particleLayer[var2] = 1;
            this.particleCoreSize[var2] = 3;
            this.particleAlpha[var2] = 0.24F + var1.nextFloat() * 0.1F;
            this.particleFallSpeed[var2] = 19.0F + var1.nextFloat() * 7.0F;
            this.particleDrift[var2] = 8.0F + var1.nextFloat() * 5.0F;
            this.particleParallax[var2] = 0.035F;
         } else {
            this.particleLayer[var2] = 2;
            this.particleCoreSize[var2] = 4;
            this.particleAlpha[var2] = 0.36F + var1.nextFloat() * 0.12F;
            this.particleFallSpeed[var2] = 29.0F + var1.nextFloat() * 9.0F;
            this.particleDrift[var2] = 12.0F + var1.nextFloat() * 6.0F;
            this.particleParallax[var2] = 0.065F;
         }
      }
   }

   void render(GuiRenderer var1, float var2) {
      this.render(var1, var2, 340.0, 205.0, true);
   }

   void render(GuiRenderer var1, float var2, double var3, double var5, boolean var7) {
      if (var7) {
         this.time += var2;
         float var8 = (float)Math.clamp(var3, 0.0, 680.0);
         float var9 = (float)Math.clamp(var5, 0.0, 410.0);
         float var10 = Math.min(1.0F, var2 * 8.0F);
         this.focusX = this.focusX + (var8 - this.focusX) * var10;
         this.focusY = this.focusY + (var9 - this.focusY) * var10;
         float var11 = this.focusX - 340.0F;
         float var12 = this.focusY - 205.0F;
         float var13 = 0.14279966F;
         float var14 = 0.11219974F;
         float var15 = 0.09239978F;
         int var16 = Math.round(520.0F + 75.0F * (float)Math.sin(this.time * var13) - var11 * 0.012F);
         int var17 = Math.round(115.0F + 50.0F * (float)Math.cos(this.time * var14) - var12 * 0.012F);
         int var18 = Math.round(210.0F + 20.0F * (float)Math.sin(this.time * var15));
         var1.drawShadow(var16, var17, var18, -2131476642);
         int var19 = Math.round(210.0F + 85.0F * (float)Math.cos(this.time * var14 + 1.2F) - var11 * 0.01F);
         int var20 = Math.round(285.0F + 55.0F * (float)Math.sin(this.time * var15 + 0.7F) - var12 * 0.01F);
         int var21 = Math.round(225.0F + 22.0F * (float)Math.cos(this.time * var13));
         var1.drawShadow(var19, var20, var21, 1757286972);
         int var22 = Math.round(370.0F + 90.0F * (float)Math.sin(this.time * var15 + 2.5F) - var11 * 0.015F);
         int var23 = Math.round(195.0F + 60.0F * (float)Math.sin(this.time * var13 + 1.8F) - var12 * 0.015F);
         int var24 = Math.round(190.0F + 18.0F * (float)Math.sin(this.time * var14));
         var1.drawShadow(var22, var23, var24, 1625365832);
         if (this.mode != 2) {
            for (int var25 = 0; var25 < 16; var25++) {
               this.particleY[var25] = this.particleY[var25] - this.particleFallSpeed[var25] * var2;
               this.particleX[var25] = this.particleX[var25]
                  + (float)Math.sin(this.time * this.particleDriftSpeed[var25] + this.particlePhase[var25]) * this.particleDrift[var25] * var2;
               if (this.particleY[var25] < 10.0F) {
                  this.particleY[var25] = this.particleY[var25] + 390.0F;
                  this.particleX[var25] = 24.0F + (this.particleX[var25] * 37.0F + var25 * 53.0F) % 632.0F;
                  if (this.particleX[var25] < 24.0F) {
                     this.particleX[var25] = this.particleX[var25] + 632.0F;
                  }
               }

               if (this.particleX[var25] < 16.0F) {
                  this.particleX[var25] = this.particleX[var25] + 648.0F;
               }

               if (this.particleX[var25] > 664.0F) {
                  this.particleX[var25] = this.particleX[var25] - 648.0F;
               }

               float var26 = this.particleX[var25] - var11 * this.particleParallax[var25];
               float var27 = this.particleY[var25] - var12 * this.particleParallax[var25];
               float var28 = Math.clamp((var27 - 14.0F) / 80.0F, 0.0F, 1.0F);
               float var29 = Math.clamp((402.0F - var27) / 32.0F, 0.0F, 1.0F);
               float var30 = Math.clamp(Math.min(var26 - 8.0F, 672.0F - var26) / 28.0F, 0.0F, 1.0F);
               float var31 = 0.65F + 0.35F * (float)Math.sin(this.time * this.particleTwinkleSpeed[var25] + this.particlePhase[var25]);
               float var32 = this.particleAlpha[var25] * var28 * var29 * var30 * var31;
               if (!(var32 < 0.015F)) {
                  int var33 = Math.round(var26);
                  int var34 = Math.round(var27);
                  int var35 = this.mode == 1 ? -2024120 : (this.particleLayer[var25] == 2 ? -154449 : -770210);
                  int var36 = this.particleLayer[var25] == 2 ? 10 : (this.particleLayer[var25] == 1 ? 7 : 5);
                  var1.drawShadow(var33, var34, var36, GuiRenderer.withAlpha(var35, Math.min(0.65F, var32 * 1.35F)));
                  int var37 = this.mode == 1 ? -3598 : (this.particleLayer[var25] == 0 ? -202765 : -1);
                  int var38 = this.particleCoreSize[var25];
                  var1.drawCircle(var33 - var38 / 2, var34 - var38 / 2, var38, GuiRenderer.withAlpha(var37, var32));
               }
            }
         }
      }
   }

   String getModeName() {
      return switch (this.mode) {
         case 1 -> "Embers";
         case 2 -> "Ambient Only";
         default -> "Ambient & Sparks";
      };
   }
}
