package dev.southside.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.southside.render.ModelView;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;

public final class MatrixStackWrapper {
   public final Deque<MatrixStackEntry> matrixStack;
   public static final MatrixStackWrapper instance = new MatrixStackWrapper();
   public static final long[] LONG_VALUE_ARRAY = new long[]{3893554464174320027L, -5186773039925096815L};
   public static final Integer[] INTEGER_ARRAY = new Integer[2];
   public static final Map<Object, Object[]> threadCipherCache = new HashMap<>(13);

   public void rotateByQuaternion(Quaternionfc quaternionfc) throws Throwable {
      MatrixStackEntry last = this.matrixStack.getLast();
      last.getModelMatrix().rotate(quaternionfc);
   }

   public void hp() {
      this.applyToModelView();
   }

   public MatrixStackWrapper() {
      ArrayDeque<MatrixStackEntry> matrixStackEntries = new ArrayDeque<>();
      matrixStackEntries.add(new MatrixStackEntry(new Matrix4f().identity(), new Matrix3f().identity()));
      this.matrixStack = matrixStackEntries;
   }

   public void scale(long l, float f, float f2, float f3) {
      if (f != 1.0F || f2 != 1.0F || f3 != 1.0F) {
         MatrixStackEntry last = this.matrixStack.getLast();
         last.getModelMatrix().scale(f, f2, f3);
         if (f != f2 || f2 != f3) {
            float f4 = 1.0F / f;
            float f5 = 1.0F / f2;
            float f6 = 1.0F / f3;
            float f7 = (float)Math.cbrt((double)(f4 * f5 * f6));
            Matrix3f matrix3f = new Matrix3f();
            matrix3f.m00 = f7 * f4;
            matrix3f.m11 = f7 * f5;
            matrix3f.m22 = f7 * f6;
            last.getNormalMatrix().mul(matrix3f);
         } else if (f < 0.0F) {
            last.getNormalMatrix().negateX().negateY().negateZ();
         }
      }
   }

   public final Object runWithMatrix(Callable callable) {
      ModelView.ModelViewStack.pushMatrix();
      this.hp();
      Object obj = null;

      try {
         obj = callable.call();
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      ModelView.ModelViewStack.popMatrix();
      return obj;
   }

   public void pop() {
      this.matrixStack.removeLast();
   }

   public void translate(float f, long l, float f2, float f3) {
      if (f != 0.0F || f2 != 0.0F || f3 != 0.0F) {
         this.matrixStack.getLast().getModelMatrix().translate(f, f2, f3);
      }
   }

   public void applyToModelView() {
      RenderSystem.getModelViewStack().mul(this.matrixStack.getLast().getModelMatrix());
   }

   public Object runWithMatrixAndModelView(Callable callable) {
      ModelView.ModelViewStack.pushMatrix();
      this.applyToModelView();
      Object obj = null;

      try {
         obj = callable.call();
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      ModelView.ModelViewStack.popMatrix();
      return obj;
   }

   public boolean isRoot() {
      boolean flag;
      if (this.matrixStack.size() == 1) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public MatrixStackWrapper copy() {
      ArrayDeque<MatrixStackEntry> matrixStackEntries = new ArrayDeque<>();
      matrixStackEntries.add(
         new MatrixStackEntry(new Matrix4f().set(this.matrixStack.getLast().getModelMatrix()), new Matrix3f().set(this.matrixStack.getLast().getNormalMatrix()))
      );
      return new MatrixStackWrapper(matrixStackEntries);
   }

   private MatrixStackWrapper(Deque<MatrixStackEntry> matrixStackEntries) {
      this.matrixStack = matrixStackEntries;
   }

   public void push() {
      this.matrixStack
         .addLast(
            new MatrixStackEntry(
               new Matrix4f().set(this.matrixStack.getLast().getModelMatrix()), new Matrix3f().set(this.matrixStack.getLast().getNormalMatrix())
            )
         );
   }

   public Object runOnModelViewStack(Callable callable) {
      ModelView.ModelViewStack.pushMatrix();
      Object obj = null;

      try {
         obj = callable.call();
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      ModelView.ModelViewStack.popMatrix();
      return obj;
   }

   public void scaleDouble(double d, double d2, double d3) {
      this.scale(7751285804653L, (float)d, (float)d2, (float)d3);
   }

   public final void translateDouble(double d, double d2, double d3) {
      this.translate((float)d, 71577892786124L, (float)d2, (float)d3);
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

      public Object withMatrixStack(MatrixStackWrapper matrixStackWrapper, Callable callable) {
         scopeStack.add(matrixStackWrapper);
         Object obj = null;

         try {
            obj = callable.call();
         } catch (Exception exception) {
            exception.printStackTrace();
         }

         scopeStack.remove(scopeStack.size() - 1);
         return obj;
      }
   }
}
