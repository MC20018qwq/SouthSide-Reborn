package dev.southside.util.render;

public class NvgTexture {
   public final int imageHandle;
   public final int width;
   public final int height;

   public int getImageHandle() {
      return this.imageHandle;
   }

   public int getWidth() {
      return this.width;
   }

   public NvgTexture(int n, short s, short s2, int n2, int n3, int n4) {
      this.imageHandle = n2;
      this.width = n3;
      this.height = n4;
   }

   public int getHeight() {
      return this.height;
   }
}
