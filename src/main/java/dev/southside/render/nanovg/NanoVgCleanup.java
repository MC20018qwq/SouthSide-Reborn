package dev.southside.render.nanovg;

import org.lwjgl.nanovg.NanoVGGL3;

public class NanoVgCleanup {
   public static long nvgContextHandle;
   public static final long LONG_VALUE = 81910002746898L;

   public static void shutdown() {
      NanoVGGL3.nvgDelete(nvgContextHandle);
   }
}
