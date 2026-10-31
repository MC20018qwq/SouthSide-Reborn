package dev.southside.gui.render;

import dev.southside.data.NoticeType;
import dev.southside.event.EventManager;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientRenderEvent2;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.render.nanovg.NanoVgCleanup;
import dev.southside.util.ClientPlatform;
import dev.southside.util.ColorUtil;
import dev.southside.util.WindowUtil;
import dev.southside.util.misc.IOUtil;
import dev.southside.util.net.HttpUtil;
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
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;
   public static long[] LONG_VALUE_ARRAY2;
   public static Long[] LONG_ARRAY;
   public static Map<Object, Object[]> cipherCache2;

   @Override
   public void beginFrame(boolean flag, LongConsumer longConsumer) {
      this.nvgFrameActive = true;
      if (this.nvgContext == -1L) {
         this.nvgContext = NanoVGGL3.nvgCreate(1);
         if (this.nvgContext == -1L) {
            throw new RuntimeException("Failed to create nvg context");
         }
      }

      try {
         ClientPlatform.getRenderer().runTask(() -> this.renderFrame(flag, longConsumer));
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      if (readbackRegion != null) {
         int n = readbackRegion[2] * readbackRegion[3];
         readbackPixels = new int[n];
         ByteBuffer byteBuffer = BufferUtils.createByteBuffer(readbackRegion[2] * readbackRegion[3] * 4);
         GL11C.glReadPixels(readbackRegion[0], readbackRegion[1], readbackRegion[2], readbackRegion[3], 6408, 5121, byteBuffer);

         for (int i = 0; i < n; i++) {
            int[] ns = readbackPixels;
            byte b = byteBuffer.get();
            byte b2;
            byte b3 = b2 = byteBuffer.get();
            byte b4 = byteBuffer.get();
            byte b5 = b;
            ns[i] = ColorUtil.packArgbClamped(b5, b4, b3, b2);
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
   public void beginFrameScaled(long l, float f, LongConsumer longConsumer) {
      this.nvgFrameActive = true;
      if (this.nvgContext == decodeLong(1153, 2830515156241032888L ^ l)) {
         this.nvgContext = NanoVGGL3.nvgCreate(1);
         if (this.nvgContext == decodeLong(13681, 7675498264376448841L ^ l)) {
            throw new RuntimeException("Failed to create nvg context");
         }
      }

      try {
         ClientPlatform.getRenderer().runTask(() -> this.renderFrame(f, longConsumer));
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      if (readbackRegion != null) {
         int n = readbackRegion[2] * readbackRegion[3];
         readbackPixels = new int[n];
         ByteBuffer byteBuffer = BufferUtils.createByteBuffer(readbackRegion[2] * readbackRegion[3] * 4);
         GL11C.glReadPixels(
            readbackRegion[0],
            readbackRegion[1],
            readbackRegion[2],
            readbackRegion[3],
            decodeIntConstant(7726, 7063059392601600701L ^ l),
            decodeIntConstant(8067, 327855980542243587L ^ l),
            byteBuffer
         );

         for (int i = 0; i < n; i++) {
            int[] ns = readbackPixels;
            byte b = byteBuffer.get();
            byte b2;
            byte b3 = b2 = byteBuffer.get();
            byte b4 = byteBuffer.get();
            byte b5 = b;
            ns[i] = ColorUtil.packArgbClamped(b5, b4, b3, b2);
         }

         readbackRegion = null;
      }
   }

   public void renderFrame(boolean flag, LongConsumer longConsumer) {
      GlStateStackEntry glStateStackEntry = new GlStateStackEntry();
      GL45.glGetIntegerv(34016, glStateStackEntry.state.getActiveTexture());
      GL45.glActiveTexture(33984);
      GL45.glGetIntegerv(35725, glStateStackEntry.state.getCurrentProgram());
      GL45.glGetIntegerv(32873, glStateStackEntry.state.getTextureBinding());
      if (glStateStackEntry.glVersion >= 330 || GL.getCapabilities().GL_ARB_sampler_objects) {
         GL45.glGetIntegerv(35097, glStateStackEntry.state.getSamplerBinding());
      }

      GL45.glGetIntegerv(34964, glStateStackEntry.state.getArrayBufferBinding());
      GL45.glGetIntegerv(34229, glStateStackEntry.state.getVertexArrayBinding());
      if (glStateStackEntry.glVersion >= 200) {
         GL45.glGetIntegerv(2880, glStateStackEntry.state.getPolygonMode());
      }

      GL45.glGetIntegerv(2978, glStateStackEntry.state.getViewport());
      GL45.glGetIntegerv(3088, glStateStackEntry.state.getScissorBox());
      GL45.glGetIntegerv(32969, glStateStackEntry.state.getBlendSrcRgb());
      GL45.glGetIntegerv(32968, glStateStackEntry.state.getBlendDstRgb());
      GL45.glGetIntegerv(32971, glStateStackEntry.state.getBlendSrcAlpha());
      GL45.glGetIntegerv(32970, glStateStackEntry.state.getBlendDstAlpha());
      GL45.glGetIntegerv(32777, glStateStackEntry.state.getBlendEquationRgb());
      GL45.glGetIntegerv(34877, glStateStackEntry.state.getBlendEquationAlpha());
      glStateStackEntry.state.setBlendEnabled(GL45.glIsEnabled(3042));
      glStateStackEntry.state.setCullFaceEnabled(GL45.glIsEnabled(2884));
      glStateStackEntry.state.setDepthTestEnabled(GL45.glIsEnabled(2929));
      glStateStackEntry.state.setStencilTestEnabled(GL45.glIsEnabled(2960));
      glStateStackEntry.state.setScissorTestEnabled(GL45.glIsEnabled(3089));
      if (glStateStackEntry.glVersion >= 310) {
         glStateStackEntry.state.setSampleShadingEnabled(GL45.glIsEnabled(36765));
      }

      glStateStackEntry.state.setDepthWriteEnabled(GL45.glGetBoolean(2930));
      GlStateStack.stack.add(glStateStackEntry);
      NanoVG.nvgSave(NanoVgCleanup.nvgContextHandle);
      if (flag) {
         NanoVG.nvgBeginFrame(this.nvgContext, (float)WindowUtil.getScaledWidth(), (float)WindowUtil.getScaledHeight(), WindowUtil.getScaleFactor());
      } else {
         NanoVG.nvgBeginFrame(this.nvgContext, (float)WindowUtil.getFramebufferWidth(), (float)WindowUtil.getFramebufferHeight(), 1.0F);
      }

      longConsumer.accept(this.nvgContext);
      NanoVG.nvgEndFrame(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgRestore(NanoVgCleanup.nvgContextHandle);
      if (GlStateStack.stack.isEmpty()) {
         throw new IllegalStateException("No state to restore.");
      } else {
         GlStateStackEntry glStateStackEntry2 = GlStateStack.stack.pop();
         GL45.glUseProgram(glStateStackEntry2.state.getCurrentProgram()[0]);
         GL45.glBindTexture(3553, glStateStackEntry2.state.getTextureBinding()[0]);
         if (glStateStackEntry2.glVersion >= 330 || GL.getCapabilities().GL_ARB_sampler_objects) {
            GL45.glBindSampler(0, glStateStackEntry2.state.getSamplerBinding()[0]);
         }

         GL45.glActiveTexture(glStateStackEntry2.state.getActiveTexture()[0]);
         GL45.glBindVertexArray(glStateStackEntry2.state.getVertexArrayBinding()[0]);
         GL45.glBindBuffer(34962, glStateStackEntry2.state.getArrayBufferBinding()[0]);
         GL45.glBlendEquationSeparate(glStateStackEntry2.state.getBlendEquationRgb()[0], glStateStackEntry2.state.getBlendEquationAlpha()[0]);
         GL45.glBlendFuncSeparate(
            glStateStackEntry2.state.getBlendSrcRgb()[0], glStateStackEntry2.state.getBlendDstRgb()[0], glStateStackEntry2.state.getBlendSrcAlpha()[0], glStateStackEntry2.state.getBlendDstAlpha()[0]
         );
         if (glStateStackEntry2.state.isBlendEnabled()) {
            GL45.glEnable(3042);
         } else {
            GL45.glDisable(3042);
         }

         if (glStateStackEntry2.state.isCullFaceEnabled()) {
            GL45.glEnable(2884);
         } else {
            GL45.glDisable(2884);
         }

         if (glStateStackEntry2.state.isDepthTestEnabled()) {
            GL45.glEnable(2929);
         } else {
            GL45.glDisable(2929);
         }

         if (glStateStackEntry2.state.isStencilTestEnabled()) {
            GL45.glEnable(2960);
         } else {
            GL45.glDisable(2960);
         }

         if (glStateStackEntry2.state.isScissorTestEnabled()) {
            GL45.glEnable(3089);
         } else {
            GL45.glDisable(3089);
         }

         if (glStateStackEntry2.glVersion >= 310) {
            if (glStateStackEntry2.state.isSampleShadingEnabled()) {
               GL45.glEnable(36765);
            } else {
               GL45.glDisable(36765);
            }
         }

         if (glStateStackEntry2.glVersion >= 200) {
            GL45.glPolygonMode(1032, glStateStackEntry2.state.getPolygonMode()[0]);
         }

         GL45.glViewport(glStateStackEntry2.state.getViewport()[0], glStateStackEntry2.state.getViewport()[1], glStateStackEntry2.state.getViewport()[2], glStateStackEntry2.state.getViewport()[3]);
         GL45.glScissor(glStateStackEntry2.state.getScissorBox()[0], glStateStackEntry2.state.getScissorBox()[1], glStateStackEntry2.state.getScissorBox()[2], glStateStackEntry2.state.getScissorBox()[3]);
         GL45.glDepthMask(glStateStackEntry2.state.isDepthWriteEnabled());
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

   public static int decodeIntConstant(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 26346;
      if (INTEGER_ARRAY[n2] == null) {
         byte[] bs = new byte[]{
            (byte)((int)(l >>> 56)),
            (byte)((int)(l >>> 48)),
            (byte)((int)(l >>> 40)),
            (byte)((int)(l >>> 32)),
            (byte)((int)(l >>> 24)),
            (byte)((int)(l >>> 16)),
            (byte)((int)(l >>> 8)),
            (byte)((int)l)
         };
         long l2 = LONG_VALUE_ARRAY[n2];
         byte[] bs2 = new byte[]{
            (byte)((int)(l2 >>> 56)),
            (byte)((int)(l2 >>> 48)),
            (byte)((int)(l2 >>> 40)),
            (byte)((int)(l2 >>> 32)),
            (byte)((int)(l2 >>> 24)),
            (byte)((int)(l2 >>> 16)),
            (byte)((int)(l2 >>> 8)),
            (byte)((int)l2)
         };
         Long longValue = Thread.currentThread().threadId();
         Object[] objs = cipherCache.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("southside/tm/fB", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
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

   public void renderFrame(float f, LongConsumer longConsumer) {
      GlStateStackEntry glStateStackEntry = new GlStateStackEntry();
      GL45.glGetIntegerv(34016, glStateStackEntry.state.getActiveTexture());
      GL45.glActiveTexture(33984);
      GL45.glGetIntegerv(35725, glStateStackEntry.state.getCurrentProgram());
      GL45.glGetIntegerv(32873, glStateStackEntry.state.getTextureBinding());
      if (glStateStackEntry.glVersion >= 330 || GL.getCapabilities().GL_ARB_sampler_objects) {
         GL45.glGetIntegerv(35097, glStateStackEntry.state.getSamplerBinding());
      }

      GL45.glGetIntegerv(34964, glStateStackEntry.state.getArrayBufferBinding());
      GL45.glGetIntegerv(34229, glStateStackEntry.state.getVertexArrayBinding());
      if (glStateStackEntry.glVersion >= 200) {
         GL45.glGetIntegerv(2880, glStateStackEntry.state.getPolygonMode());
      }

      GL45.glGetIntegerv(2978, glStateStackEntry.state.getViewport());
      GL45.glGetIntegerv(3088, glStateStackEntry.state.getScissorBox());
      GL45.glGetIntegerv(32969, glStateStackEntry.state.getBlendSrcRgb());
      GL45.glGetIntegerv(32968, glStateStackEntry.state.getBlendDstRgb());
      GL45.glGetIntegerv(32971, glStateStackEntry.state.getBlendSrcAlpha());
      GL45.glGetIntegerv(32970, glStateStackEntry.state.getBlendDstAlpha());
      GL45.glGetIntegerv(32777, glStateStackEntry.state.getBlendEquationRgb());
      GL45.glGetIntegerv(34877, glStateStackEntry.state.getBlendEquationAlpha());
      glStateStackEntry.state.setBlendEnabled(GL45.glIsEnabled(3042));
      glStateStackEntry.state.setCullFaceEnabled(GL45.glIsEnabled(2884));
      glStateStackEntry.state.setDepthTestEnabled(GL45.glIsEnabled(2929));
      glStateStackEntry.state.setStencilTestEnabled(GL45.glIsEnabled(2960));
      glStateStackEntry.state.setScissorTestEnabled(GL45.glIsEnabled(3089));
      if (glStateStackEntry.glVersion >= 310) {
         glStateStackEntry.state.setSampleShadingEnabled(GL45.glIsEnabled(36765));
      }

      glStateStackEntry.state.setDepthWriteEnabled(GL45.glGetBoolean(2930));
      GlStateStack.stack.add(glStateStackEntry);
      NanoVG.nvgSave(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgBeginFrame(this.nvgContext, (float)WindowUtil.getFramebufferWidth() / f, (float)WindowUtil.getFramebufferHeight() / f, f);
      longConsumer.accept(this.nvgContext);
      NanoVG.nvgEndFrame(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgRestore(NanoVgCleanup.nvgContextHandle);
      if (GlStateStack.stack.isEmpty()) {
         throw new IllegalStateException("No state to restore.");
      } else {
         GlStateStackEntry glStateStackEntry2 = GlStateStack.stack.pop();
         GL45.glUseProgram(glStateStackEntry2.state.getCurrentProgram()[0]);
         GL45.glBindTexture(3553, glStateStackEntry2.state.getTextureBinding()[0]);
         if (glStateStackEntry2.glVersion >= 330 || GL.getCapabilities().GL_ARB_sampler_objects) {
            GL45.glBindSampler(0, glStateStackEntry2.state.getSamplerBinding()[0]);
         }

         GL45.glActiveTexture(glStateStackEntry2.state.getActiveTexture()[0]);
         GL45.glBindVertexArray(glStateStackEntry2.state.getVertexArrayBinding()[0]);
         GL45.glBindBuffer(34962, glStateStackEntry2.state.getArrayBufferBinding()[0]);
         GL45.glBlendEquationSeparate(glStateStackEntry2.state.getBlendEquationRgb()[0], glStateStackEntry2.state.getBlendEquationAlpha()[0]);
         GL45.glBlendFuncSeparate(
            glStateStackEntry2.state.getBlendSrcRgb()[0], glStateStackEntry2.state.getBlendDstRgb()[0], glStateStackEntry2.state.getBlendSrcAlpha()[0], glStateStackEntry2.state.getBlendDstAlpha()[0]
         );
         if (glStateStackEntry2.state.isBlendEnabled()) {
            GL45.glEnable(3042);
         } else {
            GL45.glDisable(3042);
         }

         if (glStateStackEntry2.state.isCullFaceEnabled()) {
            GL45.glEnable(2884);
         } else {
            GL45.glDisable(2884);
         }

         if (glStateStackEntry2.state.isDepthTestEnabled()) {
            GL45.glEnable(2929);
         } else {
            GL45.glDisable(2929);
         }

         if (glStateStackEntry2.state.isStencilTestEnabled()) {
            GL45.glEnable(2960);
         } else {
            GL45.glDisable(2960);
         }

         if (glStateStackEntry2.state.isScissorTestEnabled()) {
            GL45.glEnable(3089);
         } else {
            GL45.glDisable(3089);
         }

         if (glStateStackEntry2.glVersion >= 310) {
            if (glStateStackEntry2.state.isSampleShadingEnabled()) {
               GL45.glEnable(36765);
            } else {
               GL45.glDisable(36765);
            }
         }

         if (glStateStackEntry2.glVersion >= 200) {
            GL45.glPolygonMode(1032, glStateStackEntry2.state.getPolygonMode()[0]);
         }

         GL45.glViewport(glStateStackEntry2.state.getViewport()[0], glStateStackEntry2.state.getViewport()[1], glStateStackEntry2.state.getViewport()[2], glStateStackEntry2.state.getViewport()[3]);
         GL45.glScissor(glStateStackEntry2.state.getScissorBox()[0], glStateStackEntry2.state.getScissorBox()[1], glStateStackEntry2.state.getScissorBox()[2], glStateStackEntry2.state.getScissorBox()[3]);
         GL45.glDepthMask(glStateStackEntry2.state.isDepthWriteEnabled());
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
         HttpUtil.openRickRollLink();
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

   public static long decodeLong(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 26705;
      if (LONG_ARRAY[n2] == null) {
         byte[] bs = new byte[]{
            (byte)((int)(l >>> 56)),
            (byte)((int)(l >>> 48)),
            (byte)((int)(l >>> 40)),
            (byte)((int)(l >>> 32)),
            (byte)((int)(l >>> 24)),
            (byte)((int)(l >>> 16)),
            (byte)((int)(l >>> 8)),
            (byte)((int)l)
         };
         long l2 = LONG_VALUE_ARRAY2[n2];
         byte[] bs2 = new byte[]{
            (byte)((int)(l2 >>> 56)),
            (byte)((int)(l2 >>> 48)),
            (byte)((int)(l2 >>> 40)),
            (byte)((int)(l2 >>> 32)),
            (byte)((int)(l2 >>> 24)),
            (byte)((int)(l2 >>> 16)),
            (byte)((int)(l2 >>> 8)),
            (byte)((int)l2)
         };
         Long longValue = Thread.currentThread().threadId();
         Object[] objs = cipherCache2.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache2.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("southside/tm/fB", exception);
         }

         long l3 = ((long)bs3[0] & 255L) << 56
            | ((long)bs3[1] & 255L) << 48
            | ((long)bs3[2] & 255L) << 40
            | ((long)bs3[3] & 255L) << 32
            | ((long)bs3[4] & 255L) << 24
            | ((long)bs3[5] & 255L) << 16
            | ((long)bs3[6] & 255L) << 8
            | (long)bs3[7] & 255L;
         LONG_ARRAY[n2] = l3;
      }

      return LONG_ARRAY[n2];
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
      LONG_VALUE_ARRAY = new long[]{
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
      INTEGER_ARRAY = new Integer[17];
      cipherCache2 = new HashMap<>(13);
      LONG_VALUE_ARRAY2 = new long[]{8802965589451461060L, 1181786347286823615L};
      LONG_ARRAY = new Long[2];
      readbackRegion = null;
      readbackPixels = new int[]{0};
   }

   public class RenderFrameStateListener {
      RenderFrameStateListener() {
      }

      @EventTarget
      public void onClientRenderEvent2(ClientRenderEvent2 clientRenderEvent2) {
         if (clientRenderEvent2.fst$0 == EventPhase.POST && NanoVGRendererImpl.this.nvgFrameActive) {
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
