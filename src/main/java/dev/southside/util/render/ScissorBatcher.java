package dev.southside.util.render;

import java.awt.Color;
import net.minecraft.client.util.math.MatrixStack;

public class ScissorBatcher {
   public static void begin(MatrixStack matrixStack) {
      MeshBuffers.quadBatch.enableWorldSpace();
      MeshBuffers.lineBatch.enableWorldSpace();
      MeshBuffers.quadBatch.setMatrixStack(matrixStack);
      MeshBuffers.lineBatch.setMatrixStack(matrixStack);
      MeshBuffers.quadBatch.begin();
      MeshBuffers.lineBatch.begin();
   }

   public static void end() {
      MeshBuffers.quadBatch.draw();
      MeshBuffers.lineBatch.draw();
      MeshBuffers.quadBatch.disableWorldSpace();
      MeshBuffers.lineBatch.disableWorldSpace();
   }

   public static void addLine(double d, double d2, double d3, double d4, double d5, double d6, Color color) {
      MeshBuffers.lineBatch
         .addLine(
            MeshBuffers.lineBatch.addVertex(d, d2, d3).color(color).vertex(), MeshBuffers.lineBatch.addVertex(d4, d5, d6).color(color).vertex()
         );
   }
}
