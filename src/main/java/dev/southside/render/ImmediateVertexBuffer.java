package dev.southside.render;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public class ImmediateVertexBuffer {
   public final Immediate vertexConsumerProviderImmediate;
   public Matrix4f matrix4f = new Matrix4f().identity();

   public Matrix4f getMatrix() {
      return this.matrix4f;
   }

   public ImmediateVertexBuffer withMatrix(MatrixStack matrixStack) {
      return this.withMatrix(matrixStack.peek().getPositionMatrix());
   }

   public ImmediateVertexBuffer withMatrix(Matrix4f matrix4f) {
      this.matrix4f = matrix4f;
      return this;
   }

   public ImmediateVertexBuffer(int n) {
      BufferAllocator bufferAllocator = new BufferAllocator(n);
      this.vertexConsumerProviderImmediate = VertexConsumerProvider.immediate(bufferAllocator);
   }

   public Immediate getVertexConsumers() {
      return this.vertexConsumerProviderImmediate;
   }
}
