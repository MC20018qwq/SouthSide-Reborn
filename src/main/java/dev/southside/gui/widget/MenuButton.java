package dev.southside.gui.widget;

import dev.southside.data.ColorPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.ColorUtil;
import java.util.HashMap;
import java.util.Map;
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
   public static final int INT_VALUE = 0;
   public static final int INT_VALUE2 = 2;
   public static final int INT_VALUE3 = 3;
   public static final int INT_VALUE4 = 32;
   public static final int INT_VALUE5 = 36;
   public static final int INT_VALUE6 = 40;
   public static final int INT_VALUE7 = 48;
   public boolean selected = false;
   public Runnable action;
   public static Map cipherCache;

   public MenuButton(int n, int n2, int n3, int n4, int n5, String str, @NotNull ColorPalette colorPalette) {
      super(n, 32, colorPalette, true);
      if (str != null) {
         this.text = str;
      }

      this.colorPalette = colorPalette;
      this.layoutMode = 2;
      this.cornerRadius = 10.0F;
      this.iconSpacing = (float)n3;
      this.textOffsetX = (float)n4;
      this.height = n2;
      int n6;
      if (n5 <= 0) {
         n6 = n2;
      } else {
         n6 = n2 / 2 - 4;
      }

      this.fontSize = (float)n6;
   }

   @Generated
   public Runnable getAction() {
      return this.action;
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

   public void setSelectedFlag(boolean flag) {
      this.selected = flag;
   }

   public String getText() {
      return this.text;
   }

   public void setText(String str) {
      this.text = str;
   }

   static {
      clinit$body();
   }

   @Override
   public void onClick(long l) {
      if (!this.disabled) {
         if (this.action != null) {
            this.action.run();
         }

         if (this.selected && this.selected) {
            this.setPalette(ColorPalette.primary);
         } else if (this.selected) {
            this.setPalette(ColorPalette.secondary);
         }
      }
   }

   @Generated
   public void setFontSize(float f) {
      this.fontSize = f;
   }

   public MenuButton(int n, int n2, String str, ColorPalette colorPalette, @NotNull long l) {
      this(n, n2, (byte)8, (byte)12, (int)(((89473238760871L ^ l) ^ 17935986813934L) << 16 >>> 32), str, colorPalette);
   }

   public void setAction(Runnable runnable) {
      this.action = runnable;
   }

   @Generated
   public void setCornerRadius(float f) {
      this.cornerRadius = f;
   }

   @Override
   public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      this.mouseX = f;
      this.mouseY = f2;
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

   public boolean hasAction() {
      boolean flag;
      if (this.action != null) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   private static void clinit$body() {
      cipherCache = new HashMap(13);
   }
}
