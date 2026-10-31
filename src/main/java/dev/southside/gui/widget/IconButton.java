package dev.southside.gui.widget;

import dev.southside.data.ColorPalette;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.gui.clickgui.GuiPage;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.SvgIcon;
import dev.southside.util.ColorUtil;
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
   public static final int ALIGNMENT_LEFT = 0;
   public static final int ALIGNMENT_CENTER = 2;
   public static final int ALIGNMENT_JUSTIFIED = 3;
   public static final int SIZE_32 = 32;
   public static final int SIZE_36 = 36;
   public static final int SIZE_40 = 40;
   public static final int SIZE_48 = 48;
   public boolean highlightSelection = false;
   public GuiPage targetPage;
   public Runnable clickAction;
   public static int staticValue;

   @Override
   public void setSelected(boolean selected) {
      this.selected = selected;
      if (selected && this.highlightSelection) {
         this.setPalette(ColorPalette.primary);
      } else if (this.highlightSelection) {
         this.setPalette(ColorPalette.secondary);
      }
   }

   public void setClickAction(Runnable runnable) {
      this.clickAction = runnable;
   }

   static {
      clinit$body();
   }

   public void setText(String text) {
      this.text = text;
   }

   public void setTargetPage(GuiPage guiPage) {
      this.targetPage = guiPage;
   }

   public IconButton(int width, int height, int iconSize, int iconSpacing, int paddingX, String text, SvgIcon leftIcon, SvgIcon rightIcon, int layoutMode, @NotNull ColorPalette colorPalette) {
      super(width, SIZE_32, colorPalette, true);
      if (text != null) {
         this.text = text;
      }

      if (leftIcon != null) {
         this.leftIcon = leftIcon;
      }

      if (rightIcon != null) {
         this.rightIcon = rightIcon;
      }

      this.colorPalette = colorPalette;
      this.layoutMode = layoutMode;
      float resolvedCornerRadius = height != SIZE_48 ? 10.0F : 14.0F;

      this.cornerRadius = resolvedCornerRadius;
      this.iconSpacing = (float)iconSpacing;
      this.paddingX = (float)paddingX;
      this.height = height;
      this.iconSize = iconSize;
      float resolvedFontSize = height != SIZE_48 ? (float)(height / 2 - 4) : 20.0F;

      this.fontSize = resolvedFontSize;
   }

   public static int getStaticField() {
      return staticValue;
   }

   public static void initStaticField() {
      staticValue = 59;
   }

   public IconButton(int width, int height, String text, SvgIcon leftIcon, SvgIcon rightIcon, int layoutMode, @NotNull ColorPalette colorPalette) {
      this(
         width,
         height,
         height / 2,
         height == SIZE_48 ? 12 : 8,
         height != SIZE_36 && height != SIZE_40 ? (height == SIZE_48 ? 20 : 12) : 16,
         text,
         leftIcon,
         rightIcon,
         layoutMode,
         colorPalette
      );
   }

   public boolean hasAction() {
      return (this.targetPage != null || this.clickAction != null);
   }

   public IconButton(int width, int height, String text, ColorPalette colorPalette) {
      this(width, height, text, null, null, ALIGNMENT_CENTER, colorPalette);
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
      if (!this.disabled) {
         if (this.targetPage != null && ClickGuiScreen.instance != null) {
            ClickGuiScreen.instance.openPage(this.targetPage);
         } else if (this.clickAction != null) {
            this.clickAction.run();
         }

         if (this.highlightSelection && this.selected) {
            this.setPalette(ColorPalette.primary);
         } else if (this.highlightSelection) {
            this.setPalette(ColorPalette.secondary);
         }
      }
   }

   public void drawIcon(long l, SvgIcon svgIcon, float f, float f2, float f3, float f4, int n) {
      NanoVGRenderer.instance.drawSvgIconTinted(l, svgIcon, f, f2, f3, f4, n);
   }

   @Override
   public void draw(long nvgContext, float x, float y, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      this.drawX = x;
      this.drawY = y;
      this.updateMouseState(x, y, renderContext);
      if (this.disabled) {
         instance.setAlpha(nvgContext, 0.5F);
      }

      float contentWidth = 0.0F;
      int contentColor;
      if (this.colorPalette != ColorPalette.outline && this.colorPalette != ColorPalette.dangerTertiary) {
         instance.drawRoundedRect(nvgContext, x, y, (float)this.width, (float)this.height, this.fillColor, this.cornerRadius);
         contentColor = ColorUtil.packAlphaRgb(-1, (int)(this.palette.getAlpha() * 255.0F));
      } else {
         contentColor = this.fillColor;
      }

      float centerX = x + (float)this.width / 2.0F;
      float iconY = y + (float)this.height / 2.0F - (float)this.iconSize / 2.0F;
      float textY = y + (float)this.height / 2.0F + this.fontSize / 8.0F;
      if (this.text != null) {
         contentWidth += instance.getTextWidth(nvgContext, this.text, this.fontSize, FontRegistry.defaultFont);
      }

      if (this.layoutMode == ALIGNMENT_CENTER) {
         if (this.leftIcon != null && this.rightIcon == null && this.text == null) {
            this.drawIcon(nvgContext, this.leftIcon, centerX - (float)this.iconSize / 2.0F, iconY, (float)this.iconSize, (float)this.iconSize, contentColor);
         } else {
            if (this.leftIcon != null) {
               contentWidth += (float)this.iconSize + this.iconSpacing;
            }

            if (this.rightIcon != null) {
               contentWidth += (float)this.iconSize + this.iconSpacing;
            }

            if (this.text != null) {
               float contentLeft = centerX - contentWidth / 2.0F;
               NanoVGRenderer textRenderer;
               long textContext;
               String label;
               float textBaseX;
               float leadingIconWidth;
               if (this.leftIcon != null) {
                  float baseX = contentLeft;
                  String text = this.text;
                  leadingIconWidth = (float)this.iconSize + this.iconSpacing;
                  textBaseX = baseX;
                  label = text;
                  textContext = nvgContext;
                  textRenderer = instance;
               } else {
                  leadingIconWidth = 0.0F;
                  textBaseX = contentLeft;
                  label = this.text;
                  textContext = nvgContext;
                  textRenderer = instance;
               }

               textRenderer.drawTextLeftTop(textContext, label, textBaseX + leadingIconWidth, textY, contentColor, this.fontSize, FontRegistry.defaultFont);
            }

            if (this.leftIcon != null) {
               this.drawIcon(nvgContext, this.leftIcon, centerX - contentWidth / 2.0F, iconY, (float)this.iconSize, (float)this.iconSize, contentColor);
            }

            if (this.rightIcon != null) {
               this.drawIcon(nvgContext, this.rightIcon, centerX + contentWidth / 2.0F - (float)this.iconSize, iconY, (float)this.iconSize, (float)this.iconSize, contentColor);
            }
         }
      } else if (this.layoutMode == ALIGNMENT_JUSTIFIED) {
         if (this.text != null) {
            instance.drawTextLeftTop(nvgContext, this.text, centerX - contentWidth / 2.0F, textY, contentColor, this.fontSize, FontRegistry.defaultFont);
         }

         if (this.leftIcon != null) {
            this.drawIcon(nvgContext, this.leftIcon, x + this.paddingX, iconY, (float)this.iconSize, (float)this.iconSize, contentColor);
         }

         if (this.rightIcon != null) {
            this.drawIcon(
               nvgContext,
               this.rightIcon,
               x + (float)this.width - this.paddingX - (float)this.iconSize,
               iconY,
               (float)this.iconSize,
               (float)this.iconSize,
               contentColor
            );
         }
      } else if (this.layoutMode == ALIGNMENT_LEFT) {
         contentWidth = this.paddingX;
         if (this.leftIcon != null) {
            this.drawIcon(nvgContext, this.leftIcon, x + contentWidth, iconY, (float)this.iconSize, (float)this.iconSize, contentColor);
            contentWidth += (float)this.iconSize + this.iconSpacing;
         }

         if (this.text != null) {
            instance.drawTextLeftTop(nvgContext, this.text, x + contentWidth, textY, contentColor, this.fontSize, FontRegistry.defaultFont);
         }

         if (this.rightIcon != null) {
            this.drawIcon(
               nvgContext,
               this.rightIcon,
               x + (float)this.width - this.paddingX - (float)this.iconSize,
               iconY,
               (float)this.iconSize,
               (float)this.iconSize,
               contentColor
            );
         }
      }

      if (this.disabled) {
         instance.setAlpha(nvgContext, 1.0F);
      }
   }

   public void setHighlightSelection(boolean enabled) {
      this.highlightSelection = enabled;
   }

   public IconButton(int width, int height, SvgIcon leftIcon, ColorPalette colorPalette) {
      this(width, height, null, leftIcon, null, ALIGNMENT_CENTER, colorPalette);
   }

   public void setRightIcon(SvgIcon rightIcon) {
      this.rightIcon = rightIcon;
   }

   public GuiPage getTargetPage() {
      return this.targetPage;
   }

   public void setLeftIcon(SvgIcon leftIcon) {
      this.leftIcon = leftIcon;
   }

   private static void clinit$body() {
      initStaticField();
   }
}
