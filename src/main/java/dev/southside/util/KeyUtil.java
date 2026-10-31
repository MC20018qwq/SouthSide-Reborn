package dev.southside.util;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class KeyUtil {
   public static final int INT_VALUE = -100;
   public static Map<Object, Object[]> perThreadCipherCache;

   public static boolean isKeyPressed(int n) {
      if (n == 0 || n == -1) {
         return false;
      } else if (n <= -96) {
         int n2 = n - -100;
         return GLFW.glfwGetMouseButton(MinecraftUtil.getWindowHandle(), n2) == 1;
      } else {
         return InputUtil.isKeyPressed(MinecraftUtil.getWindowHandle(), n);
      }
   }

   static {
      clinit$body();
   }

   public static boolean isControlDown() {
      return Screen.hasControlDown();
   }

   public static String getKeyDisplayName(int n, int n2) {
      if (n <= -96) {
         int n3 = n + 100;

         return switch (n3) {
            case 0 -> "Mouse Left";
            case 1 -> "Mouse Right";
            case 2 -> "Mouse Middle";
            default -> "Mouse " + (n3 + 1);
         };
      } else {
         return InputUtil.fromKeyCode(n, n2).getLocalizedText().getString();
      }
   }

   public static boolean isShiftDown() {
      return Screen.hasShiftDown();
   }

   public static boolean isXPressedWithControl(int n) {
      return n == 88 && isControlDown() && !isShiftDown() && !isAltDown();
   }

   public static boolean isAltDown() {
      return Screen.hasAltDown();
   }

   private static void clinit$body() {
      perThreadCipherCache = new HashMap<>(13);
   }
}
