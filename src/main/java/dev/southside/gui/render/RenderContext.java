package dev.southside.gui.render;

import dev.southside.gui.ScreenManager;
import dev.southside.utils.ClientPlatform;
import cc.polyfrost.oneconfig.renderer.scissor.Scissor;
import java.util.ArrayList;

public class RenderContext {
   public final ArrayList<Scissor> blockedRegions = new ArrayList<>();
   public double scaleX = 1.0;
   public double scaleY = 1.0;
   public boolean scrollLocked = false;
   public double pendingScroll = 0.0;

   public boolean isHovered(float x, float y, float width, float height, boolean ignoreRegions) {
      return this.isMouseOver(x, y, width, height, ignoreRegions) && this.canClick(false);
   }

   public boolean isOverAnyRegion(float x, float y) {

      for (Scissor region : this.blockedRegions) {
         if (region.contains(x, y)) {
            return true;
         }
      }

      return false;
   }

   public boolean isMouseOver(float x, float y, float width, float height, boolean ignoreRegions) {
      float mouseX = this.getMouseX();
      float mouseY = this.getMouseY();
      return (ignoreRegions || this.blockedRegions.size() == 0 || !this.isOverAnyRegion(mouseX, mouseY))
         && mouseX > x
         && mouseY > y
         && mouseX < x + width
         && mouseY < y + height;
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

   public void setScale(double scaleX, double scaleY) {
      this.scaleX = scaleX;
      this.scaleY = scaleY;
   }

   public void resetScale() {
      this.scaleX = 1.0;
      this.scaleY = 1.0;
   }

   public double getScrollDelta(boolean ignoreScrollLock) {
      double scrollDelta = this.pendingScroll != 0.0 ? this.pendingScroll : ClientPlatform.getMouseInput().getScrollDelta();

      this.pendingScroll = 0.0;
      return !ignoreScrollLock && this.scrollLocked ? 0.0 : scrollDelta;
   }

   public float getMouseX() {
      return (float)(ClientPlatform.getMouseInput().getMouseX() / this.scaleX);
   }

   public void popRegion(Scissor region) {
      this.blockedRegions.remove(region);
   }

   public boolean isMouseDown() {
      return ClientPlatform.getMouseInput().isLeftButtonDown();
   }

   public double getScrollDelta() {
      return this.getScrollDelta(false);
   }

   public boolean isHoveredDirect(float x, float y, float width, float height) {
      return this.isHovered(x, y, width, height, false);
   }

   public boolean hasRegions() {
      return !this.blockedRegions.isEmpty();
   }


   public void addScroll(double scrollDelta) {
      this.pendingScroll += scrollDelta;
   }

   public void lockScroll() {
      this.scrollLocked = true;
   }


   public boolean isMouseOverDirect(float x, float y, float width, float height) {
      return this.isMouseOver(x, y, width, height, false);
   }

   public void addRegion(Scissor region) {
      this.blockedRegions.add(region);
   }

   public boolean canClick(boolean ignoreRegions) {
      return (ScreenManager.wasLeftMouseButtonDown()
         && !ClientPlatform.getMouseInput().isLeftButtonDown()
         && (ignoreRegions || this.blockedRegions.size() == 0 || !this.isOverAnyRegion(this.getMouseX(), this.getMouseY())));
   }

   public void clearRegions() {
      this.blockedRegions.clear();
   }

   public double getScaleX() {
      return this.scaleX;
   }

   public Scissor pushRegion(float x, float y, float width, float height) {
      Scissor region = new Scissor(x, y, width, height);
      this.blockedRegions.add(region);
      return region;
   }

   public boolean isClickReady() {
      return this.canClick(false);
   }

   public void unlockScroll() {
      this.scrollLocked = false;
   }

   public Scissor pushFullScreenRegion() {
      return this.pushRegion(0.0F, 0.0F, 1920.0F, 1080.0F);
   }
}
