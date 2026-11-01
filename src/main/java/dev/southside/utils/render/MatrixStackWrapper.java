package dev.southside.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.southside.render.ModelView;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.Callable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;

public final class MatrixStackWrapper {
   public final Deque<MatrixStackEntry> matrixStack;
   public static final MatrixStackWrapper instance = new MatrixStackWrapper();

   public void rotateByQuaternion(Quaternionfc quaternion) throws Throwable {
      MatrixStackEntry entry = this.matrixStack.getLast();
      entry.getModelMatrix().rotate(quaternion);
   }


   public MatrixStackWrapper() {
      ArrayDeque<MatrixStackEntry> entries = new ArrayDeque<>();
      entries.add(new MatrixStackEntry(new Matrix4f().identity(), new Matrix3f().identity()));
      this.matrixStack = entries;
   }

   public void scale(float scaleX, float scaleY, float scaleZ) {
      if (scaleX != 1.0F || scaleY != 1.0F || scaleZ != 1.0F) {
         MatrixStackEntry entry = this.matrixStack.getLast();
         entry.getModelMatrix().scale(scaleX, scaleY, scaleZ);
         if (scaleX != scaleY || scaleY != scaleZ) {
            float inverseScaleX = 1.0F / scaleX;
            float inverseScaleY = 1.0F / scaleY;
            float inverseScaleZ = 1.0F / scaleZ;
            float inverseVolumeRoot = (float)Math.cbrt((double)(inverseScaleX * inverseScaleY * inverseScaleZ));
            Matrix3f normalTransform = new Matrix3f();
            normalTransform.m00 = inverseVolumeRoot * inverseScaleX;
            normalTransform.m11 = inverseVolumeRoot * inverseScaleY;
            normalTransform.m22 = inverseVolumeRoot * inverseScaleZ;
            entry.getNormalMatrix().mul(normalTransform);
         } else if (scaleX < 0.0F) {
            entry.getNormalMatrix().negateX().negateY().negateZ();
         }
      }
   }

   public final Object runWithMatrix(Callable action) {
      ModelView.ModelViewStack.pushMatrix();
      this.applyToModelView();
      Object result = null;

      try {
         result = action.call();
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      ModelView.ModelViewStack.popMatrix();
      return result;
   }

   public void pop() {
      this.matrixStack.removeLast();
   }

   public void translate(float x, float y, float z) {
      if (x != 0.0F || y != 0.0F || z != 0.0F) {
         this.matrixStack.getLast().getModelMatrix().translate(x, y, z);
      }
   }

   public void applyToModelView() {
      RenderSystem.getModelViewStack().mul(this.matrixStack.getLast().getModelMatrix());
   }

   public Object runWithMatrixAndModelView(Callable action) {
      ModelView.ModelViewStack.pushMatrix();
      this.applyToModelView();
      Object result = null;

      try {
         result = action.call();
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      ModelView.ModelViewStack.popMatrix();
      return result;
   }

   public boolean isRoot() {
      return this.matrixStack.size() == 1;
   }

   public MatrixStackWrapper copy() {
      ArrayDeque<MatrixStackEntry> entries = new ArrayDeque<>();
      entries.add(
         new MatrixStackEntry(new Matrix4f().set(this.matrixStack.getLast().getModelMatrix()), new Matrix3f().set(this.matrixStack.getLast().getNormalMatrix()))
      );
      return new MatrixStackWrapper(entries);
   }

   private MatrixStackWrapper(Deque<MatrixStackEntry> entries) {
      this.matrixStack = entries;
   }

   public void push() {
      this.matrixStack
         .addLast(
            new MatrixStackEntry(
               new Matrix4f().set(this.matrixStack.getLast().getModelMatrix()), new Matrix3f().set(this.matrixStack.getLast().getNormalMatrix())
            )
         );
   }

   public Object runOnModelViewStack(Callable action) {
      ModelView.ModelViewStack.pushMatrix();
      Object result = null;

      try {
         result = action.call();
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      ModelView.ModelViewStack.popMatrix();
      return result;
   }

   public void scaleDouble(double scaleX, double scaleY, double scaleZ) {
      this.scale((float)scaleX, (float)scaleY, (float)scaleZ);
   }

   public final void translateDouble(double x, double y, double z) {
      this.translate((float)x, (float)y, (float)z);
   }

   public MatrixStackEntry peek() {
      return this.matrixStack.getLast();
   }

   public static final class MatrixStackScope {
      public static final MatrixStackWrapper.MatrixStackScope instance = new MatrixStackWrapper.MatrixStackScope();
      public static final List<MatrixStackWrapper> scopeStack = new ArrayList<>();

      public final MatrixStackWrapper current() {
         return scopeStack.isEmpty() ? new MatrixStackWrapper() : scopeStack.get(scopeStack.size() - 1);
      }

      public Object withMatrixStack(MatrixStackWrapper matrices, Callable action) {
         scopeStack.add(matrices);
         Object result = null;

         try {
            result = action.call();
         } catch (Exception exception) {
            exception.printStackTrace();
         }

         scopeStack.remove(scopeStack.size() - 1);
         return result;
      }
   }
}
