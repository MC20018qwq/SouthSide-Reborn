package dev.southside.utils.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL30C;

public class BlurCaptureFramebuffer extends Framebuffer {
   public static final BlurCaptureFramebuffer captureBuffer = new BlurCaptureFramebuffer();
   public static final List<BlurCaptureFramebuffer> writeStack = new ArrayList<>();
   public int depthStencilRenderbuffer;
   public boolean active;

   @Override
   public void endWrite() {
      super.endWrite();
      if (this.active) {
         this.active = false;
         writeStack.remove(this);
      }
   }

   @Override
   public void beginWrite(boolean setViewport) {
      super.beginWrite(setViewport);
      if (!this.active) {
         writeStack.add(this);
         this.active = true;
      }
   }

   public BlurCaptureFramebuffer() {
      super(true);
      this.setClearColor(1.0F, 1.0F, 1.0F, 0.0F);
   }

   public static void capture(Runnable draw) {
      capture(MinecraftClient.getInstance().getFramebuffer(), draw);
   }

   public static boolean isCapturing() {
      return !writeStack.isEmpty();
   }

   public static void capture(Framebuffer framebuffer, Runnable draw) {
      RenderSystem.assertOnRenderThreadOrInit();
      BlurCaptureFramebuffer buffer = captureBuffer;
      buffer.resize(framebuffer.textureWidth, framebuffer.textureHeight);
      copyAttachments(framebuffer, buffer, GL30.GL_COLOR_BUFFER_BIT | GL30.GL_DEPTH_BUFFER_BIT | GL30.GL_STENCIL_BUFFER_BIT);
      buffer.beginWrite(true);
      draw.run();
      buffer.endWrite();
      copyAttachments(buffer, framebuffer, GL30.GL_COLOR_BUFFER_BIT | GL30.GL_STENCIL_BUFFER_BIT);
      buffer.clear();
      framebuffer.beginWrite(false);
   }

   private static void copyAttachments(Framebuffer source, Framebuffer destination, int mask) {
      GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, source.fbo);
      GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, destination.fbo);
      GL30C.glBlitFramebuffer(
         0, 0, source.textureWidth, source.textureHeight,
         0, 0, destination.textureWidth, destination.textureHeight,
         mask, GL30.GL_NEAREST
      );
   }

   @Override
   public void initFbo(int width, int height) {
      RenderSystem.assertOnRenderThreadOrInit();
      int maxTextureSize = RenderSystem.maxSupportedTextureSize();
      if (width > 0 && width <= maxTextureSize && height > 0 && height <= maxTextureSize) {
         this.viewportWidth = width;
         this.viewportHeight = height;
         this.textureWidth = width;
         this.textureHeight = height;
         this.fbo = GlStateManager.glGenFramebuffers();
         GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, this.fbo);
         this.colorAttachment = GlStateManager._genTexture();
         GlStateManager._bindTexture(this.colorAttachment);
         GlStateManager._texParameter(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_LINEAR);
         GlStateManager._texParameter(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, GL30.GL_LINEAR);
         GlStateManager._texImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_RGBA8, width, height, 0, GL30.GL_RGBA, GL30.GL_UNSIGNED_BYTE, null);
         GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL30.GL_TEXTURE_2D, this.colorAttachment, 0);
         this.depthStencilRenderbuffer = GlStateManager.glGenRenderbuffers();
         GlStateManager._glBindRenderbuffer(GL30.GL_RENDERBUFFER, this.depthStencilRenderbuffer);
         GL30.glRenderbufferStorage(GL30.GL_RENDERBUFFER, GL30.GL_DEPTH24_STENCIL8, width, height);
         GL30.glFramebufferRenderbuffer(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_STENCIL_ATTACHMENT, GL30.GL_RENDERBUFFER, this.depthStencilRenderbuffer);
         GlStateManager._glBindRenderbuffer(GL30.GL_RENDERBUFFER, 0);
         this.checkFramebufferStatus();
         this.clear();
         this.endRead();
      } else {
         throw new IllegalArgumentException("Window " + width + "x" + height + " size out of bounds (max. size: " + maxTextureSize + ")");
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

      if (this.depthStencilRenderbuffer > -1) {
         GlStateManager._glDeleteRenderbuffers(this.depthStencilRenderbuffer);
         this.depthStencilRenderbuffer = -1;
      }

      if (this.colorAttachment > -1) {
         TextureUtil.releaseTextureId(this.colorAttachment);
         this.colorAttachment = -1;
      }

      this.textureWidth = -1;
      this.textureHeight = -1;
   }
}
