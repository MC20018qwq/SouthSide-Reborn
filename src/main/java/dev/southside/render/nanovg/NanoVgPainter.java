package dev.southside.render.nanovg;

import java.awt.Color;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;

public class NanoVgPainter {
   public static void translate(float f, float f2) {
      NanoVG.nvgSave(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgTranslate(NanoVgCleanup.nvgContextHandle, f, f2);
   }

   public static void saveAndScissor(float f, float f2, float f3, float f4) {
      NanoVG.nvgSave(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgScissor(NanoVgCleanup.nvgContextHandle, f, f2, f3, f4);
   }

   public static void strokePolyline(float[] fs, int n, float f) {
      if (fs.length < 4) {
         throw new IllegalArgumentException("At least two points are required to render a line.");
      } else {
         NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
         setStrokeColor(new Color(n));
         NanoVG.nvgStrokeWidth(NanoVgCleanup.nvgContextHandle, f);
         NanoVG.nvgMoveTo(NanoVgCleanup.nvgContextHandle, fs[0], fs[1]);

         for (byte b = 2; b < fs.length; b += 2) {
            NanoVG.nvgLineTo(NanoVgCleanup.nvgContextHandle, fs[b], fs[b + 1]);
         }

         NanoVG.nvgStroke(NanoVgCleanup.nvgContextHandle);
      }
   }

   public static void rotate(float f, float f2, float f3) {
      NanoVG.nvgSave(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgTranslate(NanoVgCleanup.nvgContextHandle, f, f2);
      NanoVG.nvgRotate(NanoVgCleanup.nvgContextHandle, NanoVG.nvgDegToRad(f3));
      NanoVG.nvgTranslate(NanoVgCleanup.nvgContextHandle, -f, -f2);
   }

   public static void fillLinearGradientRect(float f, float f2, float f3, float f4, Color color, Color color2) {
      float f5 = f + f3;
      float f6 = f2 + f4;
      float f7 = f5;
      NVGPaint nvgPaint = NVGPaint.calloc();
      long nvgContextHandle = NanoVgCleanup.nvgContextHandle;
      NVGColor nvgColor = NVGColor.calloc();
      nvgColor.r((float)color2.getRed() / 255.0F).g((float)color2.getGreen() / 255.0F).b((float)color2.getBlue() / 255.0F).a((float)color2.getAlpha() / 255.0F);
      NVGColor nvgColor2 = NVGColor.calloc();
      nvgColor2.r((float)color.getRed() / 255.0F).g((float)color.getGreen() / 255.0F).b((float)color.getBlue() / 255.0F).a((float)color.getAlpha() / 255.0F);
      NanoVG.nvgLinearGradient(nvgContextHandle, f, f2, f7, f6, nvgColor, nvgColor2, nvgPaint);
      NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgRect(NanoVgCleanup.nvgContextHandle, f, f2, f3, f4);
      NanoVG.nvgFillPaint(NanoVgCleanup.nvgContextHandle, nvgPaint);
      NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
   }

   public static void fillRing(float f, float f2, float f3, float f4, Color color) {
      if (!(f4 <= 0.0F) && !(f3 <= f4)) {
         NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
         NanoVG.nvgArc(NanoVgCleanup.nvgContextHandle, f, f2, f3, 0.0F, (float) (Math.PI * 2), 2);
         NanoVG.nvgArc(NanoVgCleanup.nvgContextHandle, f, f2, f4, 0.0F, (float) (Math.PI * 2), 1);
         NVGColor nvgColor = NVGColor.calloc();
         nvgColor.r((float)color.getRed() / 255.0F).g((float)color.getGreen() / 255.0F).b((float)color.getBlue() / 255.0F).a((float)color.getAlpha() / 255.0F);
         NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
         nvgColor.free();
         NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
         closePath();
      }
   }

   public static void scaleX(float f, float f2, float f3) {
      NanoVG.nvgSave(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgTranslate(NanoVgCleanup.nvgContextHandle, f, f2);
      NanoVG.nvgScale(NanoVgCleanup.nvgContextHandle, f3, 1.0F);
      NanoVG.nvgTranslate(NanoVgCleanup.nvgContextHandle, -f, -f2);
   }

   public static void restore1() {
      NanoVG.nvgRestore(NanoVgCleanup.nvgContextHandle);
   }

   public static void fillRoundedRectVarying(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, Color color) {
      NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgRoundedRectVarying(NanoVgCleanup.nvgContextHandle, f, f2, f3, f4, f5, f6, f7, f8);
      NVGColor nvgColor = NVGColor.calloc();
      nvgColor.r((float)color.getRed() / 255.0F).g((float)color.getGreen() / 255.0F).b((float)color.getBlue() / 255.0F).a((float)color.getAlpha() / 255.0F);
      NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
      nvgColor.free();
      NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
   }

   public static void fillRect(float f, float f2, float f3, float f4, Color color) {
      NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgRect(NanoVgCleanup.nvgContextHandle, f, f2, f3, f4);
      NVGColor nvgColor = NVGColor.calloc();
      nvgColor.r((float)color.getRed() / 255.0F).g((float)color.getGreen() / 255.0F).b((float)color.getBlue() / 255.0F).a((float)color.getAlpha() / 255.0F);
      NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
      nvgColor.free();
      NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
   }

   public static void restore2() {
      NanoVG.nvgRestore(NanoVgCleanup.nvgContextHandle);
   }

   public static void fillLinearGradientRoundedRect(float f, float f2, float f3, float f4, float f5, Color color, Color color2) {
      float f6 = f + f3;
      float f7 = f2 + f4;
      float f8 = f6;
      NVGPaint nvgPaint = NVGPaint.calloc();
      long nvgContextHandle = NanoVgCleanup.nvgContextHandle;
      NVGColor nvgColor = NVGColor.calloc();
      nvgColor.r((float)color2.getRed() / 255.0F).g((float)color2.getGreen() / 255.0F).b((float)color2.getBlue() / 255.0F).a((float)color2.getAlpha() / 255.0F);
      NVGColor nvgColor2 = NVGColor.calloc();
      nvgColor2.r((float)color.getRed() / 255.0F).g((float)color.getGreen() / 255.0F).b((float)color.getBlue() / 255.0F).a((float)color.getAlpha() / 255.0F);
      NanoVG.nvgLinearGradient(nvgContextHandle, f, f2, f8, f7, nvgColor, nvgColor2, nvgPaint);
      NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgRoundedRect(NanoVgCleanup.nvgContextHandle, f, f2, f3, f4, f5);
      NanoVG.nvgFillPaint(NanoVgCleanup.nvgContextHandle, nvgPaint);
      NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
   }

   public static void restore() {
      NanoVG.nvgRestore(NanoVgCleanup.nvgContextHandle);
   }

   public static void fillAndStrokeRoundedRect(float f, float f2, float f3, float f4, float f5, float f6, Color color, Color color2) {
      NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgRoundedRect(NanoVgCleanup.nvgContextHandle, f, f2, f3, f4, f5);
      NVGColor nvgColor = NVGColor.calloc();
      nvgColor.r((float)color.getRed() / 255.0F).g((float)color.getGreen() / 255.0F).b((float)color.getBlue() / 255.0F).a((float)color.getAlpha() / 255.0F);
      NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
      nvgColor.free();
      NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
      closePath();
      setStrokeColor(color2);
      NanoVG.nvgStrokeWidth(NanoVgCleanup.nvgContextHandle, f6);
      NanoVG.nvgStroke(NanoVgCleanup.nvgContextHandle);
   }

   public static void setStrokeColor(Color color) {
      NVGColor nvgColor = NVGColor.calloc();
      nvgColor.r((float)color.getRed() / 255.0F).g((float)color.getGreen() / 255.0F).b((float)color.getBlue() / 255.0F).a((float)color.getAlpha() / 255.0F);
      NanoVG.nvgStrokeColor(NanoVgCleanup.nvgContextHandle, nvgColor);
      nvgColor.free();
   }

   public static void restore3() {
      NanoVG.nvgRestore(NanoVgCleanup.nvgContextHandle);
   }

   public static void closePath() {
      NanoVG.nvgClosePath(NanoVgCleanup.nvgContextHandle);
   }

   public static void fillCircle(float f, float f2, float f3, Color color) {
      NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgCircle(NanoVgCleanup.nvgContextHandle, f, f2, f3);
      NVGColor nvgColor = NVGColor.calloc();
      nvgColor.r((float)color.getRed() / 255.0F).g((float)color.getGreen() / 255.0F).b((float)color.getBlue() / 255.0F).a((float)color.getAlpha() / 255.0F);
      NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
      nvgColor.free();
      NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
   }

   public static void scale(float f, float f2, float f3) {
      NanoVG.nvgSave(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgTranslate(NanoVgCleanup.nvgContextHandle, f, f2);
      NanoVG.nvgScale(NanoVgCleanup.nvgContextHandle, f3, f3);
      NanoVG.nvgTranslate(NanoVgCleanup.nvgContextHandle, -f, -f2);
   }
}
