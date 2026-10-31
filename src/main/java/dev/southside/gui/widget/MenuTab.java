package dev.southside.gui.widget;

import dev.southside.data.ColorPalette;
import dev.southside.gui.page.AbstractMenuPage;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.netease.NelScreen;
import dev.southside.util.ColorUtil;
import java.util.HashMap;
import java.util.Map;

public class MenuTab extends GuiWidget {
   public String text;
   public final int layoutMode;
   public final float fontSize;
   public final float cornerRadius;
   public final float iconSpacing;
   public final float textOffsetX;
   public float hoverX;
   public float hoverY;
   public static final int INT_VALUE = 0;
   public static final int INT_VALUE2 = 2;
   public static final int INT_VALUE3 = 3;
   public static final int INT_VALUE4 = 32;
   public static final int INT_VALUE5 = 36;
   public static final int INT_VALUE6 = 40;
   public static final int INT_VALUE7 = 48;
   public boolean selected = false;
   public AbstractMenuPage page;
   public Runnable onClick;
   public static Map cipherCache;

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

         if (this.selected && this.selected) {
            this.setPalette(ColorPalette.primary);
         } else if (this.selected) {
            this.setPalette(ColorPalette.secondary);
         }
      }
   }

   public AbstractMenuPage getPage() {
      return this.page;
   }

   static {
      clinit$body();
   }

   @Override
   public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      this.hoverX = f;
      this.hoverY = f2;
      this.updateMouseState(f, 35760205524711L, f2, renderContext);
      float globalAlpha = instance.getGlobalAlpha();
      if (this.disabled) {
         instance.setAlpha(l, 0.5F);
      }

      float f3 = 0.0F;
      int n;
      if (this.colorPalette != ColorPalette.outline && this.colorPalette != ColorPalette.dangerTertiary) {
         instance.drawRoundedRect(l, f, f2, (float)this.layoutMode, 51467338689617L, (float)this.height, this.fillColor, this.cornerRadius);
         n = ColorUtil.packAlphaRgb(-1, (int)(this.palette.getAlpha() * 255.0F));
      } else {
         n = this.fillColor;
      }

      float f4 = f + (float)this.layoutMode / 2.0F;
      float f5 = f2 + (float)this.height / 2.0F + this.fontSize / 8.0F;
      if (this.text != null) {
         f3 += instance.getTextWidth(l, this.text, this.fontSize, FontRegistry.defaultFont);
      }

      if (this.layoutMode == 2) {
         if (this.text != null) {
            instance.drawTextLeftTop(l, this.text, f4 - f3 / 2.0F, f5, n, this.fontSize, FontRegistry.defaultFont);
         }
      } else if (this.layoutMode == 3) {
         if (this.text != null) {
            instance.drawTextLeftTop(l, this.text, f4 - f3 / 2.0F, f5, n, this.fontSize, FontRegistry.defaultFont);
         }
      } else if (this.layoutMode == 0) {
         f3 = this.textOffsetX;
         if (this.text != null) {
            instance.drawTextLeftTop(l, this.text, f + f3, f5, n, this.fontSize, FontRegistry.defaultFont);
         }
      }

      if (this.disabled) {
         instance.setAlpha(l, globalAlpha);
      }
   }

   @Override
   public void setSelected(boolean flag) {
      this.selected = flag;
      if (flag && this.selected) {
         this.setPalette(ColorPalette.primary);
      } else if (this.selected) {
         this.setPalette(ColorPalette.secondary);
      }
   }

   public boolean hasAction() {
      boolean flag;
      if (this.page == null && this.onClick == null) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public String getText() {
      return this.text;
   }

   public MenuTab(int n, int n2, String str, ColorPalette colorPalette) {
      this(n, n2, 8, 16, str, colorPalette);
   }

   public void setSelectedFlag(boolean flag) {
      this.selected = flag;
   }

   public void setText(String str) {
      this.text = str;
   }

   public MenuTab(int n, int n2, int n3, int n4, String str, ColorPalette colorPalette) {
      super(n, 32, colorPalette, true);
      if (str != null) {
         this.text = str;
      }

      this.colorPalette = colorPalette;
      this.layoutMode = 0;
      this.cornerRadius = 10.0F;
      this.iconSpacing = (float)n3;
      this.textOffsetX = (float)n4;
      this.height = n2;
      this.fontSize = (float)(n2 / 2 - 4);
   }

   public void setOnClick(Runnable runnable) {
      this.onClick = runnable;
   }

   public void setPage(AbstractMenuPage abstractMenuPage) {
      this.page = abstractMenuPage;
   }

   private static void clinit$body() {
      cipherCache = new HashMap(13);
   }
}
