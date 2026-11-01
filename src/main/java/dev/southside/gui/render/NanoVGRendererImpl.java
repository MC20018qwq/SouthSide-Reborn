package dev.southside.gui.render;

import dev.southside.data.NoticeType;
import dev.southside.event.EventManager;
import dev.southside.event.Stage;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientRenderEvent2;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.render.nanovg.NanoVgCleanup;
import dev.southside.util.ClientPlatform;
import dev.southside.util.ColorUtil;
import dev.southside.util.WindowUtil;
import dev.southside.util.misc.IOUtil;
import cc.polyfrost.oneconfig.utils.NetworkUtils;
import dev.southside.util.render.FormattingColorTable;
import dev.southside.util.render.GlStateStack;
import dev.southside.util.render.GlStateStackEntry;
import dev.southside.util.render.PngTexture;
import dev.southside.util.render.SvgIcons;
import dev.southside.util.render.TextRenderUtil;
import dev.southside.util.render.TextureCache;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.function.LongConsumer;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.SneakyThrows;
import org.lwjgl.BufferUtils;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL45;

public final class NanoVGRendererImpl implements NanoVGRenderer {
   public long nvgContext = NanoVgCleanup.nvgContextHandle;
   public static int[] readbackRegion;
   public static int[] readbackPixels;
   public boolean nvgFrameActive = false;
   public boolean framePendingClose = false;
   public float globalAlpha = 1.0F;
   public static int cipherSeed;
   public static long[] encryptedIntConstants;
   public static Integer[] decodedIntConstants;
   public static Map<Object, Object[]> cipherCache;
   public static long[] encryptedLongConstants;
   public static Long[] decodedLongConstants;
   public static Map<Object, Object[]> cipherCache2;

   @Override
   public void beginFrame(boolean useScaledCoordinates, LongConsumer drawCallback) {
      this.nvgFrameActive = true;
      if (this.nvgContext == -1L) {
         this.nvgContext = NanoVGGL3.nvgCreate(1);
         if (this.nvgContext == -1L) {
            throw new RuntimeException("Failed to create nvg context");
         }
      }

      try {
         ClientPlatform.getRenderer().runTask(() -> this.renderFrame(useScaledCoordinates, drawCallback));
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      if (readbackRegion != null) {
         int pixelCount = readbackRegion[2] * readbackRegion[3];
         readbackPixels = new int[pixelCount];
         ByteBuffer pixelBuffer = BufferUtils.createByteBuffer(readbackRegion[2] * readbackRegion[3] * 4);
         GL11C.glReadPixels(readbackRegion[0], readbackRegion[1], readbackRegion[2], readbackRegion[3], 6408, 5121, pixelBuffer);

         for (int pixelIndex = 0; pixelIndex < pixelCount; pixelIndex++) {
            int[] pixels = readbackPixels;
            byte red = pixelBuffer.get();
            byte green = pixelBuffer.get();
            byte blue = pixelBuffer.get();
            byte alpha = pixelBuffer.get();
            pixels[pixelIndex] = ColorUtil.packArgbMasked(red, green, blue, alpha);
         }

         readbackRegion = null;
      }
   }

   @Override
   public void drawImageRounded(long context, String resourcePath, float x, float y, float width, float height, float radius, Class clazz) {
      TextureCache textureCache = TextureCache.instance;
      if (textureCache.loadImage(context, resourcePath, clazz)) {
         NVGPaint nvgPaint = NVGPaint.calloc();
         int n = textureCache.getBitmapTextureId(resourcePath);
         NanoVG.nvgBeginPath(context);
         NanoVG.nvgImagePattern(context, x, y, width, height, 0.0F, n, 1.0F, nvgPaint);
         NanoVG.nvgRoundedRect(context, x, y, width, height, radius);
         NanoVG.nvgFillPaint(context, nvgPaint);
         NanoVG.nvgFill(context);
         nvgPaint.free();
      }
   }

   @Override
   public float getTextWidth(long context, String text, float fontSize, Font font) {
      String plainText = text;

      for (int i = 0; i < plainText.length(); i++) {
         String characterText = String.valueOf(plainText.charAt(i));
         if (characterText.equals("§") && i + 1 < plainText.length()) {
            plainText = plainText.replace(characterText + plainText.charAt(i + 1), "");
         }
      }

      float[] bounds = new float[4];
      NanoVG.nvgFontSize(context, fontSize);
      NanoVG.nvgFontFace(context, font.getName());
      return NanoVG.nvgTextBounds(context, 0.0F, 0.0F, plainText, bounds);
   }

   @Deprecated
   @Override
   public void drawImage2(long context, String resourcePath, float x, float y, float width, float height) {
      this.drawImageTinted(context, resourcePath, x, y, width, height, -1, IOUtil.class);
   }

   @Override
   public boolean isFrameActive() {
      return this.nvgFrameActive;
   }

   @Override
   public void beginFrameScaled(long constantKey, float pixelRatio, LongConsumer drawCallback) {
      this.nvgFrameActive = true;
      if (this.nvgContext == decodeLong(1153, 2830515156241032888L ^ constantKey)) {
         this.nvgContext = NanoVGGL3.nvgCreate(1);
         if (this.nvgContext == decodeLong(13681, 7675498264376448841L ^ constantKey)) {
            throw new RuntimeException("Failed to create nvg context");
         }
      }

      try {
         ClientPlatform.getRenderer().runTask(() -> this.renderFrame(pixelRatio, drawCallback));
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      if (readbackRegion != null) {
         int pixelCount = readbackRegion[2] * readbackRegion[3];
         readbackPixels = new int[pixelCount];
         ByteBuffer pixelBuffer = BufferUtils.createByteBuffer(readbackRegion[2] * readbackRegion[3] * 4);
         GL11C.glReadPixels(
            readbackRegion[0],
            readbackRegion[1],
            readbackRegion[2],
            readbackRegion[3],
            decodeIntConstant(7726, 7063059392601600701L ^ constantKey),
            decodeIntConstant(8067, 327855980542243587L ^ constantKey),
            pixelBuffer
         );

         for (int pixelIndex = 0; pixelIndex < pixelCount; pixelIndex++) {
            int[] pixels = readbackPixels;
            byte red = pixelBuffer.get();
            byte green = pixelBuffer.get();
            byte blue = pixelBuffer.get();
            byte alpha = pixelBuffer.get();
            pixels[pixelIndex] = ColorUtil.packArgbMasked(red, green, blue, alpha);
         }

         readbackRegion = null;
      }
   }

   public void renderFrame(boolean useScaledCoordinates, LongConsumer drawCallback) {
      GlStateStackEntry savedState = new GlStateStackEntry(GlStateStack.GL_VERSION);
      GL45.glGetIntegerv(GL45.GL_ACTIVE_TEXTURE, savedState.state.getActiveTexture());
      GL45.glActiveTexture(GL45.GL_TEXTURE0);
      GL45.glGetIntegerv(GL45.GL_CURRENT_PROGRAM, savedState.state.getCurrentProgram());
      GL45.glGetIntegerv(GL45.GL_TEXTURE_BINDING_2D, savedState.state.getTextureBinding());
      if (savedState.glVersion >= 330 || GL.getCapabilities().GL_ARB_sampler_objects) {
         GL45.glGetIntegerv(GL45.GL_SAMPLER_BINDING, savedState.state.getSamplerBinding());
      }

      GL45.glGetIntegerv(GL45.GL_ARRAY_BUFFER_BINDING, savedState.state.getArrayBufferBinding());
      GL45.glGetIntegerv(GL45.GL_VERTEX_ARRAY_BINDING, savedState.state.getVertexArrayBinding());
      if (savedState.glVersion >= 200) {
         GL45.glGetIntegerv(GL45.GL_POLYGON_MODE, savedState.state.getPolygonMode());
      }

      GL45.glGetIntegerv(GL45.GL_VIEWPORT, savedState.state.getViewport());
      GL45.glGetIntegerv(GL45.GL_SCISSOR_BOX, savedState.state.getScissorBox());
      GL45.glGetIntegerv(GL45.GL_BLEND_SRC_RGB, savedState.state.getBlendSrcRgb());
      GL45.glGetIntegerv(GL45.GL_BLEND_DST_RGB, savedState.state.getBlendDstRgb());
      GL45.glGetIntegerv(GL45.GL_BLEND_SRC_ALPHA, savedState.state.getBlendSrcAlpha());
      GL45.glGetIntegerv(GL45.GL_BLEND_DST_ALPHA, savedState.state.getBlendDstAlpha());
      GL45.glGetIntegerv(GL45.GL_BLEND_EQUATION_RGB, savedState.state.getBlendEquationRgb());
      GL45.glGetIntegerv(GL45.GL_BLEND_EQUATION_ALPHA, savedState.state.getBlendEquationAlpha());
      savedState.state.setBlendEnabled(GL45.glIsEnabled(GL45.GL_BLEND));
      savedState.state.setCullFaceEnabled(GL45.glIsEnabled(GL45.GL_CULL_FACE));
      savedState.state.setDepthTestEnabled(GL45.glIsEnabled(GL45.GL_DEPTH_TEST));
      savedState.state.setStencilTestEnabled(GL45.glIsEnabled(GL45.GL_STENCIL_TEST));
      savedState.state.setScissorTestEnabled(GL45.glIsEnabled(GL45.GL_SCISSOR_TEST));
      if (savedState.glVersion >= 310) {
         savedState.state.setPrimitiveRestartEnabled(GL45.glIsEnabled(GL45.GL_PRIMITIVE_RESTART));
      }

      savedState.state.setDepthWriteEnabled(GL45.glGetBoolean(GL45.GL_DEPTH_WRITEMASK));
      GlStateStack.stack.add(savedState);
      NanoVG.nvgSave(NanoVgCleanup.nvgContextHandle);
      if (useScaledCoordinates) {
         NanoVG.nvgBeginFrame(this.nvgContext, (float)WindowUtil.getScaledWidth(), (float)WindowUtil.getScaledHeight(), WindowUtil.getScaleFactor());
      } else {
         NanoVG.nvgBeginFrame(this.nvgContext, (float)WindowUtil.getFramebufferWidth(), (float)WindowUtil.getFramebufferHeight(), 1.0F);
      }

      drawCallback.accept(this.nvgContext);
      NanoVG.nvgEndFrame(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgRestore(NanoVgCleanup.nvgContextHandle);
      if (GlStateStack.stack.isEmpty()) {
         throw new IllegalStateException("No state to restore.");
      } else {
         GlStateStackEntry stateToRestore = GlStateStack.stack.pop();
         GL45.glUseProgram(stateToRestore.state.getCurrentProgram()[0]);
         GL45.glBindTexture(GL45.GL_TEXTURE_2D, stateToRestore.state.getTextureBinding()[0]);
         if (stateToRestore.glVersion >= 330 || GL.getCapabilities().GL_ARB_sampler_objects) {
            GL45.glBindSampler(0, stateToRestore.state.getSamplerBinding()[0]);
         }

         GL45.glActiveTexture(stateToRestore.state.getActiveTexture()[0]);
         GL45.glBindVertexArray(stateToRestore.state.getVertexArrayBinding()[0]);
         GL45.glBindBuffer(GL45.GL_ARRAY_BUFFER, stateToRestore.state.getArrayBufferBinding()[0]);
         GL45.glBlendEquationSeparate(stateToRestore.state.getBlendEquationRgb()[0], stateToRestore.state.getBlendEquationAlpha()[0]);
         GL45.glBlendFuncSeparate(
            stateToRestore.state.getBlendSrcRgb()[0], stateToRestore.state.getBlendDstRgb()[0], stateToRestore.state.getBlendSrcAlpha()[0], stateToRestore.state.getBlendDstAlpha()[0]
         );
         if (stateToRestore.state.isBlendEnabled()) {
            GL45.glEnable(GL45.GL_BLEND);
         } else {
            GL45.glDisable(GL45.GL_BLEND);
         }

         if (stateToRestore.state.isCullFaceEnabled()) {
            GL45.glEnable(GL45.GL_CULL_FACE);
         } else {
            GL45.glDisable(GL45.GL_CULL_FACE);
         }

         if (stateToRestore.state.isDepthTestEnabled()) {
            GL45.glEnable(GL45.GL_DEPTH_TEST);
         } else {
            GL45.glDisable(GL45.GL_DEPTH_TEST);
         }

         if (stateToRestore.state.isStencilTestEnabled()) {
            GL45.glEnable(GL45.GL_STENCIL_TEST);
         } else {
            GL45.glDisable(GL45.GL_STENCIL_TEST);
         }

         if (stateToRestore.state.isScissorTestEnabled()) {
            GL45.glEnable(GL45.GL_SCISSOR_TEST);
         } else {
            GL45.glDisable(GL45.GL_SCISSOR_TEST);
         }

         if (stateToRestore.glVersion >= 310) {
            if (stateToRestore.state.isPrimitiveRestartEnabled()) {
               GL45.glEnable(GL45.GL_PRIMITIVE_RESTART);
            } else {
               GL45.glDisable(GL45.GL_PRIMITIVE_RESTART);
            }
         }

         if (stateToRestore.glVersion >= 200) {
            GL45.glPolygonMode(GL45.GL_FRONT_AND_BACK, stateToRestore.state.getPolygonMode()[0]);
         }

         GL45.glViewport(stateToRestore.state.getViewport()[0], stateToRestore.state.getViewport()[1], stateToRestore.state.getViewport()[2], stateToRestore.state.getViewport()[3]);
         GL45.glScissor(stateToRestore.state.getScissorBox()[0], stateToRestore.state.getScissorBox()[1], stateToRestore.state.getScissorBox()[2], stateToRestore.state.getScissorBox()[3]);
         GL45.glDepthMask(stateToRestore.state.isDepthWriteEnabled());
      }
   }

   @Override
   public void fillRoundedRectVarying(long context, float x, float y, float width, float height, float topLeftRadius, float topRightRadius, float bottomRightRadius, float bottomLeftRadius, int argb) {
      NVGColor nvgColor = NanoVGRenderer.instance.getNVGColor(context, argb);
      float curveControlFactor = 0.625F;
      float radiusScale = 1.25F;
      NanoVG.nvgBeginPath(context);
      float maxRadius = Math.min(width, height) / (2.0F * radiusScale);
      float clampedTopLeftRadius = Math.min(topLeftRadius, maxRadius);
      float clampedTopRightRadius = Math.min(topRightRadius, maxRadius);
      float clampedBottomRightRadius = Math.min(bottomRightRadius, maxRadius);
      float clampedBottomLeftRadius = Math.min(bottomLeftRadius, maxRadius);
      if (clampedTopLeftRadius > 0.0F) {
         float scaledTopLeftRadius = clampedTopLeftRadius * radiusScale;
         NanoVG.nvgMoveTo(context, x, y + scaledTopLeftRadius);
         NanoVG.nvgBezierTo(context, x, y + scaledTopLeftRadius * (1.0F - curveControlFactor), x + scaledTopLeftRadius * (1.0F - curveControlFactor), y, x + scaledTopLeftRadius, y);
      } else {
         NanoVG.nvgMoveTo(context, x, y);
      }

      if (clampedTopRightRadius > 0.0F) {
         float scaledTopRightRadius = clampedTopRightRadius * radiusScale;
         NanoVG.nvgLineTo(context, x + width - scaledTopRightRadius, y);
         NanoVG.nvgBezierTo(context, x + width - scaledTopRightRadius * (1.0F - curveControlFactor), y, x + width, y + scaledTopRightRadius * (1.0F - curveControlFactor), x + width, y + scaledTopRightRadius);
      } else {
         NanoVG.nvgLineTo(context, x + width, y);
      }

      if (clampedBottomRightRadius > 0.0F) {
         float scaledBottomRightRadius = clampedBottomRightRadius * radiusScale;
         NanoVG.nvgLineTo(context, x + width, y + height - scaledBottomRightRadius);
         NanoVG.nvgBezierTo(
            context, x + width, y + height - scaledBottomRightRadius * (1.0F - curveControlFactor), x + width - scaledBottomRightRadius * (1.0F - curveControlFactor), y + height, x + width - scaledBottomRightRadius, y + height
         );
      } else {
         NanoVG.nvgLineTo(context, x + width, y + height);
      }

      if (clampedBottomLeftRadius > 0.0F) {
         float scaledBottomLeftRadius = clampedBottomLeftRadius * radiusScale;
         NanoVG.nvgLineTo(context, x + scaledBottomLeftRadius, y + height);
         NanoVG.nvgBezierTo(context, x + scaledBottomLeftRadius * (1.0F - curveControlFactor), y + height, x, y + height - scaledBottomLeftRadius * (1.0F - curveControlFactor), x, y + height - scaledBottomLeftRadius);
      } else {
         NanoVG.nvgLineTo(context, x, y + height);
      }

      NanoVG.nvgClosePath(context);
      NanoVG.nvgFillColor(context, nvgColor);
      NanoVG.nvgFill(context);
   }

   @Override
   public void renderFrameScaled(long l, float f, LongConsumer longConsumer) {
      long l2 = l ^ 100921821235485L;
      this.beginFrameScaled(l2, f, longConsumer);
   }

   @Override
   public void drawImageTinted(long context, PngTexture pngTexture, float x, float y, float width, float height, int argb) {
      TextureCache textureCache = TextureCache.instance;
      if (textureCache.loadPngTexture(context, pngTexture)) {
         this.drawImageTinted(context, pngTexture.path, x, y, width, height, argb, pngTexture.getClass());
      }
   }

   @Deprecated
   @Override
   public void drawShadowedString(String str, float f, float f2, int n, NanoVGRenderer.TextShadowMode textShadowMode, float f3) {
      TextRenderUtil.drawString(str, f, f2, n, TextRenderUtil.TextShadowType.fromOrdinal(textShadowMode.ordinal()), f3);
   }

   @Override
   public void drawArcStroke(long context, float centerX, float centerY, float radius, float startAngleRadians, float endAngleRadians, float baseStrokeWidth) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgArc(context, centerX, centerY, radius, startAngleRadians, endAngleRadians, 2);
      NanoVG.nvgStrokeWidth(context, baseStrokeWidth + 0.5F);
      NVGColor nvgColor = this.getNVGColor(context, -1);
      NanoVG.nvgStrokeColor(context, nvgColor);
      NanoVG.nvgStroke(context);
      nvgColor.free();
   }

   @Override
   public void drawTextCenterTop(long context, String text, float x, float y, int argb, float fontSize, Font font) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgFontSize(context, fontSize);
      NanoVG.nvgFontFace(context, font.getName());
      NanoVG.nvgTextAlign(context, 18);
      NVGColor nvgColor = this.getNVGColor(context, argb);
      NanoVG.nvgText(context, x, y, text);
      nvgColor.free();
   }

   @Override
   public void drawSvgTinted(long context, String resourcePath, float x, float y, float width, float height, int argb, float scale) {
      this.drawSvgTinted(context, resourcePath, x, y, width, height, argb, scale, IOUtil.class);
   }

   @Deprecated
   @Override
   public void drawSvgScaled(long context, String resourcePath, float x, float y, float width, float height, float scale) {
      this.drawSvgScaled(context, resourcePath, x, y, width, height, scale, IOUtil.class);
   }

   @Override
   public void rotate(long context, double angleDegrees) {
      NanoVG.nvgRotate(context, (float)Math.toRadians(angleDegrees));
   }

   public static int decodeIntConstant(int encodedIndex, long decryptionKey) {
      int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 26346;
      if (decodedIntConstants[constantIndex] == null) {
         byte[] keyBytes = new byte[]{
            (byte)((int)(decryptionKey >>> 56)),
            (byte)((int)(decryptionKey >>> 48)),
            (byte)((int)(decryptionKey >>> 40)),
            (byte)((int)(decryptionKey >>> 32)),
            (byte)((int)(decryptionKey >>> 24)),
            (byte)((int)(decryptionKey >>> 16)),
            (byte)((int)(decryptionKey >>> 8)),
            (byte)((int)decryptionKey)
         };
         long encryptedBlock = encryptedIntConstants[constantIndex];
         byte[] encryptedBytes = new byte[]{
            (byte)((int)(encryptedBlock >>> 56)),
            (byte)((int)(encryptedBlock >>> 48)),
            (byte)((int)(encryptedBlock >>> 40)),
            (byte)((int)(encryptedBlock >>> 32)),
            (byte)((int)(encryptedBlock >>> 24)),
            (byte)((int)(encryptedBlock >>> 16)),
            (byte)((int)(encryptedBlock >>> 8)),
            (byte)((int)encryptedBlock)
         };
         Long threadId = Thread.currentThread().threadId();
         Object[] cipherContext = cipherCache.get(threadId);

         byte[] decryptedBytes;
         try {
            if (cipherContext == null) {
               cipherContext = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(threadId, cipherContext);
            }

            DESKeySpec desKeySpec = new DESKeySpec(keyBytes);
            SecretKey secretKey = ((SecretKeyFactory)cipherContext[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)cipherContext[0];
            cipher.init(2, secretKey, (IvParameterSpec)cipherContext[2]);
            decryptedBytes = cipher.doFinal(encryptedBytes);
         } catch (Exception exception) {
            throw new RuntimeException("southside/tm/fB", exception);
         }

         int decodedValue = (decryptedBytes[4] & 255) << 24 | (decryptedBytes[5] & 255) << 16 | (decryptedBytes[6] & 255) << 8 | decryptedBytes[7] & 255;
         decodedIntConstants[constantIndex] = decodedValue;
      }

      return decodedIntConstants[constantIndex];
   }

   @Override
   public void renderFrame(LongConsumer longConsumer) {
      this.beginFrame(false, longConsumer);
   }

   @Deprecated
   @Override
   public int drawOutlinedString(String str, float f, float f2, int n, int n2) {
      return TextRenderUtil.drawStringOutlined(str, f, f2, n, n2);
   }

   @Override
   public void drawImage(long context, String resourcePath, float x, float y, float width, float height, Class clazz) {
      TextureCache textureCache = TextureCache.instance;
      if (textureCache.loadImage(context, resourcePath, clazz)) {
         NVGPaint nvgPaint = NVGPaint.calloc();
         int n = textureCache.getBitmapTextureId(resourcePath);
         NanoVG.nvgBeginPath(context);
         NanoVG.nvgImagePattern(context, x, y, width, height, 0.0F, n, 1.0F, nvgPaint);
         NanoVG.nvgRect(context, x, y, width, height);
         NanoVG.nvgFillPaint(context, nvgPaint);
         NanoVG.nvgFill(context);
         nvgPaint.free();
      }
   }

   @Override
   public void drawLine(long context, float startX, float startY, float endX, float endY, float strokeWidth, int argb) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgMoveTo(context, startX, startY);
      NanoVG.nvgLineTo(context, endX, endY);
      NVGColor nvgColor = this.getNVGColor(context, argb);
      NanoVG.nvgStrokeColor(context, nvgColor);
      NanoVG.nvgStrokeWidth(context, strokeWidth);
      NanoVG.nvgStroke(context);
      nvgColor.free();
   }

   @Deprecated
   @Override
   public void drawImageRoundedTexture(long context, PngTexture pngTexture, float x, float y, float width, float height, float radius) {
      if (TextureCache.instance.loadPngTexture(context, pngTexture)) {
         this.drawImageRounded(context, pngTexture.path, x, y, width, height, radius, pngTexture.getClass());
      }
   }

   @Override
   public void drawGlowShadow(long context, float x, float y, float width, float height, float f5, float f6, float radius) {
      this.drawRoundedGlowShadow(context, x, y, width, height, f5, f6, radius, new Color(0, 0, 0, 127));
   }

   @Override
   public void strokeEllipse(long context, float centerX, float centerY, float radiusX, float radiusY, int argb, float baseStrokeWidth) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgEllipse(context, centerX, centerY, radiusX, radiusY);
      NanoVG.nvgStrokeWidth(context, baseStrokeWidth + 0.5F);
      NanoVG.nvgPathWinding(context, 2);
      NVGColor nvgColor = this.getNVGColor(context, argb);
      NanoVG.nvgStrokeColor(context, nvgColor);
      NanoVG.nvgStroke(context);
      nvgColor.free();
   }

   @Override
   public void drawSvgIcon(long context, SvgIcon svgIcon, float x, float y, float width, float height) {
      this.drawSvg(context, svgIcon.path, x, y, width, height, svgIcon.getClass());
   }

   @Override
   public float[] getWrappedTextBoxBounds(long context, String text, float wrapWidth, float fontSize, float lineHeightMultiplier, Font font) {
      float[] fs = new float[4];
      NanoVG.nvgFontSize(context, fontSize);
      NanoVG.nvgFontFace(context, font.getName());
      NanoVG.nvgTextLineHeight(context, lineHeightMultiplier);
      NanoVG.nvgTextBoxBounds(context, 0.0F, 0.0F, wrapWidth, text, fs);
      return fs;
   }

   @Override
   public void drawSvgScaled(long context, String resourcePath, float x, float y, float width, float height, float scale, Class clazz) {
      float rasterWidth = width * scale;
      float rasterHeight = height * scale;
      TextureCache textureCache = TextureCache.instance;
      if (textureCache.loadSvg(context, resourcePath, rasterWidth, rasterHeight, clazz)) {
         NVGPaint nvgPaint = NVGPaint.calloc();
         int svgTextureId = textureCache.getSvgTextureId(resourcePath, rasterWidth, rasterHeight);
         NanoVG.nvgBeginPath(context);
         NanoVG.nvgImagePattern(context, x, y, width, height, 0.0F, svgTextureId, 1.0F, nvgPaint);
         NanoVG.nvgRect(context, x, y, width, height);
         NanoVG.nvgFillPaint(context, nvgPaint);
         NanoVG.nvgFill(context);
         nvgPaint.free();
      }
   }

   @Override
   public float getLineHeight(long context, float fontSize, Font font) {
      NanoVG.nvgFontSize(context, fontSize);
      float[] fs = new float[1];
      float[] fs2 = new float[1];
      float[] fs3 = new float[1];
      NanoVG.nvgFontFace(context, font.getName());
      NanoVG.nvgTextMetrics(context, fs, fs2, fs3);
      return fs3[0];
   }

   @Override
   public void drawColorCodedText(long context, String text, float x, float y, int initialArgb, float fontSize, Font font) {
      float advanceX = 0.0F;
      int currentArgb = initialArgb;

      for (int i = 0; i < text.length(); i++) {
         String characterText = String.valueOf(text.charAt(i));
         if (characterText.equals("§") && i + 1 < text.length()) {
            int formatIndex = "0123456789abcdefklmnor".indexOf(text.charAt(i + 1));
            if (formatIndex != -1) {
               switch (formatIndex) {
                  case 0:
                  case 1:
                  case 2:
                  case 3:
                  case 4:
                  case 5:
                  case 6:
                  case 7:
                  case 8:
                  case 9:
                  case 10:
                  case 11:
                  case 12:
                  case 13:
                  case 14:
                  case 15:
                     currentArgb = dev.southside.util.color.ColorUtil.withAlphaInt(FormattingColorTable.formattingColors[formatIndex], 255);
                  case 16:
                  case 17:
                  case 18:
                  case 19:
                  case 20:
                  default:
                     break;
                  case 21:
                     currentArgb = initialArgb;
               }

               i++;
               continue;
            }
         }

         float characterX = x + advanceX;
         float drawX = characterX;
         this.drawTextLeft(context, characterText, drawX, y, currentArgb, fontSize, font);
         advanceX += this.getTextWidth(context, characterText, fontSize, font);
      }
   }

   @Override
   public int[] readBackPixel(int n, int n2) {
      readbackRegion = new int[]{n, n2, 1, 1};
      int[] ns = readbackPixels;
      readbackPixels = new int[]{0};
      return ns;
   }

   @Override
   public void strokeRoundedRectCornersD(long context, double x, double y, double width, double height, double borderThickness, int argb) {
      this.strokeLineD(context, x, y, x + width, y + borderThickness, argb);
      this.strokeLineD(context, x, y, x + borderThickness, y + height, argb);
      this.strokeLineD(context, x, y + height - borderThickness, x + width, y + height, argb);
      this.strokeLineD(context, x + width - borderThickness, y, x + width, y + height, argb);
   }

   public static void setIntValue(int n) {
      cipherSeed = n;
   }

   public void renderFrame(float pixelRatio, LongConsumer drawCallback) {
      GlStateStackEntry savedState = new GlStateStackEntry(GlStateStack.GL_VERSION);
      GL45.glGetIntegerv(GL45.GL_ACTIVE_TEXTURE, savedState.state.getActiveTexture());
      GL45.glActiveTexture(GL45.GL_TEXTURE0);
      GL45.glGetIntegerv(GL45.GL_CURRENT_PROGRAM, savedState.state.getCurrentProgram());
      GL45.glGetIntegerv(GL45.GL_TEXTURE_BINDING_2D, savedState.state.getTextureBinding());
      if (savedState.glVersion >= 330 || GL.getCapabilities().GL_ARB_sampler_objects) {
         GL45.glGetIntegerv(GL45.GL_SAMPLER_BINDING, savedState.state.getSamplerBinding());
      }

      GL45.glGetIntegerv(GL45.GL_ARRAY_BUFFER_BINDING, savedState.state.getArrayBufferBinding());
      GL45.glGetIntegerv(GL45.GL_VERTEX_ARRAY_BINDING, savedState.state.getVertexArrayBinding());
      if (savedState.glVersion >= 200) {
         GL45.glGetIntegerv(GL45.GL_POLYGON_MODE, savedState.state.getPolygonMode());
      }

      GL45.glGetIntegerv(GL45.GL_VIEWPORT, savedState.state.getViewport());
      GL45.glGetIntegerv(GL45.GL_SCISSOR_BOX, savedState.state.getScissorBox());
      GL45.glGetIntegerv(GL45.GL_BLEND_SRC_RGB, savedState.state.getBlendSrcRgb());
      GL45.glGetIntegerv(GL45.GL_BLEND_DST_RGB, savedState.state.getBlendDstRgb());
      GL45.glGetIntegerv(GL45.GL_BLEND_SRC_ALPHA, savedState.state.getBlendSrcAlpha());
      GL45.glGetIntegerv(GL45.GL_BLEND_DST_ALPHA, savedState.state.getBlendDstAlpha());
      GL45.glGetIntegerv(GL45.GL_BLEND_EQUATION_RGB, savedState.state.getBlendEquationRgb());
      GL45.glGetIntegerv(GL45.GL_BLEND_EQUATION_ALPHA, savedState.state.getBlendEquationAlpha());
      savedState.state.setBlendEnabled(GL45.glIsEnabled(GL45.GL_BLEND));
      savedState.state.setCullFaceEnabled(GL45.glIsEnabled(GL45.GL_CULL_FACE));
      savedState.state.setDepthTestEnabled(GL45.glIsEnabled(GL45.GL_DEPTH_TEST));
      savedState.state.setStencilTestEnabled(GL45.glIsEnabled(GL45.GL_STENCIL_TEST));
      savedState.state.setScissorTestEnabled(GL45.glIsEnabled(GL45.GL_SCISSOR_TEST));
      if (savedState.glVersion >= 310) {
         savedState.state.setPrimitiveRestartEnabled(GL45.glIsEnabled(GL45.GL_PRIMITIVE_RESTART));
      }

      savedState.state.setDepthWriteEnabled(GL45.glGetBoolean(GL45.GL_DEPTH_WRITEMASK));
      GlStateStack.stack.add(savedState);
      NanoVG.nvgSave(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgBeginFrame(this.nvgContext, (float)WindowUtil.getFramebufferWidth() / pixelRatio, (float)WindowUtil.getFramebufferHeight() / pixelRatio, pixelRatio);
      drawCallback.accept(this.nvgContext);
      NanoVG.nvgEndFrame(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgRestore(NanoVgCleanup.nvgContextHandle);
      if (GlStateStack.stack.isEmpty()) {
         throw new IllegalStateException("No state to restore.");
      } else {
         GlStateStackEntry stateToRestore = GlStateStack.stack.pop();
         GL45.glUseProgram(stateToRestore.state.getCurrentProgram()[0]);
         GL45.glBindTexture(GL45.GL_TEXTURE_2D, stateToRestore.state.getTextureBinding()[0]);
         if (stateToRestore.glVersion >= 330 || GL.getCapabilities().GL_ARB_sampler_objects) {
            GL45.glBindSampler(0, stateToRestore.state.getSamplerBinding()[0]);
         }

         GL45.glActiveTexture(stateToRestore.state.getActiveTexture()[0]);
         GL45.glBindVertexArray(stateToRestore.state.getVertexArrayBinding()[0]);
         GL45.glBindBuffer(GL45.GL_ARRAY_BUFFER, stateToRestore.state.getArrayBufferBinding()[0]);
         GL45.glBlendEquationSeparate(stateToRestore.state.getBlendEquationRgb()[0], stateToRestore.state.getBlendEquationAlpha()[0]);
         GL45.glBlendFuncSeparate(
            stateToRestore.state.getBlendSrcRgb()[0], stateToRestore.state.getBlendDstRgb()[0], stateToRestore.state.getBlendSrcAlpha()[0], stateToRestore.state.getBlendDstAlpha()[0]
         );
         if (stateToRestore.state.isBlendEnabled()) {
            GL45.glEnable(GL45.GL_BLEND);
         } else {
            GL45.glDisable(GL45.GL_BLEND);
         }

         if (stateToRestore.state.isCullFaceEnabled()) {
            GL45.glEnable(GL45.GL_CULL_FACE);
         } else {
            GL45.glDisable(GL45.GL_CULL_FACE);
         }

         if (stateToRestore.state.isDepthTestEnabled()) {
            GL45.glEnable(GL45.GL_DEPTH_TEST);
         } else {
            GL45.glDisable(GL45.GL_DEPTH_TEST);
         }

         if (stateToRestore.state.isStencilTestEnabled()) {
            GL45.glEnable(GL45.GL_STENCIL_TEST);
         } else {
            GL45.glDisable(GL45.GL_STENCIL_TEST);
         }

         if (stateToRestore.state.isScissorTestEnabled()) {
            GL45.glEnable(GL45.GL_SCISSOR_TEST);
         } else {
            GL45.glDisable(GL45.GL_SCISSOR_TEST);
         }

         if (stateToRestore.glVersion >= 310) {
            if (stateToRestore.state.isPrimitiveRestartEnabled()) {
               GL45.glEnable(GL45.GL_PRIMITIVE_RESTART);
            } else {
               GL45.glDisable(GL45.GL_PRIMITIVE_RESTART);
            }
         }

         if (stateToRestore.glVersion >= 200) {
            GL45.glPolygonMode(GL45.GL_FRONT_AND_BACK, stateToRestore.state.getPolygonMode()[0]);
         }

         GL45.glViewport(stateToRestore.state.getViewport()[0], stateToRestore.state.getViewport()[1], stateToRestore.state.getViewport()[2], stateToRestore.state.getViewport()[3]);
         GL45.glScissor(stateToRestore.state.getScissorBox()[0], stateToRestore.state.getScissorBox()[1], stateToRestore.state.getScissorBox()[2], stateToRestore.state.getScissorBox()[3]);
         GL45.glDepthMask(stateToRestore.state.isDepthWriteEnabled());
      }
   }

   @Override
   public void translate(long context, float offsetX, float offsetY) {
      NanoVG.nvgTranslate(context, offsetX, offsetY);
   }

   public NanoVGRendererImpl() {
      EventManager.instance.register(new NanoVGRendererImpl.RenderFrameStateListener());
   }

   @Override
   public void drawTextCenteredTop(long context, String text, float x, float y, int initialArgb, float fontSize, Font font) {
      float advanceX = 0.0F;
      int currentArgb = initialArgb;

      for (int i = 0; i < text.length(); i++) {
         String characterText = String.valueOf(text.charAt(i));
         if (characterText.equals("§") && i + 1 < text.length()) {
            int formatIndex = "0123456789abcdefklmnor".indexOf(text.charAt(i + 1));
            if (formatIndex != -1) {
               switch (formatIndex) {
                  case 0:
                  case 1:
                  case 2:
                  case 3:
                  case 4:
                  case 5:
                  case 6:
                  case 7:
                  case 8:
                  case 9:
                  case 10:
                  case 11:
                  case 12:
                  case 13:
                  case 14:
                  case 15:
                     currentArgb = dev.southside.util.color.ColorUtil.withAlphaInt(FormattingColorTable.formattingColors[formatIndex], 255);
                  case 16:
                  case 17:
                  case 18:
                  case 19:
                  case 20:
                  default:
                     break;
                  case 21:
                     currentArgb = initialArgb;
               }

               i++;
               continue;
            }
         }

         this.drawTextLeftTop(context, characterText, x + advanceX, y, currentArgb, fontSize, font);
         advanceX += this.getTextWidth(context, characterText, fontSize, font);
      }
   }

   @Override
   public void setNVGColor(float red, float green, float blue, float alpha, NVGColor nvgColor) {
      nvgColor.r(red);
      nvgColor.g(green);
      nvgColor.b(blue);
      nvgColor.a(alpha);
   }

   @Override
   public void saveState(long context) {
      NanoVG.nvgSave(context);
   }

   @Override
   public void renderEasterEggWatermark(long context, float x, float y, float fontSize, Font font, RenderContext renderContext) {
      String str = "https://www.youtube.com/watch?v=dQw4w9WgXcQ";
      this.drawTextLeftTop(context, str, x, y, -15112193, fontSize, font);
      float textWidth = this.getTextWidth(context, str, fontSize, font);
      this.drawRect(context, x, y + fontSize / 2.0F, textWidth, 1.0F, -15112193);
      float f4 = (float)((int)(x - 2.0F));
      float f5 = (float)((int)(y - 1.0F));
      float f6 = (float)((int)(textWidth + 4.0F));
      float f7 = (float)((int)(fontSize / 2.0F + 3.0F));
      float f8 = f6;
      float f9 = f5;
      float f10 = f4;
      if (renderContext.isHoveredDirect(f10, f9, f8, f7)) {
         NetworkUtils.openRickRollLink();
      }
   }

   @Override
   public float getTextBoxHeight(long context, String text, float wrapWidth, float fontSize, float lineHeightMultiplier, Font font) {
      float[] fs = new float[4];
      NanoVG.nvgFontSize(context, fontSize);
      NanoVG.nvgFontFace(context, font.getName());
      NanoVG.nvgTextLineHeight(context, lineHeightMultiplier);
      NanoVG.nvgTextBoxBounds(context, 0.0F, 0.0F, wrapWidth, text, fs);
      return fs[3] - fs[1];
   }

   @Override
   public void drawSvgIconTinted(long context, SvgIcon svgIcon, float x, float y, float width, float height, int argb) {
      if (ClickGuiScreen.isOpen()) {
         this.drawSvgIconTinted(context, svgIcon, x, y, width, height, argb, ClickGuiScreen.getGuiScale());
      } else {
         this.drawSvgIconTinted(context, svgIcon, x, y, width, height, argb, 1.0F);
      }
   }

   @Override
   public void drawImageTinted(long context, String resourcePath, float x, float y, float width, float height, int argb, Class clazz) {
      TextureCache textureCache = TextureCache.instance;
      if (textureCache.loadImage(context, resourcePath, clazz)) {
         NVGPaint nvgPaint = NVGPaint.calloc();
         int n2 = textureCache.getBitmapTextureId(resourcePath);
         NanoVG.nvgBeginPath(context);
         NanoVG.nvgImagePattern(context, x, y, width, height, 0.0F, n2, 1.0F, nvgPaint);
         this.fillRectWithPaint(context, x, y, width, height, argb, nvgPaint);
         nvgPaint.free();
      }
   }

   @Override
   public void fillEllipse(long context, float centerX, float centerY, float radiusX, float radiusY, int argb) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgEllipse(context, centerX, centerY, radiusX, radiusY);
      NVGColor nvgColor = this.getNVGColor(context, argb);
      NanoVG.nvgFill(context);
      nvgColor.free();
   }

   @Override
   public void drawSvgTinted(long context, String resourcePath, float x, float y, float width, float height, int argb, Class clazz) {
      if (ClickGuiScreen.isOpen()) {
         this.drawSvgTinted(context, resourcePath, x, y, width, height, argb, ClickGuiScreen.getGuiScale(), clazz);
      } else {
         this.drawSvgTinted(context, resourcePath, x, y, width, height, argb, 1.0F, clazz);
      }
   }

   @Override
   public void drawNoticeBadge(long context, NoticeType noticeType, float f, float f2, float f3) {
      SvgIcon svgIcon = null;
      int n = 0;
      int n2 = 0;
      switch (noticeType) {
         case INFO:
            svgIcon = SvgIcons.infoIcon;
            n = -13157563;
            n2 = -11972772;
            break;
         case SUCCESS:
            svgIcon = SvgIcons.warningIcon;
            n = -16615096;
            n2 = -16541611;
            break;
         case WARNING:
            svgIcon = SvgIcons.alv;
            n = -2332669;
            n2 = -552951;
            break;
         case ERROR:
            svgIcon = SvgIcons.successIcon;
            n = -4974568;
            n2 = -2547680;
      }

      float f4 = f + f3 / 2.0F;
      float f5 = f2 + f3 / 2.0F;
      this.fillCircle(context, f4, f5, f3 / 2.0F, n);
      this.fillCircle(context, f4, f5, f3 / 2.0F - f3 / 12.0F, n2);
      float f6 = f3 / 1.75F;
      this.drawSvgIcon(context, svgIcon, f4 - f6 / 2.0F, f5 - f6 / 2.0F, f6, f6);
   }

   @Override
   public void fillRectD(long context, double x, double y, double width, double height, int argb) {
      this.drawRect(context, (float)x, (float)y, (float)width, (float)height, argb);
   }

   @Override
   public void drawRoundedRect(long context, float x, float y, float width, float height, int argb, float radius) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgRoundedRect(context, x, y, width, height, radius);
      NVGColor nvgColor = this.getNVGColor(context, argb);
      NanoVG.nvgFill(context);
      nvgColor.free();
   }

   @Override
   public NVGColor getNVGColor(long context, int argb) {
      NVGColor nvgColor = NVGColor.calloc();
      NanoVG.nvgRGBA((byte)(argb >> 16 & 0xFF), (byte)(argb >> 8 & 0xFF), (byte)(argb & 0xFF), (byte)(argb >> 24 & 0xFF), nvgColor);
      NanoVG.nvgFillColor(context, nvgColor);
      return nvgColor;
   }

   @Override
   public void drawSvgTinted(long context, String resourcePath, float x, float y, float width, float height, int argb, float scale, Class clazz) {
      float rasterWidth = width * scale;
      float rasterHeight = height * scale;
      TextureCache textureCache = TextureCache.instance;
      if (textureCache.loadSvg(context, resourcePath, rasterWidth, rasterHeight, clazz)) {
         NVGPaint nvgPaint = NVGPaint.calloc();
         int svgTextureId = textureCache.getSvgTextureId(resourcePath, rasterWidth, rasterHeight);
         NanoVG.nvgBeginPath(context);
         NanoVG.nvgImagePattern(context, x, y, width, height, 0.0F, svgTextureId, 1.0F, nvgPaint);
         this.fillRectWithPaint(context, x, y, width, height, argb, nvgPaint);
         nvgPaint.free();
      }
   }

   @Override
   public void drawSvg(long context, String resourcePath, float x, float y, float width, float height, Class clazz) {
      if (ClickGuiScreen.isOpen()) {
         this.drawSvgScaled(context, resourcePath, x, y, width, height, ClickGuiScreen.getGuiScale(), clazz);
      } else {
         this.drawSvgScaled(context, resourcePath, x, y, width, height, 1.0F, clazz);
      }
   }

   @Override
   public void drawImage(long context, PngTexture pngTexture, float x, float y, float width, float height) {
      TextureCache textureCache = TextureCache.instance;
      if (textureCache.loadPngTexture(context, pngTexture)) {
         this.drawImage(context, pngTexture.path, x, y, width, height, pngTexture.getClass());
      }
   }

   @Deprecated
   @Override
   public void drawImage(long context, String resourcePath, float x, float y, float width, float height) {
      this.drawImage(context, resourcePath, x, y, width, height, IOUtil.class);
   }

   public static long decodeLong(int encodedIndex, long decryptionKey) {
      int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 26705;
      if (decodedLongConstants[constantIndex] == null) {
         byte[] keyBytes = new byte[]{
            (byte)((int)(decryptionKey >>> 56)),
            (byte)((int)(decryptionKey >>> 48)),
            (byte)((int)(decryptionKey >>> 40)),
            (byte)((int)(decryptionKey >>> 32)),
            (byte)((int)(decryptionKey >>> 24)),
            (byte)((int)(decryptionKey >>> 16)),
            (byte)((int)(decryptionKey >>> 8)),
            (byte)((int)decryptionKey)
         };
         long encryptedBlock = encryptedLongConstants[constantIndex];
         byte[] encryptedBytes = new byte[]{
            (byte)((int)(encryptedBlock >>> 56)),
            (byte)((int)(encryptedBlock >>> 48)),
            (byte)((int)(encryptedBlock >>> 40)),
            (byte)((int)(encryptedBlock >>> 32)),
            (byte)((int)(encryptedBlock >>> 24)),
            (byte)((int)(encryptedBlock >>> 16)),
            (byte)((int)(encryptedBlock >>> 8)),
            (byte)((int)encryptedBlock)
         };
         Long threadId = Thread.currentThread().threadId();
         Object[] cipherContext = cipherCache2.get(threadId);

         byte[] decryptedBytes;
         try {
            if (cipherContext == null) {
               cipherContext = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache2.put(threadId, cipherContext);
            }

            DESKeySpec desKeySpec = new DESKeySpec(keyBytes);
            SecretKey secretKey = ((SecretKeyFactory)cipherContext[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)cipherContext[0];
            cipher.init(2, secretKey, (IvParameterSpec)cipherContext[2]);
            decryptedBytes = cipher.doFinal(encryptedBytes);
         } catch (Exception exception) {
            throw new RuntimeException("southside/tm/fB", exception);
         }

         long decodedValue = ((long)decryptedBytes[0] & 255L) << 56
            | ((long)decryptedBytes[1] & 255L) << 48
            | ((long)decryptedBytes[2] & 255L) << 40
            | ((long)decryptedBytes[3] & 255L) << 32
            | ((long)decryptedBytes[4] & 255L) << 24
            | ((long)decryptedBytes[5] & 255L) << 16
            | ((long)decryptedBytes[6] & 255L) << 8
            | (long)decryptedBytes[7] & 255L;
         decodedLongConstants[constantIndex] = decodedValue;
      }

      return decodedLongConstants[constantIndex];
   }

   @Override
   public void drawRect(long context, float x, float y, float width, float height, int argb) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgRect(context, x, y, width, height);
      NVGColor nvgColor = this.getNVGColor(context, argb);
      NanoVG.nvgFill(context);
      nvgColor.free();
   }

   @Override
   public void drawSvgTinted(long context, String resourcePath, float x, float y, float width, float height, int argb) {
      this.drawSvgTinted(context, resourcePath, x, y, width, height, argb, IOUtil.class);
   }

   @Override
   public void resetTransform(long context) {
      NanoVG.nvgResetTransform(context);
   }

   @Override
   public void restoreState(long context) {
      NanoVG.nvgRestore(context);
   }

   @Override
   public float[] getTextBoxBounds(long context, String text, float wrapWidth, float fontSize, Font font) {
      float[] fs = new float[4];
      NanoVG.nvgFontSize(context, fontSize);
      NanoVG.nvgFontFace(context, font.getName());
      NanoVG.nvgTextBoxBounds(context, 0.0F, 0.0F, wrapWidth, text, fs);
      return fs;
   }

   @Override
   public void drawTextLeftTop(long context, String text, float x, float y, int argb, float fontSize, Font font) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgFontSize(context, fontSize);
      NanoVG.nvgFontFace(context, font.getName());
      NanoVG.nvgTextAlign(context, 17);
      NVGColor nvgColor = this.getNVGColor(context, argb);
      NanoVG.nvgText(context, x, y, text);
      nvgColor.free();
   }

   @Override
   public void drawTextBox(long context, String text, float x, float y, float wrapWidth, int argb, long l2, float fontSize, Font font) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgFontSize(context, fontSize);
      NanoVG.nvgFontFace(context, font.getName());
      NanoVG.nvgTextAlign(context, decodeIntConstant(21207, 663293405846834217L ^ l2));
      NVGColor nvgColor = this.getNVGColor(context, argb);
      NanoVG.nvgTextBox(context, x, y, wrapWidth, text);
      nvgColor.free();
   }

   @Override
   public void drawSvgIconScaled(long context, SvgIcon svgIcon, float x, float y, float width, float height, float scale) {
      this.drawSvgScaled(context, svgIcon.path, x, y, width, height, scale, svgIcon.getClass());
   }

   @SneakyThrows
   @Override
   public void drawRoundedGlowShadow(long context, float x, float y, float width, float height, float f5, float f6, float radius, Color color) {
      try (
         NVGPaint nvgPaint = NVGPaint.calloc();
         NVGColor nvgColor = NVGColor.calloc();
         NVGColor nvgColor2 = NVGColor.calloc();
      ) {
         this.setNVGColor(
            (float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, (float)color.getAlpha() / 255.0F, nvgColor
         );
         this.setNVGColor((float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, 0.0F, nvgColor2);
         NanoVG.nvgBoxGradient(context, x - f6, y - f6, width + 2.0F * f6, height + 2.0F * f6, radius + f6, f5, nvgColor, nvgColor2, nvgPaint);
         NanoVG.nvgBeginPath(context);
         NanoVG.nvgRoundedRect(context, x - f6 - f5, y - f6 - f5, width + 2.0F * f6 + 2.0F * f5, height + 2.0F * f6 + 2.0F * f5, radius + f6);
         NanoVG.nvgRoundedRect(context, x, y, width, height, radius);
         NanoVG.nvgPathWinding(context, 2);
         NanoVG.nvgFillPaint(context, nvgPaint);
         NanoVG.nvgFill(context);
      }
   }

   static {
      clinit$body();
   }

   @Deprecated
   @Override
   public void drawImageRounded(long context, String resourcePath, float x, float y, float width, float height, float radius) {
      this.drawImageRounded(context, resourcePath, x, y, width, height, radius, IOUtil.class);
   }

   @Override
   public void fillRoundedRectGradient(
      long context, float x, float y, float width, float height, int startArgb, int endArgb, float radius, NanoVGRenderer.GradientDirection gradientDirection
   ) {
      NVGPaint nvgPaint = NVGPaint.create();
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgRoundedRect(context, x, y, width, height, radius);
      NVGColor startColor = this.getNVGColor(context, startArgb);
      NVGColor endColor = this.getNVGColor(context, endArgb);
      float[] gradientLine = NanoVGRenderer.GradientDirection.getGradientLine(x, y, width, height, gradientDirection);
      NanoVG.nvgFillPaint(context, NanoVG.nvgLinearGradient(context, gradientLine[0], gradientLine[1], gradientLine[2], gradientLine[3], startColor, endColor, nvgPaint));
      NanoVG.nvgFill(context);
      startColor.free();
      endColor.free();
   }

   @Override
   public void setAlpha(long context, float requestedAlpha) {
      float effectiveAlpha = requestedAlpha;
      if (ClickGuiScreen.instance != null && ClickGuiScreen.instance.isRendering() && requestedAlpha > ClickGuiScreen.instance.currentAlpha) {
         effectiveAlpha = ClickGuiScreen.instance.currentAlpha;
      }

      this.globalAlpha = effectiveAlpha;
      NanoVG.nvgGlobalAlpha(context, effectiveAlpha);
   }

   @Override
   public void drawSvgIconTinted(long context, SvgIcon svgIcon, float x, float y, float width, float height, int argb, float scale) {
      this.drawSvgTinted(context, svgIcon.path, x, y, width, height, argb, scale, svgIcon.getClass());
   }

   @Deprecated
   @Override
   public void drawSvg(long context, String resourcePath, float x, float y, float width, float height) {
      this.drawSvg(context, resourcePath, x, y, width, height, IOUtil.class);
   }

   @Override
   public void scale(long context, float scaleX, float scaleY) {
      NanoVG.nvgScale(context, scaleX, scaleY);
   }

   @Override
   public void strokeLineD(long context, double x1, double y1, double x2, double y2, int argb) {
      this.fillRectD(context, (double)((float)x1), (double)((float)y1), (double)((float)x2) - x1, (double)((float)y2) - y1, argb);
   }

   @Override
   public void fillRoundedRect(long context, float x, float y, float width, float height, int argb, float radius) {
      this.fillRoundedRectVarying(context, x, y, width, height, radius, radius, radius, radius, argb);
   }

   @Override
   public void drawRectOutline(long context, float x, float y, float width, float height, float borderThickness, int argb) {
      this.strokeLineD(context, (double)x, (double)y, (double)(x + width), (double)(y + borderThickness), argb);
      this.strokeLineD(context, (double)x, (double)y, (double)(x + borderThickness), (double)(y + height), argb);
      this.strokeLineD(context, (double)x, (double)(y + height - borderThickness), (double)(x + width), (double)(y + height), argb);
      this.strokeLineD(context, (double)(x + width - borderThickness), (double)y, (double)(x + width), (double)(y + height), argb);
   }

   @Override
   public float getWrappedTextBoxWidth(long context, String text, float wrapWidth, float fontSize, Font font) {
      float[] fs = new float[4];
      NanoVG.nvgFontSize(context, fontSize);
      NanoVG.nvgFontFace(context, font.getName());
      NanoVG.nvgTextBoxBounds(context, 0.0F, 0.0F, wrapWidth, text, fs);
      return fs[2] - fs[0];
   }

   @Override
   public void fillCircle(long context, float centerX, float centerY, float radius, int argb) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgCircle(context, centerX, centerY, radius);
      NVGColor nvgColor = this.getNVGColor(context, argb);
      NanoVG.nvgFill(context);
      nvgColor.free();
   }

   @Override
   public float getTextBoxWidth(long context, String text, float wrapWidth, float fontSize, float lineHeightMultiplier, Font font) {
      float[] fs = new float[4];
      NanoVG.nvgFontSize(context, fontSize);
      NanoVG.nvgFontFace(context, font.getName());
      NanoVG.nvgTextLineHeight(context, lineHeightMultiplier);
      NanoVG.nvgTextBoxBounds(context, 0.0F, 0.0F, wrapWidth, text, fs);
      return fs[2] - fs[0];
   }

   @Override
   public void fillRectGradient(long context, float x, float y, float width, float height, int startArgb, int endArgb, NanoVGRenderer.GradientDirection gradientDirection) {
      NVGPaint nvgPaint = NVGPaint.create();
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgRect(context, x, y, width, height);
      NVGColor startColor = this.getNVGColor(context, startArgb);
      NVGColor endColor = this.getNVGColor(context, endArgb);
      float[] gradientLine = NanoVGRenderer.GradientDirection.getGradientLine(x, y, width, height, gradientDirection);
      NanoVG.nvgFillPaint(context, NanoVG.nvgLinearGradient(context, gradientLine[0], gradientLine[1], gradientLine[2], gradientLine[3], startColor, endColor, nvgPaint));
      NanoVG.nvgFillPaint(context, nvgPaint);
      NanoVG.nvgFill(context);
      startColor.free();
      endColor.free();
   }

   @Override
   public void drawRoundedOutline(long context, float x, float y, float width, float height, int argb, float radius, float strokeInset) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgRoundedRect(context, x + strokeInset, y + strokeInset, width - strokeInset, height - strokeInset, radius);
      NanoVG.nvgStrokeWidth(context, strokeInset + 0.5F);
      NanoVG.nvgPathWinding(context, 2);
      NVGColor nvgColor = this.getNVGColor(context, argb);
      NanoVG.nvgStrokeColor(context, nvgColor);
      NanoVG.nvgStroke(context);
      nvgColor.free();
   }

   @Override
   public float getGlobalAlpha() {
      return this.globalAlpha;
   }

   @Override
   public void drawTextLeft(long context, String text, float x, float y, int argb, float fontSize, Font font) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgFontSize(context, fontSize);
      NanoVG.nvgFontFace(context, font.getName());
      NanoVG.nvgTextAlign(context, 9);
      NVGColor nvgColor = this.getNVGColor(context, argb);
      NanoVG.nvgText(context, x, y, text);
      nvgColor.free();
   }

   @Override
   public void drawColorPickerCircle(long context, float x, float y, float width, float height, int argb) {
      this.drawRoundedRect(context, x, y, width, height, argb, 8.0F);
      NVGPaint nvgPaint = NVGPaint.create();
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgRoundedRect(context, x, y, width, height, 8.0F);
      NVGColor nvgColor = this.getNVGColor(context, -1);
      NVGColor nvgColor2 = this.getNVGColor(context, 0);
      NanoVG.nvgFillPaint(context, NanoVG.nvgLinearGradient(context, x, y, x + width, y, nvgColor, nvgColor2, nvgPaint));
      NanoVG.nvgFill(context);
      nvgColor.free();
      nvgColor2.free();
      NVGPaint nvgPaint2 = NVGPaint.create();
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgRoundedRect(context, x, y, width, height, 8.0F);
      NVGColor nvgColor3 = this.getNVGColor(context, 0);
      NVGColor nvgColor4 = this.getNVGColor(context, -16777216);
      NanoVG.nvgFillPaint(context, NanoVG.nvgLinearGradient(context, x, y, x, y + height, nvgColor3, nvgColor4, nvgPaint2));
      NanoVG.nvgFill(context);
      nvgColor3.free();
      nvgColor4.free();
   }

   @Override
   public void drawText(long context, String text, float x, float y, float wrapWidth, int argb, float fontSize, float lineHeightMultiplier, Font font) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgFontSize(context, fontSize);
      NanoVG.nvgFontFace(context, font.getName());
      NanoVG.nvgTextLineHeight(context, lineHeightMultiplier);
      NanoVG.nvgTextAlign(context, 17);
      NVGColor nvgColor = this.getNVGColor(context, argb);
      NanoVG.nvgTextBox(context, x, y, wrapWidth, text);
      nvgColor.free();
   }


   public void fillRectWithPaint(long context, float x, float y, float width, float height, int argb, NVGPaint nvgPaint) {
      NanoVG.nvgRGBA((byte)(argb >> 16 & 0xFF), (byte)(argb >> 8 & 0xFF), (byte)(argb & 0xFF), (byte)(argb >> 24 & 0xFF), nvgPaint.innerColor());
      NanoVG.nvgRect(context, x, y, width, height);
      NanoVG.nvgFillPaint(context, nvgPaint);
      NanoVG.nvgFill(context);
   }

   @Override
   public void drawRoundedRectVarying(long context, float x, float y, float width, float height, int argb, float topLeftRadius, float topRightRadius, float bottomRightRadius, float bottomLeftRadius) {
      NanoVG.nvgBeginPath(context);
      NanoVG.nvgRoundedRectVarying(context, x, y, width, height, topLeftRadius, topRightRadius, bottomRightRadius, bottomLeftRadius);
      NVGColor nvgColor = this.getNVGColor(context, argb);
      NanoVG.nvgFill(context);
      nvgColor.free();
   }

   private static void clinit$body() {
      cipherSeed = 0;
      cipherCache = new HashMap<>(13);
      encryptedIntConstants = new long[]{
         586037490547575063L,
         -1570269507961354785L,
         -6489237797572905956L,
         3224715936881846271L,
         8033471427739124142L,
         -6074081354716660472L,
         -7107922510962991391L,
         5862759948589777617L,
         3837748042587809537L,
         -4100448786457325916L,
         6691918222299194625L,
         5186937308323037791L,
         2178987981704854512L,
         639703578481571870L,
         -4887397043873727684L,
         -2242539285286391315L,
         -1233965946377525802L
      };
      decodedIntConstants = new Integer[17];
      cipherCache2 = new HashMap<>(13);
      encryptedLongConstants = new long[]{8802965589451461060L, 1181786347286823615L};
      decodedLongConstants = new Long[2];
      readbackRegion = null;
      readbackPixels = new int[]{0};
   }

   public class RenderFrameStateListener {
      RenderFrameStateListener() {
      }

      @EventTarget
      public void onClientRenderEvent2(ClientRenderEvent2 clientRenderEvent2) {
         if (clientRenderEvent2.phase == Stage.POST && NanoVGRendererImpl.this.nvgFrameActive) {
            if (NanoVGRendererImpl.this.framePendingClose) {
               NanoVGRendererImpl.this.nvgFrameActive = false;
               NanoVGRendererImpl.this.framePendingClose = false;
            } else {
               NanoVGRendererImpl.this.framePendingClose = true;
            }
         }
      }
   }
}
