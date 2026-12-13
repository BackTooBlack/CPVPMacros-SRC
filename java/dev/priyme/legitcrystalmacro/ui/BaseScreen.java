package dev.priyme.legitcrystalmacro.ui;

import dev.priyme.legitcrystalmacro.util.InputUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.StyleSpriteSource.Font;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;

public abstract class BaseScreen extends Screen {
   public static final Identifier headingFont = Identifier.of("legitcrystalmacro", "heading");
   public static final Identifier headingBoldFont = Identifier.of("legitcrystalmacro", "heading_bold");
   public static final Identifier headingMediumFont = Identifier.of("legitcrystalmacro", "heading_medium");
   public static final Identifier headingTitleFont = Identifier.of("legitcrystalmacro", "heading_title");
   public static final Identifier headingSmallFont = Identifier.of("legitcrystalmacro", "heading_small");
   public static final Identifier headingSmallBoldFont = Identifier.of("legitcrystalmacro", "heading_small_bold");
   public static final Identifier iconSheet = Identifier.of("legitcrystalmacro", "icons");
   public static final Identifier rectR14 = Identifier.of("legitcrystalmacro", "textures/gui/rect_r14.png");
   public static final Identifier rectR9 = Identifier.of("legitcrystalmacro", "textures/gui/rect_r9.png");
   public static final Identifier rectR7 = Identifier.of("legitcrystalmacro", "textures/gui/rect_r7.png");
   public static final Identifier rectR5 = Identifier.of("legitcrystalmacro", "textures/gui/rect_r5.png");
   public static final Identifier rectR4 = Identifier.of("legitcrystalmacro", "textures/gui/rect_r4.png");
   public static final Identifier rectR3 = Identifier.of("legitcrystalmacro", "textures/gui/rect_r3.png");
   public static final Identifier rectR2 = Identifier.of("legitcrystalmacro", "textures/gui/rect_r2.png");
   public static final Identifier rectPill = Identifier.of("legitcrystalmacro", "textures/gui/rect_pill.png");
   public static final Identifier borderR9 = Identifier.of("legitcrystalmacro", "textures/gui/border_r9.png");
   public static final Identifier borderR7 = Identifier.of("legitcrystalmacro", "textures/gui/border_r7.png");
   public static final Identifier shadowPanel = Identifier.of("legitcrystalmacro", "textures/gui/shadow_panel.png");
   public static final Identifier logo = Identifier.of("legitcrystalmacro", "textures/gui/logo.png");
   private static final Identifier crimsonIcons = Identifier.of("legitcrystalmacro", "textures/gui/crimson-icons.png");
   private static final Identifier cardBody = Identifier.of("legitcrystalmacro", "textures/gui/card_body.png");
   private static final Identifier cardRing = Identifier.of("legitcrystalmacro", "textures/gui/card_ring.png");
   private static final Identifier tileBody = Identifier.of("legitcrystalmacro", "textures/gui/tile_body.png");
   private static final Identifier controls = Identifier.of("legitcrystalmacro", "textures/gui/controls.png");
   private static final Identifier logoPixel = Identifier.of("legitcrystalmacro", "textures/gui/logo_pixel.png");
   private static final Identifier[] spriteTextures = Arrays.stream(TextureSprite.values())
      .map(var0 -> Identifier.of("legitcrystalmacro", "textures/gui/" + var0.spriteName + ".png"))
      .toArray(Identifier[]::new);
   private final BaseScreen.ScreenRenderer renderer = new BaseScreen.ScreenRenderer();

   public static Identifier spriteTexture(TextureSprite var0) {
      return spriteTextures[(var0 == null ? TextureSprite.RECT_R9 : var0).ordinal()];
   }

   protected BaseScreen() {
      super(Text.literal("ClickGUI"));
   }

   public int getScreenWidth() {
      return this.width;
   }

   public int getScreenHeight() {
      return this.height;
   }

   protected void onClose(boolean var1) {
   }

   protected String getKeyName(int var1) {
      return InputUtil.getKeyName(var1);
   }

   public void closeScreen() {
      this.close();
   }

   public boolean shouldPause() {
      return false;
   }

   public abstract void renderScreen(RenderContext var1, int var2, int var3, float var4);

   public abstract boolean onMouseClick(int var1, int var2, int var3);

   public abstract boolean onMouseRelease(int var1, int var2, int var3);

   public abstract boolean onMouseDrag(int var1, int var2, int var3, double var4, double var6);

   public abstract boolean onMouseScroll(int var1, int var2, double var3, double var5);

   public abstract boolean onKeyPress(int var1, int var2, int var3);

   public abstract boolean onCharTyped(char var1);

   protected void init() {
      TextureManager var1 = MinecraftClient.getInstance().getTextureManager();

      for (Identifier var5 : spriteTextures) {
         var1.getTexture(var5);
      }

      for (Identifier var9 : new Identifier[]{crimsonIcons, cardBody, cardRing, tileBody, controls, logoPixel}) {
         var1.getTexture(var9);
      }

      this.renderer.bind(null, this.textRenderer);
      this.initRenderer(this.renderer);
   }

   protected void initRenderer(RenderContext var1) {
   }

   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      super.render(context, mouseX, mouseY, deltaTicks);
      this.renderer.bind(context, this.textRenderer);
      this.renderScreen(this.renderer, mouseX, mouseY, deltaTicks);
   }

   public boolean mouseClicked(Click click, boolean doubled) {
      return this.onMouseClick((int)click.x(), (int)click.y(), click.button());
   }

   public boolean mouseReleased(Click click) {
      return this.onMouseRelease((int)click.x(), (int)click.y(), click.button());
   }

   public boolean mouseDragged(Click click, double offsetX, double offsetY) {
      return this.onMouseDrag((int)click.x(), (int)click.y(), click.button(), offsetX, offsetY) ? true : super.mouseDragged(click, offsetX, offsetY);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      return this.onMouseScroll((int)mouseX, (int)mouseY, horizontalAmount, verticalAmount)
         ? true
         : super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   public boolean keyPressed(KeyInput input) {
      return this.onKeyPress(input.key(), input.scancode(), input.modifiers()) ? true : super.keyPressed(input);
   }

   public boolean charTyped(CharInput input) {
      int var2 = input.codepoint();
      return var2 >= 32 && var2 != 127 && this.onCharTyped((char)var2) ? true : super.charTyped(input);
   }

   private static class ScreenRenderer implements RenderContext {
      private DrawContext context;
      private final Map<Style, Map<String, Text>> textCache = new HashMap<>();
      private final Map<Text, Integer> widthCache = new IdentityHashMap<>();
      private TextRenderer textRenderer;
      private static final Style headingStyle = Style.EMPTY.withFont(new Font(BaseScreen.headingFont));
      private static final Style headingBoldStyle = Style.EMPTY.withFont(new Font(BaseScreen.headingBoldFont));
      private static final Style headingMediumStyle = Style.EMPTY.withFont(new Font(BaseScreen.headingMediumFont));
      private static final Style titleStyle = Style.EMPTY.withFont(new Font(BaseScreen.headingTitleFont));
      private static final Style smallStyle = Style.EMPTY.withFont(new Font(BaseScreen.headingSmallFont));
      private static final Style smallBoldStyle = Style.EMPTY.withFont(new Font(BaseScreen.headingSmallBoldFont));
      private static final Style iconStyle = Style.EMPTY.withFont(new Font(BaseScreen.iconSheet));
      private int fillCount = 0;
      private int textureCount = 0;
      private int textCount = 0;
      private int transformDepth = 0;
      private float opacity = 1.0F;
      private Identifier cachedSkin = null;
      private Object cachedPlayer = null;
      private long skinCacheTime = 0L;

      @Override
      public String getClipboard() {
         return MinecraftClient.getInstance().keyboard.getClipboard();
      }

      @Override
      public void setClipboard(String var1) {
         MinecraftClient.getInstance().keyboard.setClipboard(var1);
      }

      private Text styledText(String var1, Style var2) {
         Map<String, Text> var3 = this.textCache.computeIfAbsent(var2, var0 -> new HashMap<>());
         if (var3.size() >= 1024) {
            var3.clear();
            this.widthCache.clear();
         }

         return var3.computeIfAbsent(var1, var1x -> Text.literal(var1x).setStyle(var2));
      }

      private int styledWidth(String var1, Style var2) {
         Text var3 = this.styledText(var1, var2);
         return this.widthCache.computeIfAbsent(var3, var1x -> this.textRenderer.getWidth(var1x));
      }

      private int applyOpacity(int var1) {
         return var1 & 16777215 | Math.round((var1 >>> 24) * this.opacity) << 24;
      }

      @Override
      public void setOpacity(float var1) {
         this.opacity = Math.max(0.0F, Math.min(1.0F, var1));
      }

      @Override
      public float getOpacity() {
         return this.opacity;
      }

      @Override
      public int getFps() {
         return MinecraftClient.getInstance().getCurrentFps();
      }

      @Override
      public boolean isDebugHudVisible() {
         return MinecraftClient.getInstance().getDebugHud().shouldShowDebugHud();
      }

      @Override
      public void drawTitle(String var1, int var2, int var3, int var4) {
         if (this.context != null && this.textRenderer != null && var1 != null) {
            this.textCount++;
            this.context.drawText(this.textRenderer, this.styledText(var1, titleStyle), var2, var3 + 8, this.applyOpacity(var4), false);
         }
      }

      @Override
      public int titleWidth(String var1) {
         return this.textRenderer != null && var1 != null ? this.styledWidth(var1, titleStyle) : 0;
      }

      @Override
      public int getFillCount() {
         return this.fillCount;
      }

      @Override
      public int getTextureCount() {
         return this.textureCount;
      }

      @Override
      public int getTextCount() {
         return this.textCount;
      }

      @Override
      public int getTransformDepth() {
         return this.transformDepth;
      }

      @Override
      public void resetStats() {
         this.fillCount = 0;
         this.textureCount = 0;
         this.textCount = 0;
         this.transformDepth = 0;
      }

      void bind(DrawContext var1, TextRenderer var2) {
         this.context = var1;
         if (this.textRenderer != var2) {
            this.textCache.clear();
            this.widthCache.clear();
         }

         this.textRenderer = var2;
      }

      @Override
      public void fill(int var1, int var2, int var3, int var4, int var5) {
         if (var3 > 0 && var4 > 0 && this.context != null) {
            this.fillCount++;
            this.context.fill(var1, var2, var1 + var3, var2 + var4, this.applyOpacity(var5));
         }
      }

      @Override
      public void drawHeading(String var1, int var2, int var3, int var4, boolean var5) {
         if (this.context != null && this.textRenderer != null && var1 != null) {
            this.textCount++;
            this.context.drawText(this.textRenderer, this.styledText(var1, headingStyle), var2, var3 + 5, this.applyOpacity(var4), var5);
         }
      }

      @Override
      public void drawHeadingBold(String var1, int var2, int var3, int var4, boolean var5) {
         if (this.context != null && this.textRenderer != null && var1 != null) {
            this.textCount++;
            this.context.drawText(this.textRenderer, this.styledText(var1, headingBoldStyle), var2, var3 + 5, this.applyOpacity(var4), var5);
         }
      }

      @Override
      public void drawHeadingMedium(String var1, int var2, int var3, int var4, boolean var5) {
         if (this.context != null && this.textRenderer != null && var1 != null) {
            this.textCount++;
            this.context.drawText(this.textRenderer, this.styledText(var1, headingMediumStyle), var2, var3 + 5, this.applyOpacity(var4), var5);
         }
      }

      @Override
      public void drawSmall(String var1, int var2, int var3, int var4, boolean var5) {
         if (this.context != null && this.textRenderer != null && var1 != null) {
            this.textCount++;
            this.context.drawText(this.textRenderer, this.styledText(var1, smallStyle), var2, var3 + 3, this.applyOpacity(var4), var5);
         }
      }

      @Override
      public void drawSmallBold(String var1, int var2, int var3, int var4, boolean var5) {
         if (this.context != null && this.textRenderer != null && var1 != null) {
            this.textCount++;
            this.context.drawText(this.textRenderer, this.styledText(var1, smallBoldStyle), var2, var3 + 3, this.applyOpacity(var4), var5);
         }
      }

      @Override
      public int headingWidth(String var1) {
         return this.textRenderer != null && var1 != null ? this.styledWidth(var1, headingStyle) : 0;
      }

      @Override
      public int headingBoldWidth(String var1) {
         return this.textRenderer != null && var1 != null ? this.styledWidth(var1, headingBoldStyle) : 0;
      }

      @Override
      public int headingMediumWidth(String var1) {
         return this.textRenderer != null && var1 != null ? this.styledWidth(var1, headingMediumStyle) : 0;
      }

      @Override
      public int smallWidth(String var1) {
         return this.textRenderer != null && var1 != null ? this.styledWidth(var1, smallStyle) : 0;
      }

      @Override
      public int smallBoldWidth(String var1) {
         return this.textRenderer != null && var1 != null ? this.styledWidth(var1, smallBoldStyle) : 0;
      }

      @Override
      public List<String> wrapText(String var1, int var2) {
         ArrayList var3 = new ArrayList();
         if (var1 != null && !var1.isEmpty()) {
            String[] var4 = var1.split(" ");
            StringBuilder var5 = new StringBuilder();

            for (String var9 : var4) {
               String var10 = var5.length() == 0 ? var9 : var5 + " " + var9;
               if (this.headingWidth(var10) <= var2) {
                  var5 = new StringBuilder(var10);
               } else {
                  if (var5.length() > 0) {
                     var3.add(var5.toString());
                  }

                  var5 = new StringBuilder(var9);
               }
            }

            if (var5.length() > 0) {
               var3.add(var5.toString());
            }

            return var3;
         } else {
            return var3;
         }
      }

      @Override
      public void enableScissor(int var1, int var2, int var3, int var4) {
         if (this.context != null) {
            this.context.enableScissor(var1, var2, var1 + var3, var2 + var4);
         }
      }

      @Override
      public void disableScissor() {
         if (this.context != null) {
            this.context.disableScissor();
         }
      }

      @Override
      public void newRootLayer() {
         if (this.context != null) {
            this.context.createNewRootLayer();
         }
      }

      @Override
      public void pushMatrix() {
         this.transformDepth++;
         if (this.context != null) {
            this.context.getMatrices().pushMatrix();
         }
      }

      @Override
      public void scale(float var1, float var2) {
         if (this.context != null) {
            this.context.getMatrices().scale(var1, var2);
         }
      }

      @Override
      public void translate(float var1, float var2) {
         if (this.context != null) {
            this.context.getMatrices().translate(var1, var2);
         }
      }

      @Override
      public void popMatrix() {
         if (this.context != null) {
            this.context.getMatrices().popMatrix();
         }
      }

      @Override
      public float getScaleFactor() {
         return MinecraftClient.getInstance().getWindow().getScaleFactor();
      }

      @Override
      public void drawCategoryIcon(ModuleCategory var1, int var2, int var3, int var4, int var5) {
         if (this.context != null && var1 != null && var4 > 0) {
            this.drawTexture(BaseScreen.crimsonIcons, var2, var3, var4, var4, var1.iconOffsetU(), var1.iconOffsetV(), 64, 64, 256, 256, var5);
         }
      }

      @Override
      public void drawIconText(String var1, int var2, int var3, int var4) {
         if (this.context != null && this.textRenderer != null && var1 != null) {
            this.textCount++;
            this.context.drawText(this.textRenderer, this.styledText(var1, iconStyle), var2, var3, this.applyOpacity(var4), false);
         }
      }

      private void drawTexture(
         Identifier var1, int var2, int var3, int var4, int var5, float var6, float var7, int var8, int var9, int var10, int var11, int var12
      ) {
         var12 = this.applyOpacity(var12);
         if (var12 >>> 24 != 0) {
            this.textureCount++;
            this.context.drawTexture(RenderPipelines.GUI_TEXTURED, var1, var2, var3, var6, var7, var4, var5, var8, var9, var10, var11, var12);
         }
      }

      @Override
      public void drawSprite(TextureSprite var1, int var2, int var3, int var4, int var5, int var6) {
         if (this.context != null && var1 != null && var4 > 0 && var5 > 0) {
            int var7 = var6 >>> 24 & 0xFF;
            if (var7 != 0) {
               Identifier var8 = BaseScreen.spriteTexture(var1);
               if (var8 != null) {
                  short var9 = 222;
                  if (var4 != var9 || var5 != 44 || var1 != TextureSprite.RECT_R9 && var1 != TextureSprite.BORDER_R9) {
                     if (var4 == 26 && var5 == 26 && var1 == TextureSprite.RECT_R8) {
                        this.drawTexture(BaseScreen.tileBody, var2, var3, 26, 26, 0.0F, 0.0F, 104, 104, 104, 104, var6);
                     } else {
                        short var10 = 0;
                        int var11 = 0;
                        boolean var12 = false;
                        if (var4 != 200 || var5 != 18 || var1 != TextureSprite.RECT_R6 && var1 != TextureSprite.RECT_R8) {
                           if (var4 == 98 && var5 == 18 && var1 == TextureSprite.RECT_R8) {
                              var11 = 160;
                              var12 = true;
                           } else if (var4 == 10 && var5 == 10 && var1 == TextureSprite.RECT_R14_ALT) {
                              var10 = 800;
                              var12 = true;
                           } else if (var4 == 26 && var5 == 14 && var1 == TextureSprite.RECT_R14_ALT) {
                              var10 = 800;
                              var11 = 48;
                              var12 = true;
                           } else if (var4 == 200 && var5 == 4 && var1 == TextureSprite.RECT_R2) {
                              var11 = 240;
                              var12 = true;
                           }
                        } else {
                           var11 = var1 == TextureSprite.RECT_R8 ? 80 : 0;
                           var12 = true;
                        }

                        if (var12) {
                           this.drawTexture(BaseScreen.controls, var2, var3, var4, var5, var10, var11, var4 * 4, var5 * 4, 1024, 256, var6);
                        } else {
                           this.pushMatrix();
                           this.scale(0.25F, 0.25F);
                           int var13 = var2 * 4;
                           int var14 = var3 * 4;
                           int var15 = var4 * 4;
                           int var16 = var5 * 4;
                           int var17 = var1.u;
                           int var18 = var1.v;
                           int var19 = var1.size;
                           int var20 = Math.min(var17, Math.min(var15 / 2, var16 / 2));
                           if (var20 < 0) {
                              var20 = 0;
                           }

                           int var21 = var15 - 2 * var20;
                           int var22 = var16 - 2 * var20;
                           if (var20 > 0) {
                              this.drawTexture(var8, var13, var14, var20, var20, 0.0F, 0.0F, var17, var17, var19, var19, var6);
                           }

                           if (var21 > 0 && var20 > 0) {
                              this.drawTexture(var8, var13 + var20, var14, var21, var20, var17, 0.0F, var18, var17, var19, var19, var6);
                           }

                           if (var20 > 0) {
                              this.drawTexture(var8, var13 + var15 - var20, var14, var20, var20, var19 - var17, 0.0F, var17, var17, var19, var19, var6);
                           }

                           if (var22 > 0 && var20 > 0) {
                              this.drawTexture(var8, var13, var14 + var20, var20, var22, 0.0F, var17, var17, var18, var19, var19, var6);
                           }

                           if (var21 > 0 && var22 > 0) {
                              this.drawTexture(var8, var13 + var20, var14 + var20, var21, var22, var17, var17, var18, var18, var19, var19, var6);
                           }

                           if (var22 > 0 && var20 > 0) {
                              this.drawTexture(var8, var13 + var15 - var20, var14 + var20, var20, var22, var19 - var17, var17, var17, var18, var19, var19, var6);
                           }

                           if (var20 > 0) {
                              this.drawTexture(var8, var13, var14 + var16 - var20, var20, var20, 0.0F, var19 - var17, var17, var17, var19, var19, var6);
                           }

                           if (var21 > 0 && var20 > 0) {
                              this.drawTexture(var8, var13 + var20, var14 + var16 - var20, var21, var20, var17, var19 - var17, var18, var17, var19, var19, var6);
                           }

                           if (var20 > 0) {
                              this.drawTexture(
                                 var8,
                                 var13 + var15 - var20,
                                 var14 + var16 - var20,
                                 var20,
                                 var20,
                                 var19 - var17,
                                 var19 - var17,
                                 var17,
                                 var17,
                                 var19,
                                 var19,
                                 var6
                              );
                           }

                           this.popMatrix();
                        }
                     }
                  } else {
                     this.drawTexture(
                        var1 == TextureSprite.RECT_R9 ? BaseScreen.cardBody : BaseScreen.cardRing,
                        var2,
                        var3,
                        var4,
                        var5,
                        0.0F,
                        0.0F,
                        var4 * 4,
                        var5 * 4,
                        var4 * 4,
                        var5 * 4,
                        var6
                     );
                  }
               }
            }
         }
      }

      private Identifier getSkinTexture() {
         MinecraftClient var1 = MinecraftClient.getInstance();
         if (var1.player != null) {
            if (var1.player == this.cachedPlayer && this.cachedSkin != null && System.currentTimeMillis() - this.skinCacheTime < 2000L) {
               return this.cachedSkin;
            }

            this.cachedPlayer = var1.player;
            this.skinCacheTime = System.currentTimeMillis();

            try {
               SkinTextures var2 = var1.player.getSkin();
               if (var2 != null && var2.body() != null && var2.body().texturePath() != null) {
                  this.cachedSkin = var2.body().texturePath();
                  return this.cachedSkin;
               }
            } catch (Throwable var4) {
            }
         }

         try {
            return DefaultSkinHelper.getTexture();
         } catch (Throwable var3) {
            return null;
         }
      }

      private void drawHead(Identifier var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8) {
         Matrix3x2fStack var13 = this.context.getMatrices();
         float var9 = var13.m00();
         float var10 = var13.m11();
         float var11 = var13.m20();
         float var12 = var13.m21();
         float var14 = this.getScaleFactor();
         int var15 = Math.max(1, (int)Math.floor(var4 * Math.min(var9, var10) * var14 / var7)) * var7;
         int var16 = Math.round(((var2 + var4 / 2.0F) * var9 + var11) * var14 - var15 / 2.0F);
         int var17 = Math.round(((var3 + var4 / 2.0F) * var10 + var12) * var14 - var15 / 2.0F);
         this.pushMatrix();
         this.context.getMatrices().identity();
         this.scale(1.0F / var14, 1.0F / var14);
         this.drawTexture(var1, var16, var17, var15, var15, var5, var6, var7, var7, var8, var8, ThemeColors.iconTint);
         this.popMatrix();
      }

      @Override
      public void drawLogo(int var1, int var2, int var3) {
         this.drawHead(BaseScreen.logoPixel, var1, var2, var3, 0, 0, 16, 16);
      }

      @Override
      public boolean drawAvatar(int var1, int var2, int var3) {
         Identifier var4 = this.getSkinTexture();
         if (var4 == null) {
            return false;
         } else {
            this.drawHead(var4, var1, var2, var3, 8, 8, 8, 64);
            this.drawHead(var4, var1, var2, var3, 40, 8, 8, 64);
            return true;
         }
      }

      @Override
      public String getUsername() {
         MinecraftClient var1 = MinecraftClient.getInstance();
         return var1.getSession() != null && var1.getSession().getUsername() != null ? var1.getSession().getUsername() : "Player";
      }
   }
}
