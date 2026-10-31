package dev.southside.util.misc;

import java.util.HashMap;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

public final class ProfilerSection {
   public static final HashMap<String, Long> startTimes = new HashMap<>();
   public static final Logger logger = LogManager.getLogger("OneConfig Profiler");

   public static float endSection(@NotNull String str, @NotNull Level level) {
      float f = (float)(System.nanoTime() - startTimes.remove(str)) / 1000000.0F;
      logger.log(level, str + " took " + f + "ms");
      return f;
   }

   public static boolean startSection(@NotNull String str) {
      boolean flag;
      if (startTimes.put(str, System.nanoTime()) == null) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static float endSection(@NotNull String str) {
      return endSection(str, Level.DEBUG);
   }
}
