package dev.southside.wrapper;

import dev.southside.mixin.MouseAccessor;
import dev.southside.mixin.ScrollerAccessor;
import dev.southside.util.MinecraftUtil;
import dev.southside.util.input.MouseUtils;
import org.lwjgl.glfw.GLFW;

public class MouseInputImpl implements MouseInput {
   public double lastScrollValue = 0.0;

   @Override
   public boolean isLeftButtonDown() {
      boolean flag;
      if (GLFW.glfwGetMouseButton(MinecraftUtil.getWindowHandle(), 0) == 1) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public double getScrollDelta() {
      double cumulVertical = ((ScrollerAccessor)((MouseAccessor)MinecraftUtil.getClient().mouse).getScroller()).getCumulVertical();
      double lastScrollValue = cumulVertical - this.lastScrollValue;
      this.lastScrollValue = cumulVertical;
      return lastScrollValue;
   }

   @Override
   public double getCursorDeltaY() {
      return ((MouseAccessor)MinecraftUtil.getClient().mouse).getCursorDeltaY();
   }

   @Override
   public double getMouseX() {
      return MouseUtils.MouseUtil.getMouseX();
   }

   @Override
   public double getCursorDeltaX() {
      return ((MouseAccessor)MinecraftUtil.getClient().mouse).getCursorDeltaX();
   }

   @Override
   public int getMouseButton(int n) {
      return GLFW.glfwGetMouseButton(MinecraftUtil.getWindowHandle(), n);
   }

   @Override
   public double getMouseY() {
      return MouseUtils.MouseUtil.getMouseY();
   }
}
