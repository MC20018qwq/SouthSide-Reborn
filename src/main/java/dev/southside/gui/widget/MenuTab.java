package dev.southside.gui.widget;

import dev.southside.data.ColorPalette;
import dev.southside.gui.page.AbstractMenuPage;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.netease.NelScreen;
import dev.southside.util.ColorUtil;

public class MenuTab extends GuiWidget {
   public String text;
   public final int layoutMode;
   public final float fontSize;
   public final float cornerRadius;
   public final float iconSpacing;
   public final float textOffsetX;
   public float hoverX;
   public float hoverY;
   public static final int ALIGNMENT_LEFT = 0;
   public static final int ALIGNMENT_CENTER = 2;
   public static final int ALIGNMENT_JUSTIFIED = 3;
   public static final int SIZE_32 = 32;
   public static final int SIZE_36 = 36;
   public static final int SIZE_40 = 40;
   public static final int SIZE_48 = 48;
   public boolean highlightSelection = false;
   public AbstractMenuPage page;
   public Runnable onClick;

   @Override
   public void onClick(long l) {
      long l2 = l ^ 74400172115369L;
      AbstractMenuPage.getFooterText();
      if (!this.disabled) {
         if (this.page != null && NelScreen.instance != null) {
            NelScreen.instance.switchPage(this.page, l2);
         } else if (this.onClick != null) {
            this.onClick.run();
         }

         if (this.highlightSelection && super.selected) {
            this.setPalette(ColorPalette.primary);
         } else if (this.highlightSelection) {
            this.setPalette(ColorPalette.secondary);
         }
      }
   }

   public AbstractMenuPage getPage() {
      return this.page;
   }


   @Override
   public void draw(long nvgContext, float x, float y, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      this.hoverX = x;
      this.hoverY = y;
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

   @Override
   public void setSelected(boolean selected) {
      super.selected = selected;
      if (selected && this.highlightSelection) {
         this.setPalette(ColorPalette.primary);
      } else if (this.highlightSelection) {
         this.setPalette(ColorPalette.secondary);
      }
   }

   public boolean hasAction() {
      return (this.page != null || this.onClick != null);
   }

   public String getText() {
      return this.text;
   }

   public MenuTab(int width, int height, String text, ColorPalette colorPalette) {
      this(width, height, 8, 16, text, colorPalette);
   }

   public void setHighlightSelection(boolean enabled) {
      this.highlightSelection = enabled;
   }

   public void setText(String text) {
      this.text = text;
   }

   public MenuTab(int width, int height, int iconSpacing, int textOffsetX, String text, ColorPalette colorPalette) {
      super(width, SIZE_32, colorPalette, true);
      if (text != null) {
         this.text = text;
      }

      this.colorPalette = colorPalette;
      this.layoutMode = ALIGNMENT_LEFT;
      this.cornerRadius = 10.0F;
      this.iconSpacing = (float)iconSpacing;
      this.textOffsetX = (float)textOffsetX;
      this.height = height;
      this.fontSize = (float)(height / 2 - 4);
   }

   public void setOnClick(Runnable action) {
      this.onClick = action;
   }

   public void setPage(AbstractMenuPage page) {
      this.page = page;
   }

}
