package cc.polyfrost.oneconfig.renderer.asset;

public class NVGAsset {
   public final int imageHandle;
   public final int width;
   public final int height;

   public int getImageHandle() {
      return this.imageHandle;
   }

   public int getWidth() {
      return this.width;
   }

   public NVGAsset(int imageHandle, int width, int height) {
      this.imageHandle = imageHandle;
      this.width = width;
      this.height = height;
   }

   public int getHeight() {
      return this.height;
   }
}
