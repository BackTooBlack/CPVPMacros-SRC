package dev.priyme.legitcrystalmacro.util;

import net.minecraft.client.gui.DrawContext;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public final class SdfRenderer {
   private static int program = -1;
   private static int sizeUniform = -1;
   private static int radiusUniform = -1;
   private static int softnessUniform = -1;
   private static int colorUniform = -1;
   private static int borderWidthUniform = -1;
   private static int borderColorUniform = -1;
   private static boolean initialized = false;
   private static boolean failed = false;
   private static final String vertexShaderSource = "#version 150\nin vec3 Position;\nuniform mat4 ProjMat;\nuniform mat4 ModelViewMat;\nout vec2 v_localPos;\nvoid main() {\n    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);\n}\n";
   private static final String fragmentShaderSource = "#version 150\nuniform vec2 u_size;\nuniform float u_radius;\nuniform float u_softness;\nuniform vec4 u_color;\nuniform float u_borderWidth;\nuniform vec4 u_borderColor;\nin vec2 v_localPos;\nout vec4 fragColor;\n\nfloat roundedBoxSDF(vec2 p, vec2 halfSize, float r) {\n    vec2 q = abs(p) - halfSize + vec2(r);\n    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n}\n\nvoid main() {\n    float outerDist = roundedBoxSDF(v_localPos, u_size, u_radius);\n    float outerMask = 1.0 - smoothstep(0.0, u_softness, outerDist);\n    if (outerMask <= 0.0) {\n        discard;\n    }\n    vec4 result = u_color;\n    if (u_borderWidth > 0.0) {\n        vec2 innerHalfSize = u_size - vec2(u_borderWidth);\n        float innerRadius = max(u_radius - u_borderWidth, 0.0);\n        float innerDist = roundedBoxSDF(v_localPos, innerHalfSize, innerRadius);\n        float innerMask = 1.0 - smoothstep(0.0, u_softness, innerDist);\n        float borderMask = clamp(outerMask - innerMask, 0.0, 1.0);\n        result = mix(u_color, u_borderColor, borderMask);\n    }\n    fragColor = vec4(result.rgb, result.a * outerMask);\n}\n";

   private SdfRenderer() {
   }

   public static void initialize() {
      if (!initialized && !failed) {
         try {
            int var0 = GL20.glCreateShader(35633);
            GL20.glShaderSource(
               var0,
               "#version 150\nin vec3 Position;\nuniform mat4 ProjMat;\nuniform mat4 ModelViewMat;\nout vec2 v_localPos;\nvoid main() {\n    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);\n}\n"
            );
            GL20.glCompileShader(var0);
            if (GL20.glGetShaderi(var0, 35713) == 0) {
               System.err.println("SDF Vertex Shader compile failed: " + GL20.glGetShaderInfoLog(var0));
               failed = true;
               return;
            }

            int var1 = GL20.glCreateShader(35632);
            GL20.glShaderSource(
               var1,
               "#version 150\nuniform vec2 u_size;\nuniform float u_radius;\nuniform float u_softness;\nuniform vec4 u_color;\nuniform float u_borderWidth;\nuniform vec4 u_borderColor;\nin vec2 v_localPos;\nout vec4 fragColor;\n\nfloat roundedBoxSDF(vec2 p, vec2 halfSize, float r) {\n    vec2 q = abs(p) - halfSize + vec2(r);\n    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n}\n\nvoid main() {\n    float outerDist = roundedBoxSDF(v_localPos, u_size, u_radius);\n    float outerMask = 1.0 - smoothstep(0.0, u_softness, outerDist);\n    if (outerMask <= 0.0) {\n        discard;\n    }\n    vec4 result = u_color;\n    if (u_borderWidth > 0.0) {\n        vec2 innerHalfSize = u_size - vec2(u_borderWidth);\n        float innerRadius = max(u_radius - u_borderWidth, 0.0);\n        float innerDist = roundedBoxSDF(v_localPos, innerHalfSize, innerRadius);\n        float innerMask = 1.0 - smoothstep(0.0, u_softness, innerDist);\n        float borderMask = clamp(outerMask - innerMask, 0.0, 1.0);\n        result = mix(u_color, u_borderColor, borderMask);\n    }\n    fragColor = vec4(result.rgb, result.a * outerMask);\n}\n"
            );
            GL20.glCompileShader(var1);
            if (GL20.glGetShaderi(var1, 35713) == 0) {
               System.err.println("SDF Fragment Shader compile failed: " + GL20.glGetShaderInfoLog(var1));
               failed = true;
               return;
            }

            program = GL20.glCreateProgram();
            GL20.glAttachShader(program, var0);
            GL20.glAttachShader(program, var1);
            GL20.glLinkProgram(program);
            if (GL20.glGetProgrami(program, 35714) == 0) {
               System.err.println("SDF Program link failed: " + GL20.glGetProgramInfoLog(program));
               failed = true;
               return;
            }

            sizeUniform = GL20.glGetUniformLocation(program, "u_size");
            radiusUniform = GL20.glGetUniformLocation(program, "u_radius");
            softnessUniform = GL20.glGetUniformLocation(program, "u_softness");
            colorUniform = GL20.glGetUniformLocation(program, "u_color");
            borderWidthUniform = GL20.glGetUniformLocation(program, "u_borderWidth");
            borderColorUniform = GL20.glGetUniformLocation(program, "u_borderColor");
            initialized = true;
         } catch (Throwable var2) {
            var2.printStackTrace();
            failed = true;
         }
      }
   }

   public static boolean isReady() {
      if (!initialized && !failed) {
         initialize();
      }

      return initialized;
   }

   public static void drawRoundedRect(DrawContext var0, float var1, float var2, float var3, float var4, float var5, int var6, float var7, int var8) {
      if (isReady()) {
         float var9 = var3 / 2.0F;
         float var10 = var4 / 2.0F;
         float var11 = (var6 >> 16 & 0xFF) / 255.0F;
         float var12 = (var6 >> 8 & 0xFF) / 255.0F;
         float var13 = (var6 & 0xFF) / 255.0F;
         float var14 = (var6 >> 24 & 0xFF) / 255.0F;
         float var15 = (var8 >> 16 & 0xFF) / 255.0F;
         float var16 = (var8 >> 8 & 0xFF) / 255.0F;
         float var17 = (var8 & 0xFF) / 255.0F;
         float var18 = (var8 >> 24 & 0xFF) / 255.0F;
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL20.glUseProgram(program);
         GL20.glUniform2f(sizeUniform, var9, var10);
         GL20.glUniform1f(radiusUniform, var5);
         GL20.glUniform1f(softnessUniform, 1.0F);
         GL20.glUniform4f(colorUniform, var11, var12, var13, var14);
         GL20.glUniform1f(borderWidthUniform, var7);
         GL20.glUniform4f(borderColorUniform, var15, var16, var17, var18);
         var0.fill((int)var1, (int)var2, (int)(var1 + var3), (int)(var2 + var4), var6);
         GL20.glUseProgram(0);
      }
   }
}
