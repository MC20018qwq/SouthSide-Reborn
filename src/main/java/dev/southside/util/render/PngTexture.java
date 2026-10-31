package dev.southside.util.render;

public class PngTexture {
   public final String path;
   public final int flags;

   public PngTexture(String str) {
      this(str, 7);
   }

   public PngTexture(String str, int n) {
      this.path = str;
      this.flags = 7;
   }
}
