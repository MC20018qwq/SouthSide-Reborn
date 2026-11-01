package dev.southside.gui.widget;

import cc.polyfrost.oneconfig.utils.color.ColorPalette;
import cc.polyfrost.oneconfig.gui.animations.EaseOutQuad;
import cc.polyfrost.oneconfig.gui.animations.ColorAnimation;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import cc.polyfrost.oneconfig.renderer.asset.SVG;
import cc.polyfrost.oneconfig.internal.assets.SVGs;
import java.util.LinkedHashMap;
import java.util.Map.Entry;

public class DropdownWidget extends IconButton {
   public final LinkedHashMap<String, ColorAnimation> options;
   public int selectedIndex;
   public float maxLabelWidth = -1.0F;
   public float swingAngle;
   public final float textInsetX;
   public final float optionFontSize;
   public EaseOutQuad openAnimation = null;
   public RenderContext renderContext;

   @Override
   public void drawIcon(long context, SVG icon, float x, float y, float width, float height, int color) {
      if (this.swingAngle == 0.0F) {
         super.drawIcon(context, icon, x, y, width, height, color);
      } else {
         NanoVGHelper renderer = NanoVGHelper.INSTANCE;
         float centerX = x + width / 2.0F;
         float centerY = y + height / 2.0F;
         renderer.translate(context, centerX, centerY);
         renderer.rotate(context, this.swingAngle);
         renderer.drawSvgIconTinted(context, icon, -(width / 2.0F), -(height / 2.0F), width, height, color);
         renderer.rotate(context, -this.swingAngle);
         renderer.translate(context, -centerX, -centerY);
      }
   }

   public void onSelectionChanged(int selectedIndex) {
   }

   public int getSelectedIndex() {
      return this.selectedIndex;
   }

   @Override
   public void setSelected(boolean selected) {
      super.setSelected(selected);
      if (!selected) {
         this.renderContext.pushFullScreenRegion();
      }
   }

   @Override
   public void draw(long nvgContext, float x, float y, RenderContext renderContext) {
      NanoVGHelper instance = NanoVGHelper.INSTANCE;
      this.renderContext = renderContext;
      if (this.maxLabelWidth == -1.0F) {
         for (String label : this.options.keySet()) {
            this.maxLabelWidth = Math.max(this.maxLabelWidth, instance.getTextWidth(nvgContext, label, this.optionFontSize, Fonts.REGULAR));
         }

         this.maxLabelWidth = Math.max(this.maxLabelWidth, (float)this.width);
         this.width = (int)this.maxLabelWidth;
      }

      if (this.selected) {
         renderContext.clearRegions();
      }

      if (this.options.size() != 1 && this.openAnimation != null) {
         float expandedHeight = this.openAnimation.getCurrentValue();
         this.swingAngle = expandedHeight / ((float)(this.options.size() - 1) * this.optionFontSize * 2.0F) * 180.0F;
         float dropdownY = y + this.height;
         int backgroundColor = this.colorPalette != ColorPalette.TERTIARY ? this.fillColor : ColorPalette.SECONDARY.getNormalColor();
         instance.drawRoundedRect(nvgContext, x, dropdownY, this.maxLabelWidth, expandedHeight, backgroundColor, 8.0F);
         if (this.openAnimation.isFinished() && !this.openAnimation.isReversed() && this.selected) {
            float optionY = y + this.height;
            int optionIndex = 0;

            for (Entry<String, ColorAnimation> entry : this.options.entrySet()) {
               String label = entry.getKey();
               ColorAnimation animation = entry.getValue();
               if (optionIndex == this.selectedIndex) {
                  optionIndex++;
               } else {
                  boolean hovered = renderContext.isMouseOverDirect(x, optionY, this.maxLabelWidth, 24.0F);
                  boolean pressed = hovered && renderContext.canClick(true);

                  instance.drawRoundedRect(
                     nvgContext, x, optionY, this.maxLabelWidth, this.optionFontSize * 2.0F, animation.getColor(hovered, pressed), 8.0F
                  );
                  instance.drawTextLeftTop(
                     nvgContext, label, x + this.textInsetX, optionY + this.optionFontSize, -436207617, this.optionFontSize, Fonts.REGULAR
                  );
                  if (pressed) {
                     this.selectedIndex = optionIndex;
                     this.onSelectionChanged(this.selectedIndex);
                     super.text = label;
                     this.selected = false;
                  }

                  optionIndex++;
                  optionY += this.optionFontSize * 2.0F;
               }
            }
         }
      }

      super.draw(nvgContext, x, y, renderContext);
      if (this.selected) {
         renderContext.pushFullScreenRegion();
      }
   }

   public DropdownWidget(int width, int height, int textInsetX, String[] labels, ColorPalette colorPalette) {
      super(width, height, (height - 8) / 2, 8, textInsetX, labels[0], null, SVGs.CHEVRON_DOWN, 0, colorPalette);
      this.textInsetX = (float)textInsetX;
      this.selectedIndex = 0;
      this.options = new LinkedHashMap<>(labels.length);

      for (String optionLabel : labels) {
         ColorPalette optionPalette = colorPalette != ColorPalette.TERTIARY ? colorPalette : ColorPalette.SECONDARY;
         this.options.put(optionLabel, new ColorAnimation(optionPalette));
      }

      this.optionFontSize = (float)(height / 2 - 4);
   }

   public void selectSecondOption() {
      this.selectedIndex = 1;
      super.text = this.options.keySet().toArray(String[]::new)[1];
      this.onSelectionChanged(1);
   }

   @Override
   public void updateMouseState(float x, float y, RenderContext renderContext) {
      super.updateMouseState(x, y, renderContext);
      if (renderContext.isClickReady() && !renderContext.isMouseOverDirect(x, y, this.maxLabelWidth, (float)this.height) && this.selected) {
         this.selected = false;
         renderContext.clearRegions();
      }

      if (this.selected && this.openAnimation == null) {
         this.openAnimation = new EaseOutQuad(200, 0.0F, (float)(this.options.size() - 1) * this.optionFontSize * 2.0F, false);
      }

      if (this.openAnimation != null && this.openAnimation.isFinished() && this.openAnimation.isReversed()) {
         this.openAnimation = null;
      }

      if (!this.selected && this.openAnimation != null && !this.openAnimation.isReversed()) {
         this.openAnimation = new EaseOutQuad(200, 0.0F, (float)(this.options.size() - 1) * this.optionFontSize * 2.0F, true);
      }
   }
}
