package dev.southside.util.render;

public final class GlStateStackEntry {
   public final int glVersion;
   public final GlStateBackup state;

   public GlStateStackEntry(int glVersion) {
      this.glVersion = glVersion;
      this.state = new GlStateBackup();
   }
}
