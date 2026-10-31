package dev.southside.util.render;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.southside.module.impl.client.Theme;
import dev.southside.util.TimerUtil;
import java.awt.Color;
import java.util.ArrayList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

public class EntityEffectRenderer {
   public static MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static float previousPhase;
   public static float phase;
   public static TimerUtil timer = new TimerUtil();
   public static float rotation = 1.0F;
   public static float previousRotation;
   public static float rotationSpeed = 1.0F;
   public static boolean rotationFalling;

   public static void flushBuffer(BufferBuilder bufferBuilder) {
      BuiltBuffer builtBuffer = bufferBuilder.endNullable();
      if (builtBuffer != null) {
         BufferRenderer.drawWithGlobalProgram(builtBuffer);
      }
   }

   public static double wave(double d) {
      return Math.abs(1.0 + Math.sin(d)) / 2.0;
   }

   public static float getTickDelta() {
      return minecraftClient.getRenderTickCounter().getTickDelta(false);
   }

   static {
      timer.reset();
   }

   public static void disableBlend() {
      RenderSystem.disableBlend();
   }

   public static void enableBlend() {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
   }

   public static double lerp(double d, double d2, double d3) {
      return d + (d2 - d) * d3;
   }

   public static Color withAlpha(Color color, int n) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), MathHelper.clamp(n, 0, 255));
   }

   public static void renderFireflySwirl(int n, int n2, float f, float f2, Entity entity) {
      Camera camera = minecraftClient.gameRenderer.getCamera();
      double d = lerp(entity.prevX, entity.getX(), (double)getTickDelta()) - camera.getPos().x;
      double d2 = lerp(entity.prevY, entity.getY(), (double)getTickDelta()) - camera.getPos().y;
      double d3 = lerp(entity.prevZ, entity.getZ(), (double)getTickDelta()) - camera.getPos().z;
      float f3 = (float)lerp((double)(entity.age - 1), (double)entity.age, (double)getTickDelta());
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SrcFactor.SRC_ALPHA, DstFactor.ONE);
      RenderSystem.setShaderTexture(0, Identifier.of("southside", "hud/firefly.png"));
      RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
      BufferBuilder bufferBuilder = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      boolean flag = minecraftClient.player.canSee(entity);
      if (flag) {
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
      } else {
         RenderSystem.disableDepthTest();
      }

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j <= n; j++) {
            double d4 = Math.toRadians((double)((((float)j / 1.5F + f3) * (float)n2 + (float)(i * 120)) % (float)(n2 * 360)));
            double d5 = Math.sin(Math.toRadians((double)(f3 * 2.5F + (float)(j * (i + 1)))) * (double)f2) / (double)f;
            float f4 = (float)j / (float)n;
            MatrixStack matrixStack = new MatrixStack();
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));
            matrixStack.translate(d + Math.cos(d4) * (double)entity.getWidth(), d2 + 1.0 + d5, d3 + Math.sin(d4) * (double)entity.getWidth());
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            int n3 = (int)(180.0F * f4);
            long l = 100853705404629L;
            int n4 = n3;
            String currentValue = Theme.modeSetting.getCurrentValue();

            int n5 = withAlphaScaled(switch (currentValue) {
               case "Sky" -> {
                  n3 = Theme.numberSetting.getValue().intValue();
                  l = 76251396676858L;
                  int n6 = n3;
                  int n7 = (int)((System.currentTimeMillis() / (long)n6 + (long)n4) % 360L);
                  n7 %= 360;
                  float f5;
                  if ((double)((float)((double)n7 / 360.0)) < 0.5) {
                     f5 = -((float)((double)n7 / 360.0));
                  } else {
                     f5 = (float)((double)n7 / 360.0);
                  }

                  yield Color.getHSBColor(f5, 0.5F, 1.0F);
               }
               default -> Color.WHITE;
            }, f4).getRGB();
            float f6 = Math.max(0.24F * f4, 0.2F);
            bufferBuilder.vertex(positionMatrix, -f6, f6, 0.0F).texture(0.0F, 1.0F).color(n5);
            bufferBuilder.vertex(positionMatrix, f6, f6, 0.0F).texture(1.0F, 1.0F).color(n5);
            bufferBuilder.vertex(positionMatrix, f6, -f6, 0.0F).texture(1.0F, 0.0F).color(n5);
            bufferBuilder.vertex(positionMatrix, -f6, -f6, 0.0F).texture(0.0F, 0.0F).color(n5);
         }
      }

      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      if (flag) {
         RenderSystem.depthMask(true);
         RenderSystem.disableDepthTest();
      } else {
         RenderSystem.enableDepthTest();
      }

      RenderSystem.disableBlend();
   }

   public static float lerp(float f, float f2, double d) {
      return (float)lerp((double)f, (double)f2, (double)((float)d));
   }

   public static Color withAlphaScaled(Color color, float f) {
      f = Math.min(1.0F, Math.max(0.0F, f));
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)((float)color.getAlpha() * f));
   }

   public static void renderCaptureMarker(Entity entity) {
      Camera camera = minecraftClient.gameRenderer.getCamera();
      double d = lerp(entity.prevX, entity.getX(), (double)getTickDelta()) - camera.getPos().x;
      double d2 = lerp(entity.prevY, entity.getY(), (double)getTickDelta()) - camera.getPos().y;
      double d3 = lerp(entity.prevZ, entity.getZ(), (double)getTickDelta()) - camera.getPos().z;
      MatrixStack matrixStack = new MatrixStack();
      RenderSystem.disableDepthTest();
      RenderSystem.disableCull();
      matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));
      matrixStack.translate(d, d2 + (double)(entity.getEyeHeight(entity.getPose()) / 2.0F), d3);
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
      matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
      matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(lerp(previousRotation, rotation, (double)getTickDelta())));
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SrcFactor.SRC_ALPHA, DstFactor.ONE);
      RenderSystem.setShaderTexture(0, Identifier.of("southside", "hud/capture.png"));
      matrixStack.translate(-0.75, -0.75, -0.01);
      Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
      RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
      BufferBuilder bufferBuilder = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      VertexConsumer vertexConsumer = bufferBuilder.vertex(positionMatrix, 0.0F, 1.5F, 0.0F).texture(0.0F, 1.0F);
      new Object[]{null, 90}[0] = 100853705404629L;
      VertexConsumer vertexConsumer2 = vertexConsumer;
      String currentValue = Theme.modeSetting.getCurrentValue();
      byte b = -1;
      switch (currentValue.hashCode()) {
         case 83201:
            if (currentValue.equals("Sky")) {
               b = 0;
            }
         default:
            vertexConsumer2.color((switch (b) {
               case 0 -> {
                  int n = Theme.numberSetting.getValue().intValue();
                  byte b2 = 90;
                  long l = 76251396676858L;
                  int n2 = n;
                  int n3 = (int)((System.currentTimeMillis() / (long)n2 + 90L) % 360L);
                  n3 %= 360;
                  float f;
                  if ((double)((float)((double)n3 / 360.0)) < 0.5) {
                     f = -((float)((double)n3 / 360.0));
                  } else {
                     f = (float)((double)n3 / 360.0);
                  }

                  yield Color.getHSBColor(f, 0.5F, 1.0F);
               }
               default -> Color.WHITE;
            }).getRGB());
            vertexConsumer = bufferBuilder.vertex(positionMatrix, 1.5F, 1.5F, 0.0F).texture(1.0F, 1.0F);
            new Object[]{null, 0}[0] = 100853705404629L;
            VertexConsumer vertexConsumer3 = vertexConsumer;
            currentValue = Theme.modeSetting.getCurrentValue();
            b = -1;
            switch (currentValue.hashCode()) {
               case 83201:
                  if (currentValue.equals("Sky")) {
                     b = 0;
                  }
               default:
                  vertexConsumer3.color((switch (b) {
                     case 0 -> {
                        int n4 = Theme.numberSetting.getValue().intValue();
                        boolean flag = false;
                        long l2 = 76251396676858L;
                        int n5 = n4;
                        int n6 = (int)((System.currentTimeMillis() / (long)n5 + 0L) % 360L);
                        n6 %= 360;
                        float f2;
                        if ((double)((float)((double)n6 / 360.0)) < 0.5) {
                           f2 = -((float)((double)n6 / 360.0));
                        } else {
                           f2 = (float)((double)n6 / 360.0);
                        }

                        yield Color.getHSBColor(f2, 0.5F, 1.0F);
                     }
                     default -> Color.WHITE;
                  }).getRGB());
                  vertexConsumer = bufferBuilder.vertex(positionMatrix, 1.5F, 0.0F, 0.0F).texture(1.0F, 0.0F);
                  new Object[]{null, 180}[0] = 100853705404629L;
                  VertexConsumer vertexConsumer4 = vertexConsumer;
                  currentValue = Theme.modeSetting.getCurrentValue();
                  b = -1;
                  switch (currentValue.hashCode()) {
                     case 83201:
                        if (currentValue.equals("Sky")) {
                           b = 0;
                        }
                     default:
                        vertexConsumer4.color((switch (b) {
                           case 0 -> {
                              int n7 = Theme.numberSetting.getValue().intValue();
                              short s = 180;
                              long l3 = 76251396676858L;
                              int n8 = n7;
                              int n9 = (int)((System.currentTimeMillis() / (long)n8 + 180L) % 360L);
                              n9 %= 360;
                              float f3;
                              if ((double)((float)((double)n9 / 360.0)) < 0.5) {
                                 f3 = -((float)((double)n9 / 360.0));
                              } else {
                                 f3 = (float)((double)n9 / 360.0);
                              }

                              yield Color.getHSBColor(f3, 0.5F, 1.0F);
                           }
                           default -> Color.WHITE;
                        }).getRGB());
                        vertexConsumer = bufferBuilder.vertex(positionMatrix, 0.0F, 0.0F, 0.0F).texture(0.0F, 0.0F);
                        new Object[]{null, 270}[0] = 100853705404629L;
                        VertexConsumer vertexConsumer5 = vertexConsumer;
                        currentValue = Theme.modeSetting.getCurrentValue();
                        b = -1;
                        switch (currentValue.hashCode()) {
                           case 83201:
                              if (currentValue.equals("Sky")) {
                                 b = 0;
                              }
                           default:
                              vertexConsumer5.color((switch (b) {
                                 case 0 -> {
                                    int n10 = Theme.numberSetting.getValue().intValue();
                                    short s2 = 270;
                                    long l4 = 76251396676858L;
                                    int n11 = n10;
                                    int n12 = (int)((System.currentTimeMillis() / (long)n11 + 270L) % 360L);
                                    n12 %= 360;
                                    float f4;
                                    if ((double)((float)((double)n12 / 360.0)) < 0.5) {
                                       f4 = -((float)((double)n12 / 360.0));
                                    } else {
                                       f4 = (float)((double)n12 / 360.0);
                                    }

                                    yield Color.getHSBColor(f4, 0.5F, 1.0F);
                                 }
                                 default -> Color.WHITE;
                              }).getRGB());
                              BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
                              RenderSystem.enableCull();
                              RenderSystem.enableDepthTest();
                              RenderSystem.blendFunc(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA);
                              RenderSystem.disableBlend();
                              RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                        }
                  }
            }
      }
   }

   public static void renderCaptureRing(MatrixStack matrixStack, Entity entity) {
      double d = (double)(previousPhase + (phase - previousPhase) * getTickDelta());
      double d2 = wave(d - 0.45F);
      double d3 = wave(d);
      double x = entity.prevX + (entity.getX() - entity.prevX) * (double)getTickDelta() - minecraftClient.getEntityRenderDispatcher().camera.getPos().getX();
      double height = entity.prevY
         + (entity.getY() - entity.prevY) * (double)getTickDelta()
         - minecraftClient.getEntityRenderDispatcher().camera.getPos().getY()
         + d2 * (double)entity.getHeight();
      double z = entity.prevZ + (entity.getZ() - entity.prevZ) * (double)getTickDelta() - minecraftClient.getEntityRenderDispatcher().camera.getPos().getZ();
      double height2 = entity.prevY
         + (entity.getY() - entity.prevY) * (double)getTickDelta()
         - minecraftClient.getEntityRenderDispatcher().camera.getPos().getY()
         + d3 * (double)entity.getHeight();
      matrixStack.push();
      enableBlend();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      BufferBuilder bufferBuilder = Tessellator.getInstance().begin(DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

      for (int i = 0; i <= 30; i++) {
         float f = (float)(x + Math.cos((double)i * 6.28 / 30.0) * (double)entity.getWidth() * 0.8);
         float f2 = (float)(z + Math.sin((double)i * 6.28 / 30.0) * (double)entity.getWidth() * 0.8);
         VertexConsumer vertexConsumer = bufferBuilder.vertex(matrixStack.peek().getPositionMatrix(), f, (float)height2, f2);
         String currentValue = Theme.modeSetting.getCurrentValue();
         byte b = -1;
         switch (currentValue.hashCode()) {
            case 83201:
               if (currentValue.equals("Sky")) {
                  b = 0;
               }
         }

         Color color = switch (b) {
            case 0 -> {
               int n = Theme.numberSetting.getValue().intValue();
               long l = 76251396676858L;
               int n2 = n;
               int n3 = (int)((System.currentTimeMillis() / (long)n2 + (long)i) % 360L);
               n3 %= 360;
               float f3;
               if ((double)((float)((double)n3 / 360.0)) < 0.5) {
                  f3 = -((float)((double)n3 / 360.0));
               } else {
                  f3 = (float)((double)n3 / 360.0);
               }

               yield Color.getHSBColor(f3, 0.5F, 1.0F);
            }
            default -> Color.WHITE;
         };

         vertexConsumer.color(withAlpha(color, 170).getRGB());
         VertexConsumer vertexConsumer2 = bufferBuilder.vertex(matrixStack.peek().getPositionMatrix(), f, (float)height, f2);
         currentValue = Theme.modeSetting.getCurrentValue();

         vertexConsumer2.color(withAlpha(switch (currentValue) {
            case "Sky" -> {
               int n4 = Theme.numberSetting.getValue().intValue();
               long l2 = 76251396676858L;
               int n5 = n4;
               int n6 = (int)((System.currentTimeMillis() / (long)n5 + (long)i) % 360L);
               n6 %= 360;
               float f4;
               if ((double)((float)((double)n6 / 360.0)) < 0.5) {
                  f4 = -((float)((double)n6 / 360.0));
               } else {
                  f4 = (float)((double)n6 / 360.0);
               }

               yield Color.getHSBColor(f4, 0.5F, 1.0F);
            }
            default -> Color.WHITE;
         }, 0).getRGB());
      }

      flushBuffer(bufferBuilder);
      RenderSystem.enableCull();
      disableBlend();
      RenderSystem.enableDepthTest();
      matrixStack.pop();
   }

   public static void renderAuraTendrils(MatrixStack matrixStack, @NotNull Entity entity) {
      ArrayList arrayList = new ArrayList();
      ArrayList arrayList2 = new ArrayList();
      ArrayList arrayList3 = new ArrayList();
      double x = entity.prevX + (entity.getX() - entity.prevX) * (double)getTickDelta() - minecraftClient.getEntityRenderDispatcher().camera.getPos().getX();
      double y = entity.prevY + (entity.getY() - entity.prevY) * (double)getTickDelta() - minecraftClient.getEntityRenderDispatcher().camera.getPos().getY();
      double z = entity.prevZ + (entity.getZ() - entity.prevZ) * (double)getTickDelta() - minecraftClient.getEntityRenderDispatcher().camera.getPos().getZ();
      double height = (double)entity.getHeight();

      for (int i = 0; i <= 361; i++) {
         double d = Math.sin(Math.toRadians((double)i));
         double d2 = Math.cos(Math.toRadians((double)i));
         Vec3d vec3d = new Vec3d((double)((float)(d2 * 0.5)), height, (double)((float)(d * 0.5)));
         arrayList.add(vec3d);
         double d3 = Math.sin(Math.toRadians((double)((i + 120) % 360)));
         double d4 = Math.cos(Math.toRadians((double)(i + 120)) % 360.0);
         Vec3d vec3d2 = new Vec3d((double)((float)(d4 * 0.5)), height, (double)((float)(d3 * 0.5)));
         arrayList2.add(vec3d2);
         double d5 = Math.sin(Math.toRadians((double)((i + 240) % 360)));
         double d6 = Math.cos(Math.toRadians((double)((i + 240) % 360)));
         Vec3d vec3d3 = new Vec3d((double)((float)(d6 * 0.5)), height, (double)((float)(d5 * 0.5)));
         arrayList3.add(vec3d3);
         height -= 0.004F;
      }

      matrixStack.push();
      matrixStack.translate(x, y, z);
      enableBlend();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
      BufferBuilder bufferBuilder = Tessellator.getInstance().begin(DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

      for (int j = 0; j < arrayList.size() - 1; j++) {
         float f = 1.0F - ((float)j + (float)timer.getElapsedMillis() / 5.0F) % 360.0F / 60.0F;
         VertexConsumer vertexConsumer = bufferBuilder.vertex(
            positionMatrix, (float)((Vec3d)arrayList.get(j)).x, (float)((Vec3d)arrayList.get(j)).y, (float)((Vec3d)arrayList.get(j)).z
         );
         int n = (int)((float)j / 20.0F);
         long l = 100853705404629L;
         int n2 = n;
         VertexConsumer vertexConsumer2 = vertexConsumer;
         String currentValue = Theme.modeSetting.getCurrentValue();
         byte b = -1;
         switch (currentValue.hashCode()) {
            case 83201:
               if (currentValue.equals("Sky")) {
                  b = 0;
               }
         }

         Color color = switch (b) {
            case 0 -> {
               int n3 = Theme.numberSetting.getValue().intValue();
               long l2 = 76251396676858L;
               int n4 = n3;
               int n5 = (int)((System.currentTimeMillis() / (long)n4 + (long)n2) % 360L);
               n5 %= 360;
               float f2;
               if ((double)((float)((double)n5 / 360.0)) < 0.5) {
                  f2 = -((float)((double)n5 / 360.0));
               } else {
                  f2 = (float)((double)n5 / 360.0);
               }

               yield Color.getHSBColor(f2, 0.5F, 1.0F);
            }
            default -> Color.WHITE;
         };

         vertexConsumer2.color(withAlpha(color, (int)(f * 255.0F)).getRGB());
         vertexConsumer = bufferBuilder.vertex(
            positionMatrix, (float)((Vec3d)arrayList.get(j + 1)).x, (float)((Vec3d)arrayList.get(j + 1)).y + 0.1F, (float)((Vec3d)arrayList.get(j + 1)).z
         );
         n = (int)((float)j / 20.0F);
         l = 100853705404629L;
         int n6 = n;
         VertexConsumer vertexConsumer3 = vertexConsumer;
         currentValue = Theme.modeSetting.getCurrentValue();

         vertexConsumer3.color(withAlpha(switch (currentValue) {
            case "Sky" -> {
               int n7 = Theme.numberSetting.getValue().intValue();
               long l3 = 76251396676858L;
               int n8 = n7;
               int n9 = (int)((System.currentTimeMillis() / (long)n8 + (long)n6) % 360L);
               n9 %= 360;
               float f3;
               if ((double)((float)((double)n9 / 360.0)) < 0.5) {
                  f3 = -((float)((double)n9 / 360.0));
               } else {
                  f3 = (float)((double)n9 / 360.0);
               }

               yield Color.getHSBColor(f3, 0.5F, 1.0F);
            }
            default -> Color.WHITE;
         }, (int)(f * 255.0F)).getRGB());
      }

      flushBuffer(bufferBuilder);
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      bufferBuilder = Tessellator.getInstance().begin(DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

      for (int k = 0; k < arrayList2.size() - 1; k++) {
         float f4 = 1.0F - ((float)k + (float)timer.getElapsedMillis() / 5.0F) % 360.0F / 60.0F;
         VertexConsumer vertexConsumer4 = bufferBuilder.vertex(
            positionMatrix, (float)((Vec3d)arrayList2.get(k)).x, (float)((Vec3d)arrayList2.get(k)).y, (float)((Vec3d)arrayList2.get(k)).z
         );
         int n10 = (int)((float)k / 20.0F);
         long l4 = 100853705404629L;
         int n11 = n10;
         VertexConsumer vertexConsumer5 = vertexConsumer4;
         String currentValue2 = Theme.modeSetting.getCurrentValue();
         byte b2 = -1;
         switch (currentValue2.hashCode()) {
            case 83201:
               if (currentValue2.equals("Sky")) {
                  b2 = 0;
               }
         }

         Color color2 = switch (b2) {
            case 0 -> {
               int n12 = Theme.numberSetting.getValue().intValue();
               long l5 = 76251396676858L;
               int n13 = n12;
               int n14 = (int)((System.currentTimeMillis() / (long)n13 + (long)n11) % 360L);
               n14 %= 360;
               float f5;
               if ((double)((float)((double)n14 / 360.0)) < 0.5) {
                  f5 = -((float)((double)n14 / 360.0));
               } else {
                  f5 = (float)((double)n14 / 360.0);
               }

               yield Color.getHSBColor(f5, 0.5F, 1.0F);
            }
            default -> Color.WHITE;
         };

         vertexConsumer5.color(withAlpha(color2, (int)(f4 * 255.0F)).getRGB());
         vertexConsumer4 = bufferBuilder.vertex(
            positionMatrix, (float)((Vec3d)arrayList2.get(k + 1)).x, (float)((Vec3d)arrayList2.get(k + 1)).y + 0.1F, (float)((Vec3d)arrayList2.get(k + 1)).z
         );
         n10 = (int)((float)k / 20.0F);
         l4 = 100853705404629L;
         int n15 = n10;
         VertexConsumer vertexConsumer6 = vertexConsumer4;
         currentValue2 = Theme.modeSetting.getCurrentValue();

         vertexConsumer6.color(withAlpha(switch (currentValue2) {
            case "Sky" -> {
               int n16 = Theme.numberSetting.getValue().intValue();
               long l6 = 76251396676858L;
               int n17 = n16;
               int n18 = (int)((System.currentTimeMillis() / (long)n17 + (long)n15) % 360L);
               n18 %= 360;
               float f6;
               if ((double)((float)((double)n18 / 360.0)) < 0.5) {
                  f6 = -((float)((double)n18 / 360.0));
               } else {
                  f6 = (float)((double)n18 / 360.0);
               }

               yield Color.getHSBColor(f6, 0.5F, 1.0F);
            }
            default -> Color.WHITE;
         }, (int)(f4 * 255.0F)).getRGB());
      }

      flushBuffer(bufferBuilder);
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      bufferBuilder = Tessellator.getInstance().begin(DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

      for (int m = 0; m < arrayList3.size() - 1; m++) {
         float f7 = 1.0F - ((float)m + (float)timer.getElapsedMillis() / 5.0F) % 360.0F / 60.0F;
         VertexConsumer vertexConsumer7 = bufferBuilder.vertex(
            positionMatrix, (float)((Vec3d)arrayList3.get(m)).x, (float)((Vec3d)arrayList3.get(m)).y, (float)((Vec3d)arrayList3.get(m)).z
         );
         int n19 = (int)((float)m / 20.0F);
         long l7 = 100853705404629L;
         int n20 = n19;
         VertexConsumer vertexConsumer8 = vertexConsumer7;
         String currentValue3 = Theme.modeSetting.getCurrentValue();
         byte b3 = -1;
         switch (currentValue3.hashCode()) {
            case 83201:
               if (currentValue3.equals("Sky")) {
                  b3 = 0;
               }
         }

         Color color3 = switch (b3) {
            case 0 -> {
               int n21 = Theme.numberSetting.getValue().intValue();
               long l8 = 76251396676858L;
               int n22 = n21;
               int n23 = (int)((System.currentTimeMillis() / (long)n22 + (long)n20) % 360L);
               n23 %= 360;
               float f8;
               if ((double)((float)((double)n23 / 360.0)) < 0.5) {
                  f8 = -((float)((double)n23 / 360.0));
               } else {
                  f8 = (float)((double)n23 / 360.0);
               }

               yield Color.getHSBColor(f8, 0.5F, 1.0F);
            }
            default -> Color.WHITE;
         };

         vertexConsumer8.color(withAlpha(color3, (int)(f7 * 255.0F)).getRGB());
         vertexConsumer7 = bufferBuilder.vertex(
            positionMatrix, (float)((Vec3d)arrayList3.get(m + 1)).x, (float)((Vec3d)arrayList3.get(m + 1)).y + 0.1F, (float)((Vec3d)arrayList3.get(m + 1)).z
         );
         n19 = (int)((float)m / 20.0F);
         l7 = 100853705404629L;
         int n24 = n19;
         VertexConsumer vertexConsumer9 = vertexConsumer7;
         currentValue3 = Theme.modeSetting.getCurrentValue();

         vertexConsumer9.color(withAlpha(switch (currentValue3) {
            case "Sky" -> {
               int n25 = Theme.numberSetting.getValue().intValue();
               long l9 = 76251396676858L;
               int n26 = n25;
               int n27 = (int)((System.currentTimeMillis() / (long)n26 + (long)n24) % 360L);
               n27 %= 360;
               float f9;
               if ((double)((float)((double)n27 / 360.0)) < 0.5) {
                  f9 = -((float)((double)n27 / 360.0));
               } else {
                  f9 = (float)((double)n27 / 360.0);
               }

               yield Color.getHSBColor(f9, 0.5F, 1.0F);
            }
            default -> Color.WHITE;
         }, (int)(f7 * 255.0F)).getRGB());
      }

      flushBuffer(bufferBuilder);
      RenderSystem.enableCull();
      matrixStack.translate(-x, -y, -z);
      disableBlend();
      RenderSystem.enableDepthTest();
      matrixStack.pop();
   }

   public static void updateAnimation() {
      previousPhase = phase;
      phase += 0.15F;
      previousRotation = rotation;
      rotation = rotation + rotationSpeed;
      if (rotationSpeed > 25.0F) {
         rotationFalling = true;
      }

      if (rotationSpeed < -25.0F) {
         rotationFalling = false;
      }

      float f;
      if (rotationFalling) {
         f = rotationSpeed - 0.5F;
      } else {
         f = rotationSpeed + 0.5F;
      }

      rotationSpeed = f;
   }
}
