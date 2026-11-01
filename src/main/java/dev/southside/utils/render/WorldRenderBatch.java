package dev.southside.utils.render;

import dev.southside.render.Render3D;

import java.awt.Color;
import net.minecraft.client.util.math.MatrixStack;

public class WorldRenderBatch {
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

   public static void addLine(double startX, double startY, double startZ, double endX, double endY, double endZ, Color color) {
      Render3D.lineBatch
         .addLine(
            Render3D.lineBatch.addVertex(startX, startY, startZ).color(color).vertex(), Render3D.lineBatch.addVertex(endX, endY, endZ).color(color).vertex()
         );
   }
}
