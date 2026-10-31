package dev.southside.util.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.southside.module.impl.client.Renders;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import org.lwjgl.opengl.GL30;

public class SampleFramebuffer extends Framebuffer {
   public static final int INT_VALUE = 0;
   public static final int INT_VALUE2 = GL30.glGetInteger(36183);
   public static final Map<Integer, SampleFramebuffer> instanceCache = new HashMap<>();
   public static final List<SampleFramebuffer> activeList = new ArrayList<>();
   public final int samples;
   public int colorRenderbuffer;
   public int depthRenderbuffer;
   public boolean active;

   public static boolean hasActiveFramebuffers() {
      boolean flag;
      if (!activeList.isEmpty()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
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
         this.colorRenderbuffer = GlStateManager.glGenRenderbuffers();
         GlStateManager._glBindRenderbuffer(36161, this.colorRenderbuffer);
         GL30.glRenderbufferStorageMultisample(36161, this.samples, 32856, n, n2);
         GlStateManager._glBindRenderbuffer(36161, 0);
         this.depthRenderbuffer = GlStateManager.glGenRenderbuffers();
         GlStateManager._glBindRenderbuffer(36161, this.depthRenderbuffer);
         GL30.glRenderbufferStorageMultisample(36161, this.samples, 6402, n, n2);
         GlStateManager._glBindRenderbuffer(36161, 0);
         GL30.glFramebufferRenderbuffer(36160, 36064, 36161, this.colorRenderbuffer);
         GL30.glFramebufferRenderbuffer(36160, 36096, 36161, this.depthRenderbuffer);
         this.colorAttachment = MinecraftClient.getInstance().getFramebuffer().getColorAttachment();
         this.depthAttachment = MinecraftClient.getInstance().getFramebuffer().getDepthAttachment();
         this.checkFramebufferStatus();
         this.clear();
         this.endRead();
      } else {
         throw new IllegalArgumentException("Window " + n + "x" + n2 + " size out of bounds (max. size: " + n3 + ")");
      }
   }

   public static void runWithMsaa(Runnable runnable) {
      if (Renders.renders.MSAA.getValue()) {
         renderWithMsaa(Math.min(16, INT_VALUE2), MinecraftClient.getInstance().getFramebuffer(), runnable);
      } else {
         runnable.run();
      }
   }

   @Override
   public void endWrite() {
      super.endWrite();
      if (this.active) {
         this.active = false;
         activeList.remove(this);
      }
   }

   public SampleFramebuffer(int n) {
      super(true);
      if (n < 2 || n > INT_VALUE2) {
         throw new IllegalArgumentException(String.format("The number of samples should be >= %s and <= %s, got %s.", 2, INT_VALUE2, n));
      } else if ((n & n - 1) != 0) {
         throw new IllegalArgumentException("The number of samples must be a power of two.");
      } else {
         this.samples = n;
         this.setClearColor(1.0F, 1.0F, 1.0F, 0.0F);
      }
   }

   @Override
   public void beginWrite(boolean flag) {
      super.beginWrite(flag);
      if (!this.active) {
         activeList.add(this);
         this.active = true;
      }
   }

   @Override
   public void resize(int n, int n2) {
      if (this.textureWidth != n || this.textureHeight != n2) {
         super.resize(n, n2);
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

   public static SampleFramebuffer getOrCreate(int n) {
      return instanceCache.computeIfAbsent(n, var1 -> create(n, var1));
   }

   public static void renderWithMsaa(int n, Framebuffer framebuffer, Runnable runnable) {
      RenderSystem.assertOnRenderThreadOrInit();
      SampleFramebuffer orCreate = getOrCreate(n);
      orCreate.resize(framebuffer.textureWidth, framebuffer.textureHeight);
      GlStateManager._glBindFramebuffer(36008, framebuffer.fbo);
      GlStateManager._glBindFramebuffer(36009, orCreate.fbo);
      GlStateManager._glBlitFrameBuffer(0, 0, orCreate.textureWidth, orCreate.textureHeight, 0, 0, orCreate.textureWidth, orCreate.textureHeight, 16384, 9729);
      orCreate.beginWrite(true);
      runnable.run();
      orCreate.endWrite();
      GlStateManager._glBindFramebuffer(36008, orCreate.fbo);
      GlStateManager._glBindFramebuffer(36009, framebuffer.fbo);
      GlStateManager._glBlitFrameBuffer(0, 0, orCreate.textureWidth, orCreate.textureHeight, 0, 0, orCreate.textureWidth, orCreate.textureHeight, 16384, 9729);
      orCreate.clear();
      framebuffer.beginWrite(false);
   }

   public static SampleFramebuffer create(int n, Integer integer) {
      return new SampleFramebuffer(n);
   }
}
