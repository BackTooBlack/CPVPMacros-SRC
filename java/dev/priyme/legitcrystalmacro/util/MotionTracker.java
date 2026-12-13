package dev.priyme.legitcrystalmacro.util;

public final class MotionTracker {
   private static Object lastEntity;
   private static double lastY;
   private static double peakY;
   private static double fallDistance;

   private MotionTracker() {
   }

   public static void reset() {
      lastEntity = null;
      fallDistance = 0.0;
   }

   public static void update(Object var0, double var1, double var3, boolean var5) {
      if (Double.isFinite(var1) && Double.isFinite(var3)) {
         if (var0 != lastEntity || var5 || Math.abs(var1 - lastY) > Math.abs(var3) * 2.0 + 1.0) {
            lastEntity = var0;
            peakY = var1;
            fallDistance = 0.0;
         } else if (!(var1 >= lastY) && !(var3 >= 0.0)) {
            fallDistance = Math.max(0.0, peakY - var1);
         } else {
            peakY = var1;
            fallDistance = 0.0;
         }

         lastY = var1;
      } else {
         reset();
      }
   }

   public static double getFallDistance(double var0) {
      return Math.max(Double.isFinite(var0) ? var0 : 0.0, fallDistance);
   }
}
