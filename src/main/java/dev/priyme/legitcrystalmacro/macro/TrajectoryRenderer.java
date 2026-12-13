package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.mixin.TrajectoryFovAccessor;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

public final class TrajectoryRenderer {
   private TrajectoryRenderer() {
   }

   public static void register() {
      HudRenderCallback.EVENT.register((HudRenderCallback)(var0, var1) -> render(var0, var1.getTickProgress(false)));
   }

   private static void render(DrawContext var0, float var1) {
      MacroConfig var2 = MacroConfig.get();
      MinecraftClient var3 = MinecraftClient.getInstance();
      if (var2 != null && var2.trajectoriesEnabled && var3.player != null && var3.world != null && !var3.options.hudHidden && var3.currentScreen == null) {
         Camera var4 = var3.gameRenderer.getCamera();
         if (var4.isReady()) {
            Vec3d var5 = var4.getCameraPos();
            float var6 = ((TrajectoryFovAccessor)var3.gameRenderer).trajectoryFov(var4, var1, true);
            Matrix4f var7 = new Matrix4f(var3.gameRenderer.getBasicProjectionMatrix(var6)).rotate(new Quaternionf(var4.getRotation()).conjugate());
            int var8 = var3.getWindow().getScaledWidth();
            int var9 = var3.getWindow().getScaledHeight();
            var0.enableScissor(0, 0, var8, var9);

            try {
               for (TrajectoryPredictor.TrajectoryResult var11 : TrajectoryPredictor.computeTrajectories(var3, var4, var1)) {
                  List<Vec3d> var12 = TrajectoryPredictor.interpolatePath(var11.points());
                  double[] var13 = null;

                  for (Vec3d var15 : var12) {
                     double[] var16 = projectToScreen(var7, var15.subtract(var5), var8, var9);
                     if (var13 != null && var16 != null) {
                        drawLine(var0, var13, var16, 1.35F, var11.color());
                     }

                     var13 = var16;
                  }

                  if (var2.trajectoriesShowLanding && var11.hasHit()) {
                     double[] var20 = projectToScreen(var7, var11.points().getLast().subtract(var5), var8, var9);
                     if (var20 != null) {
                        int var21 = withAlpha(var11.color(), 0.6);
                        drawLine(var0, new double[]{var20[0] - 4.0, var20[1]}, new double[]{var20[0] + 4.0, var20[1]}, 1.35F, var21);
                        drawLine(var0, new double[]{var20[0], var20[1] - 4.0}, new double[]{var20[0], var20[1] + 4.0}, 1.35F, var21);
                     }
                  }

                  if (var11.hitEntity() != null) {
                     drawBoxOutline(
                        var0,
                        var7,
                        var5,
                        var11.hitEntity().getBoundingBox().expand(var11.hitEntity().getTargetingMargin()),
                        var8,
                        var9,
                        withAlpha(var11.color(), 0.9)
                     );
                  }
               }
            } finally {
               var0.disableScissor();
            }
         }
      }
   }

   static double[] projectToScreen(Matrix4f var0, Vec3d var1, int var2, int var3) {
      Vector4f var4 = var0.transform(new Vector4f((float)var1.x, (float)var1.y, (float)var1.z, 1.0F));
      if (Float.isFinite(var4.x) && Float.isFinite(var4.y) && Float.isFinite(var4.z) && Float.isFinite(var4.w) && !(var4.w < 0.05F)) {
         float var5 = var4.x / var4.w;
         float var6 = var4.y / var4.w;
         float var7 = var4.z / var4.w;
         return Float.isFinite(var5) && Float.isFinite(var6) && Float.isFinite(var7) && !(var7 < -1.0F) && !(var7 > 1.0F)
            ? new double[]{(var5 * 0.5 + 0.5) * var2, (-var6 * 0.5 + 0.5) * var3}
            : null;
      } else {
         return null;
      }
   }

   private static void drawBoxOutline(DrawContext var0, Matrix4f var1, Vec3d var2, Box var3, int var4, int var5, int var6) {
      double var7 = Double.POSITIVE_INFINITY;
      double var9 = var7;
      double var11 = Double.NEGATIVE_INFINITY;
      double var13 = var11;

      for (int var15 = 0; var15 < 8; var15++) {
         Vec3d var16 = new Vec3d((var15 & 1) == 0 ? var3.minX : var3.maxX, (var15 & 2) == 0 ? var3.minY : var3.maxY, (var15 & 4) == 0 ? var3.minZ : var3.maxZ);
         double[] var17 = projectToScreen(var1, var16.subtract(var2), var4, var5);
         if (var17 == null) {
            return;
         }

         var7 = Math.min(var7, var17[0]);
         var9 = Math.min(var9, var17[1]);
         var11 = Math.max(var11, var17[0]);
         var13 = Math.max(var13, var17[1]);
      }

      double[] var19 = new double[]{var7, var9};
      double[] var20 = new double[]{var11, var9};
      double[] var21 = new double[]{var11, var13};
      double[] var18 = new double[]{var7, var13};
      drawLine(var0, var19, var20, 1.5F, var6);
      drawLine(var0, var20, var21, 1.5F, var6);
      drawLine(var0, var21, var18, 1.5F, var6);
      drawLine(var0, var18, var19, 1.5F, var6);
   }

   private static int withAlpha(int var0, double var1) {
      return (int)Math.round((var0 >>> 24) * var1) << 24 | var0 & 16777215;
   }

   private static void drawLine(DrawContext var0, double[] var1, double[] var2, float var3, int var4) {
      double var5 = var2[0] - var1[0];
      double var7 = var2[1] - var1[1];
      double var9 = Math.hypot(var5, var7);
      if (Double.isFinite(var9) && !(var9 < 0.01) && !(var9 > 100000.0)) {
         float var11 = (float)Math.atan2(var7, var5);
         var0.getMatrices().pushMatrix();
         var0.getMatrices().translate((float)var1[0], (float)var1[1]);
         var0.getMatrices().rotate(var11);
         var0.getMatrices().translate(0.0F, -var3 / 2.0F);
         var0.getMatrices().scale((float)var9, var3);
         var0.fill(0, 0, 1, 1, var4);
         var0.getMatrices().popMatrix();
      }
   }
}
