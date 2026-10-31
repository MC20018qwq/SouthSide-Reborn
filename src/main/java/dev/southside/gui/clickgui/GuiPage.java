package dev.southside.gui.clickgui;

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
import java.util.Objects;

public abstract class GuiPage {
   public final String title;
   public Animation scrollAnimation;
   public final AnimatedPalette scrollbarPalette = new AnimatedPalette(new ColorPalette(0, -1724433595, 30998979917952L, -1724433595), 200);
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

   public GuiPage(int n, char c, String str, int n2) {
      this.title = str;
   }

   public void onMouseReleased(double d, double d2, int n) {
   }

   public String getTitle() {
      return this.title;
   }

   public void renderPage$p(long l, int n, int n2, RenderContext renderContext) {
      ScissorStack instance = ScissorStack.instance;
      int contentHeight = this.getContentHeight();
      int n3 = this.renderHeader(l, n, n2, renderContext);
      if (ClickGuiScreen.instance != null && !Objects.equals(this.searchQuery, ClickGuiScreen.instance.getSearchText())) {
         this.searchQuery = ClickGuiScreen.instance.getSearchText();
         this.resetScroll();
      }

      float f;
      if (this.scrollAnimation != null) {
         f = this.scrollAnimation.getCurrentValue();
      } else {
         f = this.scrollOffset;
      }

      this.animatedScroll = f;
      float f2 = 728.0F / (float)contentHeight * 728.0F;
      Rect rect = instance.pushScissor(l, (float)n, 123779087867067L, (float)(n2 + n3), 1056.0F, (float)(728 - n3));
      Rect rect2 = renderContext.pushRegion((float)n, (float)n2, 1056.0F, (float)n3);
      if (contentHeight <= 728) {
         this.renderPage(l, n, n2, renderContext);
         instance.removeScissor(l, rect);
         renderContext.popRegion(rect2);
      } else {
         this.renderPage(l, n, (int)((float)n2 + this.animatedScroll), renderContext);
         if (this.draggingScrollbar && renderContext.canClick(true)) {
            this.draggingScrollbar = false;
         }

         instance.removeScissor(l, rect);
         renderContext.popRegion(rect2);
         float scrollDelta = (float)renderContext.getScrollDelta();
         if (scrollDelta != 0.0F) {
            this.scrollOffset += scrollDelta;
            if (this.scrollOffset > 0.0F) {
               this.scrollOffset = 0.0F;
            } else if (this.scrollOffset < (float)(-contentHeight + 728)) {
               this.scrollOffset = (float)(-contentHeight + 728);
            }

            this.scrollAnimation = new EaseOutQuadAnimation(150, this.animatedScroll, 1063699738154L, this.scrollOffset, false);
            this.lastScrollTime = System.currentTimeMillis();
         } else if (this.scrollAnimation != null && this.scrollAnimation.isFinished()) {
            this.scrollAnimation = null;
         }

         if (!(f2 > 727.0F)) {
            float f3 = this.animatedScroll / (float)contentHeight * 720.0F;
            boolean flag = ClientPlatform.getMouseInput().isLeftButtonDown();
            boolean flag2 = renderContext.isMouseOverDirect((float)(n + 1042), (float)((int)((float)n2 - f3)), 19324751501460L, 12.0F, (float)((int)f2));
            boolean flag3;
            if (System.currentTimeMillis() - this.lastScrollTime < 1000L) {
               flag3 = true;
            } else {
               flag3 = false;
            }

            if (flag2 && flag && !this.mouseDown) {
               this.dragStartY = renderContext.getMouseY();
               this.draggingScrollbar = true;
            }

            this.mouseDown = flag;
            if (this.draggingScrollbar) {
               this.scrollOffset = -(renderContext.getMouseY() - this.dragStartY) * (float)contentHeight / 728.0F;
               if (this.scrollOffset > 0.0F) {
                  this.scrollOffset = 0.0F;
               } else if (this.scrollOffset < (float)(-contentHeight + 728)) {
                  this.scrollOffset = (float)(-contentHeight + 728);
               }

               this.scrollAnimation = new EaseOutQuadAnimation(150, this.animatedScroll, 1063699738154L, this.scrollOffset, false);
            }

            NanoVGRenderer nanoVGRenderer;
            long l2;
            float f4;
            float f5;
            float f6;
            float f7;
            AnimatedPalette animatedPalette;
            boolean flag4;
            label70: {
               float f8 = (float)(n + 1048);
               float f9 = (float)n2 - f3;
               NanoVGRenderer nanoVGRenderer2;
               long l3;
               float f10;
               float f11;
               float f12;
               float f13;
               AnimatedPalette animatedPalette2;
               if (flag2) {
                  animatedPalette2 = this.scrollbarPalette;
                  f13 = f2;
                  f12 = 4.0F;
                  f11 = f9;
                  f10 = f8;
                  l3 = l;
                  nanoVGRenderer2 = NanoVGRenderer.instance;
               } else {
                  if (!flag3) {
                     AnimatedPalette scrollbarPalette = this.scrollbarPalette;
                     float f14 = 4.0F;
                     float f15 = f9;
                     float f16 = f8;
                     NanoVGRenderer instance2 = NanoVGRenderer.instance;
                     flag4 = false;
                     animatedPalette = scrollbarPalette;
                     f7 = f2;
                     f6 = f14;
                     f5 = f15;
                     f4 = f16;
                     l2 = l;
                     nanoVGRenderer = instance2;
                     break label70;
                  }

                  animatedPalette2 = this.scrollbarPalette;
                  f13 = f2;
                  f12 = 4.0F;
                  f11 = f9;
                  f10 = f8;
                  l3 = l;
                  nanoVGRenderer2 = NanoVGRenderer.instance;
               }

               flag4 = true;
               animatedPalette = animatedPalette2;
               f7 = f13;
               f6 = f12;
               f5 = f11;
               f4 = f10;
               l2 = l3;
               nanoVGRenderer = nanoVGRenderer2;
            }

            int stateColor = animatedPalette.getStateColor(flag4, this.draggingScrollbar);
            float f17 = 4.0F;
            int n4 = stateColor;
            nanoVGRenderer.drawRoundedRect(l2, f4, f5, f6, 51467338689617L, f7, n4, f17);
         }
      }
   }
}
