package dev.southside.gui.widget;

import dev.southside.data.ColorPalette;
import dev.southside.gui.animation.EaseOutQuadAnimation;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.SvgIcon;
import dev.southside.util.render.SvgIcons;
import java.util.LinkedHashMap;
import java.util.Map.Entry;

public class DropdownWidget extends IconButton {
   public final LinkedHashMap<String, AnimatedPalette> options;
   public int selectedIndex;
   public float maxLabelWidth = -1.0F;
   public float swingAngle;
   public final float textInsetX;
   public final float optionFontSize;
   public EaseOutQuadAnimation openAnimation = null;
   public RenderContext renderContext;

   @Override
   public void drawIcon(long l, SvgIcon svgIcon, float f, float f2, float f3, float f4, int n) {
      if (this.swingAngle == 0.0F) {
         super.drawIcon(l, svgIcon, f, f2, f3, f4, n);
      } else {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         float f5 = f + f3 / 2.0F;
         float f6 = f2 + f4 / 2.0F;
         instance.translate(l, f5, f6);
         instance.rotate(l, (double)this.swingAngle);
         instance.drawSvgIconTinted(l, svgIcon, -(f3 / 2.0F), -(f4 / 2.0F), f3, f4, n);
         instance.rotate(l, (double)(-this.swingAngle));
         instance.translate(l, -f5, -f6);
      }
   }

   public void onSelectionChanged(int n) {
   }

   public int getSelectedIndex() {
      return this.selectedIndex;
   }

   @Override
   public void setSelected(boolean flag) {
      super.setSelected(flag);
      if (!flag) {
         this.renderContext.pushFullScreenRegion();
      }
   }

   @Override
   public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      this.renderContext = renderContext;
      if (this.maxLabelWidth == -1.0F) {
         for (String str : this.options.keySet()) {
            this.maxLabelWidth = Math.max(this.maxLabelWidth, instance.getTextWidth(l, str, this.optionFontSize, FontRegistry.interRegular));
         }

         this.maxLabelWidth = Math.max(this.maxLabelWidth, (float)this.selectedIndex);
         this.selectedIndex = (int)this.maxLabelWidth;
      }

      if (this.selected) {
         renderContext.clearRegions();
      }

      if (this.options.size() != 1 && this.openAnimation != null) {
         float currentValue = this.openAnimation.getCurrentValue();
         this.swingAngle = currentValue / ((float)(this.options.size() - 1) * this.optionFontSize * 2.0F) * 180.0F;
         float iconSize = f2 + (float)this.iconSize;
         float maxLabelWidth = this.maxLabelWidth;
         NanoVGRenderer nanoVGRenderer;
         long l3;
         float f3;
         float f4;
         float f5;
         float f6;
         int n;
         if (this.colorPalette != ColorPalette.outline) {
            float maxLabelWidth2 = this.maxLabelWidth;
            float f7 = iconSize;
            n = this.fillColor;
            f6 = currentValue;
            f5 = maxLabelWidth2;
            f4 = f7;
            f3 = f;
            l3 = l;
            nanoVGRenderer = instance;
         } else {
            n = ColorPalette.secondary.getNormalColor();
            f6 = currentValue;
            f5 = maxLabelWidth;
            f4 = iconSize;
            f3 = f;
            l3 = l;
            nanoVGRenderer = instance;
         }

         float f8 = 8.0F;
         nanoVGRenderer.drawRoundedRect(l3, f3, f4, f5, 51467338689617L, f6, n, f8);
         if (this.openAnimation.isFinished() && !this.openAnimation.isReversed() && this.selected) {
            float iconSize2 = f2 + (float)this.iconSize;
            int n2 = 0;

            for (Entry entry : this.options.entrySet()) {
               String key = (String)entry.getKey();
               AnimatedPalette animatedPalette = (AnimatedPalette)entry.getValue();
               if (n2 == this.selectedIndex) {
                  n2++;
               } else {
                  boolean flag = renderContext.isMouseOverDirect(f, iconSize2, 19324751501460L, this.maxLabelWidth, 24.0F);
                  boolean flag2;
                  if (flag && renderContext.canClick(true)) {
                     flag2 = true;
                  } else {
                     flag2 = false;
                  }

                  instance.drawRoundedRect(
                     l, f, iconSize2, this.maxLabelWidth, 51467338689617L, this.optionFontSize * 2.0F, animatedPalette.getStateColor(flag, flag2), 8.0F
                  );
                  instance.drawTextLeftTop(
                     l, key, f + this.textInsetX, iconSize2 + this.optionFontSize, -436207617, this.optionFontSize, FontRegistry.interRegular
                  );
                  if (flag2) {
                     this.selectedIndex = n2;
                     this.onSelectionChanged(this.selectedIndex);
                     super.text = key;
                     this.selected = false;
                  }

                  n2++;
                  iconSize2 += this.optionFontSize * 2.0F;
               }
            }
         }
      }

      super.draw(l, 4616839855180L, f, f2, renderContext);
      if (this.selected) {
         renderContext.pushFullScreenRegion();
      }
   }

   public DropdownWidget(int n, int n2, int n3, String[] strs, ColorPalette colorPalette) {
      super(n, n2, (n2 - 8) / 2, 8, n3, strs[0], null, SvgIcons.upArrowIcon, 0, colorPalette);
      this.textInsetX = (float)n3;
      this.selectedIndex = 0;
      this.options = new LinkedHashMap<>(strs.length);

      for (String str : strs) {
         LinkedHashMap linkedHashMap;
         String str2;
         ColorPalette colorPalette2;
         if (colorPalette != ColorPalette.outline) {
            LinkedHashMap options = this.options;
            colorPalette2 = colorPalette;
            str2 = str;
            linkedHashMap = options;
         } else {
            colorPalette2 = ColorPalette.secondary;
            str2 = str;
            linkedHashMap = this.options;
         }

         long l = 61111935540575L;
         linkedHashMap.put(str2, new AnimatedPalette(l, colorPalette2));
      }

      this.optionFontSize = (float)(n2 / 2 - 4);
   }

   public void selectSecondOption() {
      this.selectedIndex = 1;
      super.text = (String)this.options.keySet().toArray()[1];
      this.onSelectionChanged(1);
   }

   @Override
   public void updateMouseState(float f, long l, float f2, RenderContext renderContext) {
      super.updateMouseState(f, 35760205524711L, f2, renderContext);
      if (renderContext.isClickReady() && !renderContext.isMouseOverDirect(f, f2, 19324751501460L, this.maxLabelWidth, (float)this.iconSize) && this.selected) {
         this.selected = false;
         renderContext.clearRegions();
      }

      if (this.selected && this.openAnimation == null) {
         this.openAnimation = new EaseOutQuadAnimation(200, 0.0F, 1063699738154L, (float)(this.options.size() - 1) * this.optionFontSize * 2.0F, false);
      }

      if (this.openAnimation != null && this.openAnimation.isFinished() && this.openAnimation.isReversed()) {
         this.openAnimation = null;
      }

      if (!this.selected && this.openAnimation != null && !this.openAnimation.isReversed()) {
         this.openAnimation = new EaseOutQuadAnimation(200, 0.0F, 1063699738154L, (float)(this.options.size() - 1) * this.optionFontSize * 2.0F, true);
      }
   }
}
