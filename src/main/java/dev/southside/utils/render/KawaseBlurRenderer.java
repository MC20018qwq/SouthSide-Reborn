package dev.southside.utils.render;

import com.mojang.blaze3d.platform.GlStateManager;
import dev.southside.utils.MinecraftInstance;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class KawaseBlurRenderer implements MinecraftInstance {
   public static ShaderUtil kawaseDownShader = new ShaderUtil("kawaseDown");
   public static ShaderUtil kawaseUpShader = new ShaderUtil("kawaseUp");
   public static Framebuffer pingPongBuffer = new SimpleFramebuffer(1, 1, false);
   public static int levelCount;
   public static final List<Framebuffer> framebuffers = new ArrayList<>();

   public static void setAlphaThreshold(float thresholdPercent) {
      GL11.glAlphaFunc(516, (float)((double)thresholdPercent * 0.01));
   }

   public static boolean needsResize(Framebuffer framebuffer) {
      return (framebuffer == null || framebuffer.textureWidth != client.getWindow().getWidth() || framebuffer.textureHeight != client.getWindow().getHeight());
   }

   public static void enableBlendState() {
      GL11.glDisable(3008);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
   }

   public static void runKawasePass(Framebuffer target, int sourceTexture, ShaderUtil shader, float offset) {
      target.clear();
      target.beginWrite(false);
      shader.init();
      GlStateManager._bindTexture(sourceTexture);
      if (shader == kawaseUpShader) {
         shader.setUniformf("Radius", offset);
      }

      shader.setUniformf("offset", offset, offset);
      shader.setUniformi("inTexture", 0);
      shader.setUniformi("check", 0);
      shader.setUniformf("halfpixel", 1.0F / (float)target.textureWidth, 1.0F / (float)target.textureHeight);
      shader.setUniformf("iResolution", (float)target.textureWidth, (float)target.textureHeight);
      ShaderUtil.drawQuads();
      shader.unload();
   }

   public static void buildChain(float levels) {
      for (Framebuffer framebuffer : framebuffers) {
         framebuffer.delete();
      }

      framebuffers.clear();
      framebuffers.add(pingPongBuffer = buildChain(null));

      for (int level = 1; (float)level <= levels; level++) {
         SimpleFramebuffer levelBuffer = new SimpleFramebuffer(
            (int)((double)client.getWindow().getWidth() / Math.pow(2.0, (double)level)),
            (int)((double)client.getWindow().getWidth() / Math.pow(2.0, (double)level)),
            false
         );
         levelBuffer.setTexFilter(9729);
         GlStateManager._bindTexture(levelBuffer.getColorAttachment());
         GL11.glTexParameteri(3553, 10242, 33648);
         GL11.glTexParameteri(3553, 10243, 33648);
         GlStateManager._bindTexture(0);
         framebuffers.add(levelBuffer);
      }
   }

   public static Framebuffer resizeFramebuffer(Framebuffer framebuffer, boolean useDepth) {
      if (needsResize(framebuffer) && client.getWindow().getWidth() != 0 && client.getWindow().getHeight() != 0) {
         if (framebuffer != null) {
            framebuffer.delete();
         }

         return new SimpleFramebuffer(client.getWindow().getWidth(), client.getWindow().getHeight(), useDepth);
      } else {
         return framebuffer;
      }
   }

   public static Framebuffer buildChain(Framebuffer framebuffer) {
      return resizeFramebuffer(framebuffer, false);
   }

   public static void drawBlur(float x, float y, float width, float height, int maskTexture, int iterations, float offset) {
      if (client.getWindow().getWidth() != 0
         && client.getWindow().getHeight() != 0
         && (
            levelCount != iterations
               || pingPongBuffer.textureWidth != client.getWindow().getWidth()
               || pingPongBuffer.textureHeight != client.getWindow().getHeight()
         )) {
         buildChain((float)iterations);
         levelCount = iterations;
      }

      int scissorX = (int)((double)x * client.getWindow().getScaleFactor());
      int scissorY = (int)(
         (double)((int)((double)client.getWindow().getHeight() - (double)height * client.getWindow().getScaleFactor()))
            - (double)y * client.getWindow().getScaleFactor()
      );

      try {
         runKawasePass(framebuffers.get(1), client.getFramebuffer().getColorAttachment(), kawaseDownShader, offset);
      } catch (IndexOutOfBoundsException ignored) {
      }

      GL11.glPushMatrix();
      GL11.glEnable(3089);
      GL11.glScissor(scissorX, scissorY, (int)((double)width * client.getWindow().getScaleFactor()), (int)((double)height * client.getWindow().getScaleFactor()));
      Framebuffer framebuffer = framebuffers.get(0);
      framebuffer.clear();
      framebuffer.beginWrite(false);
      kawaseUpShader.init();
      kawaseUpShader.setUniformf("offset", offset, offset);
      kawaseUpShader.setUniformi("inTexture", 0);
      kawaseUpShader.setUniformi("check", 1);
      kawaseUpShader.setUniformf("Radius", offset);
      kawaseUpShader.setUniformi("textureToCheck", 16);
      kawaseUpShader.setUniformf("halfpixel", 1.0F / (float)framebuffer.textureWidth, 1.0F / (float)framebuffer.textureHeight);
      kawaseUpShader.setUniformf("iResolution", (float)framebuffer.textureWidth, (float)framebuffer.textureHeight);
      GL13.glActiveTexture(34000);
      GlStateManager._bindTexture(maskTexture);
      GL13.glActiveTexture(33984);
      GlStateManager._bindTexture(framebuffers.get(1).getColorAttachment());
      ShaderUtil.drawQuads();
      kawaseUpShader.unload();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager._disableBlend();
      GlStateManager._bindTexture(0);
      GL11.glDisable(3089);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glEnable(3089);
      GL11.glScissor(scissorX, scissorY, (int)((double)width * client.getWindow().getScaleFactor()), (int)((double)height * client.getWindow().getScaleFactor()));
      client.getFramebuffer().beginWrite(true);
      GlStateManager._bindTexture(framebuffers.get(0).getColorAttachment());
      setAlphaThreshold(0.0F);
      enableBlendState();
      ShaderUtil.drawQuads();
      GlStateManager._bindTexture(0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager._disableBlend();
      GlStateManager._bindTexture(0);
      GL11.glDisable(3089);
      GL11.glPopMatrix();
   }
}
