package cc.polyfrost.oneconfig.platform.impl;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public class ImmediateVertexBuffer {
   public final Immediate vertexConsumers;
   public Matrix4f matrix = new Matrix4f().identity();

   public Matrix4f getMatrix() {
      return this.matrix;
   }

   public ImmediateVertexBuffer withMatrix(MatrixStack matrices) {
      return this.withMatrix(matrices.peek().getPositionMatrix());
   }

   public ImmediateVertexBuffer withMatrix(Matrix4f matrix) {
      this.matrix = matrix;
      return this;
   }

   public ImmediateVertexBuffer(int capacity) {
      BufferAllocator allocator = new BufferAllocator(capacity);
      this.vertexConsumers = VertexConsumerProvider.immediate(allocator);
   }

   public Immediate getVertexConsumers() {
      return this.vertexConsumers;
   }
}
