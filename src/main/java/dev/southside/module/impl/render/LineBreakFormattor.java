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

public class LineBreakFormattor extends Module {
   public boolean renderNameLabel(EntityRenderState entityRenderState, Text text, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int n) {
      if (this.isEnabled() && text != null && entityRenderState != null) {
         EntityRenderDispatcher entityRenderDispatcher = Module.minecraftClient.getEntityRenderDispatcher();
         if (entityRenderDispatcher == null || Module.minecraftClient.textRenderer == null || Module.minecraftClient.options == null) {
            return false;
         } else if (entityRenderState.squaredDistanceToCamera > 4096.0) {
            return false;
         } else {
            Vec3d nameLabelPos = entityRenderState.nameLabelPos;
            if (nameLabelPos == null) {
               return false;
            } else {
               LineBreakFormattor.LineBreakResult lineBreakResult = this.splitLines(text.asOrderedText());
               if (!lineBreakResult.hasLineBreak()) {
                  return false;
               } else {
                  List<OrderedText> orderedTexts = lineBreakResult.lines();
                  boolean sneaking = entityRenderState.sneaking;
                  TextRenderer textRenderer = Module.minecraftClient.textRenderer;
                  float f;
                  if ("deadmau5".equals(text.getString())) {
                     f = -10.0F;
                  } else {
                     f = 0.0F;
                  }

                  float f2 = 9.0F + 2.0F;
                  float f3 = f - (float)(orderedTexts.size() - 1) * f2 / 2.0F;
                  matrixStack.push();
                  matrixStack.translate(nameLabelPos.x, nameLabelPos.y + 0.5, nameLabelPos.z);
                  matrixStack.multiply(entityRenderDispatcher.getRotation());
                  matrixStack.scale(0.025F, -0.025F, 0.025F);
                  Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
                  float textBackgroundOpacity = Module.minecraftClient.options.getTextBackgroundOpacity(0.25F);
                  int n2 = (int)(textBackgroundOpacity * 255.0F) << 24;

                  for (OrderedText orderedText : orderedTexts) {
                     this.drawNameLine(textRenderer, positionMatrix, vertexConsumerProvider, orderedText, sneaking, n2, n, f3);
                     f3 += f2;
                  }

                  matrixStack.pop();
                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   public LineBreakFormattor.LineBreakResult splitLines(OrderedText orderedText) {
      ArrayList<OrderedText> orderedTexts = new ArrayList<>();
      ArrayList arrayList = new ArrayList();
      LineBreakFormattor.StyledCharacter[] styledCharacters = new LineBreakFormattor.StyledCharacter[1];
      boolean[] flags = new boolean[1];
      orderedText.accept((var5, var6x, var7x) -> this.acceptCharacter(styledCharacters, orderedTexts, arrayList, flags, var5, var6x, var7x));
      if (styledCharacters[0] != null) {
         arrayList.add(styledCharacters[0]);
      }

      orderedTexts.add(this.toOrderedText(arrayList));
      return new LineBreakFormattor.LineBreakResult(orderedTexts, flags[0]);
   }

   public static boolean replayCharacters(List<LineBreakFormattor.StyledCharacter> styledCharacters, CharacterVisitor characterVisitor) {
      int n = 0;

      for (LineBreakFormattor.StyledCharacter styledCharacter : styledCharacters) {
         if (!characterVisitor.accept(n++, styledCharacter.style, styledCharacter.codePoint)) {
            return false;
         }
      }

      return true;
   }

   public void drawNameLine(TextRenderer textRenderer, Matrix4f matrix4f, VertexConsumerProvider vertexConsumerProvider, OrderedText orderedText, boolean flag, int n, int n2, float f) {
      float f2 = (float)(-textRenderer.getWidth(orderedText)) / 2.0F;
      TextLayerType textLayerType;
      if (flag) {
         textLayerType = TextLayerType.SEE_THROUGH;
      } else {
         textLayerType = TextLayerType.NORMAL;
      }

      textRenderer.draw(orderedText, f2, f, 553648127, false, matrix4f, vertexConsumerProvider, textLayerType, n, n2);
      if (!flag) {
         textRenderer.draw(orderedText, f2, f, -1, false, matrix4f, vertexConsumerProvider, TextLayerType.NORMAL, 0, n2);
      }
   }

   public boolean acceptCharacter(LineBreakFormattor.StyledCharacter[] styledCharacters, List list, List list2, boolean[] flags, int n, Style style, int n2) {
      if (styledCharacters[0] != null) {
         if (n2 == 110) {
            list.add(this.toOrderedText(list2));
            list2.clear();
            styledCharacters[0] = null;
            flags[0] = true;
            return true;
         }

         list2.add(styledCharacters[0]);
         styledCharacters[0] = null;
      }

      if (n2 == 92) {
         styledCharacters[0] = new LineBreakFormattor.StyledCharacter(style, n2);
         return true;
      } else {
         list2.add(new LineBreakFormattor.StyledCharacter(style, n2));
         return true;
      }
   }

   public OrderedText toOrderedText(List list) {
      List list2 = List.copyOf(list);
      return var1x -> replayCharacters(list2, var1x);
   }

   public LineBreakFormattor() {
      super(Category.Render, "LineBreakFormattor", "Render nametags that contain literal \\n on multiple lines.");
   }

   public static record LineBreakResult(List<OrderedText> lines, boolean hasLineBreak) {
   }

   public static record StyledCharacter(Style style, int codePoint) {
   }
}
