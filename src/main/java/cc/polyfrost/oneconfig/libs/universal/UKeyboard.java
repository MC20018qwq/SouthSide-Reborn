package cc.polyfrost.oneconfig.libs.universal;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class UKeyboard {
   public static final int MOUSE_BUTTON_OFFSET = -100;

   private UKeyboard() {
   }

   public static boolean isKeyDown(int keyCode) {
      if (keyCode == 0 || keyCode == -1) {
         return false;
      } else if (keyCode <= -96) {
         int mouseButton = keyCode - MOUSE_BUTTON_OFFSET;
         return GLFW.glfwGetMouseButton(UMinecraft.getWindowHandle(), mouseButton) == GLFW.GLFW_PRESS;
      } else {
         return InputUtil.isKeyPressed(UMinecraft.getWindowHandle(), keyCode);
      }
   }

   public static boolean isCtrlKeyDown() {
      return Screen.hasControlDown();
   }

   public static boolean isShiftKeyDown() {
      return Screen.hasShiftDown();
   }

   public static boolean isAltKeyDown() {
      return Screen.hasAltDown();
   }

   public static boolean isKeyComboCtrlX(int keyCode) {
      return keyCode == GLFW.GLFW_KEY_X && isCtrlKeyDown() && !isShiftKeyDown() && !isAltKeyDown();
   }

   public static String getKeyName(int keyCode, int scanCode) {
      if (keyCode <= -96) {
         int mouseButton = keyCode - MOUSE_BUTTON_OFFSET;
         return switch (mouseButton) {
            case 0 -> "Mouse Left";
            case 1 -> "Mouse Right";
            case 2 -> "Mouse Middle";
            default -> "Mouse " + (mouseButton + 1);
         };
      }
      return InputUtil.fromKeyCode(keyCode, scanCode).getLocalizedText().getString();
   }
}
