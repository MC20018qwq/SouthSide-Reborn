package dev.southside.util.render;

import java.util.Stack;
import org.lwjgl.opengl.GL30;

public final class GlStateStack {
   public static GlStateStack instance = new GlStateStack();
   public static final int GL_VERSION;
   public static final Stack<GlStateStackEntry> stack = new Stack<>();

   private GlStateStack() {
   }

   static {
      int[] majorVersion = new int[1];
      int[] minorVersion = new int[1];
      GL30.glGetIntegerv(GL30.GL_MAJOR_VERSION, majorVersion);
      GL30.glGetIntegerv(GL30.GL_MINOR_VERSION, minorVersion);
      GL_VERSION = majorVersion[0] * 100 + minorVersion[0] * 10;
   }
}
