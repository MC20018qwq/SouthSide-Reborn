package dev.southside.util.render;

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
   public int depthRenderbuffer;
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
   public void beginWrite(boolean flag) {
      super.beginWrite(flag);
      if (!this.active) {
         writeStack.add(this);
         this.active = true;
      }
   }

   public BlurCaptureFramebuffer() {
      super(true);
      this.setClearColor(1.0F, 1.0F, 1.0F, 0.0F);
   }

   public static void capture(Runnable runnable) {
      capture(MinecraftClient.getInstance().getFramebuffer(), runnable);
   }

   public static boolean isCapturing() {
      boolean flag;
      if (!writeStack.isEmpty()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static void capture(Framebuffer framebuffer, Runnable runnable) {
      RenderSystem.assertOnRenderThreadOrInit();
      BlurCaptureFramebuffer blurCaptureFramebuffer = captureBuffer;
      blurCaptureFramebuffer.resize(framebuffer.textureWidth, framebuffer.textureHeight);
      GlStateManager._glBindFramebuffer(36008, framebuffer.fbo);
      GlStateManager._glBindFramebuffer(36009, blurCaptureFramebuffer.fbo);
      GL30C.glBlitFramebuffer(0, 0, framebuffer.textureWidth, framebuffer.textureHeight, 0, 0, blurCaptureFramebuffer.textureWidth, blurCaptureFramebuffer.textureHeight, 17664, 9728);
      blurCaptureFramebuffer.beginWrite(true);
      runnable.run();
      blurCaptureFramebuffer.endWrite();
      GlStateManager._glBindFramebuffer(36008, blurCaptureFramebuffer.fbo);
      GlStateManager._glBindFramebuffer(36009, framebuffer.fbo);
      GL30C.glBlitFramebuffer(0, 0, blurCaptureFramebuffer.textureWidth, blurCaptureFramebuffer.textureHeight, 0, 0, framebuffer.textureWidth, framebuffer.textureHeight, 17408, 9728);
      blurCaptureFramebuffer.clear();
      framebuffer.beginWrite(false);
   }

   @Override
   public void initFbo(int n, int n2) {
      RenderSystem.assertOnRenderThreadOrInit();
      int n3 = RenderSystem.maxSupportedTextureSize();
      if (n > 0 && n <= n3 && n2 > 0 && n2 <= n3) {
         this.viewportWidth = n;
         this.viewportHeight = n2;
         this.textureWidth = n;
         this.textureHeight = n2;
         this.fbo = GlStateManager.glGenFramebuffers();
         GlStateManager._glBindFramebuffer(36160, this.fbo);
         this.colorAttachment = GlStateManager._genTexture();
         GlStateManager._bindTexture(this.colorAttachment);
         GlStateManager._texParameter(3553, 10241, 9729);
         GlStateManager._texParameter(3553, 10240, 9729);
         GlStateManager._texImage2D(3553, 0, 32856, n, n2, 0, 6408, 5121, null);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, this.colorAttachment, 0);
         this.depthRenderbuffer = GlStateManager.glGenRenderbuffers();
         GlStateManager._glBindRenderbuffer(36161, this.depthRenderbuffer);
         GL30.glRenderbufferStorage(36161, 35056, n, n2);
         GL30.glFramebufferRenderbuffer(36160, 33306, 36161, this.depthRenderbuffer);
         GlStateManager._glBindRenderbuffer(36161, 0);
         this.checkFramebufferStatus();
         this.clear();
         this.endRead();
      } else {
         throw new IllegalArgumentException("Window " + n + "x" + n2 + " size out of bounds (max. size: " + n3 + ")");
      }
   }

   @Override
   public void delete() {
      RenderSystem.assertOnRenderThreadOrInit();
      this.endRead();
      this.endWrite();
      if (this.fbo > -1) {
         GlStateManager._glBindFramebuffer(36160, 0);
         GlStateManager._glDeleteFramebuffers(this.fbo);
         this.fbo = -1;
      }

      if (this.depthRenderbuffer > -1) {
         GlStateManager._glDeleteRenderbuffers(this.depthRenderbuffer);
         this.depthRenderbuffer = -1;
      }

      if (this.colorAttachment > -1) {
         TextureUtil.releaseTextureId(this.colorAttachment);
         this.colorAttachment = -1;
      }

      this.textureWidth = -1;
      this.textureHeight = -1;
   }
}
