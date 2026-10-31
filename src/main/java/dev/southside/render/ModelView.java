package dev.southside.render;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Quaternionf;

public class ModelView {
   public static class ModelViewStack {
      public static void scale(float f, float f2, float f3) {
         RenderSystem.getModelViewStack().scale(f, f2, f3);
      }

      public static void translate(double d, double d2, double d3) {
         RenderSystem.getModelViewStack().translate((float)d, (float)d2, (float)d3);
      }

      public static void pushMatrix() {
         RenderSystem.getModelViewStack().pushMatrix();
      }

      public static void scale(double d, double d2, double d3) {
         RenderSystem.getModelViewStack().scale((float)d, (float)d2, (float)d3);
      }

      public static void rotate(float f, float f2, float f3, float f4) {
         RenderSystem.getModelViewStack().rotate(new Quaternionf(f2, f3, f4, f));
      }

      public static void translate(float f, float f2, float f3) {
         translate((double)f, (double)f2, (double)f3);
      }

      public static void popMatrix() {
         RenderSystem.getModelViewStack().popMatrix();
      }

      public ModelViewStack(ModelView modelView) {
      }
   }
}
