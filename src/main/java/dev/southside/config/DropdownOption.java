package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import dev.southside.data.ColorPalette;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.EaseOutQuadAnimation;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.SvgIcon;
import dev.southside.gui.widget.TextInputWidget;
import dev.southside.util.ClientPlatform;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import dev.southside.util.render.SvgIcons;
import java.awt.Color;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class DropdownOption extends BasicOption {
   public final String[] options;
   public final List<String> filteredOptions;
   public final AnimatedPalette backgroundColor = new AnimatedPalette(ColorPalette.secondary);
   public final AnimatedPalette expandButtonColor = new AnimatedPalette(new ColorPalette(-15445300, -15112193, -15112193));
   public final AnimatedPalette scrollbarColor = new AnimatedPalette(new ColorPalette(-868795579, -13157563, -13157563), 200);
   public final TextInputWidget searchField;
   public boolean open = false;
   public Rect savedScissor = null;
   public Animation scrollAnimation = null;
   public float scrollOffset = 0.0F;
   public long lastScrollTime = 0L;
   public boolean mouseDown = false;
   public boolean draggingScrollbar = false;
   public float dragStartMouseY = 0.0F;
   public float animatedScrollOffset = 0.0F;
   public RenderContext graphics;

   public DropdownOption(Field field, Object boundObject, String displayName, String tooltipText, String groupName, String categoryName, int layoutColumn, String[] options) {
      super(field, boundObject, displayName, tooltipText, groupName, categoryName, layoutColumn);
      this.options = options;
      this.filteredOptions = new ArrayList<>(options.length);
      this.filteredOptions.addAll(Arrays.asList(options));
      short inputWidth;
      if (layoutColumn != 1) {
         inputWidth = 640;
      } else {
         inputWidth = 256;
      }

      float cornerRadius = 12.0F;
      SvgIcon searchIcon = SvgIcons.searchIcon;
      String placeholder = "Search...";
      boolean password = false;
      boolean multiline = false;
      byte inputHeight = 32;
      this.searchField = new TextInputWidget(inputWidth, inputHeight, placeholder, multiline, password, searchIcon, cornerRadius);
   }

   @Override
   public void renderOverlay(long nvgContext, int x, int y, RenderContext renderContext) {
      super.renderOverlay(nvgContext, x, y, renderContext);
      if (!this.open) {
         this.resetState(false);
      } else {
         if (this.draggingScrollbar) {
            renderContext.pushFullScreenRegion();
         }

         NanoVGRenderer renderer = NanoVGRenderer.instance;
         boolean headerHovered = this.layoutColumn == 1 ? renderContext.isMouseOver((float)(x + 224), (float)y, 256.0F, 32.0F, true) : renderContext.isMouseOver((float)(x + 352), (float)y, 640.0F, 32.0F, true);

         this.searchField.setValidationError(this.filteredOptions.isEmpty());
         if (headerHovered && ClientPlatform.getMouseInput().isLeftButtonDown()) {
            renderer.setAlpha(nvgContext, 0.8F);
         }

         if (this.layoutColumn == 1) {
            this.searchField.draw(nvgContext, (float)(x + 224), (float)y, renderContext);
         } else {
            this.searchField.draw(nvgContext, (float)(x + 352), (float)y, renderContext);
         }

         if (!this.filteredOptions.isEmpty()) {
            if (this.layoutColumn == 1) {
               renderer.setAlpha(nvgContext, 1.0F);
               renderer.drawRoundedRect(
                  nvgContext,
                  (float)(x + 224),
                  (float)(y + 40),
                  256.0F,
                  (float)(Math.min(this.filteredOptions.size(), 10) * 32 + 8),
                  -14539994,
                  12.0F
               );
               renderer.drawRoundedOutline(
                  nvgContext,
                  (float)(x + 223),
                  (float)(y + 39),
                  258.0F,
                  (float)(Math.min(this.filteredOptions.size(), 10) * 32 + 10),
                  new Color(204, 204, 204, 77).getRGB(),
                  12.0F,
                  1.0F
               );
               ScissorStack narrowScissorStack = ScissorStack.instance;
               Rect narrowClip = null;
               if (this.filteredOptions.size() > 10) {
                  narrowClip = narrowScissorStack.pushScissor(nvgContext, (float)(x + 224), (float)(y + 40), 256.0F, 328.0F);
               }

               float narrowVisibleHeight = (float)(Math.min(this.filteredOptions.size(), 10) * 32 + 8);
               boolean narrowListHovered = renderContext.isMouseOver((float)(x + 224), (float)(y + 40), 256.0F, narrowVisibleHeight, true);
               if (this.open && narrowListHovered) {
                  renderContext.lockScroll();
               }

               float narrowScrollOffset = this.scrollAnimation != null ? this.scrollAnimation.getCurrentValue() : this.scrollOffset;

               this.animatedScrollOffset = narrowScrollOffset;
               float narrowContentHeight = (float)(this.filteredOptions.size() * 32 + 8);
               float narrowThumbHeight = narrowVisibleHeight / narrowContentHeight * narrowVisibleHeight;
               float scrollDelta = (float)renderContext.getScrollDelta(true);
               if (scrollDelta != 0.0F) {
                  this.scrollOffset += scrollDelta;
                  if (this.scrollOffset > 0.0F) {
                     this.scrollOffset = 0.0F;
                  } else if (this.scrollOffset < -narrowContentHeight + narrowVisibleHeight) {
                     this.scrollOffset = -narrowContentHeight + narrowVisibleHeight;
                  }

                  this.scrollAnimation = new EaseOutQuadAnimation(150, this.animatedScrollOffset, this.scrollOffset, false);
                  this.lastScrollTime = System.currentTimeMillis();
               } else if (this.scrollAnimation != null && this.scrollAnimation.isFinished()) {
                  this.scrollAnimation = null;
               }

               float narrowRowY = (float)(y + 44) + this.animatedScrollOffset;

               for (String narrowOption : this.filteredOptions) {
                  int narrowTextColor = -855638017;
                  boolean narrowRowHovered = renderContext.isMouseOver((float)(x + 224), narrowRowY, 252.0F, 32.0F, true);
                  if (narrowRowHovered && ClientPlatform.getMouseInput().isLeftButtonDown()) {
                     renderer.drawRoundedRect(nvgContext, (float)(x + 228), narrowRowY + 2.0F, 248.0F, 28.0F, -871217230, 8.0F);
                  } else if (narrowRowHovered) {
                     renderer.drawRoundedRect(nvgContext, (float)(x + 228), narrowRowY + 2.0F, 248.0F, 28.0F, -15579214, 8.0F);
                     narrowTextColor = -1;
                  }

                  if (narrowRowHovered) {
                     RenderContext narrowClickContext;
                     boolean narrowNotDragging;
                     if (this.draggingScrollbar) {
                        narrowNotDragging = false;
                        narrowClickContext = renderContext;
                     } else {
                        narrowNotDragging = true;
                        narrowClickContext = renderContext;
                     }

                     if (narrowClickContext.canClick(narrowNotDragging)) {
                        try {
                           Integer narrowSelectedIndex = Arrays.asList(this.options).indexOf(narrowOption);
                           this.writeFieldValue(narrowSelectedIndex);
                        } catch (IllegalAccessException illegalAccessException) {
                        }

                        this.open = false;
                        this.backgroundColor.setPalette(ColorPalette.secondary);
                        renderContext.unlockScroll();
                        if (this.savedScissor != null && !this.draggingScrollbar) {
                           renderContext.popRegion(this.savedScissor);
                        }
                     }
                  }

                  renderer.drawTextLeftTop(nvgContext, narrowOption, (float)(x + 240), narrowRowY + 18.0F, narrowTextColor, 14.0F, FontRegistry.defaultFont);
                  narrowRowY += 32.0F;
               }

               if (narrowClip != null) {
                  narrowScissorStack.removeScissor(nvgContext, narrowClip);
               }

               if (this.draggingScrollbar && renderContext.canClick(true)) {
                  this.draggingScrollbar = false;
                  renderContext.clearRegions();
               }

               if (!(narrowThumbHeight >= narrowVisibleHeight)) {
                  float narrowThumbOffset = this.animatedScrollOffset / narrowContentHeight * (narrowVisibleHeight - 8.0F) - 45.0F;
                  boolean narrowLeftButtonDown = ClientPlatform.getMouseInput().isLeftButtonDown();
                  boolean narrowThumbHovered = renderContext.isMouseOver((float)(x + 476), (float)y - narrowThumbOffset, 12.0F, (float)((int)narrowThumbHeight - 5), true);
                  boolean narrowRecentlyScrolled = System.currentTimeMillis() - this.lastScrollTime < 1000L;

                  if (narrowThumbHovered && narrowLeftButtonDown && !this.mouseDown) {
                     this.dragStartMouseY = renderContext.getMouseY();
                     this.draggingScrollbar = true;
                  }

                  this.mouseDown = narrowLeftButtonDown;
                  if (this.draggingScrollbar) {
                     this.scrollOffset = -(renderContext.getMouseY() - this.dragStartMouseY) * narrowContentHeight / narrowVisibleHeight;
                     if (this.scrollOffset > 0.0F) {
                        this.scrollOffset = 0.0F;
                     } else if (this.scrollOffset < -narrowContentHeight + narrowVisibleHeight) {
                        this.scrollOffset = -narrowContentHeight + narrowVisibleHeight;
                     }

                     this.scrollAnimation = new EaseOutQuadAnimation(150, this.animatedScrollOffset, this.scrollOffset, false);
                  }

                  float scrollbarX = (float)(x + 476);
                  float scrollbarY = (float)y - narrowThumbOffset;
                  float scrollbarHeight = narrowThumbHeight - 5.0F;
                  AnimatedPalette palette = this.scrollbarColor;
                  NanoVGRenderer scrollbarRenderer = NanoVGRenderer.instance;
                  boolean highlighted = narrowThumbHovered || narrowRecentlyScrolled;
                  int stateColor = palette.getStateColor(highlighted, this.draggingScrollbar);
                  scrollbarRenderer.drawRoundedRect(nvgContext, scrollbarX, scrollbarY, 4.0F, scrollbarHeight, stateColor, 4.0F);
               }

               if (narrowListHovered && this.open) {
                  renderContext.lockScroll();
               }
            } else {
               renderer.setAlpha(nvgContext, 1.0F);
               renderer.drawRoundedRect(
                  nvgContext,
                  (float)(x + 352),
                  (float)(y + 40),
                  640.0F,
                  (float)(Math.min(this.filteredOptions.size(), 10) * 32 + 8),
                  -14539994,
                  12.0F
               );
               renderer.drawRoundedOutline(
                  nvgContext,
                  (float)(x + 351),
                  (float)(y + 39),
                  642.0F,
                  (float)(Math.min(this.filteredOptions.size(), 10) * 32 + 10),
                  new Color(204, 204, 204, 77).getRGB(),
                  12.0F,
                  1.0F
               );
               ScissorStack wideScissorStack = ScissorStack.instance;
               Rect wideClip = null;
               if (this.filteredOptions.size() > 10) {
                  wideClip = wideScissorStack.pushScissor(nvgContext, (float)(x + 352), (float)(y + 40), 640.0F, 328.0F);
               }

               float wideVisibleHeight = (float)(Math.min(this.filteredOptions.size(), 10) * 32 + 8);
               boolean wideListHovered = renderContext.isMouseOver((float)(x + 352), (float)(y + 40), 640.0F, wideVisibleHeight, true);
               if (this.open && wideListHovered) {
                  renderContext.lockScroll();
               }

               float wideScrollOffset = this.scrollAnimation != null ? this.scrollAnimation.getCurrentValue() : this.scrollOffset;

               this.animatedScrollOffset = wideScrollOffset;
               float wideContentHeight = (float)(this.filteredOptions.size() * 32 + 8);
               float wideThumbHeight = wideVisibleHeight / wideContentHeight * wideVisibleHeight;
               float wideScrollDelta = (float)renderContext.getScrollDelta(true);
               if (wideScrollDelta != 0.0F) {
                  this.scrollOffset += wideScrollDelta;
                  if (this.scrollOffset > 0.0F) {
                     this.scrollOffset = 0.0F;
                  } else if (this.scrollOffset < -wideContentHeight + wideVisibleHeight) {
                     this.scrollOffset = -wideContentHeight + wideVisibleHeight;
                  }

                  this.scrollAnimation = new EaseOutQuadAnimation(150, this.animatedScrollOffset, this.scrollOffset, false);
                  this.lastScrollTime = System.currentTimeMillis();
               } else if (this.scrollAnimation != null && this.scrollAnimation.isFinished()) {
                  this.scrollAnimation = null;
               }

               float wideRowY = (float)(y + 44) + this.animatedScrollOffset;

               for (String wideOption : this.filteredOptions) {
                  int wideTextColor = -855638017;
                  boolean wideRowHovered = renderContext.isMouseOver((float)(x + 352), wideRowY, 640.0F, 36.0F, true);
                  if (wideRowHovered && ClientPlatform.getMouseInput().isLeftButtonDown()) {
                     renderer.drawRoundedRect(nvgContext, (float)(x + 356), wideRowY + 2.0F, 632.0F, 28.0F, -871217230, 8.0F);
                  } else if (wideRowHovered) {
                     renderer.drawRoundedRect(nvgContext, (float)(x + 356), wideRowY + 2.0F, 632.0F, 28.0F, -15579214, 8.0F);
                     wideTextColor = -1;
                  }

                  renderer.drawTextLeftTop(nvgContext, wideOption, (float)(x + 368), wideRowY + 18.0F, wideTextColor, 14.0F, FontRegistry.defaultFont);
                  if (wideRowHovered) {
                     RenderContext wideClickContext;
                     boolean wideNotDragging;
                     if (this.draggingScrollbar) {
                        wideNotDragging = false;
                        wideClickContext = renderContext;
                     } else {
                        wideNotDragging = true;
                        wideClickContext = renderContext;
                     }

                     if (wideClickContext.canClick(wideNotDragging)) {
                        try {
                           Integer wideSelectedIndex = Arrays.asList(this.options).indexOf(wideOption);
                           this.writeFieldValue(wideSelectedIndex);
                        } catch (IllegalAccessException illegalAccessException2) {
                        }

                        this.open = false;
                        this.backgroundColor.setPalette(ColorPalette.secondary);
                        renderContext.unlockScroll();
                        if (this.savedScissor != null && !this.draggingScrollbar) {
                           renderContext.popRegion(this.savedScissor);
                        }
                     }
                  }

                  wideRowY += 32.0F;
               }

               if (wideClip != null) {
                  wideScissorStack.removeScissor(nvgContext, wideClip);
               }

               if (this.draggingScrollbar && renderContext.canClick(true)) {
                  this.draggingScrollbar = false;
                  renderContext.clearRegions();
               }

               if (!(wideThumbHeight >= wideVisibleHeight)) {
                  float wideThumbOffset = this.animatedScrollOffset / wideContentHeight * (wideVisibleHeight - 8.0F) - 45.0F;
                  boolean wideLeftButtonDown = ClientPlatform.getMouseInput().isLeftButtonDown();
                  boolean wideThumbHovered = renderContext.isMouseOver((float)(x + 988), (float)y - wideThumbOffset, 12.0F, (float)((int)wideThumbHeight - 5), true);
                  boolean wideRecentlyScrolled = System.currentTimeMillis() - this.lastScrollTime < 1000L;

                  if (wideThumbHovered && wideLeftButtonDown && !this.mouseDown) {
                     this.dragStartMouseY = renderContext.getMouseY();
                     this.draggingScrollbar = true;
                  }

                  this.mouseDown = wideLeftButtonDown;
                  if (this.draggingScrollbar) {
                     this.scrollOffset = -(renderContext.getMouseY() - this.dragStartMouseY) * wideContentHeight / wideVisibleHeight;
                     if (this.scrollOffset > 0.0F) {
                        this.scrollOffset = 0.0F;
                     } else if (this.scrollOffset < -wideContentHeight + wideVisibleHeight) {
                        this.scrollOffset = -wideContentHeight + wideVisibleHeight;
                     }

                     this.scrollAnimation = new EaseOutQuadAnimation(150, this.animatedScrollOffset, this.scrollOffset, false);
                  }

                  float scrollbarX = (float)(x + 988);
                  float scrollbarY = (float)y - wideThumbOffset;
                  float scrollbarHeight = wideThumbHeight - 5.0F;
                  AnimatedPalette palette = this.scrollbarColor;
                  NanoVGRenderer scrollbarRenderer = NanoVGRenderer.instance;
                  boolean highlighted = wideThumbHovered || wideRecentlyScrolled;
                  int stateColor = palette.getStateColor(highlighted, this.draggingScrollbar);
                  scrollbarRenderer.drawRoundedRect(nvgContext, scrollbarX, scrollbarY, 4.0F, scrollbarHeight, stateColor, 4.0F);
               }

               if (wideListHovered && this.open) {
                  renderContext.lockScroll();
               }
            }

            renderer.setAlpha(nvgContext, 1.0F);
         }
      }
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      this.graphics = renderContext;
      NanoVGRenderer renderer = NanoVGRenderer.instance;
      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }

      renderer.drawTextLeftTop(nvgContext, this.displayName, (float)x, (float)(y + 16), this.textColor, 14.0F, FontRegistry.defaultFont);
      boolean headerHovered;
      if (this.layoutColumn == 1) {
         boolean narrowHeaderHovered = renderContext.isMouseOverDirect((float)(x + 224), (float)y, 256.0F, 32.0F) && this.isConditionMet();

         headerHovered = narrowHeaderHovered;
      } else {
         boolean wideHeaderHovered = renderContext.isMouseOverDirect((float)(x + 352), (float)y, 640.0F, 32.0F) && this.isConditionMet();

         headerHovered = wideHeaderHovered;
      }

      updateOpenState: {
         if (!headerHovered || !renderContext.isClickReady()) {
            if (!this.open) {
               break updateOpenState;
            }

            RenderContext clickContext;
            boolean notDraggingScrollbar;
            if (this.draggingScrollbar) {
               notDraggingScrollbar = false;
               clickContext = renderContext;
            } else {
               notDraggingScrollbar = true;
               clickContext = renderContext;
            }

            if (!clickContext.canClick(notDraggingScrollbar)
               || (this.layoutColumn != 1 || renderContext.isMouseOver((float)(x + 224), (float)(y + 40), 256.0F, (float)(this.filteredOptions.size() * 32), true))
                  && (
                     this.layoutColumn != 2
                        || renderContext.isMouseOver((float)(x + 352), (float)(y + 40), 640.0F, (float)(this.filteredOptions.size() * 32), true)
                  )) {
               break updateOpenState;
            }
         }

         boolean newOpen = !(this.open);

         this.open = newOpen;
         if (!this.open) {
            renderContext.unlockScroll();
            renderContext.clearRegions();
            if (this.savedScissor != null) {
               renderContext.popRegion(this.savedScissor);
            }
         } else {
            this.savedScissor = renderContext.pushFullScreenRegion();
            this.searchField.onClick(42436412329213L);
            this.filteredOptions.clear();

            for (String optionText : this.options) {
               if (optionText.toLowerCase(Locale.ENGLISH).contains(this.searchField.getText().toLowerCase(Locale.ENGLISH))) {
                  this.filteredOptions.add(optionText);
               }
            }
         }

         AnimatedPalette paletteToUpdate;
         ColorPalette nextPalette;
         if (!this.open) {
            AnimatedPalette inactivePalette = this.backgroundColor;
            nextPalette = ColorPalette.secondary;
            paletteToUpdate = inactivePalette;
         } else {
            nextPalette = ColorPalette.primary;
            paletteToUpdate = this.backgroundColor;
         }

         paletteToUpdate.setPalette(nextPalette);
      }

      if (!this.open) {
         int selectedIndex = 0;

         try {
            selectedIndex = (Integer)this.readFieldValue();
         } catch (IllegalAccessException illegalAccessException) {
         }

         if (headerHovered && ClientPlatform.getMouseInput().isLeftButtonDown()) {
            renderer.setAlpha(nvgContext, 0.8F);
         }

         if (this.layoutColumn == 1) {
            float backgroundX = (float)(x + 224);
            float backgroundY = (float)y;
            AnimatedPalette palette = this.backgroundColor;
            boolean pressed = false;
            if (!headerHovered) {
               palette = this.backgroundColor;
            } else {
               pressed = ClientPlatform.getMouseInput().isLeftButtonDown();
            }

            int stateColor = palette.getStateColor(headerHovered, pressed);
            renderer.drawRoundedRect(nvgContext, backgroundX, backgroundY, 256.0F, 32.0F, stateColor, 12.0F);
            renderer.drawTextLeftTop(nvgContext, this.options[selectedIndex], (float)(x + 236), (float)(y + 16), -855638017, 14.0F, FontRegistry.defaultFont);
            renderer.drawRoundedRect(
               nvgContext, (float)(x + 452), (float)(y + 4), 24.0F, 24.0F, this.expandButtonColor.getStateColor(headerHovered, false), 8.0F
            );
            renderer.drawSvgIcon(nvgContext, SvgIcons.alj, (float)(x + 452), (float)(y + 4), 24.0F, 24.0F);
         } else {
            float backgroundX = (float)(x + 352);
            float backgroundY = (float)y;
            AnimatedPalette palette = this.backgroundColor;
            boolean pressed = false;
            if (!headerHovered) {
               palette = this.backgroundColor;
            } else {
               pressed = ClientPlatform.getMouseInput().isLeftButtonDown();
            }

            int stateColor = palette.getStateColor(headerHovered, pressed);
            renderer.drawRoundedRect(nvgContext, backgroundX, backgroundY, 640.0F, 32.0F, stateColor, 12.0F);
            renderer.drawTextLeftTop(nvgContext, this.options[selectedIndex], (float)(x + 364), (float)(y + 16), -855638017, 14.0F, FontRegistry.defaultFont);
            renderer.drawRoundedRect(
               nvgContext, (float)(x + 964), (float)(y + 4), 24.0F, 24.0F, this.expandButtonColor.getStateColor(headerHovered, false), 8.0F
            );
            renderer.drawSvgIcon(nvgContext, SvgIcons.alj, (float)(x + 964), (float)(y + 4), 24.0F, 24.0F);
         }

         renderer.setAlpha(nvgContext, 1.0F);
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
   }

   public void resetState(boolean releaseInput) {
      super.onFocusLost();
      this.searchField.setText("");
      this.animatedScrollOffset = 0.0F;
      this.scrollOffset = 0.0F;
      this.lastScrollTime = 0L;
      this.scrollAnimation = null;
      if (releaseInput && this.graphics != null) {
         this.graphics.unlockScroll();
         this.graphics.clearRegions();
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

   @Override
   public void onKeyPressed(int keyCode) {
      super.onKeyPressed(keyCode);
      this.searchField.keyPressed(keyCode);
      if (this.open) {
         this.filteredOptions.clear();

         for (String optionText : this.options) {
            if (optionText.toLowerCase(Locale.ENGLISH).contains(this.searchField.getText().toLowerCase(Locale.ENGLISH))) {
               this.filteredOptions.add(optionText);
            }
         }
      }
   }
}
