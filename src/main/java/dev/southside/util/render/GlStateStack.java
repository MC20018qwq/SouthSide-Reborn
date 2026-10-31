package dev.southside.util.render;

import java.util.Stack;
import org.lwjgl.opengl.GL30;

public final class GlStateStack {
   public static GlStateStack instance = new GlStateStack();
   public static final int INT_VALUE;
   public static final Stack<GlStateStackEntry> stack = new Stack<>();

   private GlStateStack() {
   }

   static {
      int[] ns = new int[1];
      int[] ns2 = new int[1];
      GL30.glGetIntegerv(33307, ns);
      GL30.glGetIntegerv(33308, ns2);
      INT_VALUE = ns[0] * 100 + ns2[0] * 10;
   }
}
