package dev.southside.utils.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.southside.module.impl.client.Renders;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public class MultisampleFramebuffer extends Framebuffer {
   public static final int MAX_SAMPLES = GL30.glGetInteger(GL30.GL_MAX_SAMPLES);
   private static final Map<Integer, MultisampleFramebuffer> FRAMEBUFFERS = new HashMap<>();
   private static final List<MultisampleFramebuffer> ACTIVE_FRAMEBUFFERS = new ArrayList<>();
   public final int samples;
   public int colorRenderbuffer;
   public int depthRenderbuffer;
   public boolean active;

   public static boolean hasActiveFramebuffers() {
      return !ACTIVE_FRAMEBUFFERS.isEmpty();
   }

   @Override
   public void initFbo(int width, int height) {
      RenderSystem.assertOnRenderThreadOrInit();
      int maxSize = RenderSystem.maxSupportedTextureSize();
      if (width <= 0 || width > maxSize || height <= 0 || height > maxSize) {
         throw new IllegalArgumentException("Window " + width + "x" + height + " size out of bounds (max. size: " + maxSize + ")");
      }

      this.viewportWidth = width;
      this.viewportHeight = height;
      this.textureWidth = width;
      this.textureHeight = height;
      this.fbo = GlStateManager.glGenFramebuffers();
      GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, this.fbo);
      this.colorRenderbuffer = GlStateManager.glGenRenderbuffers();
      GlStateManager._glBindRenderbuffer(GL30.GL_RENDERBUFFER, this.colorRenderbuffer);
      GL30.glRenderbufferStorageMultisample(GL30.GL_RENDERBUFFER, this.samples, GL11.GL_RGBA8, width, height);
      GlStateManager._glBindRenderbuffer(GL30.GL_RENDERBUFFER, 0);
      this.depthRenderbuffer = GlStateManager.glGenRenderbuffers();
      GlStateManager._glBindRenderbuffer(GL30.GL_RENDERBUFFER, this.depthRenderbuffer);
      GL30.glRenderbufferStorageMultisample(GL30.GL_RENDERBUFFER, this.samples, GL11.GL_DEPTH_COMPONENT, width, height);
      GlStateManager._glBindRenderbuffer(GL30.GL_RENDERBUFFER, 0);
      GL30.glFramebufferRenderbuffer(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL30.GL_RENDERBUFFER, this.colorRenderbuffer);
      GL30.glFramebufferRenderbuffer(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL30.GL_RENDERBUFFER, this.depthRenderbuffer);
      this.colorAttachment = MinecraftClient.getInstance().getFramebuffer().getColorAttachment();
      this.depthAttachment = MinecraftClient.getInstance().getFramebuffer().getDepthAttachment();
      this.checkFramebufferStatus();
      this.clear();
      this.endRead();
   }

   public static void runWithMsaa(Runnable drawAction) {
      if (Renders.renders.msaa.getValue()) {
         renderWithMsaa(Math.min(16, MAX_SAMPLES), MinecraftClient.getInstance().getFramebuffer(), drawAction);
      } else {
         drawAction.run();
      }
   }

   @Override
   public void endWrite() {
      super.endWrite();
      if (this.active) {
         this.active = false;
         ACTIVE_FRAMEBUFFERS.remove(this);
      }
   }

   public MultisampleFramebuffer(int samples) {
      super(true);
      if (samples < 2 || samples > MAX_SAMPLES) {
         throw new IllegalArgumentException(String.format("The number of samples should be >= %s and <= %s, got %s.", 2, MAX_SAMPLES, samples));
      }
      if ((samples & (samples - 1)) != 0) {
         throw new IllegalArgumentException("The number of samples must be a power of two.");
      }
      this.samples = samples;
      this.setClearColor(1.0F, 1.0F, 1.0F, 0.0F);
   }

   @Override
   public void beginWrite(boolean setViewport) {
      super.beginWrite(setViewport);
      if (!this.active) {
         ACTIVE_FRAMEBUFFERS.add(this);
         this.active = true;
      }
   }

   @Override
   public void resize(int width, int height) {
      if (this.textureWidth != width || this.textureHeight != height) {
         super.resize(width, height);
      }
   }

   @Override
   public void delete() {
      RenderSystem.assertOnRenderThreadOrInit();
      this.endRead();
      this.endWrite();
      if (this.fbo > -1) {
         GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0);
         GlStateManager._glDeleteFramebuffers(this.fbo);
         this.fbo = -1;
      }

      if (this.colorRenderbuffer > -1) {
         GlStateManager._glDeleteRenderbuffers(this.colorRenderbuffer);
         this.colorRenderbuffer = -1;
      }

      if (this.depthRenderbuffer > -1) {
         GlStateManager._glDeleteRenderbuffers(this.depthRenderbuffer);
         this.depthRenderbuffer = -1;
      }

      this.colorAttachment = -1;
      this.depthAttachment = -1;
      this.textureWidth = -1;
      this.textureHeight = -1;
   }

   public static MultisampleFramebuffer getOrCreate(int samples) {
      return FRAMEBUFFERS.computeIfAbsent(samples, MultisampleFramebuffer::new);
   }

   public static void renderWithMsaa(int samples, Framebuffer target, Runnable drawAction) {
      RenderSystem.assertOnRenderThreadOrInit();
      MultisampleFramebuffer multisample = getOrCreate(samples);
      multisample.resize(target.textureWidth, target.textureHeight);
      GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, target.fbo);
      GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, multisample.fbo);
      GlStateManager._glBlitFrameBuffer(
         0, 0, multisample.textureWidth, multisample.textureHeight,
         0, 0, multisample.textureWidth, multisample.textureHeight, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_LINEAR
      );
      multisample.beginWrite(true);
      drawAction.run();
      multisample.endWrite();
      GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, multisample.fbo);
      GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, target.fbo);
      GlStateManager._glBlitFrameBuffer(
         0, 0, multisample.textureWidth, multisample.textureHeight,
         0, 0, multisample.textureWidth, multisample.textureHeight, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_LINEAR
      );
      multisample.clear();
      target.beginWrite(false);
   }
}
