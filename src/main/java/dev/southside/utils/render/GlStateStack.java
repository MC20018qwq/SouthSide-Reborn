package dev.southside.utils.render;

import java.util.Stack;
import org.lwjgl.opengl.GL30;

public final class GlStateStack {
   private static final int GL_VERSION;
   private static final Stack<GlStateBackup> stack = new Stack<>();

   private GlStateStack() {
   }

   public static void push() {
      stack.push(new GlStateBackup(GL_VERSION));
   }

   public static void pop() {
      if (stack.isEmpty()) {
         throw new IllegalStateException("No state to restore.");
      }
      stack.pop().restore();
   }

   static {
      int[] majorVersion = new int[1];
      int[] minorVersion = new int[1];
      GL30.glGetIntegerv(GL30.GL_MAJOR_VERSION, majorVersion);
      GL30.glGetIntegerv(GL30.GL_MINOR_VERSION, minorVersion);
      GL_VERSION = majorVersion[0] * 100 + minorVersion[0] * 10;
   }
}
