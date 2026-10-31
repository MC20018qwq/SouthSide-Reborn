package dev.southside.util.render;

public class GlStateSnapshot {
   public boolean depthTestEnabled;
   public boolean blendEnabled;
   public boolean cullEnabled;
   public boolean scissorEnabled;
   public GlStateSnapshot next;
   public GlStateSnapshot previous;
}
