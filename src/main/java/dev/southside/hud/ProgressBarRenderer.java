package dev.southside.hud;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.render.FontManager;
import dev.southside.render.FontRenderer2;
import dev.southside.render.nanovg.NanoVgCleanup;
import dev.southside.render.nanovg.NanoVgPainter;
import dev.southside.setting.ModeSetting;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.render.GlStateStack;
import dev.southside.util.render.GlStateStackEntry;
import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL45;

public class ProgressBarRenderer implements MinecraftInstance {
   public static final float FLOAT_VALUE = 200.0F;
   public static final float FLOAT_VALUE2 = 0.0F;
   public static final float FLOAT_VALUE3 = 4.0F;
   public static final float FLOAT_VALUE4 = 0.0F;
   public static final float FLOAT_VALUE5 = 10.0F;
   public static final float FLOAT_VALUE6 = 13.0F;
   public static final float FLOAT_VALUE7 = 11.0F;
   public static final float FLOAT_VALUE8 = 20.0F;
   public static final float FLOAT_VALUE9 = 8.0F;
   public static final float FLOAT_VALUE10 = 28.0F;
   public static final Color color = new Color(0, 0, 0, 180);
   public static final Color trackColor = new Color(255, 255, 255, 30);
   public static final Color fillColor = new Color(255, 255, 255, 220);
   public static final Color labelColor = new Color(255, 255, 255, 240);
   public static final Color percentColor = new Color(180, 180, 180);
   public static final int INT_VALUE = 120;
   public static final int INT_VALUE2 = 2;
   public static final int INT_VALUE3 = 20;
   public final LinkedHashMap<Long, ProgressBarRenderer.ProgressTask> linkedHashMap = new LinkedHashMap<>();
   public long nextTaskId = 0L;
   public final AnimatedFloat listHeightAnimation = new AnimatedFloat(4.0F, 0.0F);
   public final AnimatedFloat globalAlphaAnimation = new AnimatedFloat(5.0F, 0.0F);
   public boolean hadActiveTasks = false;

   public synchronized void pruneExpired() {
      if (!this.linkedHashMap.isEmpty()) {
         long l = System.currentTimeMillis();
         this.linkedHashMap.values().removeIf(var2 -> createTask(l, var2));
      }
   }

   public synchronized void pruneExpired(long l) {
      this.linkedHashMap.remove(Long.valueOf(l));
   }

   public static boolean createTask(long l, ProgressBarRenderer.ProgressTask progressTask) {
      boolean flag;
      if (progressTask.finishTime > 0L && l - progressTask.finishTime >= 1200L) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public synchronized void clearAll() {
      this.linkedHashMap.clear();
   }

   public void createTask(ProgressBarRenderer.ProgressRenderEntry progressRenderEntry, float f, float f2, float f3) {
      FontRenderer2 defaultFont = FontManager.defaultFont;
      float f4;
      if (progressRenderEntry.totalSteps <= 0) {
         f4 = 0.0F;
      } else {
         f4 = (float)progressRenderEntry.currentStep / (float)progressRenderEntry.totalSteps;
      }

      float f5 = MathHelper.clamp(f4, 0.0F, 1.0F);
      int n = (int)(f5 * 100.0F);
      float f6 = f + 10.0F;
      float f7 = 180.0F;
      if (progressRenderEntry.hasLabel) {
         defaultFont.drawTextLeftAligned(progressRenderEntry.label, f6, f2, 13.0F, createTask(labelColor, f3));
      }

      String str = n + "%";
      float textWidth = defaultFont.getTextWidth(str, 11.0F);
      Color color;
      if (n >= 100) {
         color = Color.WHITE;
      } else {
         color = percentColor;
      }

      defaultFont.drawTextLeftAligned(str, f6 + f7 - textWidth, f2 + 1.0F, 11.0F, createTask(color, f3));
      float f8 = f2 + 20.0F - 4.0F;
      Color color2 = createTask(trackColor, f3);
      float f9 = 0.0F;
      float f10 = 4.0F;
      NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgRoundedRect(NanoVgCleanup.nvgContextHandle, f6, f8, f7, f10, f9);
      NVGColor nvgColor = NVGColor.calloc();
      nvgColor.r((float)color2.getRed() / 255.0F).g((float)color2.getGreen() / 255.0F).b((float)color2.getBlue() / 255.0F).a((float)color2.getAlpha() / 255.0F);
      NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
      nvgColor.free();
      NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
      NanoVgPainter.closePath();
      float f11 = f7 * f5;
      if (f11 > 0.5F) {
         color2 = createTask(fillColor, f3);
         f9 = 0.0F;
         f10 = 4.0F;
         NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
         NanoVG.nvgRoundedRect(NanoVgCleanup.nvgContextHandle, f6, f8, f11, f10, f9);
         nvgColor = NVGColor.calloc();
         nvgColor.r((float)color2.getRed() / 255.0F).g((float)color2.getGreen() / 255.0F).b((float)color2.getBlue() / 255.0F).a((float)color2.getAlpha() / 255.0F);
         NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
         nvgColor.free();
         NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
         NanoVgPainter.closePath();
      }
   }

   public synchronized ProgressBarRenderer.NotificationHandle createTask(int n, @Nullable String str) {
      this.nextTaskId++;
      ProgressBarRenderer.ProgressTask progressTask = new ProgressBarRenderer.ProgressTask(this.nextTaskId, Math.max(1, n), str);
      this.linkedHashMap.put(Long.valueOf(progressTask.id), progressTask);
      return new ProgressBarRenderer.NotificationHandle(progressTask.id);
   }

   public static Color createTask(Color color, float f) {
      int n = MathHelper.clamp((int)((float)color.getAlpha() * f), 0, 255);
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), n);
   }

   public ProgressBarRenderer.NotificationHandle createTask(int n) {
      return this.createTask(n, (String)null);
   }

   public synchronized List<ProgressBarRenderer.ProgressRenderEntry> createTask() {
      this.pruneExpired();
      ArrayList<ProgressBarRenderer.ProgressRenderEntry> progressRenderEntries = new ArrayList<>();
      int n = 0;
      long l = System.currentTimeMillis();

      for (ProgressBarRenderer.ProgressTask progressTask : this.linkedHashMap.values()) {
         float f = 1.0F;
         long createdTime = l - progressTask.createdTime;
         if (createdTime < 300L) {
            f = MathHelper.clamp((float)createdTime / 300.0F, 0.0F, 1.0F);
         }

         if (progressTask.finishTime > 0L) {
            long finishTime = l - progressTask.finishTime;
            if (finishTime > 800L) {
               f = MathHelper.clamp(1.0F - (float)(finishTime - 800L) / 400.0F, 0.0F, 1.0F);
            }
         }

         progressRenderEntries.add(
            new ProgressBarRenderer.ProgressRenderEntry(progressTask.id, progressTask.totalSteps, progressTask.currentStep, progressTask.label, progressTask.text, progressTask.hasLabel, n, f)
         );
         n++;
      }

      return progressRenderEntries;
   }

   public static int createTask(int n, float f) {
      int n2 = MathHelper.clamp((int)((float)(n >> 24 & 0xFF) * f), 0, 255);
      return n2 << 24 | n & 16777215;
   }

   public synchronized void incrementTask(long l) {
      ProgressBarRenderer.ProgressTask progressTask = this.linkedHashMap.get(l);
      if (progressTask != null) {
         this.createTask(l, progressTask.currentStep + 1);
      }
   }

   public synchronized boolean hasActiveTasks() {
      this.pruneExpired();
      boolean flag;
      if (!this.linkedHashMap.isEmpty()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void createTask(DrawContext drawContext, float f, int n, int n2, int n3, float f2) {
      int n4 = (int)Math.ceil((double)((float)n3 * f));
      int n5 = createTask(1627389951, f2);
      int n6 = createTask(-11552513, f2);
      drawContext.fill(n - 1, n2 - 1, n + n3 + 1, n2, n5);
      drawContext.fill(n - 1, n2 + 2, n + n3 + 1, n2 + 2 + 1, n5);
      drawContext.fill(n - 1, n2, n, n2 + 2, n5);
      drawContext.fill(n + n3, n2, n + n3 + 1, n2 + 2, n5);
      if (n4 > 0) {
         drawContext.fill(n, n2, n + n4, n2 + 2, n6);
      }
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      List<ProgressBarRenderer.ProgressRenderEntry> progressRenderEntries = this.createTask();
      boolean flag;
      if (!progressRenderEntries.isEmpty()) {
         flag = true;
      } else {
         flag = false;
      }

      if (flag && !this.hadActiveTasks) {
         this.globalAlphaAnimation.setTarget(1.0F);
      } else if (!flag && this.hadActiveTasks) {
         this.globalAlphaAnimation.setTarget(0.0F);
      }

      this.hadActiveTasks = flag;
      float globalAlphaAnimation = this.globalAlphaAnimation.getValue();
      if (!(globalAlphaAnimation <= 0.01F) || flag) {
         ModeSetting progressBarStyle = ClientSettings.progressBarStyle;
         (new Object[1])[0] = "Classic";
         ModeSetting modeSetting = progressBarStyle;
         String str = "Classic";
         if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            this.createTask(gameRendererRenderEvent.getDrawContext(), progressRenderEntries, globalAlphaAnimation);
         } else {
            this.createTask(progressRenderEntries, globalAlphaAnimation);
         }
      }
   }

   public synchronized void createTask(long l, int n) {
      ProgressBarRenderer.ProgressTask progressTask = this.linkedHashMap.get(l);
      if (progressTask != null) {
         progressTask.currentStep = MathHelper.clamp(n, 0, progressTask.totalSteps);
         if (progressTask.currentStep >= progressTask.totalSteps) {
            progressTask.finishTime = System.currentTimeMillis();
         } else {
            progressTask.finishTime = -1L;
         }
      }
   }

   public void createTask(DrawContext drawContext, List<ProgressBarRenderer.ProgressRenderEntry> progressRenderEntries, float f) {
      TextRenderer textRenderer = client.textRenderer;
      int scaledWidth = client.getWindow().getScaledWidth();
      int scaledHeight = client.getWindow().getScaledHeight();

      for (ProgressBarRenderer.ProgressRenderEntry progressRenderEntry : progressRenderEntries) {
         float alpha = f * progressRenderEntry.alpha;
         if (!(alpha <= 0.01F)) {
            byte b;
            int n;
            if (!progressRenderEntry.hasLabel) {
               byte b2 = 120;
               n = 0;
               b = b2;
            } else {
               n = textRenderer.getWidth(progressRenderEntry.text);
               b = 120;
            }

            int n2 = Math.max(b, n);
            int n3 = (scaledWidth - n2) / 2;
            int n4 = scaledHeight / 2 + ClientSettings.progressBarOffset.getValue().intValue() + progressRenderEntry.index * 20;
            float f2;
            if (progressRenderEntry.totalSteps <= 0) {
               f2 = 0.0F;
            } else {
               f2 = (float)progressRenderEntry.currentStep / (float)progressRenderEntry.totalSteps;
            }

            float f3 = MathHelper.clamp(f2, 0.0F, 1.0F);
            String str = (int)(f3 * 100.0F) + "%";
            int width = textRenderer.getWidth(str);
            int n5 = n4 - 12;
            if (progressRenderEntry.hasLabel) {
               drawContext.drawText(textRenderer, progressRenderEntry.text, n3, n5, createTask(-1, alpha), false);
            }

            drawContext.drawText(textRenderer, Text.literal(str), n3 + n2 - width, n5, createTask(-3355444, alpha), false);
            this.createTask(drawContext, f3, n3, n4, n2, alpha);
         }
      }
   }

   public void createTask(List<ProgressBarRenderer.ProgressRenderEntry> progressRenderEntries, float f) {
      int scaledWidth = client.getWindow().getScaledWidth();
      int scaledHeight = client.getWindow().getScaledHeight();
      int n = progressRenderEntries.size();
      float f2;
      if (n > 0) {
         f2 = 10.0F + (float)n * 20.0F + (float)(n - 1) * 8.0F + 10.0F;
      } else {
         f2 = 0.0F;
      }

      this.listHeightAnimation.setTarget(f2);
      float listHeightAnimation = this.listHeightAnimation.getValue();
      if (!(listHeightAnimation < 1.0F)) {
         float f3 = ((float)scaledWidth - 200.0F) / 2.0F;
         float f4 = ClientSettings.progressBarOffset.getValue().floatValue();
         float f5 = (float)scaledHeight / 2.0F + f4;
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
         NanoVG.nvgBeginFrame(
            NanoVgCleanup.nvgContextHandle,
            (float)MinecraftClient.getInstance().getWindow().getWidth(),
            (float)MinecraftClient.getInstance().getWindow().getHeight(),
            1.0F
         );
         NanoVgPainter.scale(0.0F, 0.0F, (float)MinecraftClient.getInstance().getWindow().getScaleFactor());
         float f6 = (1.0F - f) * 8.0F;
         f5 += f6;
         int n2 = (int)(40.0F * f);
         float f7 = 0.0F;
         int n3 = n2;
         float f8 = 8.0F;
         float f9 = 200.0F;
         NVGPaint nvgPaint = NVGPaint.calloc();
         long nvgContextHandle = NanoVgCleanup.nvgContextHandle;
         Color color2 = new Color(0, 0, 0, n3);
         NVGColor nvgColor = NVGColor.calloc();
         nvgColor.r((float)color2.getRed() / 255.0F).g((float)color2.getGreen() / 255.0F).b((float)color2.getBlue() / 255.0F).a((float)color2.getAlpha() / 255.0F);
         color2 = new Color(0, 0, 0, 0);
         NVGColor nvgColor2 = NVGColor.calloc();
         nvgColor2.r((float)color2.getRed() / 255.0F).g((float)color2.getGreen() / 255.0F).b((float)color2.getBlue() / 255.0F).a((float)color2.getAlpha() / 255.0F);
         NanoVG.nvgBoxGradient(nvgContextHandle, f3, f5, f9, listHeightAnimation, f7, f8, nvgColor, nvgColor2, nvgPaint);
         NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
         NanoVG.nvgRect(NanoVgCleanup.nvgContextHandle, f3 - f8, f5 - f8, f9 + f8 * 2.0F, listHeightAnimation + f8 * 2.0F);
         NanoVG.nvgRoundedRect(NanoVgCleanup.nvgContextHandle, f3, f5, f9, listHeightAnimation, f7);
         NanoVG.nvgPathWinding(NanoVgCleanup.nvgContextHandle, 2);
         NanoVG.nvgFillPaint(NanoVgCleanup.nvgContextHandle, nvgPaint);
         NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
         nvgPaint.free();
         Color color3 = createTask(color, f);
         f8 = 0.0F;
         f9 = 200.0F;
         NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
         NanoVG.nvgRoundedRect(NanoVgCleanup.nvgContextHandle, f3, f5, f9, listHeightAnimation, f8);
         NVGColor nvgColor3 = NVGColor.calloc();
         nvgColor3.r((float)color3.getRed() / 255.0F).g((float)color3.getGreen() / 255.0F).b((float)color3.getBlue() / 255.0F).a((float)color3.getAlpha() / 255.0F);
         NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor3);
         nvgColor3.free();
         NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
         NanoVgPainter.closePath();

         for (ProgressBarRenderer.ProgressRenderEntry progressRenderEntry : progressRenderEntries) {
            float alpha = f * progressRenderEntry.alpha;
            if (!(alpha <= 0.01F)) {
               float f10 = f5 + 10.0F + (float)progressRenderEntry.index * 28.0F;
               this.createTask(progressRenderEntry, f3, f10, alpha);
            }
         }

         NanoVgPainter.restore();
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
   }

   public synchronized void createTask(long l) {
      ProgressBarRenderer.ProgressTask progressTask = this.linkedHashMap.get(l);
      if (progressTask != null) {
         progressTask.currentStep = progressTask.totalSteps;
         progressTask.finishTime = System.currentTimeMillis();
      }
   }

   public synchronized boolean isTaskTracked(long l) {
      this.pruneExpired();
      return this.linkedHashMap.containsKey(Long.valueOf(l));
   }

   public final class NotificationHandle {
      public final long id;

      public void increment() {
         this.byi$k();
      }

      public void byi$k() {
         ProgressBarRenderer.this.incrementTask(this.id);
      }

      public void setProgress(int n) {
         ProgressBarRenderer.this.createTask(this.id, n);
      }

      public void complete() {
         ProgressBarRenderer.this.createTask(this.id);
      }

      public boolean isActive() {
         return ProgressBarRenderer.this.isTaskTracked(this.id);
      }

      public void dismiss() {
         ProgressBarRenderer.this.pruneExpired(this.id);
      }

      private NotificationHandle(long l) {
         this.id = l;
      }
   }

   public static record ProgressRenderEntry(long id, int totalSteps, int currentStep, String label, Text text, boolean hasLabel, int index, float alpha) {

      public long getId() {
         return this.id;
      }

      public int getCurrentStep() {
         return this.currentStep;
      }

      public int getIndex() {
         return this.index;
      }

      public Text getText() {
         return this.text;
      }

      public float getAlpha() {
         return this.alpha;
      }

      public String getLabel() {
         return this.label;
      }

      public int getTotalSteps() {
         return this.totalSteps;
      }
   }

   public static final class ProgressTask {
      public final long id;
      public final int totalSteps;
      public int currentStep;
      public final String label;
      public final Text text;
      public final boolean hasLabel;
      public final long createdTime;
      public long finishTime;

      ProgressTask(long l, int n, @Nullable String str) {
         this.id = l;
         this.totalSteps = n;
         this.currentStep = 0;
         this.createdTime = System.currentTimeMillis();
         this.finishTime = -1L;
         if (str != null && !str.isBlank()) {
            this.label = str.trim();
            this.text = Text.literal(this.label);
            this.hasLabel = true;
         } else {
            this.label = "";
            this.text = Text.empty();
            this.hasLabel = false;
         }
      }
   }
}
