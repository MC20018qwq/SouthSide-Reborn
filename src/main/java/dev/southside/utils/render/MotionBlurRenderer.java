package dev.southside.utils.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.FloatBuffer;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.EXTBlendColor;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL14C;
import org.lwjgl.opengl.GL20C;
import org.lwjgl.opengl.GL30C;
import org.lwjgl.system.MemoryStack;

public final class MotionBlurRenderer {
   private Framebuffer history;
   private ClientWorld world;
   private Entity camera;
   private Perspective perspective;
   private long lastFrame;

   public void render(Framebuffer target, ClientWorld world, Entity camera, Perspective perspective, double halfLife) {
      int width = target.textureWidth;
      int height = target.textureHeight;
      if (width <= 0 || height <= 0) {
         invalidate();
         return;
      }

      long now = System.nanoTime();
      long elapsed = now - lastFrame;
      boolean sameSize = history != null && history.textureWidth == width && history.textureHeight == height;
      boolean continuous = sameSize && lastFrame != 0 && elapsed > 0 && elapsed <= 250_000_000L
         && this.world == world && this.camera == camera && this.perspective == perspective;

      GlStateManagerUtil.pushState();
      try (MemoryStack stack = MemoryStack.stackPush()) {
         try {
            RenderSystem.disableScissor();
            if (!sameSize) {
               if (history == null) {
                  history = new SimpleFramebuffer(width, height, false);
               } else {
                  history.resize(width, height);
               }
            }
            if (continuous) {
               target.beginWrite(true);
               drawHistory((float)Math.exp(-Math.log(2.0) * elapsed / (halfLife * 1_000_000.0)), stack);
            }

            // Accumulate the composited result. The sampled image is never attached to the draw target.
            GlStateManager._glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER, target.fbo);
            GlStateManager._glBindFramebuffer(GL30C.GL_DRAW_FRAMEBUFFER, history.fbo);
            GlStateManager._glBlitFrameBuffer(0, 0, width, height, 0, 0, width, height,
               GL11C.GL_COLOR_BUFFER_BIT, GL11C.GL_NEAREST);
            this.world = world;
            this.camera = camera;
            this.perspective = perspective;
            lastFrame = now;
         } finally {
            target.beginWrite(true);
         }
      } finally {
         GlStateManagerUtil.popState();
      }
   }

   private void drawHistory(float weight, MemoryStack stack) {
      ShaderProgram previousShader = RenderSystem.getShader();
      ShaderProgram shader = RenderSystem.setShader(ShaderProgramKeys.BLIT_SCREEN);
      if (shader == null) {
         RenderSystem.setShader(previousShader);
         return;
      }

      FloatBuffer blendColor = stack.mallocFloat(4);
      GL11C.glGetFloatv(EXTBlendColor.GL_BLEND_COLOR_EXT, blendColor);
      int sourceRgb = GL11C.glGetInteger(GL14C.GL_BLEND_SRC_RGB);
      int destinationRgb = GL11C.glGetInteger(GL14C.GL_BLEND_DST_RGB);
      int sourceAlpha = GL11C.glGetInteger(GL14C.GL_BLEND_SRC_ALPHA);
      int destinationAlpha = GL11C.glGetInteger(GL14C.GL_BLEND_DST_ALPHA);
      int blendEquation = GL11C.glGetInteger(GL20C.GL_BLEND_EQUATION_RGB);
      int alphaEquation = GL11C.glGetInteger(GL20C.GL_BLEND_EQUATION_ALPHA);
      try {
         RenderSystem.disableDepthTest();
         RenderSystem.disableCull();
         RenderSystem.enableBlend();
         GL20C.glBlendEquationSeparate(GL14C.GL_FUNC_ADD, GL14C.GL_FUNC_ADD);
         GL14C.glBlendColor(0, 0, 0, weight);
         RenderSystem.blendFuncSeparate(GL14C.GL_CONSTANT_ALPHA, GL14C.GL_ONE_MINUS_CONSTANT_ALPHA, GL11C.GL_ZERO, GL11C.GL_ONE);
         shader.addSamplerTexture("InSampler", history.getColorAttachment());

         BufferBuilder quad = RenderSystem.renderThreadTesselator().begin(DrawMode.QUADS, VertexFormats.BLIT_SCREEN);
         quad.vertex(0, 0, 0);
         quad.vertex(1, 0, 0);
         quad.vertex(1, 1, 0);
         quad.vertex(0, 1, 0);
         BufferRenderer.drawWithGlobalProgram(quad.end());
      } finally {
         RenderSystem.blendFuncSeparate(sourceRgb, destinationRgb, sourceAlpha, destinationAlpha);
         GL20C.glBlendEquationSeparate(blendEquation, alphaEquation);
         GL14C.glBlendColor(blendColor.get(0), blendColor.get(1), blendColor.get(2), blendColor.get(3));
         RenderSystem.setShader(previousShader);
      }
   }

   public void invalidate() {
      world = null;
      camera = null;
      lastFrame = 0;
   }

   public boolean close() {
      invalidate();
      if (history == null) {
         return false;
      }
      history.delete();
      history = null;
      return true;
   }
}
