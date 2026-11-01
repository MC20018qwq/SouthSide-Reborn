package dev.southside.render;

import dev.southside.utils.render.MeshBuilder;
import java.awt.Color;
import net.minecraft.util.math.Box;

public class Render3D {
   public static MeshBuilder quadBatch;
   public static MeshBuilder lineBatch;

   public static void boxLines(Box box, Color color) {
      lineBatch.addBoxEdges(box, color);
   }

   public static void boxSides(Box box, Color color) {
      quadBatch.addBoxFaces(box, color);
   }
}
