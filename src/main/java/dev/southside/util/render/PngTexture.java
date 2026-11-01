package dev.southside.util.render;

public class PngTexture {
   public final String path;
   public final int flags;

   public PngTexture(String path) {
      this(path, 7);
   }

   public PngTexture(String path, int flags) {
      this.path = path;
      this.flags = flags;
   }
}
