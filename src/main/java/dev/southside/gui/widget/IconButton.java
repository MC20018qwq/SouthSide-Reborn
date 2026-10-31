package dev.southside.gui.widget;

import dev.southside.data.ColorPalette;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.gui.clickgui.GuiPage;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.SvgIcon;
import dev.southside.util.ColorUtil;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.NotNull;

public class IconButton extends GuiWidget {
   public String text;
   public SvgIcon leftIcon;
   public SvgIcon rightIcon;
   public final int layoutMode;
   public final float fontSize;
   public final float cornerRadius;
   public final float iconSpacing;
   public final float paddingX;
   public final int iconSize;
   public float drawX;
   public float drawY;
   public static final int INT_VALUE = 0;
   public static final int INT_VALUE2 = 2;
   public static final int INT_VALUE3 = 3;
   public static final int INT_VALUE4 = 32;
   public static final int INT_VALUE5 = 36;
   public static final int INT_VALUE6 = 40;
   public static final int INT_VALUE7 = 48;
   public boolean active = false;
   public GuiPage targetPage;
   public Runnable clickAction;
   public static int staticValue;
   public static Map cipherCache;

   @Override
   public void setSelected(boolean flag) {
      this.selected = flag;
      if (flag && this.active) {
         this.setPalette(ColorPalette.primary);
      } else if (this.active) {
         this.setPalette(ColorPalette.secondary);
      }
   }

   public void setClickAction(Runnable runnable) {
      this.clickAction = runnable;
   }

   static {
      clinit$body();
   }

   public void setText(String str) {
      this.text = str;
   }

   public void setTargetPage(GuiPage guiPage) {
      this.targetPage = guiPage;
   }

   public IconButton(int n, int n2, int n3, int n4, int n5, String str, SvgIcon svgIcon, SvgIcon svgIcon2, int n6, @NotNull ColorPalette colorPalette) {
      super(n, 32, colorPalette, true);
      if (str != null) {
         this.text = str;
      }

      if (svgIcon != null) {
         this.leftIcon = svgIcon;
      }

      if (svgIcon2 != null) {
         this.rightIcon = svgIcon2;
      }

      this.colorPalette = colorPalette;
      this.layoutMode = n6;
      float f;
      if (n2 != 48) {
         f = 10.0F;
      } else {
         f = 14.0F;
      }

      this.cornerRadius = f;
      this.iconSpacing = (float)n4;
      this.paddingX = (float)n5;
      this.iconSize = n3;
      float f2;
      if (n2 != 48) {
         f2 = (float)(n2 / 2 - 4);
      } else {
         f2 = 20.0F;
      }

      this.fontSize = f2;
   }

   public static int getStaticField() {
      return staticValue;
   }

   public static void initStaticField() {
      staticValue = 59;
   }

   public IconButton(int n, int n2, String str, SvgIcon svgIcon, SvgIcon svgIcon2, int n3, @NotNull ColorPalette colorPalette) {
      this(
         n,
         n2,
         n2 / 2,
         n2 == 48 ? 12 : 8,
         n2 != 36 && n2 != 40 ? (n2 == 48 ? 20 : 12) : 16,
         str,
         svgIcon,
         svgIcon2,
         n3,
         colorPalette
      );
   }

   public boolean hasAction() {
      boolean flag;
      if (this.targetPage == null && this.clickAction == null) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public IconButton(int n, int n2, String str, ColorPalette colorPalette) {
      this(n, n2, str, null, null, 2, colorPalette);
   }

   public static int getToggledValue() {
      int staticField = getStaticField();
      return staticField == 0 ? 63 : 0;
   }

   public String getText() {
      return this.text;
   }

   @Override
   public void onClick(long l) {
      long l2 = l ^ 55796936122023L;
      if (!this.disabled) {
         if (this.targetPage != null && ClickGuiScreen.instance != null) {
            ClickGuiScreen.instance.openPage(l2, this.targetPage);
         } else if (this.clickAction != null) {
            this.clickAction.run();
         }

         if (this.active && this.selected) {
            this.setPalette(ColorPalette.primary);
         } else if (this.active) {
            this.setPalette(ColorPalette.secondary);
         }
      }
   }

   public void drawIcon(long l, SvgIcon svgIcon, float f, float f2, float f3, float f4, int n) {
      NanoVGRenderer.instance.drawSvgIconTinted(l, svgIcon, f, f2, f3, f4, n);
   }

   @Override
   public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      this.drawX = f;
      this.drawY = f2;
      this.updateMouseState(f, 35760205524711L, f2, renderContext);
      if (this.disabled) {
         instance.setAlpha(l, 0.5F);
      }

      float f3 = 0.0F;
      int n;
      if (this.colorPalette != ColorPalette.outline && this.colorPalette != ColorPalette.dangerTertiary) {
         instance.drawRoundedRect(l, f, f2, (float)this.layoutMode, 51467338689617L, (float)this.iconSize, this.fillColor, this.cornerRadius);
         n = ColorUtil.packAlphaRgb(-1, (int)(this.palette.getAlpha() * 255.0F));
      } else {
         n = this.fillColor;
      }

      float f4 = f + (float)this.layoutMode / 2.0F;
      float f5 = f2 + (float)this.iconSize / 2.0F - (float)this.iconSize / 2.0F;
      float f6 = f2 + (float)this.iconSize / 2.0F + this.fontSize / 8.0F;
      if (this.text != null) {
         f3 += instance.getTextWidth(l, this.text, this.fontSize, FontRegistry.defaultFont);
      }

      if (this.layoutMode == 2) {
         if (this.leftIcon != null && this.rightIcon == null && this.text == null) {
            this.drawIcon(l, this.leftIcon, f4 - (float)this.iconSize / 2.0F, f5, (float)this.iconSize, (float)this.iconSize, n);
         } else {
            if (this.leftIcon != null) {
               f3 += (float)this.iconSize + this.iconSpacing;
            }

            if (this.rightIcon != null) {
               f3 += (float)this.iconSize + this.iconSpacing;
            }

            if (this.text != null) {
               float f7 = f4 - f3 / 2.0F;
               NanoVGRenderer nanoVGRenderer;
               long l3;
               String str;
               float f8;
               float f9;
               if (this.leftIcon != null) {
                  float f10 = f7;
                  String text = this.text;
                  f9 = (float)this.iconSize + this.iconSpacing;
                  f8 = f10;
                  str = text;
                  l3 = l;
                  nanoVGRenderer = instance;
               } else {
                  f9 = 0.0F;
                  f8 = f7;
                  str = this.text;
                  l3 = l;
                  nanoVGRenderer = instance;
               }

               nanoVGRenderer.drawTextLeftTop(l3, str, f8 + f9, f6, n, this.fontSize, FontRegistry.defaultFont);
            }

            if (this.leftIcon != null) {
               this.drawIcon(l, this.leftIcon, f4 - f3 / 2.0F, f5, (float)this.iconSize, (float)this.iconSize, n);
            }

            if (this.rightIcon != null) {
               this.drawIcon(l, this.rightIcon, f4 + f3 / 2.0F - (float)this.iconSize, f5, (float)this.iconSize, (float)this.iconSize, n);
            }
         }
      } else if (this.layoutMode == 3) {
         if (this.text != null) {
            instance.drawTextLeftTop(l, this.text, f4 - f3 / 2.0F, f6, n, this.fontSize, FontRegistry.defaultFont);
         }

         if (this.leftIcon != null) {
            this.drawIcon(l, this.leftIcon, f + this.paddingX, f5, (float)this.iconSize, (float)this.iconSize, n);
         }

         if (this.rightIcon != null) {
            this.drawIcon(
               l,
               this.rightIcon,
               f + (float)this.layoutMode - this.paddingX - (float)this.iconSize,
               f5,
               (float)this.iconSize,
               (float)this.iconSize,
               n
            );
         }
      } else if (this.layoutMode == 0) {
         f3 = this.paddingX;
         if (this.leftIcon != null) {
            this.drawIcon(l, this.leftIcon, f + f3, f5, (float)this.iconSize, (float)this.iconSize, n);
            f3 += (float)this.iconSize + this.iconSpacing;
         }

         if (this.text != null) {
            instance.drawTextLeftTop(l, this.text, f + f3, f6, n, this.fontSize, FontRegistry.defaultFont);
         }

         if (this.rightIcon != null) {
            this.drawIcon(
               l,
               this.rightIcon,
               f + (float)this.layoutMode - this.paddingX - (float)this.iconSize,
               f5,
               (float)this.iconSize,
               (float)this.iconSize,
               n
            );
         }
      }

      if (this.disabled) {
         instance.setAlpha(l, 1.0F);
      }
   }

   public void setActive(boolean flag) {
      this.active = flag;
   }

   public IconButton(int n, int n2, SvgIcon svgIcon, ColorPalette colorPalette) {
      this(n, n2, null, svgIcon, null, 2, colorPalette);
   }

   public void setRightIcon(SvgIcon svgIcon) {
      this.rightIcon = svgIcon;
   }

   public GuiPage getTargetPage() {
      return this.targetPage;
   }

   public void setLeftIcon(SvgIcon svgIcon) {
      this.leftIcon = svgIcon;
   }

   private static void clinit$body() {
      cipherCache = new HashMap(13);
      initStaticField();
   }
}
