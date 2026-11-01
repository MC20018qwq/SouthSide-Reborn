package dev.southside.utils.input;

import dev.southside.utils.MinecraftUtil;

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
