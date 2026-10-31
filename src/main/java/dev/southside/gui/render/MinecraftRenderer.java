package dev.southside.gui.render;

import dev.southside.util.render.MatrixStackWrapper;

public interface MinecraftRenderer {
   default float qy(String str, float f, float f2, int n, boolean flag) {
      return this.drawString(null, str, f, f2, n, flag);
   }

   int qy(String str);

   void fillRect(MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, float f4, long l, int n);

   float drawString(MatrixStackWrapper matrixStackWrapper, String str, float f, float f2, int n, boolean flag);

   void runTask(Runnable runnable);
}
