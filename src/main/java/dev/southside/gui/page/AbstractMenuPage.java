package dev.southside.gui.page;

import dev.southside.data.ColorPalette;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.EaseOutQuadAnimation;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.ClientPlatform;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import java.util.ArrayList;

public abstract class AbstractMenuPage {
   public static final float FLOAT_VALUE = 1056.0F;
   public static final float FLOAT_VALUE2 = 728.0F;
   public final String title;
   public Animation scrollAnimation;
   public final AnimatedPalette thumbPalette = new AnimatedPalette(new ColorPalette(0, -1724433595, -1724433595), 200);
   public float scrollTarget;
   public long lastDragTime;
   public boolean mousePressed;
   public boolean draggingThumb;
   public float dragAnchorY;
   public float scrollCurrent;
   public final ArrayList<AbstractMenuPage> pageStack = new ArrayList<>();
   public String unusedText = "";
   public static String footerText;
   public static long LONG_VALUE;

   public boolean requiresConnection() {
      return false;
   }

   public void onMouseReleased(double d, double d2, int n) {
   }

   public void renderWithScrolling(long nvgContext, int x, int y, RenderContext renderContext) {
      ScissorStack scissors = ScissorStack.instance;
      getFooterText();
      int contentHeight = this.getContentHeight();
      int headerHeight = this.getHeaderHeight();
      float animatedOffset = this.scrollAnimation != null ? this.scrollAnimation.getCurrentValue() : this.scrollTarget;

      this.scrollCurrent = animatedOffset;
      float thumbHeight = 728.0F / (float)contentHeight * 728.0F;
      Rect scissorRegion = scissors.pushScissor(nvgContext, (float)x, (float)(y + headerHeight), 1056.0F, (float)(728 - headerHeight));
      Rect inputRegion = renderContext.pushRegion((float)x, (float)y, 1056.0F, (float)headerHeight);
      if (contentHeight <= 728) {
         this.renderPage2(nvgContext, x, y, renderContext);
         scissors.removeScissor(nvgContext, scissorRegion);
         renderContext.popRegion(inputRegion);
      } else {
         this.renderPage2(nvgContext, x, (int)((float)y + this.scrollCurrent), renderContext);
         if (this.draggingThumb && renderContext.canClick(true)) {
            this.draggingThumb = false;
         }

         scissors.removeScissor(nvgContext, scissorRegion);
         renderContext.popRegion(inputRegion);
         float scrollDelta = (float)renderContext.getScrollDelta();
         if (scrollDelta != 0.0F) {
            this.scrollTarget += scrollDelta;
            if (this.scrollTarget > 0.0F) {
               this.scrollTarget = 0.0F;
            } else if (this.scrollTarget < (float)(-contentHeight + 728)) {
               this.scrollTarget = (float)(-contentHeight + 728);
            }

            this.scrollAnimation = new EaseOutQuadAnimation(150, this.scrollCurrent, this.scrollTarget, false);
            this.lastDragTime = System.currentTimeMillis();
         } else if (this.scrollAnimation != null && this.scrollAnimation.isFinished()) {
            this.scrollAnimation = null;
         }

         if (!(thumbHeight > 727.0F)) {
            float thumbOffset = this.scrollCurrent / (float)contentHeight * 720.0F;
            boolean leftButtonDown = ClientPlatform.getMouseInput().isLeftButtonDown();
            boolean thumbHovered = renderContext.isMouseOverDirect((float)(x + 1042), (float)((int)((float)y - thumbOffset)), 12.0F, (float)((int)thumbHeight));
            boolean recentlyScrolled = System.currentTimeMillis() - this.lastDragTime < 1000L;

            if (thumbHovered && leftButtonDown && !this.mousePressed) {
               this.dragAnchorY = renderContext.getMouseY();
               this.draggingThumb = true;
            }

            this.mousePressed = leftButtonDown;
            if (this.draggingThumb) {
               this.scrollTarget = -(renderContext.getMouseY() - this.dragAnchorY) * (float)contentHeight / 728.0F;
               if (this.scrollTarget > 0.0F) {
                  this.scrollTarget = 0.0F;
               } else if (this.scrollTarget < (float)(-contentHeight + 728)) {
                  this.scrollTarget = (float)(-contentHeight + 728);
               }

               this.scrollAnimation = new EaseOutQuadAnimation(150, this.scrollCurrent, this.scrollTarget, false);
            }

            float thumbX = (float)(x + 1048);
            float thumbY = (float)y - thumbOffset;
            AnimatedPalette thumbPalette = this.thumbPalette;
            NanoVGRenderer thumbRenderer = NanoVGRenderer.instance;
            int stateColor = thumbPalette.getStateColor(thumbHovered || recentlyScrolled, this.draggingThumb);
            thumbRenderer.drawRoundedRect(nvgContext, thumbX, thumbY, 4.0F, thumbHeight, stateColor, 4.0F);
         }
      }
   }

   public void onCharTyped(int n) {
   }

   public void onKeyPressed(int n) {
   }

   public int getHeaderHeight() {
      return 0;
   }

   public int getContentHeight() {
      return 728;
   }

   public void resetScroll() {
      this.scrollCurrent = 0.0F;
      this.scrollTarget = 0.0F;
      this.lastDragTime = 0L;
      this.scrollAnimation = null;
   }

   static {
      clinit$body();
   }

   public static String getFooterText() {
      return footerText;
   }

   public void onMouseClicked(double d, double d2, int n) {
   }

   public void onOpen() {
   }

   public abstract void renderPage2(long l, int n, int n2, RenderContext renderContext);

   public String getTitle() {
      return this.title;
   }

   public AbstractMenuPage(String str) {
      this.title = str;
   }

   public static void setFooterText(String str) {
      footerText = str;
   }

   public boolean isRootPage() {
      return false;
   }

   private static void clinit$body() {
      setFooterText("lWZvsb");
      LONG_VALUE = 1000L;
   }
}
