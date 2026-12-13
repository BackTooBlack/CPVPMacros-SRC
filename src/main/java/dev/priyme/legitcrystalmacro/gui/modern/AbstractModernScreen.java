package dev.priyme.legitcrystalmacro.gui.modern;

import dev.priyme.legitcrystalmacro.ui.BaseScreen;
import dev.priyme.legitcrystalmacro.ui.RenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;

public abstract class AbstractModernScreen extends BaseScreen implements GuiTexture {
   private static final Identifier primitivesTexture = Identifier.of("legitcrystalmacro", "textures/gui/modern/primitives.png");
   private DrawContext drawContext;
   private int drawCallCount;

   protected GuiTexture getGuiTexture(RenderContext var1) {
      return this;
   }

   public int getDrawCallCount() {
      return this.drawCallCount;
   }

   @Override
   protected void init() {
      super.init();
      MinecraftClient.getInstance().getTextureManager().getTexture(primitivesTexture);
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      this.drawContext = context;
      this.drawCallCount = 0;

      try {
         super.render(context, mouseX, mouseY, deltaTicks);
      } finally {
         this.drawContext = null;
      }
   }

   @Override
   public void drawTexture(GuiTexture.Region var1, int var2, int var3, int var4, int var5, int var6) {
      if (this.drawContext != null && var4 > 0 && var5 > 0 && var6 >>> 24 != 0) {
         this.drawCallCount++;
         this.drawContext
            .drawTexture(RenderPipelines.GUI_TEXTURED, primitivesTexture, var2, var3, var1.u, var1.v, var4, var5, var1.width, var1.height, 2048, 1280, var6);
      }
   }

   @Override
   public void drawLine(float var1, float var2, float var3, float var4, int var5) {
      if (this.drawContext != null && var5 >>> 24 != 0) {
         float var6 = (float)Math.atan2(var4 - var2, var3 - var1);
         int var7 = Math.max(1, Math.round((float)Math.hypot(var3 - var1, var4 - var2)));
         Matrix3x2fStack var8 = this.drawContext.getMatrices();
         var8.pushMatrix();
         var8.translate(var1, var2);
         var8.rotate(var6);
         this.drawTexture(GuiTexture.Region.LINE, 0, 0, var7, 1, var5);
         var8.popMatrix();
      }
   }
}
