package dev.southside.util.input;

import dev.southside.util.MinecraftUtil;

public class MouseUtils {
   public static final class MouseUtil {
      public static double getMouseY() {
         return MinecraftUtil.getClient().mouse.getY();
      }

      public static double getMouseX() {
         return MinecraftUtil.getClient().mouse.getX();
      }
   }
}
