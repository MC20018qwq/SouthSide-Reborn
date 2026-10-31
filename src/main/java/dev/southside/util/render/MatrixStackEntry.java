package dev.southside.util.render;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

public record MatrixStackEntry(Matrix4f matrix4f, Matrix3f matrix3f) {

   public Matrix4f getModelMatrix() {
      return this.matrix4f;
   }

   public Matrix3f getNormalMatrix() {
      return this.matrix3f;
   }
}
