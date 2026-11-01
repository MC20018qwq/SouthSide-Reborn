package dev.southside.render;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Quaternionf;

public class ModelView {
   public static class ModelViewStack {
      public static void scale(float scaleX, float scaleY, float scaleZ) {
         RenderSystem.getModelViewStack().scale(scaleX, scaleY, scaleZ);
      }

      public static void translate(double x, double y, double z) {
         RenderSystem.getModelViewStack().translate((float)x, (float)y, (float)z);
      }

      public static void pushMatrix() {
         RenderSystem.getModelViewStack().pushMatrix();
      }

      public static void scale(double scaleX, double scaleY, double scaleZ) {
         RenderSystem.getModelViewStack().scale((float)scaleX, (float)scaleY, (float)scaleZ);
      }

      public static void rotate(float w, float x, float y, float z) {
         RenderSystem.getModelViewStack().rotate(new Quaternionf(x, y, z, w));
      }

      public static void translate(float x, float y, float z) {
         translate((double)x, (double)y, (double)z);
      }

      public static void popMatrix() {
         RenderSystem.getModelViewStack().popMatrix();
      }

      public ModelViewStack(ModelView modelView) {
      }
   }
}
