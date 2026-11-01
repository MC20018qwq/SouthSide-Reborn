package dev.southside.utils;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class KeyUtil {
   public static final int MOUSE_BUTTON_OFFSET = -100;

   public static boolean isKeyPressed(int keyCode) {
      if (keyCode == 0 || keyCode == -1) {
         return false;
      } else if (keyCode <= -96) {
         int mouseButton = keyCode - -100;
         return GLFW.glfwGetMouseButton(MinecraftUtil.getWindowHandle(), mouseButton) == 1;
      } else {
         return InputUtil.isKeyPressed(MinecraftUtil.getWindowHandle(), keyCode);
      }
   }


   public static boolean isControlDown() {
      return Screen.hasControlDown();
   }

   public static String getKeyDisplayName(int keyCode, int scanCode) {
      if (keyCode <= -96) {
         int mouseButton = keyCode + 100;

         return switch (mouseButton) {
            case 0 -> "Mouse Left";
            case 1 -> "Mouse Right";
            case 2 -> "Mouse Middle";
            default -> "Mouse " + (mouseButton + 1);
         };
      } else {
         return InputUtil.fromKeyCode(keyCode, scanCode).getLocalizedText().getString();
      }
   }

   public static boolean isShiftDown() {
      return Screen.hasShiftDown();
   }

   public static boolean isXPressedWithControl(int keyCode) {
      return keyCode == 88 && isControlDown() && !isShiftDown() && !isAltDown();
   }

   public static boolean isAltDown() {
      return Screen.hasAltDown();
   }

}
