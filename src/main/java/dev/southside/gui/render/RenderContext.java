package dev.southside.gui.render;

import dev.southside.gui.ScreenManager;
import dev.southside.util.ClientPlatform;
import dev.southside.util.render.Rect;
import java.util.ArrayList;

public class RenderContext {
   public final ArrayList<Rect> scissorStack = new ArrayList<>();
   public double scaleX = 1.0;
   public double scaleY = 1.0;
   public boolean scrollLocked = false;
   public double pendingScroll = 0.0;
   public static String[] stringArray;

   public boolean isHovered(float f, float f2, float f3, float f4, boolean flag) {
      boolean flag2;
      if (this.isMouseOver(f, f2, f3, f4, flag) && this.canClick(false)) {
         flag2 = true;
      } else {
         flag2 = false;
      }

      return flag2;
   }

   public boolean isOverAnyRegion(long l, float f, float f2) {
      getStringArray();

      for (Rect rect : this.scissorStack) {
         if (rect.contains(f, f2)) {
            return true;
         }
      }

      return false;
   }

   public boolean isMouseOver(float f, float f2, float f3, float f4, boolean flag) {
      getStringArray();
      float mouseX = this.getMouseX();
      float mouseY = this.getMouseY();
      boolean flag2;
      if ((flag || this.scissorStack.size() == 0 || !this.isOverAnyRegion(34165388737643L, mouseX, mouseY))
         && mouseX > f
         && mouseY > f2
         && mouseX < f + f3
         && mouseY < f2 + f4) {
         flag2 = true;
      } else {
         flag2 = false;
      }

      return flag2;
   }

   public boolean isLeftButtonDown() {
      return this.isMouseDown();
   }

   public double getScaleY() {
      return this.scaleY;
   }

   public float getMouseY() {
      return (float)(ClientPlatform.getMouseInput().getMouseY() / this.scaleY);
   }

   public void setScale(double d, double d2) {
      this.scaleX = d;
      this.scaleY = d2;
   }

   public void resetScale() {
      this.scaleX = 1.0;
      this.scaleY = 1.0;
   }

   public double getScrollDelta(boolean flag) {
      double d;
      if (this.pendingScroll != 0.0) {
         d = this.pendingScroll;
      } else {
         d = ClientPlatform.getMouseInput().getScrollDelta();
      }

      this.pendingScroll = 0.0;
      return !flag && this.scrollLocked ? 0.0 : d;
   }

   public float getMouseX() {
      return (float)(ClientPlatform.getMouseInput().getMouseX() / this.scaleX);
   }

   public void popRegion(Rect rect) {
      this.scissorStack.remove(rect);
   }

   public boolean isMouseDown() {
      return ClientPlatform.getMouseInput().isLeftButtonDown();
   }

   public double getScrollDelta() {
      return this.getScrollDelta(false);
   }

   public boolean isHoveredDirect(float f, float f2, float f3, float f4) {
      return this.isHovered(f, f2, f3, f4, false);
   }

   public boolean hasRegions() {
      boolean flag;
      if (!this.scissorStack.isEmpty()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static void setStringArray(String[] strs) {
      stringArray = strs;
   }

   public void addScroll(double d) {
      this.pendingScroll += d;
   }

   public void lockScroll() {
      this.scrollLocked = true;
   }

   public static String[] getStringArray() {
      return stringArray;
   }

   public boolean isMouseOverDirect(float f, float f2, long l, float f3, float f4) {
      return this.isMouseOver(f, f2, f3, f4, false);
   }

   public void addRegion(Rect rect) {
      this.scissorStack.add(rect);
   }

   public boolean canClick(boolean flag) {
      getStringArray();
      boolean flag2;
      if (!ScreenManager.isScreenOpen()
         || ClientPlatform.getMouseInput().isLeftButtonDown()
         || !flag && this.scissorStack.size() != 0 && this.isOverAnyRegion(34165388737643L, this.getMouseX(), this.getMouseY())) {
         flag2 = false;
      } else {
         flag2 = true;
      }

      return flag2;
   }

   public void clearRegions() {
      this.scissorStack.clear();
   }

   public double getScaleX() {
      return this.scaleX;
   }

   public Rect pushRegion(float f, float f2, float f3, float f4) {
      Rect rect = new Rect(new Rect(f, f2, f3, f4));
      this.scissorStack.add(rect);
      return rect;
   }

   public boolean isClickReady() {
      return this.canClick(false);
   }

   public void unlockScroll() {
      this.scrollLocked = false;
   }

   public Rect pushFullScreenRegion() {
      return this.pushRegion(0.0F, 0.0F, 1920.0F, 1080.0F);
   }
}
