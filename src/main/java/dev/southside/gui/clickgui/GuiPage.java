package dev.southside.gui.clickgui;

import cc.polyfrost.oneconfig.utils.color.ColorPalette;
import cc.polyfrost.oneconfig.gui.animations.Animation;
import cc.polyfrost.oneconfig.gui.animations.EaseOutQuad;
import cc.polyfrost.oneconfig.gui.animations.ColorAnimation;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.utils.ClientPlatform;
import cc.polyfrost.oneconfig.renderer.scissor.Scissor;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import java.util.ArrayList;
import java.util.Objects;

public abstract class GuiPage {
   public final String title;
   public Animation scrollAnimation;
   public final ColorAnimation scrollbarPalette = new ColorAnimation(new ColorPalette(0, -1724433595, -1724433595), 200);
   public float scrollOffset;
   public long lastScrollTime;
   public boolean mouseDown;
   public boolean draggingScrollbar;
   public float dragStartY;
   public float animatedScroll;
   public final ArrayList<GuiPage> history = new ArrayList<>();
   public String searchQuery = "";

   public int renderHeader(long l, int n, int n2, RenderContext renderContext) {
      return 0;
   }

   public int getContentHeight() {
      return 728;
   }

   public abstract void renderPage(long l, int n, int n2, RenderContext renderContext);

   public void onCharTyped(int n) {
   }

   public void resetScroll() {
      this.animatedScroll = 0.0F;
      this.scrollOffset = 0.0F;
      this.lastScrollTime = 0L;
      this.scrollAnimation = null;
   }

   public void onMouseClicked(double d, double d2, int n) {
   }

   public void onKeyPressed(int n) {
   }

   public boolean showInNavigation() {
      return false;
   }

   public GuiPage(String str) {
      this.title = str;
   }

   public void onMouseReleased(double d, double d2, int n) {
   }

   public String getTitle() {
      return this.title;
   }

   public void renderWithScrolling(long nvgContext, int x, int y, RenderContext renderContext) {
      ScissorHelper scissors = ScissorHelper.INSTANCE;
      int contentHeight = this.getContentHeight();
      int headerHeight = this.renderHeader(nvgContext, x, y, renderContext);
      if (ClickGuiScreen.instance != null && !Objects.equals(this.searchQuery, ClickGuiScreen.instance.getSearchText())) {
         this.searchQuery = ClickGuiScreen.instance.getSearchText();
         this.resetScroll();
      }

      float animatedOffset = this.scrollAnimation != null ? this.scrollAnimation.getCurrentValue() : this.scrollOffset;

      this.animatedScroll = animatedOffset;
      float thumbHeight = 728.0F / (float)contentHeight * 728.0F;
      Scissor scissorRegion = scissors.scissor(nvgContext, (float)x, (float)(y + headerHeight), 1056.0F, (float)(728 - headerHeight));
      Scissor inputRegion = renderContext.pushRegion((float)x, (float)y, 1056.0F, (float)headerHeight);
      if (contentHeight <= 728) {
         this.renderPage(nvgContext, x, y, renderContext);
         scissors.resetScissor(nvgContext, scissorRegion);
         renderContext.popRegion(inputRegion);
      } else {
         this.renderPage(nvgContext, x, (int)((float)y + this.animatedScroll), renderContext);
         if (this.draggingScrollbar && renderContext.canClick(true)) {
            this.draggingScrollbar = false;
         }

         scissors.resetScissor(nvgContext, scissorRegion);
         renderContext.popRegion(inputRegion);
         float scrollDelta = (float)renderContext.getScrollDelta();
         if (scrollDelta != 0.0F) {
            this.scrollOffset += scrollDelta;
            if (this.scrollOffset > 0.0F) {
               this.scrollOffset = 0.0F;
            } else if (this.scrollOffset < (float)(-contentHeight + 728)) {
               this.scrollOffset = (float)(-contentHeight + 728);
            }

            this.scrollAnimation = new EaseOutQuad(150, this.animatedScroll, this.scrollOffset, false);
            this.lastScrollTime = System.currentTimeMillis();
         } else if (this.scrollAnimation != null && this.scrollAnimation.isFinished()) {
            this.scrollAnimation = null;
         }

         if (!(thumbHeight > 727.0F)) {
            float thumbOffset = this.animatedScroll / (float)contentHeight * 720.0F;
            boolean leftButtonDown = ClientPlatform.getMouseInput().isLeftButtonDown();
            boolean thumbHovered = renderContext.isMouseOverDirect((float)(x + 1042), (float)((int)((float)y - thumbOffset)), 12.0F, (float)((int)thumbHeight));
            boolean recentlyScrolled = System.currentTimeMillis() - this.lastScrollTime < 1000L;

            if (thumbHovered && leftButtonDown && !this.mouseDown) {
               this.dragStartY = renderContext.getMouseY();
               this.draggingScrollbar = true;
            }

            this.mouseDown = leftButtonDown;
            if (this.draggingScrollbar) {
               this.scrollOffset = -(renderContext.getMouseY() - this.dragStartY) * (float)contentHeight / 728.0F;
               if (this.scrollOffset > 0.0F) {
                  this.scrollOffset = 0.0F;
               } else if (this.scrollOffset < (float)(-contentHeight + 728)) {
                  this.scrollOffset = (float)(-contentHeight + 728);
               }

               this.scrollAnimation = new EaseOutQuad(150, this.animatedScroll, this.scrollOffset, false);
            }

            float thumbX = (float)(x + 1048);
            float thumbY = (float)y - thumbOffset;
            ColorAnimation thumbPalette = this.scrollbarPalette;
            NanoVGHelper thumbRenderer = NanoVGHelper.INSTANCE;
            int stateColor = thumbPalette.getColor(thumbHovered || recentlyScrolled, this.draggingScrollbar);
            thumbRenderer.drawRoundedRect(nvgContext, thumbX, thumbY, 4.0F, thumbHeight, stateColor, 4.0F);
         }
      }
   }
}
