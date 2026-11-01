package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import cc.polyfrost.oneconfig.gui.animations.ColorAnimation;
import cc.polyfrost.oneconfig.internal.assets.Colors;
import cc.polyfrost.oneconfig.internal.assets.SVGs;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.scissor.Scissor;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import cc.polyfrost.oneconfig.utils.color.ColorPalette;
import cc.polyfrost.oneconfig.gui.animations.Animation;
import cc.polyfrost.oneconfig.gui.animations.EaseOutQuad;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.TextInputWidget;
import dev.southside.utils.ClientPlatform;
import java.awt.Color;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class ConfigDropdown extends BasicOption {
   private final String[] options;
   private final List<String> filteredOptions;
   private final ColorAnimation backgroundColor = new ColorAnimation(ColorPalette.SECONDARY);
   private final ColorAnimation expandButtonColor = new ColorAnimation(new ColorPalette(Colors.PRIMARY_600, Colors.PRIMARY_500, Colors.PRIMARY_500));
   private final ColorAnimation scrollbarColor = new ColorAnimation(new ColorPalette(Colors.GRAY_400_80, Colors.GRAY_400, Colors.GRAY_400), 200);
   private final TextInputWidget searchField;
   private boolean open;
   private Scissor savedScissor;
   private Animation scrollAnimation;
   private float scrollOffset;
   private long lastScrollTime;
   private boolean mouseDown;
   private boolean draggingScrollbar;
   private float dragStartMouseY;
   private float animatedScrollOffset;
   private RenderContext context;

   public ConfigDropdown(Field field, Object boundObject, String displayName, String description,
                         String category, String subcategory, int size, String[] options) {
      super(field, boundObject, displayName, description, category, subcategory, size);
      this.options = options;
      this.filteredOptions = new ArrayList<>(options.length);
      this.filteredOptions.addAll(Arrays.asList(options));
      this.searchField = new TextInputWidget(size != 1 ? 640 : 256, 32, "Search...", false, false, SVGs.SEARCH_SM, 12.0F);
   }

   @Override
   public void renderOverlay(long nvgContext, int x, int y, RenderContext renderContext) {
      super.renderOverlay(nvgContext, x, y, renderContext);
      if (!this.open) {
         this.resetState(false);
         return;
      }
      if (this.draggingScrollbar) {
         renderContext.pushFullScreenRegion();
      }

      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      boolean narrow = this.layoutColumn == 1;
      int contentX = x + (narrow ? 224 : 352);
      int width = narrow ? 256 : 640;
      boolean headerHovered = renderContext.isMouseOver(contentX, y, width, 32.0F, true);
      this.searchField.setValidationError(this.filteredOptions.isEmpty());
      if (headerHovered && ClientPlatform.getMouseInput().isLeftButtonDown()) {
         renderer.setAlpha(nvgContext, 0.8F);
      }
      this.searchField.draw(nvgContext, contentX, y, renderContext);
      if (this.filteredOptions.isEmpty()) {
         return;
      }

      renderer.setAlpha(nvgContext, 1.0F);
      renderer.drawRoundedRect(nvgContext, contentX, y + 40, width,
         Math.min(this.filteredOptions.size(), 10) * 32 + 8, Colors.GRAY_700, 12.0F);
      renderer.drawRoundedOutline(nvgContext, contentX - 1, y + 39, width + 2,
         Math.min(this.filteredOptions.size(), 10) * 32 + 10, new Color(204, 204, 204, 77).getRGB(), 12.0F, 1.0F);
      ScissorHelper scissors = ScissorHelper.INSTANCE;
      Scissor clip = null;
      if (this.filteredOptions.size() > 10) {
         clip = scissors.scissor(nvgContext, contentX, y + 40, width, 328.0F);
      }

      float visibleHeight = Math.min(this.filteredOptions.size(), 10) * 32 + 8;
      boolean listHovered = renderContext.isMouseOver(contentX, y + 40, width, visibleHeight, true);
      if (this.open && listHovered) {
         renderContext.lockScroll();
      }
      this.animatedScrollOffset = this.scrollAnimation != null ? this.scrollAnimation.getCurrentValue() : this.scrollOffset;
      float contentHeight = this.filteredOptions.size() * 32 + 8;
      float thumbHeight = visibleHeight / contentHeight * visibleHeight;
      this.updateScroll(renderContext, visibleHeight, contentHeight);
      this.drawRows(nvgContext, contentX, y, width, narrow, renderContext);

      if (clip != null) {
         scissors.resetScissor(nvgContext, clip);
      }
      if (this.draggingScrollbar && renderContext.canClick(true)) {
         this.draggingScrollbar = false;
         renderContext.clearRegions();
      }
      this.drawScrollbar(nvgContext, contentX + width - 4, y, thumbHeight, visibleHeight, contentHeight, renderContext);
      if (listHovered && this.open) {
         renderContext.lockScroll();
      }
   }

   private void updateScroll(RenderContext renderContext, float visibleHeight, float contentHeight) {
      float scrollDelta = (float)renderContext.getScrollDelta(true);
      if (scrollDelta != 0.0F) {
         this.scrollOffset += scrollDelta;
         this.animateScroll(visibleHeight, contentHeight);
         this.lastScrollTime = System.currentTimeMillis();
      } else if (this.scrollAnimation != null && this.scrollAnimation.isFinished()) {
         this.scrollAnimation = null;
      }
   }

   private void animateScroll(float visibleHeight, float contentHeight) {
      if (this.scrollOffset > 0.0F) {
         this.scrollOffset = 0.0F;
      } else if (this.scrollOffset < -contentHeight + visibleHeight) {
         this.scrollOffset = -contentHeight + visibleHeight;
      }
      this.scrollAnimation = new EaseOutQuad(150, this.animatedScrollOffset, this.scrollOffset, false);
   }

   private void drawRows(long nvgContext, int x, int y, int width, boolean narrow, RenderContext renderContext) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      float rowY = y + 44 + this.animatedScrollOffset;
      for (String option : this.filteredOptions) {
         int color = Colors.WHITE_80;
         boolean hovered = renderContext.isMouseOver(x, rowY, narrow ? 252.0F : 640.0F, narrow ? 32.0F : 36.0F, true);
         if (hovered && ClientPlatform.getMouseInput().isLeftButtonDown()) {
            renderer.drawRoundedRect(nvgContext, x + 4, rowY + 2.0F, width - 8, 28.0F, Colors.PRIMARY_700_80, 8.0F);
         } else if (hovered) {
            renderer.drawRoundedRect(nvgContext, x + 4, rowY + 2.0F, width - 8, 28.0F, Colors.PRIMARY_700, 8.0F);
            color = Colors.WHITE;
         }
         if (narrow) {
            this.selectOptionOnClick(option, hovered, renderContext);
         }
         renderer.drawTextLeftTop(nvgContext, option, x + 16, rowY + 18.0F, color, 14.0F, Fonts.defaultFont);
         if (!narrow) {
            this.selectOptionOnClick(option, hovered, renderContext);
         }
         rowY += 32.0F;
      }
   }

   private void selectOptionOnClick(String option, boolean hovered, RenderContext renderContext) {
      if (!hovered || !renderContext.canClick(!this.draggingScrollbar)) {
         return;
      }
      try {
         this.writeFieldValue(Arrays.asList(this.options).indexOf(option));
      } catch (IllegalAccessException ignored) {
      }
      this.open = false;
      this.backgroundColor.setPalette(ColorPalette.SECONDARY);
      renderContext.unlockScroll();
      if (this.savedScissor != null && !this.draggingScrollbar) {
         renderContext.popRegion(this.savedScissor);
      }
   }

   private void drawScrollbar(long nvgContext, int x, int y, float thumbHeight,
                              float visibleHeight, float contentHeight, RenderContext renderContext) {
      if (thumbHeight >= visibleHeight) {
         return;
      }
      float thumbOffset = this.animatedScrollOffset / contentHeight * (visibleHeight - 8.0F) - 45.0F;
      boolean leftButtonDown = ClientPlatform.getMouseInput().isLeftButtonDown();
      boolean hovered = renderContext.isMouseOver(x, y - thumbOffset, 12.0F, (int)thumbHeight - 5, true);
      boolean recentlyScrolled = System.currentTimeMillis() - this.lastScrollTime < 1000L;
      if (hovered && leftButtonDown && !this.mouseDown) {
         this.dragStartMouseY = renderContext.getMouseY();
         this.draggingScrollbar = true;
      }
      this.mouseDown = leftButtonDown;
      if (this.draggingScrollbar) {
         this.scrollOffset = -(renderContext.getMouseY() - this.dragStartMouseY) * contentHeight / visibleHeight;
         this.animateScroll(visibleHeight, contentHeight);
      }
      int color = this.scrollbarColor.getColor(hovered || recentlyScrolled, this.draggingScrollbar);
      NanoVGHelper.INSTANCE.drawRoundedRect(nvgContext, x, y - thumbOffset, 4.0F, thumbHeight - 5.0F, color, 4.0F);
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      this.context = renderContext;
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }
      renderer.drawTextLeftTop(nvgContext, this.displayName, x, y + 16, this.textColor, 14.0F, Fonts.defaultFont);
      int contentX = x + (this.layoutColumn == 1 ? 224 : 352);
      int width = this.layoutColumn == 1 ? 256 : 640;
      boolean hovered = renderContext.isMouseOverDirect(contentX, y, width, 32.0F) && this.isConditionMet();
      if (hovered && renderContext.isClickReady() || this.isOutsideClick(x, y, renderContext)) {
         this.open = !this.open;
         if (!this.open) {
            renderContext.unlockScroll();
            renderContext.clearRegions();
            if (this.savedScissor != null) {
               renderContext.popRegion(this.savedScissor);
            }
         } else {
            this.savedScissor = renderContext.pushFullScreenRegion();
            this.searchField.onClick();
            this.refreshFilteredOptions();
         }
         this.backgroundColor.setPalette(this.open ? ColorPalette.PRIMARY : ColorPalette.SECONDARY);
      }

      if (!this.open) {
         int selectedIndex = 0;
         try {
            selectedIndex = (Integer)this.readFieldValue();
         } catch (IllegalAccessException ignored) {
         }
         if (hovered && ClientPlatform.getMouseInput().isLeftButtonDown()) {
            renderer.setAlpha(nvgContext, 0.8F);
         }
         int color = this.backgroundColor.getColor(hovered, hovered && ClientPlatform.getMouseInput().isLeftButtonDown());
         renderer.drawRoundedRect(nvgContext, contentX, y, width, 32.0F, color, 12.0F);
         renderer.drawTextLeftTop(nvgContext, this.options[selectedIndex], contentX + 12, y + 16, Colors.WHITE_80, 14.0F, Fonts.defaultFont);
         renderer.drawRoundedRect(nvgContext, contentX + width - 28, y + 4, 24.0F, 24.0F,
            this.expandButtonColor.getColor(hovered, false), 8.0F);
         renderer.drawSvgIcon(nvgContext, SVGs.DROPDOWN_LIST, contentX + width - 28, y + 4, 24.0F, 24.0F);
         renderer.setAlpha(nvgContext, 1.0F);
      }
   }

   private boolean isOutsideClick(int x, int y, RenderContext renderContext) {
      return this.open && renderContext.canClick(!this.draggingScrollbar)
         && (this.layoutColumn == 1 && !renderContext.isMouseOver(x + 224, y + 40, 256.0F, this.filteredOptions.size() * 32, true)
          || this.layoutColumn == 2 && !renderContext.isMouseOver(x + 352, y + 40, 640.0F, this.filteredOptions.size() * 32, true));
   }

   private void refreshFilteredOptions() {
      this.filteredOptions.clear();
      String query = this.searchField.getText().toLowerCase(Locale.ENGLISH);
      for (String option : this.options) {
         if (option.toLowerCase(Locale.ENGLISH).contains(query)) {
            this.filteredOptions.add(option);
         }
      }
   }

   @Override
   public boolean isTooltipHoveredLong() {
      return super.isTooltipHoveredLong() && !this.open;
   }

   @Override
   public void onCharTyped(int character) {
      super.onCharTyped(character);
      this.searchField.charTyped(character);
      if (this.open) {
         this.refreshFilteredOptions();
      }
   }

   @Override
   public void onKeyPressed(int keyCode) {
      super.onKeyPressed(keyCode);
      this.searchField.keyPressed(keyCode);
      if (this.open) {
         this.refreshFilteredOptions();
      }
   }

   private void resetState(boolean releaseInput) {
      super.onFocusLost();
      this.searchField.setText("");
      this.animatedScrollOffset = 0.0F;
      this.scrollOffset = 0.0F;
      this.lastScrollTime = 0L;
      this.scrollAnimation = null;
      if (releaseInput && this.context != null) {
         this.context.unlockScroll();
         this.context.clearRegions();
      }
   }

   @Override
   public void onFocusLost() {
      super.onFocusLost();
      this.resetState(true);
   }

   @Override
   public int getHeight() {
      return 32;
   }
}
