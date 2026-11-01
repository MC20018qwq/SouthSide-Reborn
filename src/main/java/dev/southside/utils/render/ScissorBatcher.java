package dev.southside.utils.render;

import dev.southside.render.Render3D;

import java.awt.Color;
import net.minecraft.client.util.math.MatrixStack;

public class ScissorBatcher {
   public static void begin(MatrixStack matrixStack) {
      Render3D.quadBatch.enableWorldSpace();
      Render3D.lineBatch.enableWorldSpace();
      Render3D.quadBatch.setMatrixStack(matrixStack);
      Render3D.lineBatch.setMatrixStack(matrixStack);
      Render3D.quadBatch.begin();
      Render3D.lineBatch.begin();
   }

   public static void end() {
      Render3D.quadBatch.draw();
      Render3D.lineBatch.draw();
      Render3D.quadBatch.disableWorldSpace();
      Render3D.lineBatch.disableWorldSpace();
   }

   public static void addLine(double d, double d2, double d3, double d4, double d5, double d6, Color color) {
      Render3D.lineBatch
         .addLine(
            Render3D.lineBatch.addVertex(d, d2, d3).color(color).vertex(), Render3D.lineBatch.addVertex(d4, d5, d6).color(color).vertex()
         );
   }
}
