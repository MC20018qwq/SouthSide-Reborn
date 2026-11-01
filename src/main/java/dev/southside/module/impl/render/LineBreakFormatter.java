package dev.southside.module.impl.render;

import dev.southside.module.Category;
import dev.southside.module.Module;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.CharacterVisitor;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class LineBreakFormatter extends Module {
   public LineBreakFormatter() {
      // Retain the module key used by existing configurations.
      super(Category.Render, "LineBreakFormattor", "Render nametags that contain literal \\n on multiple lines.");
   }

   public boolean renderNameLabel(EntityRenderState state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
      if (!this.isEnabled() || text == null || state == null) {
         return false;
      }
      EntityRenderDispatcher dispatcher = Module.minecraftClient.getEntityRenderDispatcher();
      if (dispatcher == null || Module.minecraftClient.textRenderer == null || Module.minecraftClient.options == null) {
         return false;
      }
      if (state.squaredDistanceToCamera > 4096.0) {
         return false;
      }
      Vec3d labelPosition = state.nameLabelPos;
      if (labelPosition == null) {
         return false;
      }

      LineBreakResult result = splitLines(text.asOrderedText());
      if (!result.hasLineBreak()) {
         return false;
      }
      List<OrderedText> lines = result.lines();
      boolean sneaking = state.sneaking;
      TextRenderer textRenderer = Module.minecraftClient.textRenderer;
      float verticalOffset = "deadmau5".equals(text.getString()) ? -10.0F : 0.0F;
      float lineSpacing = 11.0F;
      float lineY = verticalOffset - (float)(lines.size() - 1) * lineSpacing / 2.0F;

      matrices.push();
      try {
         matrices.translate(labelPosition.x, labelPosition.y + 0.5, labelPosition.z);
         matrices.multiply(dispatcher.getRotation());
         matrices.scale(0.025F, -0.025F, 0.025F);
         Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
         float backgroundOpacity = Module.minecraftClient.options.getTextBackgroundOpacity(0.25F);
         int backgroundColor = (int)(backgroundOpacity * 255.0F) << 24;
         for (OrderedText line : lines) {
            drawNameLine(textRenderer, positionMatrix, vertexConsumers, line, sneaking, backgroundColor, light, lineY);
            lineY += lineSpacing;
         }
      } finally {
         matrices.pop();
      }
      return true;
   }

   private static void drawNameLine(TextRenderer textRenderer, Matrix4f matrix, VertexConsumerProvider vertexConsumers, OrderedText line, boolean sneaking, int backgroundColor, int light, float y) {
      float x = (float)(-textRenderer.getWidth(line)) / 2.0F;
      TextLayerType layer = sneaking ? TextLayerType.SEE_THROUGH : TextLayerType.NORMAL;
      textRenderer.draw(line, x, y, 0x20FFFFFF, false, matrix, vertexConsumers, layer, backgroundColor, light);
      if (!sneaking) {
         textRenderer.draw(line, x, y, 0xFFFFFFFF, false, matrix, vertexConsumers, TextLayerType.NORMAL, 0, light);
      }
   }

   private static LineBreakResult splitLines(OrderedText text) {
      LineSplitter splitter = new LineSplitter();
      text.accept(splitter);
      return splitter.finish();
   }

   private static OrderedText toOrderedText(List<StyledCharacter> characters) {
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

   private static final class LineSplitter implements CharacterVisitor {
      private final List<OrderedText> lines = new ArrayList<>();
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

   private record LineBreakResult(List<OrderedText> lines, boolean hasLineBreak) {
   }

   private record StyledCharacter(Style style, int codePoint) {
   }
}
