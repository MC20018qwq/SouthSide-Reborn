package dev.southside.gui.component;

import dev.southside.config.ConfigProfile;
import dev.southside.data.ColorPalette;
import dev.southside.data.OneColor;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.SvgIcon;
import dev.southside.gui.widget.DropdownWidget;
import dev.southside.gui.widget.GuiWidget;
import dev.southside.gui.widget.IconButton;
import dev.southside.gui.widget.TextInputWidget;
import dev.southside.util.ClientPlatform;
import dev.southside.util.ColorUtil;
import dev.southside.util.WindowUtil;
import dev.southside.util.input.MouseUtils;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import dev.southside.util.render.SvgIcons;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.NotNull;

public class ColorPickerPopup {
   public OneColor currentColor;
   public static final IconButton closeButton = new IconButton(32, 32, SvgIcons.closeIcon, ColorPalette.dangerTertiary);
   public final IconButton favoriteButton = new IconButton(32, 32, SvgIcons.favoritedIcon, ColorPalette.secondary);
   public final IconButton recentButton = new ColorPickerPopup.RecentColorButton(32, 32, SvgIcons.recentColorIcon, ColorPalette.secondary);
   public static final IconButton eyedropperButton = new IconButton(32, 32, SvgIcons.likeIcon, ColorPalette.outline);
   public final DropdownWidget modeDropdown = new ColorPickerPopup.ColorModeDropdown(128, 36, 18, new String[]{"Solid Color", "Chroma"}, ColorPalette.outline);
   public final DropdownWidget formatDropdown = new ColorPickerPopup.ColorFormatDropdown(90, 36, 20, new String[]{"HEX", "HSBA"}, ColorPalette.outline);
   public final ArrayList<ColorPickerPopup.ColorSwatch> favoriteColors = new ArrayList<>(6);
   public final ArrayList<ColorPickerPopup.ColorSwatch> recentColors = new ArrayList<>(6);
   public float posX;
   public float posY;
   public float dragOffsetX;
   public float dragOffsetY;
   @NotNull
   public ColorPickerPopup.ColorInputPanel channelFields;
   @NotNull
   public ColorPickerPopup.ColorPickerPanel pickerBody;
   public static float popupWidth = 296.0F;
   public static float popupHeight = 398.0F;
   public boolean pickerDragging;
   public boolean mouseWasDown;
   public boolean windowDragging;
   public final boolean alphaEnabled;
   public Rect popupRegion;
   public final RenderContext renderContext;
   public static final Map CRYPTO_CONSTANTS = new HashMap(13);

   public OneColor getColor() {
      return this.currentColor;
   }

   public boolean hasAlpha() {
      return this.alphaEnabled;
   }

   public void charTyped(int n) {
      this.channelFields.charTyped(n);
   }

   public static void addRecentColor(OneColor oneColor) {
      if (ConfigProfile.profileColorPalette2.size() == 6) {
         ConfigProfile.profileColorPalette2.remove(5);
         ConfigProfile.profileColorPalette2.add(0, oneColor);
      } else {
         ConfigProfile.profileColorPalette2.add(oneColor);
      }
   }

   public void render(long l) {
      if (this.popupRegion != null) {
         this.renderContext.popRegion(this.popupRegion);
      }

      if (eyedropperButton.selected) {
         this.renderContext.pushFullScreenRegion();
         int n = NanoVGRenderer.instance
            .readBackPixel((int)MouseUtils.MouseUtil.getMouseX(), WindowUtil.getFramebufferHeight2() - (int)MouseUtils.MouseUtil.getMouseY())[0];
         NanoVGRenderer.instance
            .drawRoundedRect(l, this.renderContext.getMouseX() - 16.0F, this.renderContext.getMouseY() - 33.0F, 32.0F, 51467338689617L, 32.0F, -1, 16.0F);
         NanoVGRenderer.instance
            .drawRoundedRect(l, this.renderContext.getMouseX() - 15.0F, this.renderContext.getMouseY() - 32.0F, 30.0F, 51467338689617L, 30.0F, n, 15.0F);
         if (this.renderContext.canClick(true)) {
            this.setColor(new OneColor(n));
            eyedropperButton.selected = false;
            this.renderContext.clearRegions();
         }
      } else {
         Rect rect = ScissorStack.instance.pushScissor(l, this.posX - 3.0F, 123779087867067L, this.posY - 3.0F, popupWidth + 6.0F, popupHeight + 6.0F);
         NanoVGRenderer.instance
            .drawRoundedOutline(l, this.posX - 3.0F, this.posY - 3.0F, popupWidth + 3.0F, 82259409755868L, popupHeight + 3.0F, -14539994, 20.0F, 3.0F);
         NanoVGRenderer.instance.drawRoundedRect(l, this.posX, this.posY, popupWidth, 51467338689617L, popupHeight, -15395305, 20.0F);
         closeButton.draw(l, 4616839855180L, this.posX + 248.0F + 8.0F, this.posY + 12.0F, this.renderContext);
         this.pickerBody.renderPanel(l, this.posX + 16.0F, this.posY + 48.0F, this.renderContext);
         if (this.modeDropdown.getSelectedIndex() == 1) {
            this.posY += 20.0F;
            this.renderContext.clearRegions();
         }

         float f = this.posX + 100.0F;
         long l2 = 73964261185925L;
         float f2 = this.posY + 260.0F;
         RenderContext renderContext = this.renderContext;
         float f3 = f2;
         float f4 = f;
         this.channelFields.render(l, f4, f3, renderContext);
         eyedropperButton.draw(l, 4616839855180L, this.posX + 252.0F, this.posY + 260.0F, this.renderContext);
         this.favoriteButton.draw(l, 4616839855180L, this.posX + 12.0F, this.posY + 304.0F, this.renderContext);
         if (this.favoriteButton.wasClicked()) {
            this.favoriteColors.remove(5);
            this.favoriteColors.add(0, new ColorPickerPopup.ColorSwatch(this.currentColor.gt()));
         }

         this.recentButton.draw(l, 4616839855180L, this.posX + 12.0F, this.posY + 348.0F, this.renderContext);

         for (int i = 0; i < 6; i++) {
            ColorPickerPopup.ColorSwatch colorSwatch = this.favoriteColors.get(i);
            colorSwatch.draw(l, 4616839855180L, this.posX + 52.0F + (float)(i * 40), this.posY + 304.0F, this.renderContext);
            if (colorSwatch.wasClicked()) {
               this.setColor(colorSwatch.getColor().gt());
            }

            ColorPickerPopup.ColorSwatch colorSwatch2 = this.recentColors.get(i);
            colorSwatch2.draw(l, 4616839855180L, this.posX + 52.0F + (float)(i * 40), this.posY + 348.0F, this.renderContext);
            if (colorSwatch2.wasClicked()) {
               this.setColor(colorSwatch2.getColor().gt());
            }
         }

         this.formatDropdown.draw(l, 4616839855180L, this.posX - 2.0F, this.posY + 260.0F, this.renderContext);
         if (this.modeDropdown.getSelectedIndex() == 1) {
            this.posY -= 20.0F;
         }

         this.modeDropdown.draw(l, 4616839855180L, this.posX - 2.0F, this.posY + 8.0F, this.renderContext);
         boolean flag;
         if (ClientPlatform.getMouseInput().isLeftButtonDown()
            && this.renderContext.isMouseOverDirect(this.posX, this.posY, 19324751501460L, popupWidth, 48.0F)) {
            flag = true;
         } else {
            flag = false;
         }

         if (flag && ClientPlatform.getMouseInput().isLeftButtonDown() && !this.mouseWasDown) {
            this.windowDragging = true;
            this.dragOffsetX = this.renderContext.getMouseX() - this.posX;
            this.dragOffsetY = this.renderContext.getMouseY() - this.posY;
         }

         if (this.windowDragging) {
            this.posX = this.renderContext.getMouseX() - this.dragOffsetX;
            this.posY = this.renderContext.getMouseY() - this.dragOffsetY;
         }

         this.popupRegion = this.renderContext.pushRegion(this.posX, this.posY, popupWidth, popupHeight);
         if (closeButton.wasClicked() && !this.pickerDragging) {
            ClickGuiScreen.instance.closeAndGetColor();
         }

         ScissorStack.instance.removeScissor(l, rect);
         if (this.windowDragging && this.renderContext.canClick(true)) {
            this.windowDragging = false;
         }

         if (this.pickerDragging && this.renderContext.canClick(true)) {
            this.pickerDragging = false;
         }

         this.mouseWasDown = ClientPlatform.getMouseInput().isLeftButtonDown();
      }
   }

   public void commitPalette() {
      long l = 0L;
      l = 124601441581217L ^ l;
      long l2 = l ^ 67456123492978L;
      this.renderContext.clearRegions();
      int n = 0;

      for (ColorPickerPopup.ColorSwatch colorSwatch : this.favoriteColors) {
         if (!colorSwatch.isEmpty()) {
            setFavoriteColor(l2, colorSwatch.getColor().gt(), n);
            n++;
         }
      }

      addRecentColor(this.currentColor.gt());
      ConfigProfile.getInstance().save();
   }

   public void keyPressed(int n) {
      this.channelFields.keyPressed(n);
   }

   public static void setFavoriteColor(long l, OneColor oneColor, int n) {
      int n2 = n;
      if (n < 0) {
         n2 = 0;
      }

      if (n2 > 5) {
         n2 = 5;
      }

      if (n2 >= ConfigProfile.profileColorPalette.size()) {
         ConfigProfile.profileColorPalette.add(oneColor);
      } else {
         ConfigProfile.profileColorPalette.set(n2, oneColor);
      }
   }

   public void setColor(OneColor oneColor) {
      if (oneColor.getArgb() != 0) {
         this.currentColor = oneColor;
         this.pickerBody.syncFromColor();
         this.channelFields.refreshFields();
      }
   }

   public ColorPickerPopup(OneColor oneColor, float f, float f2, boolean flag, RenderContext renderContext) {
      this.renderContext = renderContext;

      for (OneColor oneColor2 : ConfigProfile.profileColorPalette2) {
         this.recentColors.add(new ColorPickerPopup.ColorSwatch(oneColor2));
      }

      for (OneColor oneColor3 : ConfigProfile.profileColorPalette) {
         this.favoriteColors.add(new ColorPickerPopup.ColorSwatch(oneColor3));
      }

      while (this.favoriteColors.size() < 6) {
         this.favoriteColors.add(new ColorPickerPopup.ColorSwatch(new OneColor(0, '\u0000', 0, 0, 0, 35638884458910L)));
      }

      while (this.recentColors.size() < 6) {
         this.recentColors.add(new ColorPickerPopup.ColorSwatch(new OneColor(0, '\u0000', 0, 0, 0, 35638884458910L)));
      }

      this.currentColor = oneColor;
      this.alphaEnabled = flag;
      if (oneColor.getChromaSpeedSeconds() != -1) {
         this.modeDropdown.selectSecondOption();
      } else {
         this.pickerBody = new ColorPickerPopup.SolidColorPickerPanel(43683062270650L, this);
      }

      this.posX = f - popupWidth / 2.0F;
      this.posY = Math.max(0.0F, f2 - popupHeight);
      this.channelFields = new ColorPickerPopup.ColorHexAlphaFields(this);
   }

   public static class AlphaPercentField extends TextInputWidget {
      public final ColorPickerPopup.ColorHexAlphaFields parent;

      AlphaPercentField(ColorPickerPopup.ColorHexAlphaFields colorHexAlphaFields, int n, int n2, boolean flag, float f) {
         super(n, n2, flag, f);
         this.parent = colorHexAlphaFields;
      }

      @Override
      public void onSubmit() {
         this.parent.alphaField.setText(Math.round((float)this.parent.colorPicker.currentColor.getAlpha() / 2.55F) + "%");
      }
   }

   public static final class ChromaColorPickerPanel implements ColorPickerPopup.ColorPickerPanel {
      public float saturationPos;
      public float brightnessPos;
      public final ColorPickerPopup.ColorValueSlider alphaSlider;
      public final SliderWidget chromaSpeedSlider;
      public final ColorPickerPopup colorPicker;
      public static Map CRYPTO_CONSTANTS;

      @Override
      public void renderPanel(long l, float f, float f2, RenderContext renderContext) {
         this.chromaSpeedSlider.draw(l, 4616839855180L, f, f2, renderContext);
         float f3 = f2 + 20.0F;
         NanoVGRenderer.instance.drawColorPickerCircle(l, f, f3, 200.0F, 200.0F, this.colorPicker.currentColor.getArgbForPicker(true));
         this.drawKnob(l, f + this.saturationPos, f3 + this.brightnessPos, this.colorPicker.currentColor.getArgb());
         this.alphaSlider.draw(l, 4616839855180L, f + 216.0F, f3, renderContext);
         this.alphaSlider.setBarThickness(this.colorPicker.currentColor.getRgbWithFullAlpha());
         if (this.alphaSlider.isDragging() || this.chromaSpeedSlider.isDragging()) {
            this.colorPicker
               .currentColor
               .setHsba(
                  this.colorPicker.currentColor.getHue(),
                  136000814605310L,
                  this.colorPicker.currentColor.getSaturation(),
                  this.colorPicker.currentColor.getBrightness(),
                  (int)this.alphaSlider.getValue()
               );
            this.colorPicker.currentColor.setChromaSpeed(Math.round(this.chromaSpeedSlider.getValue()));
         }

         if (!this.colorPicker.channelFields.isChanged()) {
            this.colorPicker.channelFields.refreshFields();
         }

         boolean flag;
         if (ClientPlatform.getMouseInput().isLeftButtonDown() && renderContext.isMouseOverDirect(f, f3, 19324751501460L, 200.0F, 200.0F)) {
            flag = true;
         } else {
            flag = false;
         }

         if (flag && ClientPlatform.getMouseInput().isLeftButtonDown() && !this.colorPicker.mouseWasDown) {
            this.colorPicker.pickerDragging = true;
         }

         if (this.colorPicker.pickerDragging && !this.colorPicker.channelFields.isChanged()) {
            this.saturationPos = renderContext.getMouseX() - f;
            this.brightnessPos = renderContext.getMouseY() - f3;
            if (this.saturationPos < 0.0F) {
               this.saturationPos = 0.0F;
            }

            if (this.brightnessPos < 0.0F) {
               this.brightnessPos = 0.0F;
            }

            if (this.saturationPos > 200.0F) {
               this.saturationPos = 200.0F;
            }

            if (this.brightnessPos > 200.0F) {
               this.brightnessPos = 200.0F;
            }

            float f4 = this.saturationPos / 200.0F;
            float f5 = Math.abs(this.brightnessPos / 200.0F - 1.0F);
            this.colorPicker
               .currentColor
               .setHsba(
                  this.colorPicker.currentColor.getHue(),
                  136000814605310L,
                  Math.round(f4 * 100.0F),
                  Math.round(f5 * 100.0F),
                  (int)this.alphaSlider.getValue()
               );
         }
      }

      @Override
      public void syncFromColor() {
         this.saturationPos = (float)this.colorPicker.currentColor.getSaturation() / 100.0F * 200.0F;
         this.brightnessPos = (1.0F - (float)this.colorPicker.currentColor.getBrightness() / 100.0F) * 200.0F;
         this.alphaSlider.setValue((float)this.colorPicker.currentColor.getAlpha());
         this.alphaSlider.setBarThickness(this.colorPicker.currentColor.getRgbWithFullAlpha());
         this.chromaSpeedSlider.setValue((float)this.colorPicker.currentColor.getChromaSpeedSeconds());
      }

      public ChromaColorPickerPanel(int n, short s, int n2, ColorPickerPopup colorPickerPopup) {
         this.colorPicker = colorPickerPopup;
         this.chromaSpeedSlider = new SliderWidget(200, 1.0F, 30.0F, 1.0F, 2);
         ColorPickerPopup.popupWidth = 296.0F;
         ColorPickerPopup.popupHeight = 408.0F;
         this.saturationPos = (float)colorPickerPopup.currentColor.getSaturation() / 100.0F * 200.0F;
         this.brightnessPos = (1.0F - (float)colorPickerPopup.currentColor.getBrightness() / 100.0F) * 200.0F;
         this.alphaSlider = new ColorPickerPopup.ColorValueSlider(
            200, 0.0F, 255.0F, (float)(255 - colorPickerPopup.currentColor.getAlpha()), colorPickerPopup.currentColor.getArgbForPicker(true)
         );
         if (colorPickerPopup.currentColor.getChromaSpeedSeconds() == -1) {
            colorPickerPopup.currentColor.setChromaSpeed(30);
         }

         this.chromaSpeedSlider.setValue((float)colorPickerPopup.currentColor.getChromaSpeedSeconds());
         if (!colorPickerPopup.alphaEnabled) {
            this.alphaSlider.setDisabled2(true);
         }
      }

      static {
         clinit$body();
      }

      private static void clinit$body() {
         CRYPTO_CONSTANTS = new HashMap(13);
      }
   }

   public static class ColorChannelField extends TextInputWidget {
      public final ColorPickerPopup owner;
      public final int channelIndex;
      public final ColorPickerPopup.ColorChannelFields fields;

      ColorChannelField(ColorPickerPopup.ColorChannelFields colorChannelFields, int n, int n2, boolean flag, float f, ColorPickerPopup colorPickerPopup, int n3) {
         super(n, n2, flag, f);
         this.fields = colorChannelFields;
         this.owner = colorPickerPopup;
         this.channelIndex = n3;
      }

      @Override
      public void onSubmit() {
         this.fields.fields[this.channelIndex].setText(this.fields.colorPicker.currentColor.getHsbaChannels()[this.channelIndex] + "");
      }
   }

   public static final class ColorChannelFields implements ColorPickerPopup.ColorInputPanel {
      public final TextInputWidget[] fields;
      public boolean changed;
      public final ColorPickerPopup colorPicker;

      ColorChannelFields(long l, ColorPickerPopup colorPickerPopup) {
         this.colorPicker = colorPickerPopup;
         this.fields = new TextInputWidget[4];
         this.changed = false;

         for (int i = 0; i < this.fields.length; i++) {
            this.fields[i] = new ColorPickerPopup.ColorChannelField(this, 40, 32, true, 4.0F, colorPickerPopup, i);
            this.fields[i].setPadding(1.0F);
            this.fields[i].setText(colorPickerPopup.currentColor.getHsbaChannels()[i] + "");
         }

         if (!colorPickerPopup.alphaEnabled) {
            this.fields[3].setDisabled2(true);
         }
      }

      @Override
      public void keyPressed(int n) {
         for (TextInputWidget textInputWidget : this.fields) {
            textInputWidget.keyPressed(n);
         }
      }

      @Override
      public void render(long l, float f, float f2, RenderContext renderContext) {
         this.changed = false;

         for (int i = 0; i < 4; i++) {
            TextInputWidget textInputWidget = this.fields[i];
            textInputWidget.setFocused(false);
            textInputWidget.draw(l, 4616839855180L, f - 12.0F + (float)(42 * i), f2, renderContext);
            if (textInputWidget.isSelected()) {
               this.changed = true;
               this.colorPicker.currentColor.setChannelValue(i, this.zg(textInputWidget.getText(), this.colorPicker.currentColor.getHsbaChannels()[i]));
               this.colorPicker.pickerBody.syncFromColor();
            }
         }
      }

      @Override
      public void refreshFields() {
         this.fields[0].setText(this.colorPicker.currentColor.getHue() + "");
         this.fields[1].setText(this.colorPicker.currentColor.getSaturation() + "");
         this.fields[2].setText(this.colorPicker.currentColor.getBrightness() + "");
         this.fields[3].setText(this.colorPicker.currentColor.getAlpha() + "");
      }

      @Override
      public void charTyped(int n) {
         for (TextInputWidget textInputWidget : this.fields) {
            textInputWidget.charTyped(n);
         }
      }

      public int zg(String str, int n) {
         try {
            return Integer.parseInt(str);
         } catch (Exception exception) {
            return n;
         }
      }

      @Override
      public boolean isChanged() {
         return this.changed;
      }
   }

   public class ColorFormatDropdown extends DropdownWidget {
      @Override
      public void onSelectionChanged(int n) {
         switch (n) {
            case 0:
            default:
               ColorPickerPopup.this.channelFields = new ColorPickerPopup.ColorHexAlphaFields(ColorPickerPopup.this);
               break;
            case 1:
               ColorPickerPopup.this.channelFields = new ColorPickerPopup.ColorChannelFields(91048081705296L, ColorPickerPopup.this);
         }
      }

      ColorFormatDropdown(int n, int n2, int n3, String[] strs, ColorPalette colorPalette) {
         super(n, n2, n3, strs, colorPalette);
      }
   }

   public static final class ColorHexAlphaFields implements ColorPickerPopup.ColorInputPanel {
      public final TextInputWidget alphaField;
      public final TextInputWidget hexField;
      public boolean changed;
      public final ColorPickerPopup colorPicker;

      @Override
      public void refreshFields() {
         this.hexField.setText("#" + this.colorPicker.currentColor.getHexString());
         this.alphaField.setText(Math.round((float)this.colorPicker.currentColor.getAlpha() / 2.55F) + "%");
      }

      @Override
      public boolean isChanged() {
         return this.changed;
      }

      @Override
      public void keyPressed(int n) {
         this.hexField.keyPressed(n);
         this.alphaField.keyPressed(n);
      }

      @Override
      public void charTyped(int n) {
         this.hexField.charTyped(n);
         this.alphaField.charTyped(n);
      }

      public ColorHexAlphaFields(ColorPickerPopup colorPickerPopup) {
         this.colorPicker = colorPickerPopup;
         this.alphaField = new ColorPickerPopup.AlphaPercentField(this, 56, 32, true, 4.0F);
         this.hexField = new ColorPickerPopup.HexColorField(this, 80, 32, true, 4.0F);
         this.changed = false;
         this.hexField.setPadding(1.0F);
         this.alphaField.setPadding(1.0F);
         this.hexField.setText("#" + colorPickerPopup.currentColor.getHexString());
         this.alphaField.setText(Math.round((float)colorPickerPopup.currentColor.getAlpha() / 2.55F) + "%");
         if (!colorPickerPopup.alphaEnabled) {
            this.alphaField.setDisabled2(true);
         }
      }

      @Override
      public void render(long l, float f, float f2, RenderContext renderContext) {
         boolean flag = false;
         this.hexField.draw(l, 4616839855180L, f, f2, renderContext);
         this.alphaField.draw(l, 4616839855180L, f + 88.0F, f2, renderContext);
         this.hexField.setFocused(false);
         this.alphaField.setFocused(false);
         this.changed = false;
         if (this.hexField.isSelected()) {
            this.changed = true;

            try {
               this.colorPicker.currentColor.setFromHexString(this.hexField.getText());
               this.colorPicker.pickerBody.syncFromColor();
            } catch (Exception exception) {
               this.hexField.setFocused(true);
            }
         }

         if (this.alphaField.isSelected()) {
            this.changed = true;
            String str;
            if (this.alphaField.getText().endsWith("%")) {
               str = this.alphaField.getText().substring(0, this.alphaField.getText().length() - 1);
            } else {
               str = this.alphaField.getText();
            }

            String str2 = str;

            try {
               this.colorPicker.currentColor.gt(Math.round(Math.max(0.0F, Math.min(Float.parseFloat(str2), 100.0F)) * 2.55F));
               this.colorPicker.pickerBody.syncFromColor();
            } catch (Exception exception2) {
               this.alphaField.setFocused(true);
            }
         }
      }
   }

   public interface ColorInputPanel {
      void refreshFields();

      void render(long l, float f, float f2, RenderContext renderContext);

      void keyPressed(int n);

      void charTyped(int n);

      boolean isChanged();
   }

   public class ColorModeDropdown extends DropdownWidget {
      @Override
      public void onSelectionChanged(int n) {
         switch (n) {
            case 0:
            default:
               ColorPickerPopup.this.pickerBody = new ColorPickerPopup.SolidColorPickerPanel(43683062270650L, ColorPickerPopup.this);
               break;
            case 1:
               ColorPickerPopup.this.pickerBody = new ColorPickerPopup.ChromaColorPickerPanel(16789, (short)27266, 41929, ColorPickerPopup.this);
         }
      }

      ColorModeDropdown(int n, int n2, int n3, String[] strs, ColorPalette colorPalette) {
         super(n, n2, n3, strs, colorPalette);
      }
   }

   public interface ColorPickerPanel {
      void syncFromColor();

      void renderPanel(long l, float f, float f2, RenderContext renderContext);

      default void drawKnob(long l, float f, float f2, int n) {
         NanoVGRenderer.instance.drawRoundedRect(l, f - 7.0F, f2 - 7.0F, 14.0F, 51467338689617L, 14.0F, -1, 14.0F);
         NanoVGRenderer.instance.drawRoundedRect(l, f - 5.0F, f2 - 5.0F, 10.0F, 51467338689617L, 10.0F, n, 10.0F);
      }
   }

   public static final class ColorSwatch extends GuiWidget {
      public OneColor oneColor;
      public static Map CRYPTO_CONSTANTS;

      public OneColor getColor() {
         return this.oneColor;
      }

      static {
         clinit$body();
      }

      public boolean isEmpty() {
         boolean flag;
         if (this.oneColor.getArgb() == 0) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }

      public void setColor(OneColor oneColor) {
         this.oneColor = oneColor;
      }

      public ColorSwatch(OneColor oneColor) {
         super(
            32,
            32,
            new ColorPalette(
               oneColor.getArgb(), oneColor.toAwtColor().brighter().getRGB(), 34627904918949L, ColorUtil.packAlphaRgb(oneColor.getArgb(), (int)((float)oneColor.getAlpha() * 0.8F))
            ),
            true
         );
         this.oneColor = oneColor;
      }

      @Override
      public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
         NanoVGRenderer.instance.drawRoundedRect(l, f, f2, 32.0F, 51467338689617L, 32.0F, -15921649, 8.0F);
         NanoVGRenderer.instance.drawRoundedRect(l, f, f2, 32.0F, 51467338689617L, 32.0F, this.oneColor.getArgb(), 8.0F);
         super.updateMouseState(f, 35760205524711L, f2, renderContext);
      }

      private static void clinit$body() {
         CRYPTO_CONSTANTS = new HashMap(13);
      }
   }

   public static final class ColorValueSlider extends SliderWidget {
      public int barWidth;
      public int barHeight;
      public final boolean noFillColor;

      public ColorValueSlider(int n, float f, float f2, float f3, int n2) {
         super(n, f, f2, f3, 16);
         super.handleSize = (float)this.barWidth;
         if (n2 == 0) {
            this.barWidth = 0;
            this.barHeight = 0;
            this.noFillColor = true;
         } else {
            this.barWidth = 0;
            this.barHeight = n2;
            this.noFillColor = false;
         }
      }

      public ColorValueSlider(int n, float f, float f2, float f3) {
         this(n, f, f2, f3, 0);
      }

      @Override
      public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
         if (!this.disabled) {
            super.updateMouseState(f, 35760205524711L, f2, renderContext);
         } else {
            NanoVGRenderer.instance.setAlpha(l, 0.5F);
         }

         if (this.noFillColor) {
            NanoVGRenderer.instance
               .drawImageRoundedTexture(l, ColorPickerTextures.hueGradient, f, f2, (float)this.barWidth, (float)this.barHeight, 8.0F);
         } else {
            NanoVGRenderer.instance
               .drawImageRoundedTexture(
                  l, ColorPickerTextures.verticalAlphaGrid, f + 1.0F, f2 + 1.0F, (float)(this.barWidth - 2), (float)(this.barHeight - 2), 8.0F
               );
            float barWidth = (float)this.barWidth;
            long l3 = 123271008584724L;
            float barHeight = (float)this.barHeight;
            NanoVGRenderer.GradientDirection gradientDirection = NanoVGRenderer.GradientDirection.DOWN;
            float f3 = 8.0F;
            int barHeight2 = this.barHeight;
            int barWidth2 = this.barWidth;
            float f4 = barHeight;
            float f5 = barWidth;
            NanoVGRenderer.instance.fillRoundedRectGradient(l, f, f2, f5, f4, barWidth2, barHeight2, f3, gradientDirection);
         }

         NanoVGRenderer.instance
            .drawRoundedOutline(l, f, this.handlePos, (float)(this.barWidth - 1), 82259409755868L, (float)(this.barWidth - 1), -1, 8.0F, 1.0F);
         NanoVGRenderer.instance.setAlpha(l, 1.0F);
      }

      public void setBarThickness(int n) {
         if (!this.noFillColor) {
            this.barHeight = 0;
            this.barWidth = n;
         }
      }
   }

   public static class HexColorField extends TextInputWidget {
      public final ColorPickerPopup.ColorHexAlphaFields parent;

      HexColorField(ColorPickerPopup.ColorHexAlphaFields colorHexAlphaFields, int n, int n2, boolean flag, float f) {
         super(n, n2, flag, f);
         this.parent = colorHexAlphaFields;
      }

      @Override
      public void onSubmit() {
         this.parent.hexField.setText("#" + this.parent.colorPicker.currentColor.getHexString());
      }
   }

   public class RecentColorButton extends IconButton {
      RecentColorButton(int n, int n2, SvgIcon svgIcon, ColorPalette colorPalette) {
         super(n, n2, svgIcon, colorPalette);
      }

      @Override
      public void onClick(long l) {
         long l2 = l ^ 0L;
         super.onClick(l2);
         if (!ColorPickerPopup.this.recentColors.get(0).getColor().equals(ColorPickerPopup.this.currentColor)) {
            ColorPickerPopup.addRecentColor(ColorPickerPopup.this.currentColor.gt());
            ColorPickerPopup.this.recentColors.remove(5);
            ColorPickerPopup.this.recentColors.add(0, new ColorPickerPopup.ColorSwatch(ColorPickerPopup.this.currentColor.gt()));
         }
      }
   }

   public static final class SolidColorPickerPanel implements ColorPickerPopup.ColorPickerPanel {
      public float saturationPos;
      public float brightnessPos;
      public final ColorPickerPopup.ColorValueSlider alphaSlider;
      public final ColorPickerPopup.ColorValueSlider hueSlider;
      public final ColorPickerPopup colorPicker;

      public SolidColorPickerPanel(long l, ColorPickerPopup colorPickerPopup) {
         this.colorPicker = colorPickerPopup;
         ColorPickerPopup.popupWidth = 296.0F;
         ColorPickerPopup.popupHeight = 398.0F;
         this.saturationPos = (float)colorPickerPopup.currentColor.getSaturation() / 100.0F * 200.0F;
         this.brightnessPos = (1.0F - (float)colorPickerPopup.currentColor.getBrightness() / 100.0F) * 200.0F;
         this.alphaSlider = new ColorPickerPopup.ColorValueSlider(
            200, 0.0F, 255.0F, (float)(255 - colorPickerPopup.currentColor.getAlpha()), colorPickerPopup.currentColor.getArgbForPicker(true)
         );
         this.hueSlider = new ColorPickerPopup.ColorValueSlider(200, 0.0F, 360.0F, (float)(360 - colorPickerPopup.currentColor.getHue()));
         colorPickerPopup.currentColor.setChromaSpeed(-1);
         if (!colorPickerPopup.alphaEnabled) {
            this.alphaSlider.setDisabled2(true);
         }
      }

      @Override
      public void syncFromColor() {
         this.saturationPos = (float)this.colorPicker.currentColor.getSaturation() / 100.0F * 200.0F;
         this.brightnessPos = (1.0F - (float)this.colorPicker.currentColor.getBrightness() / 100.0F) * 200.0F;
         this.alphaSlider.setValue((float)this.colorPicker.currentColor.getAlpha());
         this.hueSlider.setValue((float)this.colorPicker.currentColor.getHue());
         this.alphaSlider.setBarThickness(this.colorPicker.currentColor.getRgbWithFullAlpha());
      }

      @Override
      public void renderPanel(long l, float f, float f2, RenderContext renderContext) {
         NanoVGRenderer.instance.drawColorPickerCircle(l, f, f2, 200.0F, 200.0F, this.colorPicker.currentColor.getArgbForPicker(true));
         this.drawKnob(l, f + this.saturationPos, f2 + this.brightnessPos, this.colorPicker.currentColor.getArgb());
         this.hueSlider.draw(l, 4616839855180L, f + 216.0F, f2, renderContext);
         this.alphaSlider.draw(l, 4616839855180L, f + 248.0F, f2, renderContext);
         this.alphaSlider.setBarThickness(this.colorPicker.currentColor.getRgbWithFullAlpha());
         if (this.hueSlider.isDragging() || this.alphaSlider.isDragging()) {
            this.colorPicker
               .currentColor
               .setHsba(
                  (int)this.hueSlider.getValue(),
                  136000814605310L,
                  this.colorPicker.currentColor.getSaturation(),
                  this.colorPicker.currentColor.getBrightness(),
                  (int)this.alphaSlider.getValue()
               );
            this.colorPicker.channelFields.refreshFields();
         }

         boolean flag;
         if (ClientPlatform.getMouseInput().isLeftButtonDown() && renderContext.isMouseOverDirect(f, f2, 19324751501460L, 200.0F, 200.0F)) {
            flag = true;
         } else {
            flag = false;
         }

         if (flag && ClientPlatform.getMouseInput().isLeftButtonDown() && !this.colorPicker.mouseWasDown) {
            this.colorPicker.pickerDragging = true;
         }

         if (this.colorPicker.pickerDragging) {
            this.saturationPos = renderContext.getMouseX() - f;
            this.brightnessPos = renderContext.getMouseY() - f2;
            if (this.saturationPos < 0.0F) {
               this.saturationPos = 0.0F;
            }

            if (this.brightnessPos < 0.0F) {
               this.brightnessPos = 0.0F;
            }

            if (this.saturationPos > 200.0F) {
               this.saturationPos = 200.0F;
            }

            if (this.brightnessPos > 200.0F) {
               this.brightnessPos = 200.0F;
            }

            float f3 = this.saturationPos / 200.0F;
            float f4 = Math.abs(this.brightnessPos / 200.0F - 1.0F);
            this.colorPicker
               .currentColor
               .setHsba(
                  (int)this.hueSlider.getValue(), 136000814605310L, Math.round(f3 * 100.0F), Math.round(f4 * 100.0F), (int)this.alphaSlider.getValue()
               );
         }
      }
   }
}
