package dev.southside.gui.render;

import dev.southside.render.ImmediateVertexBuffer;
import dev.southside.render.RenderBuffers;
import dev.southside.util.MinecraftUtil;
import dev.southside.util.ScreenManagerImpl;
import dev.southside.util.render.MatrixStackWrapper;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.util.math.ColorHelper;
import org.joml.Matrix4f;

public class MinecraftRendererImpl implements MinecraftRenderer {
   public final TextRenderer textRenderer;

   @Override
   public void runTask(Runnable runnable) {
      runnable.run();
   }

   @Override
   public float drawString(MatrixStackWrapper matrices, String text, float x, float y, int argb, boolean shadow) {
      ImmediateVertexBuffer buffer = RenderBuffers.textBuffer.withMatrix(matrices.peek().getModelMatrix());
      Immediate vertexConsumers = buffer.getVertexConsumers();
      return (float)this.textRenderer.draw(text, x, y, argb, shadow, buffer.getMatrix(), vertexConsumers, TextLayerType.NORMAL, 0, 15728880);
   }

   public MinecraftRendererImpl() {
      this.textRenderer = MinecraftUtil.getClient().textRenderer;
   }

   @Override
   public int getTextWidth(String text) {
      return MinecraftUtil.getClient().textRenderer.getWidth(text);
   }

   @Override
   public void fillRect(MatrixStackWrapper matrices, float x1, float y1, float x2, float y2, long orderingGuard, int argb) {
      float firstX = x1;
      float firstY = y1;
      float secondX = x2;
      float secondY = y2;
      ScreenManagerImpl.getConfigurables();
      Matrix4f modelMatrix = matrices.peek().getModelMatrix();
      float deltaX;
      int xComparison = (deltaX = x1 - x2) == 0.0F ? 0 : (deltaX < 0.0F ? -1 : 1);
      int ySwapComparison;
      if (orderingGuard <= 0L) {
         ySwapComparison = xComparison;
      } else {
         if (xComparison < 0) {
            firstX = x2;
            secondX = x1;
         }

         float deltaY;
         ySwapComparison = (deltaY = y1 - y2) == 0.0F ? 0 : (deltaY < 0.0F ? -1 : 1);
      }

      if (ySwapComparison < 0) {
         firstY = y2;
         secondY = y1;
      }

      float alpha = (float)ColorHelper.getAlpha(argb) / 255.0F;
      float red = (float)ColorHelper.getRed(argb) / 255.0F;
      float green = (float)ColorHelper.getGreen(argb) / 255.0F;
      float blue = (float)ColorHelper.getBlue(argb) / 255.0F;
      VertexConsumer vertexConsumer = RenderBuffers.guiQuadBuffer.withMatrix(modelMatrix).getVertexConsumers().getBuffer(RenderLayer.getGui());
      vertexConsumer.vertex(modelMatrix, firstX, firstY, 0.0F).color(red, green, blue, alpha);
      vertexConsumer.vertex(modelMatrix, firstX, secondY, 0.0F).color(red, green, blue, alpha);
      vertexConsumer.vertex(modelMatrix, secondX, secondY, 0.0F).color(red, green, blue, alpha);
      vertexConsumer.vertex(modelMatrix, secondX, firstY, 0.0F).color(red, green, blue, alpha);
   }
}
