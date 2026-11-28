package dev.southside.module.impl.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.southside.module.Category;
import dev.southside.module.Module;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class LineBreakFormatter extends Module {
   public LineBreakFormatter() {
      // Retain the module key used by existing configurations.
      super(Category.Render, "LineBreakFormattor", "Render nametags that contain literal \\n on multiple lines.");
   }

   public boolean renderNameLabel(EntityRenderState state, Component text, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, int light) {
      if (!this.isEnabled() || text == null || state == null) {
         return false;
      }
      EntityRenderDispatcher dispatcher = Module.minecraftClient.getEntityRenderDispatcher();
      if (dispatcher == null || Module.minecraftClient.font == null || Module.minecraftClient.options == null) {
         return false;
      }
      if (state.distanceToCameraSq > 4096.0) {
         return false;
      }
      Vec3 labelPosition = state.nameTagAttachment;
      if (labelPosition == null) {
         return false;
      }

      LineBreakResult result = splitLines(text.getVisualOrderText());
      if (!result.hasLineBreak()) {
         return false;
      }
      List<FormattedCharSequence> lines = result.lines();
      boolean sneaking = state.isDiscrete;
      Font textRenderer = Module.minecraftClient.font;
      float verticalOffset = "deadmau5".equals(text.getString()) ? -10.0F : 0.0F;
      float lineSpacing = 11.0F;
      float lineY = verticalOffset - (float)(lines.size() - 1) * lineSpacing / 2.0F;

      matrices.pushPose();
      try {
         matrices.translate(labelPosition.x, labelPosition.y + 0.5, labelPosition.z);
         matrices.mulPose(Module.minecraftClient.gameRenderer.getMainCamera().rotation());
         matrices.scale(0.025F, -0.025F, 0.025F);
         
         float backgroundOpacity = Module.minecraftClient.options.getBackgroundOpacity(0.25F);
         int backgroundColor = (int)(backgroundOpacity * 255.0F) << 24;
         for (FormattedCharSequence line : lines) {
            drawNameLine(textRenderer, matrices, collector, line, sneaking, backgroundColor, light, lineY);
            lineY += lineSpacing;
         }
      } finally {
         matrices.popPose();
      }
      return true;
   }

   private static void drawNameLine(Font textRenderer, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, FormattedCharSequence line, boolean sneaking, int backgroundColor, int light, float y) {
      float x = (float)(-textRenderer.width(line)) / 2.0F;
      DisplayMode layer = sneaking ? DisplayMode.SEE_THROUGH : DisplayMode.NORMAL;
      collector.submitText(matrices, x, y, line, false, layer, light, 0x20FFFFFF, backgroundColor, 0);
      if (!sneaking) {
         collector.submitText(matrices, x, y, line, false, DisplayMode.NORMAL, light, 0xFFFFFFFF, 0, 0);
      }
   }

   private static LineBreakResult splitLines(FormattedCharSequence text) {
      LineSplitter splitter = new LineSplitter();
      text.accept(splitter);
      return splitter.finish();
   }

   private static FormattedCharSequence toOrderedText(List<StyledCharacter> characters) {
      List<StyledCharacter> snapshot = List.copyOf(characters);
      return visitor -> {
         int index = 0;
         for (StyledCharacter character : snapshot) {
            if (!visitor.accept(index++, character.style(), character.codePoint())) {
               return false;
            }
         }
         return true;
      };
   }

   private static final class LineSplitter implements FormattedCharSink {
      private final List<FormattedCharSequence> lines = new ArrayList<>();
      private final List<StyledCharacter> currentLine = new ArrayList<>();
      private StyledCharacter pendingBackslash;
      private boolean hasLineBreak;

      @Override
      public boolean accept(int index, Style style, int codePoint) {
         if (this.pendingBackslash != null) {
            if (codePoint == 'n') {
               this.lines.add(toOrderedText(this.currentLine));
               this.currentLine.clear();
               this.pendingBackslash = null;
               this.hasLineBreak = true;
               return true;
            }
            this.currentLine.add(this.pendingBackslash);
            this.pendingBackslash = null;
         }

         if (codePoint == '\\') {
            this.pendingBackslash = new StyledCharacter(style, codePoint);
         } else {
            this.currentLine.add(new StyledCharacter(style, codePoint));
         }
         return true;
      }

      private LineBreakResult finish() {
         if (this.pendingBackslash != null) {
            this.currentLine.add(this.pendingBackslash);
         }
         this.lines.add(toOrderedText(this.currentLine));
         return new LineBreakResult(this.lines, this.hasLineBreak);
      }
   }

   private record LineBreakResult(List<FormattedCharSequence> lines, boolean hasLineBreak) {
   }

   private record StyledCharacter(Style style, int codePoint) {
   }
}
