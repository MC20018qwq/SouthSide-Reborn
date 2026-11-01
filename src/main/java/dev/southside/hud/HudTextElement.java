package dev.southside.hud;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.config.options.impl.Color;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Text;
import dev.southside.utils.render.MatrixStackWrapper;
import dev.southside.utils.render.TextRenderUtil;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

public abstract class HudTextElement extends TextListHudElement {
   public Switch showBrackets = new Switch("Brackets", false);
   public Color bracketsColor = new Color("Brackets Color", new OneColor(-1));
   public Text titleSetting = new Text("Title", "", false, false, "", 1, "");
   public Dropdown titleLocation;

   @Override
   public float getContentWidth(float f, boolean flag) {
      HudElement.getStaticString();
      if (this.entries == null) {
         return 0.0F;
      } else {
         return !this.showBrackets.getValue() ? this.measureTextWidth(this.entries.get(0), f) : this.measureTextWidth("[" + this.entries.get(0) + "]", f);
      }
   }

   public String getTitleText() {
      return null;
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
      float f4 = f;
      if (this.showBrackets.getValue()) {
         this.drawColoredText("[", f, f2, this.bracketsColor.getValue(), f3);
         f4 = f + this.measureTextWidth("[", f3);
      }

      this.drawText(this.entries.get(0), f4, f2, f3);
      if (this.showBrackets.getValue()) {
         f4 += this.measureTextWidth(this.entries.get(0), f3);
         this.drawColoredText("]", f4, f2, this.bracketsColor.getValue(), f3);
      }
   }

   public void drawColoredText(String str, float f, float f2, OneColor oneColor, float f3) {
      TextRenderUtil.drawString(str, f, f2, oneColor.getArgb(), TextRenderUtil.TextShadowType.fromOrdinal(this.textType.getValue()), f3);
   }

   public abstract String getDisplayText();

   public final String appendTitle(String str) {
      boolean flag = !this.titleSetting.getValue().trim().isEmpty();

      StringBuilder stringBuilder = new StringBuilder();
      if (flag && this.titleLocation.getValue() == 0) {
         stringBuilder.append(this.titleSetting.getValue()).append(": ");
      }

      stringBuilder.append(str);
      if (flag && this.titleLocation.getValue() == 1) {
         stringBuilder.append(" ").append(this.titleSetting);
      }

      return stringBuilder.toString();
   }

   @Override
   public void collectEntries(List list, boolean flag) {
      list.add(this.appendTitle(this.getDisplayText()));
   }

   @Override
   public void onListUpdated(List list, boolean flag) {
      HudElement.getStaticString();
      String titleText = this.getTitleText();
      if (titleText != null) {
         list.clear();
         list.add(this.appendTitle(titleText));
      }
   }

   public HudTextElement(
      String title,
      boolean enabled,
      float x,
      float y,
      float scale,
      boolean background,
      boolean roundedCorners,
      float cornerRadius,
      float xPadding,
      float yPadding,
      OneColor backgroundColor,
      boolean outlineBorder,
      float borderThickness,
      OneColor borderColor
   ) {
      super(x, y, scale, background, roundedCorners, cornerRadius, xPadding, yPadding, backgroundColor, outlineBorder, borderThickness, borderColor);
      this.titleLocation = new Dropdown("Title Location", new String[]{"Left", "Right"}, "", 1, 0);
      this.titleSetting.setValue(title);
   }

   public HudTextElement(String title, boolean enabled) {
      this(title, enabled, 0.0F, 0.0F, 1.0F, true, false, 2.0F, 5.0F, 5.0F, new OneColor(0, 0, 0, 120), false, 2.0F, new OneColor(0, 0, 0));
   }
}
