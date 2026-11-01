package dev.southside.event.events;

import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public class Render3DEvent {
   public Camera camera;
   public MatrixStack matrixStack;
   public float tickDelta;

   public Camera getCamera() {
      return this.camera;
   }

   public Matrix4f getPositionMatrix() {
      return this.matrixStack.peek().getPositionMatrix();
   }

   public Render3DEvent(Camera camera, MatrixStack matrixStack, float tickDelta) {
      this.tickDelta = tickDelta;
      this.camera = camera;
      this.matrixStack = matrixStack;
   }

   public MatrixStack getMatrixStack() {
      return this.matrixStack;
   }
}
