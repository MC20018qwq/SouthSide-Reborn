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
            long l = 115921848169856L;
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
   public void drawImageRounded(long l, String str, float f, float f2, float f3, float f4, float f5, Class clazz) {
      TextureCache textureCache = TextureCache.ge;
      if (textureCache.loadImage(l, str, clazz)) {
         NVGPaint nvgPaint = NVGPaint.calloc();
         int n = textureCache.ge(str);
         NanoVG.nvgBeginPath(l);
         NanoVG.nvgImagePattern(l, f, f2, f3, f4, 0.0F, n, 1.0F, nvgPaint);
         NanoVG.nvgRoundedRect(l, f, f2, f3, f4, f5);
         NanoVG.nvgFillPaint(l, nvgPaint);
         NanoVG.nvgFill(l);
         nvgPaint.free();
      }
   }

   @Override
   public float getTextWidth(long l, String str, float f, Font font) {
      String str2 = str;

      for (int i = 0; i < str2.length(); i++) {
         String str3 = String.valueOf(str2.charAt(i));
         if (str3.equals("§") && i + 1 < str2.length()) {
            str2 = str2.replace(str3 + str2.charAt(i + 1), "");
         }
      }

      float[] fs = new float[4];
      NanoVG.nvgFontSize(l, f);
      NanoVG.nvgFontFace(l, font.getName());
      return NanoVG.nvgTextBounds(l, 0.0F, 0.0F, str2, fs);
   }

   @Deprecated
   @Override
   public void drawImage2(long l, String str, float f, float f2, float f3, float f4) {
      this.drawImageTinted(l, str, f, f2, f3, f4, -1, IOUtil.class);
   }

   @Override
   public boolean isFrameActive() {
      return this.nvgFrameActive;
   }

   @Override
   public void beginFrameScaled(long l, float f, LongConsumer longConsumer) {
      long l2 = l ^ 18754288795625L;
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
            renderFrame(7726, 7063059392601600701L ^ l),
            renderFrame(8067, 327855980542243587L ^ l),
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
   public void fillRoundedRectVarying(long l, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, int n) {
      NVGColor nvgColor = NanoVGRenderer.instance.getNVGColor(l, n);
      float f9 = 0.625F;
      float f10 = 1.25F;
      NanoVG.nvgBeginPath(l);
      float f11 = Math.min(f3, f4) / (2.0F * f10);
      float f12 = Math.min(f5, f11);
      float f13 = Math.min(f6, f11);
      float f14 = Math.min(f7, f11);
      float f15 = Math.min(f8, f11);
      if (f12 > 0.0F) {
         float f16 = f12 * f10;
         NanoVG.nvgMoveTo(l, f, f2 + f16);
         NanoVG.nvgBezierTo(l, f, f2 + f16 * (1.0F - f9), f + f16 * (1.0F - f9), f2, f + f16, f2);
      } else {
         NanoVG.nvgMoveTo(l, f, f2);
      }

      if (f13 > 0.0F) {
         float f17 = f13 * f10;
         NanoVG.nvgLineTo(l, f + f3 - f17, f2);
         NanoVG.nvgBezierTo(l, f + f3 - f17 * (1.0F - f9), f2, f + f3, f2 + f17 * (1.0F - f9), f + f3, f2 + f17);
      } else {
         NanoVG.nvgLineTo(l, f + f3, f2);
      }

      if (f14 > 0.0F) {
         float f18 = f14 * f10;
         NanoVG.nvgLineTo(l, f + f3, f2 + f4 - f18);
         NanoVG.nvgBezierTo(
            l, f + f3, f2 + f4 - f18 * (1.0F - f9), f + f3 - f18 * (1.0F - f9), f2 + f4, f + f3 - f18, f2 + f4
         );
      } else {
         NanoVG.nvgLineTo(l, f + f3, f2 + f4);
      }

      if (f15 > 0.0F) {
         float f19 = f15 * f10;
         NanoVG.nvgLineTo(l, f + f19, f2 + f4);
         NanoVG.nvgBezierTo(l, f + f19 * (1.0F - f9), f2 + f4, f, f2 + f4 - f19 * (1.0F - f9), f, f2 + f4 - f19);
      } else {
         NanoVG.nvgLineTo(l, f, f2 + f4);
      }

      NanoVG.nvgClosePath(l);
      NanoVG.nvgFillColor(l, nvgColor);
      NanoVG.nvgFill(l);
   }

   @Override
   public void renderFrameScaled(long l, float f, LongConsumer longConsumer) {
      long l2 = l ^ 100921821235485L;
      this.beginFrameScaled(l2, f, longConsumer);
   }

   @Override
   public void drawImageTinted(long l, PngTexture pngTexture, float f, float f2, float f3, float f4, int n) {
      TextureCache textureCache = TextureCache.ge;
      if (textureCache.loadPngTexture(l, pngTexture)) {
         this.drawImageTinted(l, pngTexture.path, f, f2, f3, f4, n, pngTexture.getClass());
      }
   }

   @Deprecated
   @Override
   public void drawShadowedString(String str, float f, float f2, int n, NanoVGRenderer.TextShadowMode textShadowMode, float f3) {
      TextRenderUtil.drawString(str, f, f2, n, TextRenderUtil.TextShadowType.fromOrdinal(textShadowMode.ordinal()), f3);
   }

   @Override
   public void drawArcStroke(long l, float f, float f2, float f3, float f4, float f5, float f6) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgArc(l, f, f2, f3, f4, f5, 2);
      NanoVG.nvgStrokeWidth(l, f6 + 0.5F);
      NVGColor nvgColor = this.getNVGColor(l, -1);
      NanoVG.nvgStrokeColor(l, nvgColor);
      NanoVG.nvgStroke(l);
      nvgColor.free();
   }

   @Override
   public void drawTextCenterTop(long l, String str, float f, float f2, int n, float f3, Font font) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgFontSize(l, f3);
      NanoVG.nvgFontFace(l, font.getName());
      NanoVG.nvgTextAlign(l, 18);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NanoVG.nvgText(l, f, f2, str);
      nvgColor.free();
   }

   @Override
   public void drawSvgTinted(long l, String str, float f, float f2, float f3, float f4, int n, float f5) {
      this.drawSvgTinted(l, str, f, f2, f3, f4, n, f5, IOUtil.class);
   }

   @Deprecated
   @Override
   public void drawSvgScaled(long l, String str, float f, float f2, float f3, float f4, float f5) {
      this.drawSvgScaled(l, str, f, f2, f3, f4, f5, IOUtil.class);
   }

   @Override
   public void rotate(long l, double d) {
      NanoVG.nvgRotate(l, (float)Math.toRadians(d));
   }

   public static int renderFrame(int n, long l) {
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
   public void drawImage(long l, String str, float f, float f2, float f3, float f4, Class clazz) {
      TextureCache textureCache = TextureCache.ge;
      if (textureCache.loadImage(l, str, clazz)) {
         NVGPaint nvgPaint = NVGPaint.calloc();
         int n = textureCache.ge(str);
         NanoVG.nvgBeginPath(l);
         NanoVG.nvgImagePattern(l, f, f2, f3, f4, 0.0F, n, 1.0F, nvgPaint);
         NanoVG.nvgRect(l, f, f2, f3, f4);
         NanoVG.nvgFillPaint(l, nvgPaint);
         NanoVG.nvgFill(l);
         nvgPaint.free();
      }
   }

   @Override
   public void drawLine(long l, float f, float f2, float f3, float f4, long l2, float f5, int n) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgMoveTo(l, f, f2);
      NanoVG.nvgLineTo(l, f3, f4);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NanoVG.nvgStrokeColor(l, nvgColor);
      NanoVG.nvgStrokeWidth(l, f5);
      NanoVG.nvgStroke(l);
      nvgColor.free();
   }

   @Deprecated
   @Override
   public void drawImageRoundedTexture(long l, PngTexture pngTexture, float f, float f2, float f3, float f4, float f5) {
      if (TextureCache.ge.loadPngTexture(l, pngTexture)) {
         this.drawImageRounded(l, pngTexture.path, f, f2, f3, f4, f5, pngTexture.getClass());
      }
   }

   @Override
   public void drawGlowShadow(long l, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      this.drawRoundedGlowShadow(l, f, f2, f3, f4, f5, f6, f7, new Color(0, 0, 0, 127));
   }

   @Override
   public void strokeEllipse(long l, float f, float f2, float f3, float f4, int n, float f5) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgEllipse(l, f, f2, f3, f4);
      NanoVG.nvgStrokeWidth(l, f5 + 0.5F);
      NanoVG.nvgPathWinding(l, 2);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NanoVG.nvgStrokeColor(l, nvgColor);
      NanoVG.nvgStroke(l);
      nvgColor.free();
   }

   @Override
   public void drawSvgIcon(long l, SvgIcon svgIcon, float f, float f2, float f3, float f4) {
      this.drawSvg(l, svgIcon.path, f, f2, f3, f4, svgIcon.getClass());
   }

   @Override
   public float[] getWrappedTextBoxBounds(long l, String str, float f, float f2, float f3, Font font) {
      float[] fs = new float[4];
      NanoVG.nvgFontSize(l, f2);
      NanoVG.nvgFontFace(l, font.getName());
      NanoVG.nvgTextLineHeight(l, f3);
      NanoVG.nvgTextBoxBounds(l, 0.0F, 0.0F, f, str, fs);
      return fs;
   }

   @Override
   public void drawSvgScaled(long l, String str, float f, float f2, float f3, float f4, float f5, Class clazz) {
      float f6 = f3 * f5;
      float f7 = f4 * f5;
      TextureCache textureCache = TextureCache.ge;
      if (textureCache.loadSvg(l, str, f6, f7, clazz)) {
         NVGPaint nvgPaint = NVGPaint.calloc();
         int svgTextureId = textureCache.getSvgTextureId(str, f6, f7);
         NanoVG.nvgBeginPath(l);
         NanoVG.nvgImagePattern(l, f, f2, f3, f4, 0.0F, svgTextureId, 1.0F, nvgPaint);
         NanoVG.nvgRect(l, f, f2, f3, f4);
         NanoVG.nvgFillPaint(l, nvgPaint);
         NanoVG.nvgFill(l);
         nvgPaint.free();
      }
   }

   @Override
   public float getLineHeight(long l, float f, Font font) {
      NanoVG.nvgFontSize(l, f);
      float[] fs = new float[1];
      float[] fs2 = new float[1];
      float[] fs3 = new float[1];
      NanoVG.nvgFontFace(l, font.getName());
      NanoVG.nvgTextMetrics(l, fs, fs2, fs3);
      return fs3[0];
   }

   @Override
   public void drawColorCodedText(long l, String str, float f, float f2, int n, float f3, Font font) {
      float f4 = 0.0F;
      int n2 = n;

      for (int i = 0; i < str.length(); i++) {
         String str2 = String.valueOf(str.charAt(i));
         if (str2.equals("§") && i + 1 < str.length()) {
            int n3 = "0123456789abcdefklmnor".indexOf(str.charAt(i + 1));
            if (n3 != -1) {
               switch (n3) {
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
                     n2 = dev.southside.util.color.ColorUtil.withAlphaInt(FormattingColorTable.formattingColors[n3], 255);
                  case 16:
                  case 17:
                  case 18:
                  case 19:
                  case 20:
                  default:
                     break;
                  case 21:
                     n2 = n;
               }

               i++;
               continue;
            }
         }

         float f5 = f + f4;
         long l2 = 55457327068770L;
         float f6 = f5;
         this.drawTextLeft(l, str2, f6, f2, n2, f3, font);
         f4 += this.getTextWidth(l, str2, f3, font);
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
   public void strokeRoundedRectCornersD(long l, double d, double d2, double d3, double d4, double d5, int n) {
      this.strokeLineD(l, d, d2, d + d3, d2 + d5, n);
      this.strokeLineD(l, d, d2, d + d5, d2 + d4, n);
      this.strokeLineD(l, d, d2 + d4 - d5, d + d3, d2 + d4, n);
      this.strokeLineD(l, d + d3 - d5, d2, d + d3, d2 + d4, n);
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
   public void translate(long l, float f, float f2) {
      NanoVG.nvgTranslate(l, f, f2);
   }

   public NanoVGRendererImpl() {
      EventManager.instance.postArray(new NanoVGRendererImpl.RenderFrameStateListener());
   }

   @Override
   public void drawTextCenteredTop(long l, String str, float f, float f2, int n, float f3, Font font) {
      float f4 = 0.0F;
      int n2 = n;

      for (int i = 0; i < str.length(); i++) {
         String str2 = String.valueOf(str.charAt(i));
         if (str2.equals("§") && i + 1 < str.length()) {
            int n3 = "0123456789abcdefklmnor".indexOf(str.charAt(i + 1));
            if (n3 != -1) {
               switch (n3) {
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
                     n2 = dev.southside.util.color.ColorUtil.withAlphaInt(FormattingColorTable.formattingColors[n3], 255);
                  case 16:
                  case 17:
                  case 18:
                  case 19:
                  case 20:
                  default:
                     break;
                  case 21:
                     n2 = n;
               }

               i++;
               continue;
            }
         }

         this.drawTextLeftTop(l, str2, f + f4, f2, n2, f3, font);
         f4 += this.getTextWidth(l, str2, f3, font);
      }
   }

   @Override
   public void setNVGColor(float f, float f2, float f3, float f4, NVGColor nvgColor) {
      nvgColor.r(f);
      nvgColor.g(f2);
      nvgColor.b(f3);
      nvgColor.a(f4);
   }

   @Override
   public void saveState(long l) {
      NanoVG.nvgSave(l);
   }

   @Override
   public void renderEasterEggWatermark(Object[] objs) {
      long l = (Long)objs[0];
      String str = "https://www.youtube.com/watch?v=dQw4w9WgXcQ";
      float f = (Float)objs[3];
      float f2 = (Float)objs[4];
      float f3 = (Float)objs[5];
      Font font = (Font)objs[6];
      RenderContext renderContext = (RenderContext)objs[7];
      this.drawTextLeftTop(l, str, f, f2, -15112193, f3, font);
      float textWidth = this.getTextWidth(l, str, f3, font);
      this.drawRect(l, f, 47859392016180L, f2 + f3 / 2.0F, textWidth, 1.0F, -15112193);
      float f4 = (float)((int)(f - 2.0F));
      float f5 = (float)((int)(f2 - 1.0F));
      float f6 = (float)((int)(textWidth + 4.0F));
      long l2 = 5489892529270L;
      float f7 = (float)((int)(f3 / 2.0F + 3.0F));
      float f8 = f6;
      float f9 = f5;
      float f10 = f4;
      if (renderContext.isHoveredDirect(f10, f9, f8, f7)) {
         HttpUtil.openRickRollLink();
      }
   }

   @Override
   public float getTextBoxHeight(long l, String str, float f, float f2, float f3, Font font) {
      float[] fs = new float[4];
      NanoVG.nvgFontSize(l, f2);
      NanoVG.nvgFontFace(l, font.getName());
      NanoVG.nvgTextLineHeight(l, f3);
      NanoVG.nvgTextBoxBounds(l, 0.0F, 0.0F, f, str, fs);
      return fs[3] - fs[1];
   }

   @Override
   public void drawSvgIconTinted(long l, SvgIcon svgIcon, float f, float f2, float f3, float f4, int n) {
      if (ClickGuiScreen.isOpen()) {
         this.drawSvgIconTinted(l, svgIcon, f, f2, 70588598071547L, f3, f4, n, ClickGuiScreen.getGuiScale());
      } else {
         this.drawSvgIconTinted(l, svgIcon, f, f2, 70588598071547L, f3, f4, n, 1.0F);
      }
   }

   @Override
   public void drawImageTinted(long l, String str, float f, float f2, float f3, float f4, int n, Class clazz) {
      TextureCache textureCache = TextureCache.ge;
      if (textureCache.loadImage(l, str, clazz)) {
         NVGPaint nvgPaint = NVGPaint.calloc();
         int n2 = textureCache.ge(str);
         NanoVG.nvgBeginPath(l);
         NanoVG.nvgImagePattern(l, f, f2, f3, f4, 0.0F, n2, 1.0F, nvgPaint);
         this.fillRectWithPaint(l, f, f2, f3, f4, n, nvgPaint);
         nvgPaint.free();
      }
   }

   @Override
   public void fillEllipse(long l, float f, float f2, float f3, float f4, int n) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgEllipse(l, f, f2, f3, f4);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NanoVG.nvgFill(l);
      nvgColor.free();
   }

   @Override
   public void drawSvgTinted(long l, String str, float f, float f2, float f3, float f4, int n, Class clazz) {
      if (ClickGuiScreen.isOpen()) {
         this.drawSvgTinted(l, str, f, f2, f3, f4, n, ClickGuiScreen.getGuiScale(), clazz);
      } else {
         this.drawSvgTinted(l, str, f, f2, f3, f4, n, 1.0F, clazz);
      }
   }

   @Override
   public void drawNoticeBadge(long l, NoticeType noticeType, float f, float f2, float f3) {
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
      this.fillCircle(l, f4, f5, f3 / 2.0F, n);
      this.fillCircle(l, f4, f5, f3 / 2.0F - f3 / 12.0F, n2);
      float f6 = f3 / 1.75F;
      this.drawSvgIcon(l, svgIcon, f4 - f6 / 2.0F, f5 - f6 / 2.0F, f6, f6);
   }

   @Override
   public void fillRectD(long l, double d, double d2, double d3, double d4, int n) {
      this.drawRect(l, (float)d, 47859392016180L, (float)d2, (float)d3, (float)d4, n);
   }

   @Override
   public void drawRoundedRect(long l, float f, float f2, float f3, long l2, float f4, int n, float f5) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgRoundedRect(l, f, f2, f3, f4, f5);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NanoVG.nvgFill(l);
      nvgColor.free();
   }

   @Override
   public NVGColor getNVGColor(long l, int n) {
      NVGColor nvgColor = NVGColor.calloc();
      NanoVG.nvgRGBA((byte)(n >> 16 & 0xFF), (byte)(n >> 8 & 0xFF), (byte)(n & 0xFF), (byte)(n >> 24 & 0xFF), nvgColor);
      NanoVG.nvgFillColor(l, nvgColor);
      return nvgColor;
   }

   @Override
   public void drawSvgTinted(long l, String str, float f, float f2, float f3, float f4, int n, float f5, Class clazz) {
      float f6 = f3 * f5;
      float f7 = f4 * f5;
      TextureCache textureCache = TextureCache.ge;
      if (textureCache.loadSvg(l, str, f6, f7, clazz)) {
         NVGPaint nvgPaint = NVGPaint.calloc();
         int svgTextureId = textureCache.getSvgTextureId(str, f6, f7);
         NanoVG.nvgBeginPath(l);
         NanoVG.nvgImagePattern(l, f, f2, f3, f4, 0.0F, svgTextureId, 1.0F, nvgPaint);
         this.fillRectWithPaint(l, f, f2, f3, f4, n, nvgPaint);
         nvgPaint.free();
      }
   }

   @Override
   public void drawSvg(long l, String str, float f, float f2, float f3, float f4, Class clazz) {
      if (ClickGuiScreen.isOpen()) {
         this.drawSvgScaled(l, str, f, f2, f3, f4, ClickGuiScreen.getGuiScale(), clazz);
      } else {
         this.drawSvgScaled(l, str, f, f2, f3, f4, 1.0F, clazz);
      }
   }

   @Override
   public void drawImage(long l, PngTexture pngTexture, float f, float f2, float f3, float f4) {
      TextureCache textureCache = TextureCache.ge;
      if (textureCache.loadPngTexture(l, pngTexture)) {
         this.drawImage(l, pngTexture.path, f, f2, f3, f4, pngTexture.getClass());
      }
   }

   @Deprecated
   @Override
   public void drawImage(long l, String str, float f, float f2, float f3, float f4) {
      this.drawImage(l, str, f, f2, f3, f4, IOUtil.class);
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
   public void drawRect(long l, float f, long l2, float f2, float f3, float f4, int n) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgRect(l, f, f2, f3, f4);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NanoVG.nvgFill(l);
      nvgColor.free();
   }

   @Override
   public void drawSvgTinted(long l, String str, float f, float f2, float f3, float f4, int n) {
      this.drawSvgTinted(l, str, f, f2, f3, f4, n, IOUtil.class);
   }

   @Override
   public void resetTransform(long l) {
      NanoVG.nvgResetTransform(l);
   }

   @Override
   public void restoreState(long l) {
      NanoVG.nvgRestore(l);
   }

   @Override
   public float[] getTextBoxBounds(long l, String str, float f, float f2, Font font) {
      float[] fs = new float[4];
      NanoVG.nvgFontSize(l, f2);
      NanoVG.nvgFontFace(l, font.getName());
      NanoVG.nvgTextBoxBounds(l, 0.0F, 0.0F, f, str, fs);
      return fs;
   }

   @Override
   public void drawTextLeftTop(long l, String str, float f, float f2, int n, float f3, Font font) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgFontSize(l, f3);
      NanoVG.nvgFontFace(l, font.getName());
      NanoVG.nvgTextAlign(l, 17);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NanoVG.nvgText(l, f, f2, str);
      nvgColor.free();
   }

   @Override
   public void drawTextBox(long l, String str, float f, float f2, float f3, int n, long l2, float f4, Font font) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgFontSize(l, f4);
      NanoVG.nvgFontFace(l, font.getName());
      NanoVG.nvgTextAlign(l, renderFrame(21207, 663293405846834217L ^ l2));
      NVGColor nvgColor = this.getNVGColor(l, n);
      NanoVG.nvgTextBox(l, f, f2, f3, str);
      nvgColor.free();
   }

   @Override
   public void drawSvgIconScaled(long l, SvgIcon svgIcon, float f, float f2, float f3, float f4, float f5) {
      this.drawSvgScaled(l, svgIcon.path, f, f2, f3, f4, f5, svgIcon.getClass());
   }

   @SneakyThrows
   @Override
   public void drawRoundedGlowShadow(long l, float f, float f2, float f3, float f4, float f5, float f6, float f7, Color color) {
      try (
         NVGPaint nvgPaint = NVGPaint.calloc();
         NVGColor nvgColor = NVGColor.calloc();
         NVGColor nvgColor2 = NVGColor.calloc();
      ) {
         this.setNVGColor(
            (float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, (float)color.getAlpha() / 255.0F, nvgColor
         );
         this.setNVGColor((float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, 0.0F, nvgColor2);
         NanoVG.nvgBoxGradient(l, f - f6, f2 - f6, f3 + 2.0F * f6, f4 + 2.0F * f6, f7 + f6, f5, nvgColor, nvgColor2, nvgPaint);
         NanoVG.nvgBeginPath(l);
         NanoVG.nvgRoundedRect(l, f - f6 - f5, f2 - f6 - f5, f3 + 2.0F * f6 + 2.0F * f5, f4 + 2.0F * f6 + 2.0F * f5, f7 + f6);
         NanoVG.nvgRoundedRect(l, f, f2, f3, f4, f7);
         NanoVG.nvgPathWinding(l, 2);
         NanoVG.nvgFillPaint(l, nvgPaint);
         NanoVG.nvgFill(l);
      }
   }

   static {
      clinit$body();
   }

   @Deprecated
   @Override
   public void drawImageRounded(long l, String str, float f, float f2, float f3, float f4, float f5) {
      this.drawImageRounded(l, str, f, f2, f3, f4, f5, IOUtil.class);
   }

   @Override
   public void fillRoundedRectGradient(
      long l, float f, float f2, float f3, float f4, int n, int n2, float f5, NanoVGRenderer.GradientDirection gradientDirection
   ) {
      NVGPaint nvgPaint = NVGPaint.create();
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgRoundedRect(l, f, f2, f3, f4, f5);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NVGColor nvgColor2 = this.getNVGColor(l, n2);
      float[] gradientLine = NanoVGRenderer.GradientDirection.getGradientLine(f, f2, f3, f4, gradientDirection);
      NanoVG.nvgFillPaint(l, NanoVG.nvgLinearGradient(l, gradientLine[0], gradientLine[1], gradientLine[2], gradientLine[3], nvgColor, nvgColor2, nvgPaint));
      NanoVG.nvgFill(l);
      nvgColor.free();
      nvgColor2.free();
   }

   @Override
   public void setAlpha(long l, float f) {
      float f2 = f;
      if (ClickGuiScreen.instance != null && ClickGuiScreen.instance.isRendering() && f > ClickGuiScreen.instance.currentAlpha) {
         f2 = ClickGuiScreen.instance.currentAlpha;
      }

      this.globalAlpha = f2;
      NanoVG.nvgGlobalAlpha(l, f2);
   }

   @Override
   public void drawSvgIconTinted(long l, SvgIcon svgIcon, float f, float f2, long l2, float f3, float f4, int n, float f5) {
      this.drawSvgTinted(l, svgIcon.path, f, f2, f3, f4, n, f5, svgIcon.getClass());
   }

   @Deprecated
   @Override
   public void drawSvg(long l, String str, float f, float f2, float f3, float f4) {
      this.drawSvg(l, str, f, f2, f3, f4, IOUtil.class);
   }

   @Override
   public void scale(long l, float f, float f2) {
      NanoVG.nvgScale(l, f, f2);
   }

   @Override
   public void strokeLineD(long l, double d, double d2, double d3, double d4, int n) {
      this.fillRectD(l, (double)((float)d), (double)((float)d2), (double)((float)d3) - d, (double)((float)d4) - d2, n);
   }

   @Override
   public void fillRoundedRect(long l, float f, float f2, float f3, float f4, int n, float f5) {
      this.fillRoundedRectVarying(l, f, f2, f3, f4, f5, f5, f5, f5, n);
   }

   @Override
   public void drawRectOutline(long l, float f, float f2, float f3, float f4, float f5, int n) {
      this.strokeLineD(l, (double)f, (double)f2, (double)(f + f3), (double)(f2 + f5), n);
      this.strokeLineD(l, (double)f, (double)f2, (double)(f + f5), (double)(f2 + f4), n);
      this.strokeLineD(l, (double)f, (double)(f2 + f4 - f5), (double)(f + f3), (double)(f2 + f4), n);
      this.strokeLineD(l, (double)(f + f3 - f5), (double)f2, (double)(f + f3), (double)(f2 + f4), n);
   }

   @Override
   public float getWrappedTextBoxWidth(long l, String str, float f, float f2, Font font) {
      float[] fs = new float[4];
      NanoVG.nvgFontSize(l, f2);
      NanoVG.nvgFontFace(l, font.getName());
      NanoVG.nvgTextBoxBounds(l, 0.0F, 0.0F, f, str, fs);
      return fs[2] - fs[0];
   }

   @Override
   public void fillCircle(long l, float f, float f2, float f3, int n) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgCircle(l, f, f2, f3);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NanoVG.nvgFill(l);
      nvgColor.free();
   }

   @Override
   public float getTextBoxWidth(long l, String str, float f, float f2, float f3, Font font) {
      float[] fs = new float[4];
      NanoVG.nvgFontSize(l, f2);
      NanoVG.nvgFontFace(l, font.getName());
      NanoVG.nvgTextLineHeight(l, f3);
      NanoVG.nvgTextBoxBounds(l, 0.0F, 0.0F, f, str, fs);
      return fs[2] - fs[0];
   }

   @Override
   public void fillRectGradient(long l, float f, float f2, float f3, float f4, int n, int n2, NanoVGRenderer.GradientDirection gradientDirection) {
      NVGPaint nvgPaint = NVGPaint.create();
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgRect(l, f, f2, f3, f4);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NVGColor nvgColor2 = this.getNVGColor(l, n2);
      float[] gradientLine = NanoVGRenderer.GradientDirection.getGradientLine(f, f2, f3, f4, gradientDirection);
      NanoVG.nvgFillPaint(l, NanoVG.nvgLinearGradient(l, gradientLine[0], gradientLine[1], gradientLine[2], gradientLine[3], nvgColor, nvgColor2, nvgPaint));
      NanoVG.nvgFillPaint(l, nvgPaint);
      NanoVG.nvgFill(l);
      nvgColor.free();
      nvgColor2.free();
   }

   @Override
   public void drawRoundedOutline(long l, float f, float f2, float f3, long l2, float f4, int n, float f5, float f6) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgRoundedRect(l, f + f6, f2 + f6, f3 - f6, f4 - f6, f5);
      NanoVG.nvgStrokeWidth(l, f6 + 0.5F);
      NanoVG.nvgPathWinding(l, 2);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NanoVG.nvgStrokeColor(l, nvgColor);
      NanoVG.nvgStroke(l);
      nvgColor.free();
   }

   @Override
   public float getGlobalAlpha() {
      return this.globalAlpha;
   }

   @Override
   public void drawTextLeft(long l, String str, float f, float f2, int n, float f3, Font font) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgFontSize(l, f3);
      NanoVG.nvgFontFace(l, font.getName());
      NanoVG.nvgTextAlign(l, 9);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NanoVG.nvgText(l, f, f2, str);
      nvgColor.free();
   }

   @Override
   public void drawColorPickerCircle(long l, float f, float f2, float f3, float f4, int n) {
      this.drawRoundedRect(l, f, f2, f3, 51467338689617L, f4, n, 8.0F);
      NVGPaint nvgPaint = NVGPaint.create();
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgRoundedRect(l, f, f2, f3, f4, 8.0F);
      NVGColor nvgColor = this.getNVGColor(l, -1);
      NVGColor nvgColor2 = this.getNVGColor(l, 0);
      NanoVG.nvgFillPaint(l, NanoVG.nvgLinearGradient(l, f, f2, f + f3, f2, nvgColor, nvgColor2, nvgPaint));
      NanoVG.nvgFill(l);
      nvgColor.free();
      nvgColor2.free();
      NVGPaint nvgPaint2 = NVGPaint.create();
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgRoundedRect(l, f, f2, f3, f4, 8.0F);
      NVGColor nvgColor3 = this.getNVGColor(l, 0);
      NVGColor nvgColor4 = this.getNVGColor(l, -16777216);
      NanoVG.nvgFillPaint(l, NanoVG.nvgLinearGradient(l, f, f2, f, f2 + f4, nvgColor3, nvgColor4, nvgPaint2));
      NanoVG.nvgFill(l);
      nvgColor3.free();
      nvgColor4.free();
   }

   @Override
   public void drawText(long l, String str, float f, float f2, float f3, int n, float f4, float f5, Font font) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgFontSize(l, f4);
      NanoVG.nvgFontFace(l, font.getName());
      NanoVG.nvgTextLineHeight(l, f5);
      NanoVG.nvgTextAlign(l, 17);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NanoVG.nvgTextBox(l, f, f2, f3, str);
      nvgColor.free();
   }

   @Override
   public void beginFrame(long l, boolean flag, LongConsumer longConsumer) {
      this.beginFrame(flag, longConsumer);
   }

   public void fillRectWithPaint(long l, float f, float f2, float f3, float f4, int n, NVGPaint nvgPaint) {
      NanoVG.nvgRGBA((byte)(n >> 16 & 0xFF), (byte)(n >> 8 & 0xFF), (byte)(n & 0xFF), (byte)(n >> 24 & 0xFF), nvgPaint.innerColor());
      NanoVG.nvgRect(l, f, f2, f3, f4);
      NanoVG.nvgFillPaint(l, nvgPaint);
      NanoVG.nvgFill(l);
   }

   @Override
   public void drawRoundedRectVarying(long l, float f, float f2, float f3, float f4, int n, float f5, float f6, float f7, float f8) {
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgRoundedRectVarying(l, f, f2, f3, f4, f5, f6, f7, f8);
      NVGColor nvgColor = this.getNVGColor(l, n);
      NanoVG.nvgFill(l);
      nvgColor.free();
   }

   @SneakyThrows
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
      Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
      SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
      byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
      int n = 1;
      byte[] bs2 = bs;
      SecretKeyFactory secretKeyFactory = instance2;
      byte b = 2;

      Cipher cipher;
      for (cipher = instance; n < 8; cipher = cipher) {
         bs2[n] = (byte)((int)(99228135432925L << n * 8 >>> 56));
         n++;
         bs2 = bs2;
         secretKeyFactory = secretKeyFactory;
         b = b;
      }

      cipher.init(b, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
      long[] ls = new long[2];
      int n2 = 0;
      String str = "·\u000eÒPJOcÙ¦&sÐ;@\u0083\u0004";
      int n3 = str.length();
      byte b2 = 0;

      do {
         int n4 = b2;
         b2 += 8;
         byte[] bytes = str.substring(n4, b2).getBytes("ISO-8859-1");
         n4 = n2++;
         long l = ((long)bytes[0] & 255L) << 56
            | ((long)bytes[1] & 255L) << 48
            | ((long)bytes[2] & 255L) << 40
            | ((long)bytes[3] & 255L) << 32
            | ((long)bytes[4] & 255L) << 24
            | ((long)bytes[5] & 255L) << 16
            | ((long)bytes[6] & 255L) << 8
            | (long)bytes[7] & 255L;
         byte b3 = -1;
         long l2 = l;
         int n5 = n4;
         byte[] bs3 = instance.doFinal(
            new byte[]{
               (byte)((int)(l2 >>> 56)),
               (byte)((int)(l2 >>> 48)),
               (byte)((int)(l2 >>> 40)),
               (byte)((int)(l2 >>> 32)),
               (byte)((int)(l2 >>> 24)),
               (byte)((int)(l2 >>> 16)),
               (byte)((int)(l2 >>> 8)),
               (byte)((int)l2)
            }
         );
         long l3 = ((long)bs3[0] & 255L) << 56
            | ((long)bs3[1] & 255L) << 48
            | ((long)bs3[2] & 255L) << 40
            | ((long)bs3[3] & 255L) << 32
            | ((long)bs3[4] & 255L) << 24
            | ((long)bs3[5] & 255L) << 16
            | ((long)bs3[6] & 255L) << 8
            | (long)bs3[7] & 255L;
         ls[n5] = l3;
      } while (b2 < n3);

      LONG_VALUE_ARRAY2 = ls;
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
