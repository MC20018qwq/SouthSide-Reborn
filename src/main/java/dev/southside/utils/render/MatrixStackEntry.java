package dev.southside.utils.render;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

public record MatrixStackEntry(Matrix4f modelMatrix, Matrix3f normalMatrix) {

   public Matrix4f getModelMatrix() {
      return this.modelMatrix;
   }

   public Matrix3f getNormalMatrix() {
      return this.normalMatrix;
   }
}
