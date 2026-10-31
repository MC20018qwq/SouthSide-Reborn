package dev.southside.gui.widget;

import dev.southside.data.ColorPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.ColorUtil;
import lombok.Generated;
import org.jetbrains.annotations.NotNull;

public class MenuButton extends GuiWidget {
   public String text;
   public final int layoutMode;
   public float fontSize;
   public float cornerRadius;
   public final float iconSpacing;
   public final float textOffsetX;
   public float mouseX;
   public float mouseY;
   public static final int ALIGNMENT_LEFT = 0;
   public static final int ALIGNMENT_CENTER = 2;
   public static final int ALIGNMENT_JUSTIFIED = 3;
   public static final int SIZE_32 = 32;
   public static final int SIZE_36 = 36;
   public static final int SIZE_40 = 40;
   public static final int SIZE_48 = 48;
   public boolean highlightSelection = false;
   public Runnable action;

   public MenuButton(int width, int height, int iconSpacing, int textOffsetX, int fontSizeMode, String text, @NotNull ColorPalette colorPalette) {
      super(width, SIZE_32, colorPalette, true);
      if (text != null) {
         this.text = text;
      }

      this.colorPalette = colorPalette;
      this.layoutMode = ALIGNMENT_CENTER;
      this.cornerRadius = 10.0F;
      this.iconSpacing = (float)iconSpacing;
      this.textOffsetX = (float)textOffsetX;
      this.height = height;
      int resolvedFontSize = fontSizeMode <= 0 ? height : height / 2 - 4;

      this.fontSize = (float)resolvedFontSize;
   }

   @Generated
   public Runnable getAction() {
      return this.action;
   }

   @Override
   public void setSelected(boolean selected) {
      super.selected = selected;
      if (selected && this.highlightSelection) {
         this.setPalette(ColorPalette.primary);
      } else if (this.highlightSelection) {
         this.setPalette(ColorPalette.secondary);
      }
   }

   public void setHighlightSelection(boolean enabled) {
      this.highlightSelection = enabled;
   }

   public String getText() {
      return this.text;
   }

   public void setText(String text) {
      this.text = text;
   }


   @Override
   public void onClick(long l) {
      if (!this.disabled) {
         if (this.action != null) {
            this.action.run();
         }

         if (this.highlightSelection && super.selected) {
            this.setPalette(ColorPalette.primary);
         } else if (this.highlightSelection) {
            this.setPalette(ColorPalette.secondary);
         }
      }
   }

   @Generated
   public void setFontSize(float fontSize) {
      this.fontSize = fontSize;
   }

   public MenuButton(int width, int height, String text, ColorPalette colorPalette, @NotNull long fontKey) {
      this(width, height, (byte)8, (byte)12, (int)(((89473238760871L ^ fontKey) ^ 17935986813934L) << 16 >>> 32), text, colorPalette);
   }

   public void setAction(Runnable action) {
      this.action = action;
   }

   @Generated
   public void setCornerRadius(float cornerRadius) {
      this.cornerRadius = cornerRadius;
   }

   @Override
   public void draw(long nvgContext, float x, float y, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      this.mouseX = x;
      this.mouseY = y;
      this.updateMouseState(x, y, renderContext);
      float globalAlpha = instance.getGlobalAlpha();
      if (this.disabled) {
         instance.setAlpha(nvgContext, 0.5F);
      }

      float textWidth = 0.0F;
      int textColor;
      if (this.colorPalette != ColorPalette.outline && this.colorPalette != ColorPalette.dangerTertiary) {
         instance.drawRoundedRect(nvgContext, x, y, (float)this.width, (float)this.height, this.fillColor, this.cornerRadius);
         textColor = ColorUtil.packAlphaRgb(-1, (int)(this.palette.getAlpha() * 255.0F));
      } else {
         textColor = this.fillColor;
      }

      float centerX = x + (float)this.width / 2.0F;
      float textY = y + (float)this.height / 2.0F + this.fontSize / 8.0F;
      if (this.text != null) {
         textWidth += instance.getTextWidth(nvgContext, this.text, this.fontSize, FontRegistry.defaultFont);
      }

      if (this.layoutMode == ALIGNMENT_CENTER) {
         if (this.text != null) {
            instance.drawTextLeftTop(nvgContext, this.text, centerX - textWidth / 2.0F, textY, textColor, this.fontSize, FontRegistry.defaultFont);
         }
      } else if (this.layoutMode == ALIGNMENT_JUSTIFIED) {
         if (this.text != null) {
            instance.drawTextLeftTop(nvgContext, this.text, centerX - textWidth / 2.0F, textY, textColor, this.fontSize, FontRegistry.defaultFont);
         }
      } else if (this.layoutMode == ALIGNMENT_LEFT) {
         textWidth = this.textOffsetX;
         if (this.text != null) {
            instance.drawTextLeftTop(nvgContext, this.text, x + textWidth, textY, textColor, this.fontSize, FontRegistry.defaultFont);
         }
      }

      if (this.disabled) {
         instance.setAlpha(nvgContext, globalAlpha);
      }
   }

   public boolean hasAction() {
      return this.action != null;
   }

}
