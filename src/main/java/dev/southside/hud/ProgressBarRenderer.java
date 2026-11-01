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
   public static final Color backgroundColor = new Color(0, 0, 0, 180);
   public static final Color trackColor = new Color(255, 255, 255, 30);
   public static final Color fillColor = new Color(255, 255, 255, 220);
   public static final Color labelColor = new Color(255, 255, 255, 240);
   public static final Color percentColor = new Color(180, 180, 180);
   public static final int INT_VALUE = 120;
   public static final int INT_VALUE2 = 2;
   public static final int INT_VALUE3 = 20;
   public final LinkedHashMap<Long, ProgressBarRenderer.ProgressTask> tasks = new LinkedHashMap<>();
   public long nextTaskId = 0L;
   public final AnimatedFloat listHeightAnimation = new AnimatedFloat(4.0F, 0.0F);
   public final AnimatedFloat globalAlphaAnimation = new AnimatedFloat(5.0F, 0.0F);
   public boolean hadActiveTasks = false;

   public synchronized void pruneExpired() {
      if (!this.tasks.isEmpty()) {
         long nowMillis = System.currentTimeMillis();
         this.tasks.values().removeIf(task -> isExpired(nowMillis, task));
      }
   }

   public synchronized void dismissTask(long taskId) {
      this.tasks.remove(Long.valueOf(taskId));
   }

   public static boolean isExpired(long nowMillis, ProgressBarRenderer.ProgressTask task) {
      return task.finishTime > 0L && nowMillis - task.finishTime >= 1200L;
   }

   public synchronized void clearAll() {
      this.tasks.clear();
   }

   public void drawModernEntry(ProgressBarRenderer.ProgressRenderEntry entry, float x, float y, float alpha) {
      FontRenderer2 defaultFont = FontManager.defaultFont;
      float progress = entry.totalSteps <= 0 ? 0.0F : (float)entry.currentStep / (float)entry.totalSteps;

      float clampedProgress = MathHelper.clamp(progress, 0.0F, 1.0F);
      int percentage = (int)(clampedProgress * 100.0F);
      float contentX = x + 10.0F;
      float barWidth = 180.0F;
      if (entry.hasLabel) {
         defaultFont.drawTextLeftAligned(entry.label, contentX, y, 13.0F, multiplyAlpha(labelColor, alpha));
      }

      String percentageText = percentage + "%";
      float percentageWidth = defaultFont.getTextWidth(percentageText, 11.0F);
      Color percentageColor = percentage >= 100 ? Color.WHITE : percentColor;

      defaultFont.drawTextLeftAligned(percentageText, contentX + barWidth - percentageWidth, y + 1.0F, 11.0F, multiplyAlpha(percentageColor, alpha));
      float barY = y + 20.0F - 4.0F;
      Color barColor = multiplyAlpha(trackColor, alpha);
      float cornerRadius = 0.0F;
      float barHeight = 4.0F;
      NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
      NanoVG.nvgRoundedRect(NanoVgCleanup.nvgContextHandle, contentX, barY, barWidth, barHeight, cornerRadius);
      NVGColor nvgColor = NVGColor.calloc();
      nvgColor.r((float)barColor.getRed() / 255.0F).g((float)barColor.getGreen() / 255.0F).b((float)barColor.getBlue() / 255.0F).a((float)barColor.getAlpha() / 255.0F);
      NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
      nvgColor.free();
      NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
      NanoVgPainter.closePath();
      float fillWidth = barWidth * clampedProgress;
      if (fillWidth > 0.5F) {
         barColor = multiplyAlpha(fillColor, alpha);
         cornerRadius = 0.0F;
         barHeight = 4.0F;
         NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
         NanoVG.nvgRoundedRect(NanoVgCleanup.nvgContextHandle, contentX, barY, fillWidth, barHeight, cornerRadius);
         nvgColor = NVGColor.calloc();
         nvgColor.r((float)barColor.getRed() / 255.0F).g((float)barColor.getGreen() / 255.0F).b((float)barColor.getBlue() / 255.0F).a((float)barColor.getAlpha() / 255.0F);
         NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
         nvgColor.free();
         NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
         NanoVgPainter.closePath();
      }
   }

   public synchronized ProgressBarRenderer.NotificationHandle createTask(int totalSteps, @Nullable String label) {
      this.nextTaskId++;
      ProgressBarRenderer.ProgressTask task = new ProgressBarRenderer.ProgressTask(this.nextTaskId, Math.max(1, totalSteps), label);
      this.tasks.put(Long.valueOf(task.id), task);
      return new ProgressBarRenderer.NotificationHandle(task.id);
   }

   public static Color multiplyAlpha(Color color, float alphaMultiplier) {
      int alpha = MathHelper.clamp((int)((float)color.getAlpha() * alphaMultiplier), 0, 255);
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
   }

   public ProgressBarRenderer.NotificationHandle createTask(int totalSteps) {
      return this.createTask(totalSteps, (String)null);
   }

   public synchronized List<ProgressBarRenderer.ProgressRenderEntry> collectRenderEntries() {
      this.pruneExpired();
      ArrayList<ProgressBarRenderer.ProgressRenderEntry> entries = new ArrayList<>();
      int index = 0;
      long nowMillis = System.currentTimeMillis();

      for (ProgressBarRenderer.ProgressTask task : this.tasks.values()) {
         float alpha = 1.0F;
         long timeSinceCreated = nowMillis - task.createdTime;
         if (timeSinceCreated < 300L) {
            alpha = MathHelper.clamp((float)timeSinceCreated / 300.0F, 0.0F, 1.0F);
         }

         if (task.finishTime > 0L) {
            long timeSinceFinished = nowMillis - task.finishTime;
            if (timeSinceFinished > 800L) {
               alpha = MathHelper.clamp(1.0F - (float)(timeSinceFinished - 800L) / 400.0F, 0.0F, 1.0F);
            }
         }

         entries.add(
            new ProgressBarRenderer.ProgressRenderEntry(task.id, task.totalSteps, task.currentStep, task.label, task.text, task.hasLabel, index, alpha)
         );
         index++;
      }

      return entries;
   }

   public static int multiplyAlpha(int argb, float alphaMultiplier) {
      int alpha = MathHelper.clamp((int)((float)(argb >> 24 & 0xFF) * alphaMultiplier), 0, 255);
      return alpha << 24 | argb & 16777215;
   }

   public synchronized void incrementTask(long taskId) {
      ProgressBarRenderer.ProgressTask task = this.tasks.get(taskId);
      if (task != null) {
         this.setTaskProgress(taskId, task.currentStep + 1);
      }
   }

   public synchronized boolean hasActiveTasks() {
      this.pruneExpired();
      return !this.tasks.isEmpty();
   }

   public void drawClassicBar(DrawContext context, float progress, int x, int y, int width, float alpha) {
      int fillWidth = (int)Math.ceil((double)((float)width * progress));
      int borderColor = multiplyAlpha(1627389951, alpha);
      int fillColor = multiplyAlpha(-11552513, alpha);
      context.fill(x - 1, y - 1, x + width + 1, y, borderColor);
      context.fill(x - 1, y + 2, x + width + 1, y + 2 + 1, borderColor);
      context.fill(x - 1, y, x, y + 2, borderColor);
      context.fill(x + width, y, x + width + 1, y + 2, borderColor);
      if (fillWidth > 0) {
         context.fill(x, y, x + fillWidth, y + 2, fillColor);
      }
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent event) {
      List<ProgressBarRenderer.ProgressRenderEntry> entries = this.collectRenderEntries();
      boolean hasEntries = !entries.isEmpty();

      if (hasEntries && !this.hadActiveTasks) {
         this.globalAlphaAnimation.setTarget(1.0F);
      } else if (!hasEntries && this.hadActiveTasks) {
         this.globalAlphaAnimation.setTarget(0.0F);
      }

      this.hadActiveTasks = hasEntries;
      float globalAlpha = this.globalAlphaAnimation.getValue();
      if (!(globalAlpha <= 0.01F) || hasEntries) {
         ModeSetting progressBarStyle = ClientSettings.progressBarStyle;
         String classicStyle = "Classic";
         if (progressBarStyle.options[progressBarStyle.getValue()].equalsIgnoreCase(classicStyle)) {
            this.renderClassic(event.getDrawContext(), entries, globalAlpha);
         } else {
            this.renderModern(entries, globalAlpha);
         }
      }
   }

   public synchronized void setTaskProgress(long taskId, int currentStep) {
      ProgressBarRenderer.ProgressTask task = this.tasks.get(taskId);
      if (task != null) {
         task.currentStep = MathHelper.clamp(currentStep, 0, task.totalSteps);
         if (task.currentStep >= task.totalSteps) {
            task.finishTime = System.currentTimeMillis();
         } else {
            task.finishTime = -1L;
         }
      }
   }

   public void renderClassic(DrawContext context, List<ProgressBarRenderer.ProgressRenderEntry> entries, float globalAlpha) {
      TextRenderer textRenderer = client.textRenderer;
      int scaledWidth = client.getWindow().getScaledWidth();
      int scaledHeight = client.getWindow().getScaledHeight();

      for (ProgressBarRenderer.ProgressRenderEntry entry : entries) {
         float alpha = globalAlpha * entry.alpha;
         if (!(alpha <= 0.01F)) {
            byte minimumWidth;
            int labelWidth;
            if (!entry.hasLabel) {
               byte defaultWidth = 120;
               labelWidth = 0;
               minimumWidth = defaultWidth;
            } else {
               labelWidth = textRenderer.getWidth(entry.text);
               minimumWidth = 120;
            }

            int barWidth = Math.max(minimumWidth, labelWidth);
            int x = (scaledWidth - barWidth) / 2;
            int barY = scaledHeight / 2 + ClientSettings.progressBarOffset.getValue().intValue() + entry.index * 20;
            float progress = entry.totalSteps <= 0 ? 0.0F : (float)entry.currentStep / (float)entry.totalSteps;

            float clampedProgress = MathHelper.clamp(progress, 0.0F, 1.0F);
            String percentageText = (int)(clampedProgress * 100.0F) + "%";
            int percentageWidth = textRenderer.getWidth(percentageText);
            int labelY = barY - 12;
            if (entry.hasLabel) {
               context.drawText(textRenderer, entry.text, x, labelY, multiplyAlpha(-1, alpha), false);
            }

            context.drawText(textRenderer, Text.literal(percentageText), x + barWidth - percentageWidth, labelY, multiplyAlpha(-3355444, alpha), false);
            this.drawClassicBar(context, clampedProgress, x, barY, barWidth, alpha);
         }
      }
   }

   public void renderModern(List<ProgressBarRenderer.ProgressRenderEntry> entries, float globalAlpha) {
      int scaledWidth = client.getWindow().getScaledWidth();
      int scaledHeight = client.getWindow().getScaledHeight();
      int entryCount = entries.size();
      float targetHeight = entryCount > 0 ? 10.0F + (float)entryCount * 20.0F + (float)(entryCount - 1) * 8.0F + 10.0F : 0.0F;

      this.listHeightAnimation.setTarget(targetHeight);
      float panelHeight = this.listHeightAnimation.getValue();
      if (!(panelHeight < 1.0F)) {
         float panelX = ((float)scaledWidth - 200.0F) / 2.0F;
         float verticalOffset = ClientSettings.progressBarOffset.getValue().floatValue();
         float panelY = (float)scaledHeight / 2.0F + verticalOffset;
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
         NanoVG.nvgBeginFrame(
            NanoVgCleanup.nvgContextHandle,
            (float)MinecraftClient.getInstance().getWindow().getWidth(),
            (float)MinecraftClient.getInstance().getWindow().getHeight(),
            1.0F
         );
         NanoVgPainter.scale(0.0F, 0.0F, (float)MinecraftClient.getInstance().getWindow().getScaleFactor());
         float slideOffset = (1.0F - globalAlpha) * 8.0F;
         panelY += slideOffset;
         int shadowAlpha = (int)(40.0F * globalAlpha);
         float shadowRadius = 0.0F;
         int gradientAlpha = shadowAlpha;
         float edgeSize = 8.0F;
         float panelWidth = 200.0F;
         NVGPaint shadowPaint = NVGPaint.calloc();
         long context = NanoVgCleanup.nvgContextHandle;
         Color gradientColor = new Color(0, 0, 0, gradientAlpha);
         NVGColor innerShadowColor = NVGColor.calloc();
         innerShadowColor.r((float)gradientColor.getRed() / 255.0F).g((float)gradientColor.getGreen() / 255.0F).b((float)gradientColor.getBlue() / 255.0F).a((float)gradientColor.getAlpha() / 255.0F);
         gradientColor = new Color(0, 0, 0, 0);
         NVGColor outerShadowColor = NVGColor.calloc();
         outerShadowColor.r((float)gradientColor.getRed() / 255.0F).g((float)gradientColor.getGreen() / 255.0F).b((float)gradientColor.getBlue() / 255.0F).a((float)gradientColor.getAlpha() / 255.0F);
         NanoVG.nvgBoxGradient(context, panelX, panelY, panelWidth, panelHeight, shadowRadius, edgeSize, innerShadowColor, outerShadowColor, shadowPaint);
         NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
         NanoVG.nvgRect(NanoVgCleanup.nvgContextHandle, panelX - edgeSize, panelY - edgeSize, panelWidth + edgeSize * 2.0F, panelHeight + edgeSize * 2.0F);
         NanoVG.nvgRoundedRect(NanoVgCleanup.nvgContextHandle, panelX, panelY, panelWidth, panelHeight, shadowRadius);
         NanoVG.nvgPathWinding(NanoVgCleanup.nvgContextHandle, 2);
         NanoVG.nvgFillPaint(NanoVgCleanup.nvgContextHandle, shadowPaint);
         NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
         shadowPaint.free();
         Color panelColor = multiplyAlpha(backgroundColor, globalAlpha);
         edgeSize = 0.0F;
         panelWidth = 200.0F;
         NanoVG.nvgBeginPath(NanoVgCleanup.nvgContextHandle);
         NanoVG.nvgRoundedRect(NanoVgCleanup.nvgContextHandle, panelX, panelY, panelWidth, panelHeight, edgeSize);
         NVGColor panelNvgColor = NVGColor.calloc();
         panelNvgColor.r((float)panelColor.getRed() / 255.0F).g((float)panelColor.getGreen() / 255.0F).b((float)panelColor.getBlue() / 255.0F).a((float)panelColor.getAlpha() / 255.0F);
         NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, panelNvgColor);
         panelNvgColor.free();
         NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
         NanoVgPainter.closePath();

         for (ProgressBarRenderer.ProgressRenderEntry entry : entries) {
            float alpha = globalAlpha * entry.alpha;
            if (!(alpha <= 0.01F)) {
               float entryY = panelY + 10.0F + (float)entry.index * 28.0F;
               this.drawModernEntry(entry, panelX, entryY, alpha);
            }
         }

         NanoVgPainter.restore();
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
   }

   public synchronized void completeTask(long taskId) {
      ProgressBarRenderer.ProgressTask task = this.tasks.get(taskId);
      if (task != null) {
         task.currentStep = task.totalSteps;
         task.finishTime = System.currentTimeMillis();
      }
   }

   public synchronized boolean isTaskTracked(long taskId) {
      this.pruneExpired();
      return this.tasks.containsKey(Long.valueOf(taskId));
   }

   public final class NotificationHandle {
      public final long id;

      public void increment() {
         ProgressBarRenderer.this.incrementTask(this.id);
      }

      public void setProgress(int currentStep) {
         ProgressBarRenderer.this.setTaskProgress(this.id, currentStep);
      }

      public void complete() {
         ProgressBarRenderer.this.completeTask(this.id);
      }

      public boolean isActive() {
         return ProgressBarRenderer.this.isTaskTracked(this.id);
      }

      public void dismiss() {
         ProgressBarRenderer.this.dismissTask(this.id);
      }

      private NotificationHandle(long id) {
         this.id = id;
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

      ProgressTask(long id, int totalSteps, @Nullable String label) {
         this.id = id;
         this.totalSteps = totalSteps;
         this.currentStep = 0;
         this.createdTime = System.currentTimeMillis();
         this.finishTime = -1L;
         if (label != null && !label.isBlank()) {
            this.label = label.trim();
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
