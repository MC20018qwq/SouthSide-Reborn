package dev.southside.utils.render;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.southside.module.impl.client.Theme;
import dev.southside.utils.TimerUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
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

   static {
      timer.reset();
   }

   public static void flushBuffer(BufferBuilder buffer) {
      BuiltBuffer builtBuffer = buffer.endNullable();
      if (builtBuffer != null) {
         BufferRenderer.drawWithGlobalProgram(builtBuffer);
      }
   }

   public static double wave(double angle) {
      return Math.abs(1.0 + Math.sin(angle)) / 2.0;
   }

   public static float getTickDelta() {
      return minecraftClient.getRenderTickCounter().getTickDelta(false);
   }

   public static void disableBlend() {
      RenderSystem.disableBlend();
   }

   public static void enableBlend() {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
   }

   public static double lerp(double start, double end, double delta) {
      return start + (end - start) * delta;
   }

   public static float lerp(float start, float end, double delta) {
      return (float)lerp((double)start, (double)end, (double)(float)delta);
   }

   public static Color withAlpha(Color color, int alpha) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), MathHelper.clamp(alpha, 0, 255));
   }

   public static Color withAlphaScaled(Color color, float opacity) {
      opacity = Math.min(1.0F, Math.max(0.0F, opacity));
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(color.getAlpha() * opacity));
   }

   public static void renderFireflySwirl(int trailLength, int rotationMultiplier, float heightDivisor, float waveFrequency, Entity entity) {
      Camera camera = minecraftClient.gameRenderer.getCamera();
      double x = lerp(entity.prevX, entity.getX(), getTickDelta()) - camera.getPos().x;
      double y = lerp(entity.prevY, entity.getY(), getTickDelta()) - camera.getPos().y;
      double z = lerp(entity.prevZ, entity.getZ(), getTickDelta()) - camera.getPos().z;
      float age = (float)lerp((double)(entity.age - 1), (double)entity.age, getTickDelta());
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SrcFactor.SRC_ALPHA, DstFactor.ONE);
      RenderSystem.setShaderTexture(0, Identifier.of("southside", "hud/firefly.png"));
      RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
      BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      boolean visible = minecraftClient.player.canSee(entity);
      if (visible) {
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
      } else {
         RenderSystem.disableDepthTest();
      }

      for (int arm = 0; arm < 3; arm++) {
         for (int point = 0; point <= trailLength; point++) {
            double angle = Math.toRadians(((point / 1.5F + age) * rotationMultiplier + arm * 120) % (float)(rotationMultiplier * 360));
            double heightOffset = Math.sin(Math.toRadians(age * 2.5F + point * (arm + 1)) * waveFrequency) / heightDivisor;
            float progress = (float)point / (float)trailLength;
            MatrixStack matrices = new MatrixStack();
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));
            matrices.translate(x + Math.cos(angle) * entity.getWidth(), y + 1.0 + heightOffset, z + Math.sin(angle) * entity.getWidth());
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            int colorOffset = (int)(180.0F * progress);
            int color = withAlphaScaled(Theme.getColor(colorOffset), progress).getRGB();
            float radius = Math.max(0.24F * progress, 0.2F);
            buffer.vertex(matrix, -radius, radius, 0.0F).texture(0.0F, 1.0F).color(color);
            buffer.vertex(matrix, radius, radius, 0.0F).texture(1.0F, 1.0F).color(color);
            buffer.vertex(matrix, radius, -radius, 0.0F).texture(1.0F, 0.0F).color(color);
            buffer.vertex(matrix, -radius, -radius, 0.0F).texture(0.0F, 0.0F).color(color);
         }
      }

      BufferRenderer.drawWithGlobalProgram(buffer.end());
      if (visible) {
         RenderSystem.depthMask(true);
         RenderSystem.disableDepthTest();
      } else {
         RenderSystem.enableDepthTest();
      }
      RenderSystem.disableBlend();
   }

   public static void renderCaptureMarker(Entity entity) {
      Camera camera = minecraftClient.gameRenderer.getCamera();
      double x = lerp(entity.prevX, entity.getX(), getTickDelta()) - camera.getPos().x;
      double y = lerp(entity.prevY, entity.getY(), getTickDelta()) - camera.getPos().y;
      double z = lerp(entity.prevZ, entity.getZ(), getTickDelta()) - camera.getPos().z;
      MatrixStack matrices = new MatrixStack();
      RenderSystem.disableDepthTest();
      RenderSystem.disableCull();
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));
      matrices.translate(x, y + entity.getEyeHeight(entity.getPose()) / 2.0F, z);
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
      matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(lerp(previousRotation, rotation, getTickDelta())));
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SrcFactor.SRC_ALPHA, DstFactor.ONE);
      RenderSystem.setShaderTexture(0, Identifier.of("southside", "hud/capture.png"));
      matrices.translate(-0.75, -0.75, -0.01);
      Matrix4f matrix = matrices.peek().getPositionMatrix();
      RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
      BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      buffer.vertex(matrix, 0.0F, 1.5F, 0.0F).texture(0.0F, 1.0F).color(Theme.getColor(90).getRGB());
      buffer.vertex(matrix, 1.5F, 1.5F, 0.0F).texture(1.0F, 1.0F).color(Theme.getColor(0).getRGB());
      buffer.vertex(matrix, 1.5F, 0.0F, 0.0F).texture(1.0F, 0.0F).color(Theme.getColor(180).getRGB());
      buffer.vertex(matrix, 0.0F, 0.0F, 0.0F).texture(0.0F, 0.0F).color(Theme.getColor(270).getRGB());
      BufferRenderer.drawWithGlobalProgram(buffer.end());
      RenderSystem.enableCull();
      RenderSystem.enableDepthTest();
      RenderSystem.blendFunc(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA);
      RenderSystem.disableBlend();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void renderCaptureRing(MatrixStack matrices, Entity entity) {
      double interpolatedPhase = previousPhase + (phase - previousPhase) * getTickDelta();
      double trailingWave = wave(interpolatedPhase - 0.45F);
      double leadingWave = wave(interpolatedPhase);
      double x = entity.prevX + (entity.getX() - entity.prevX) * getTickDelta() - minecraftClient.getEntityRenderDispatcher().camera.getPos().getX();
      double trailingY = entity.prevY
         + (entity.getY() - entity.prevY) * getTickDelta()
         - minecraftClient.getEntityRenderDispatcher().camera.getPos().getY()
         + trailingWave * entity.getHeight();
      double z = entity.prevZ + (entity.getZ() - entity.prevZ) * getTickDelta() - minecraftClient.getEntityRenderDispatcher().camera.getPos().getZ();
      double leadingY = entity.prevY
         + (entity.getY() - entity.prevY) * getTickDelta()
         - minecraftClient.getEntityRenderDispatcher().camera.getPos().getY()
         + leadingWave * entity.getHeight();
      matrices.push();
      enableBlend();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

      for (int point = 0; point <= 30; point++) {
         float ringX = (float)(x + Math.cos(point * 6.28 / 30.0) * entity.getWidth() * 0.8);
         float ringZ = (float)(z + Math.sin(point * 6.28 / 30.0) * entity.getWidth() * 0.8);
         buffer.vertex(matrices.peek().getPositionMatrix(), ringX, (float)leadingY, ringZ)
            .color(withAlpha(Theme.getColor(point), 170).getRGB());
         buffer.vertex(matrices.peek().getPositionMatrix(), ringX, (float)trailingY, ringZ)
            .color(withAlpha(Theme.getColor(point), 0).getRGB());
      }

      flushBuffer(buffer);
      RenderSystem.enableCull();
      disableBlend();
      RenderSystem.enableDepthTest();
      matrices.pop();
   }

   public static void renderAuraTendrils(MatrixStack matrices, @NotNull Entity entity) {
      List<Vec3d> first = new ArrayList<>();
      List<Vec3d> second = new ArrayList<>();
      List<Vec3d> third = new ArrayList<>();
      double x = entity.prevX + (entity.getX() - entity.prevX) * getTickDelta() - minecraftClient.getEntityRenderDispatcher().camera.getPos().getX();
      double y = entity.prevY + (entity.getY() - entity.prevY) * getTickDelta() - minecraftClient.getEntityRenderDispatcher().camera.getPos().getY();
      double z = entity.prevZ + (entity.getZ() - entity.prevZ) * getTickDelta() - minecraftClient.getEntityRenderDispatcher().camera.getPos().getZ();
      double height = entity.getHeight();

      for (int point = 0; point <= 361; point++) {
         double firstSin = Math.sin(Math.toRadians(point));
         double firstCos = Math.cos(Math.toRadians(point));
         first.add(new Vec3d((float)(firstCos * 0.5), height, (float)(firstSin * 0.5)));
         double secondSin = Math.sin(Math.toRadians((point + 120) % 360));
         double secondCos = Math.cos(Math.toRadians(point + 120) % 360.0);
         second.add(new Vec3d((float)(secondCos * 0.5), height, (float)(secondSin * 0.5)));
         double thirdSin = Math.sin(Math.toRadians((point + 240) % 360));
         double thirdCos = Math.cos(Math.toRadians((point + 240) % 360));
         third.add(new Vec3d((float)(thirdCos * 0.5), height, (float)(thirdSin * 0.5)));
         height -= 0.004F;
      }

      matrices.push();
      matrices.translate(x, y, z);
      enableBlend();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      Matrix4f matrix = matrices.peek().getPositionMatrix();
      BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
      drawTendril(buffer, matrix, first);
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      buffer = Tessellator.getInstance().begin(DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
      drawTendril(buffer, matrix, second);
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      buffer = Tessellator.getInstance().begin(DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
      drawTendril(buffer, matrix, third);
      RenderSystem.enableCull();
      matrices.translate(-x, -y, -z);
      disableBlend();
      RenderSystem.enableDepthTest();
      matrices.pop();
   }

   private static void drawTendril(BufferBuilder buffer, Matrix4f matrix, List<Vec3d> points) {
      for (int point = 0; point < points.size() - 1; point++) {
         float opacity = 1.0F - ((float)point + (float)timer.getElapsedMillis() / 5.0F) % 360.0F / 60.0F;
         Vec3d current = points.get(point);
         buffer.vertex(matrix, (float)current.x, (float)current.y, (float)current.z)
            .color(withAlpha(Theme.getColor((int)((float)point / 20.0F)), (int)(opacity * 255.0F)).getRGB());
         Vec3d next = points.get(point + 1);
         buffer.vertex(matrix, (float)next.x, (float)next.y + 0.1F, (float)next.z)
            .color(withAlpha(Theme.getColor((int)((float)point / 20.0F)), (int)(opacity * 255.0F)).getRGB());
      }
      flushBuffer(buffer);
   }

   public static void updateAnimation() {
      previousPhase = phase;
      phase += 0.15F;
      previousRotation = rotation;
      rotation += rotationSpeed;
      if (rotationSpeed > 25.0F) {
         rotationFalling = true;
      }
      if (rotationSpeed < -25.0F) {
         rotationFalling = false;
      }
      rotationSpeed = rotationFalling ? rotationSpeed - 0.5F : rotationSpeed + 0.5F;
   }
}
