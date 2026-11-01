package dev.southside.gui.render;

import dev.southside.utils.render.MatrixStackWrapper;

public interface MinecraftRenderer {
   default float drawString(String text, float x, float y, int argb, boolean shadow) {
      return this.drawString(null, text, x, y, argb, shadow);
   }

   int getTextWidth(String text);

   void fillRect(MatrixStackWrapper matrices, float x1, float y1, float x2, float y2, long orderingGuard, int argb);

   float drawString(MatrixStackWrapper matrices, String text, float x, float y, int argb, boolean shadow);

   void runTask(Runnable runnable);
}
