package dev.southside.util.render;

import com.mojang.blaze3d.platform.GlStateManager;
import dev.southside.util.MinecraftInstance;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class KawaseBlurRenderer implements MinecraftInstance {
   public static GlShaderProgram kawaseDownShader = new GlShaderProgram("kawaseDown");
   public static GlShaderProgram kawaseUpShader = new GlShaderProgram("kawaseUp");
   public static Framebuffer pingPongBuffer = new SimpleFramebuffer(1, 1, false);
   public static int levelCount;
   public static final List<Framebuffer> framebuffers = new ArrayList<>();

   public static void setAlphaThreshold(float f) {
      GL11.glAlphaFunc(516, (float)((double)f * 0.01));
   }

   public static boolean needsResize(Framebuffer framebuffer) {
      boolean flag;
      if (framebuffer != null && framebuffer.textureWidth == client.getWindow().getWidth() && framebuffer.textureHeight == client.getWindow().getHeight()) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public static void enableBlendState() {
      GL11.glDisable(3008);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
   }

   public static void runKawasePass(Framebuffer framebuffer, int n, GlShaderProgram glShaderProgram, float f) {
      framebuffer.clear();
      framebuffer.beginWrite(false);
      glShaderProgram.use();
      GlStateManager._bindTexture(n);
      if (glShaderProgram == kawaseUpShader) {
         glShaderProgram.setUniformFloat("Radius", f);
      }

      glShaderProgram.setUniformFloat("offset", f, f);
      glShaderProgram.setUniformInt("inTexture", 0);
      glShaderProgram.setUniformInt("check", 0);
      glShaderProgram.setUniformFloat("halfpixel", 1.0F / (float)framebuffer.textureWidth, 1.0F / (float)framebuffer.textureHeight);
      glShaderProgram.setUniformFloat("iResolution", (float)framebuffer.textureWidth, (float)framebuffer.textureHeight);
      GlShaderProgram.drawFullscreenQuad();
      glShaderProgram.stop();
   }

   public static void buildChain(float f) {
      for (Framebuffer framebuffer : framebuffers) {
         framebuffer.delete();
      }

      framebuffers.clear();
      framebuffers.add(pingPongBuffer = buildChain(null));

      for (int i = 1; (float)i <= f; i++) {
         SimpleFramebuffer simpleFramebuffer = new SimpleFramebuffer(
            (int)((double)client.getWindow().getWidth() / Math.pow(2.0, (double)i)),
            (int)((double)client.getWindow().getWidth() / Math.pow(2.0, (double)i)),
            false
         );
         simpleFramebuffer.setTexFilter(9729);
         GlStateManager._bindTexture(simpleFramebuffer.getColorAttachment());
         GL11.glTexParameteri(3553, 10242, 33648);
         GL11.glTexParameteri(3553, 10243, 33648);
         GlStateManager._bindTexture(0);
         framebuffers.add(simpleFramebuffer);
      }
   }

   public static Framebuffer resizeFramebuffer(Framebuffer framebuffer, boolean flag) {
      if (needsResize(framebuffer) && client.getWindow().getWidth() != 0 && client.getWindow().getHeight() != 0) {
         if (framebuffer != null) {
            framebuffer.delete();
         }

         return new SimpleFramebuffer(client.getWindow().getWidth(), client.getWindow().getHeight(), flag);
      } else {
         return framebuffer;
      }
   }

   public static Framebuffer buildChain(Framebuffer framebuffer) {
      return resizeFramebuffer(framebuffer, false);
   }

   public static void drawBlur(float f, float f2, float f3, float f4, int n, int n2, float f5) {
      if (client.getWindow().getWidth() != 0
         && client.getWindow().getHeight() != 0
         && (
            levelCount != n2
               || pingPongBuffer.textureWidth != client.getWindow().getWidth()
               || pingPongBuffer.textureHeight != client.getWindow().getHeight()
         )) {
         buildChain((float)n2);
         levelCount = n2;
      }

      int n3 = (int)((double)f * client.getWindow().getScaleFactor());
      int n4 = (int)(
         (double)((int)((double)client.getWindow().getHeight() - (double)f4 * client.getWindow().getScaleFactor()))
            - (double)f2 * client.getWindow().getScaleFactor()
      );

      try {
         runKawasePass(framebuffers.get(1), client.getFramebuffer().getColorAttachment(), kawaseDownShader, f5);
      } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
      }

      GL11.glPushMatrix();
      GL11.glEnable(3089);
      GL11.glScissor(n3, n4, (int)((double)f3 * client.getWindow().getScaleFactor()), (int)((double)f4 * client.getWindow().getScaleFactor()));
      Framebuffer framebuffer = framebuffers.get(0);
      framebuffer.clear();
      framebuffer.beginWrite(false);
      kawaseUpShader.use();
      kawaseUpShader.setUniformFloat("offset", f5, f5);
      kawaseUpShader.setUniformInt("inTexture", 0);
      kawaseUpShader.setUniformInt("check", 1);
      kawaseUpShader.setUniformFloat("Radius", f5);
      kawaseUpShader.setUniformInt("textureToCheck", 16);
      kawaseUpShader.setUniformFloat("halfpixel", 1.0F / (float)framebuffer.textureWidth, 1.0F / (float)framebuffer.textureHeight);
      kawaseUpShader.setUniformFloat("iResolution", (float)framebuffer.textureWidth, (float)framebuffer.textureHeight);
      GL13.glActiveTexture(34000);
      GlStateManager._bindTexture(n);
      GL13.glActiveTexture(33984);
      GlStateManager._bindTexture(framebuffers.get(1).getColorAttachment());
      GlShaderProgram.drawFullscreenQuad();
      kawaseUpShader.stop();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager._disableBlend();
      GlStateManager._bindTexture(0);
      GL11.glDisable(3089);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glEnable(3089);
      GL11.glScissor(n3, n4, (int)((double)f3 * client.getWindow().getScaleFactor()), (int)((double)f4 * client.getWindow().getScaleFactor()));
      client.getFramebuffer().beginWrite(true);
      GlStateManager._bindTexture(framebuffers.get(0).getColorAttachment());
      setAlphaThreshold(0.0F);
      enableBlendState();
      GlShaderProgram.drawFullscreenQuad();
      GlStateManager._bindTexture(0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager._disableBlend();
      GlStateManager._bindTexture(0);
      GL11.glDisable(3089);
      GL11.glPopMatrix();
   }
}
