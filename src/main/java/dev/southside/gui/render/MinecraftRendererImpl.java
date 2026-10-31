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
   public float drawString(MatrixStackWrapper matrixStackWrapper, String str, float f, float f2, int n, boolean flag) {
      ImmediateVertexBuffer immediateVertexBuffer = RenderBuffers.textBuffer.withMatrix(matrixStackWrapper.peek().getModelMatrix());
      Immediate immediate = immediateVertexBuffer.getVertexConsumers();
      return (float)this.textRenderer.draw(str, f, f2, n, flag, immediateVertexBuffer.getMatrix(), immediate, TextLayerType.NORMAL, 0, 15728880);
   }

   public MinecraftRendererImpl() {
      this.textRenderer = MinecraftUtil.getClient().textRenderer;
   }

   @Override
   public int qy(String str) {
      return MinecraftUtil.getClient().textRenderer.getWidth(str);
   }

   @Override
   public void fillRect(MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, float f4, long l, int n) {
      float f5 = f;
      float f6 = f2;
      float f7 = f3;
      float f8 = f4;
      ScreenManagerImpl.getConfigurables();
      Matrix4f modelMatrix = matrixStackWrapper.peek().getModelMatrix();
      float f9;
      int n2 = (f9 = f - f3) == 0.0F ? 0 : (f9 < 0.0F ? -1 : 1);
      int n3;
      if (l <= 0L) {
         n3 = n2;
      } else {
         if (n2 < 0) {
            f5 = f3;
            f7 = f;
         }

         float f10;
         n3 = (f10 = f2 - f4) == 0.0F ? 0 : (f10 < 0.0F ? -1 : 1);
      }

      if (n3 < 0) {
         f6 = f4;
         f8 = f2;
      }

      float f11 = (float)ColorHelper.getAlpha(n) / 255.0F;
      float f12 = (float)ColorHelper.getRed(n) / 255.0F;
      float f13 = (float)ColorHelper.getGreen(n) / 255.0F;
      float f14 = (float)ColorHelper.getBlue(n) / 255.0F;
      VertexConsumer vertexConsumer = RenderBuffers.guiQuadBuffer.withMatrix(modelMatrix).getVertexConsumers().getBuffer(RenderLayer.getGui());
      vertexConsumer.vertex(modelMatrix, f5, f6, 0.0F).color(f12, f13, f14, f11);
      vertexConsumer.vertex(modelMatrix, f5, f8, 0.0F).color(f12, f13, f14, f11);
      vertexConsumer.vertex(modelMatrix, f7, f8, 0.0F).color(f12, f13, f14, f11);
      vertexConsumer.vertex(modelMatrix, f7, f6, 0.0F).color(f12, f13, f14, f11);
   }
}
