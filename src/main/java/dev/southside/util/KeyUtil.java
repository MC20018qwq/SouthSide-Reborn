package dev.southside.util;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class KeyUtil {
   public static final int INT_VALUE = -100;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> perThreadCipherCache;

   public static boolean isKeyPressed(int n) {
      if (n == 0 || n == -1) {
         return false;
      } else if (n <= -96) {
         int n2 = n - -100;
         boolean flag;
         if (GLFW.glfwGetMouseButton(MinecraftUtil.getWindowHandle(), n2) == 1) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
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
      LONG_VALUE_ARRAY = new long[]{
         8635085508581935689L,
         -6511288747798263424L,
         5948073286841767574L,
         -2365849011668674476L,
         327533196166167531L,
         -1913962273396217132L,
         -6988194851830823802L,
         5766722016642294622L,
         -4085228659512261405L,
         -2706564159969268827L,
         -4953709995330330944L,
         -690206638656641781L,
         8778806221845659192L,
         -2170660488090646150L,
         7907931790412004602L
      };
      INTEGER_ARRAY = new Integer[15];
   }
}
