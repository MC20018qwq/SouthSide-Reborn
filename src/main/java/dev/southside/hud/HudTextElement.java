package dev.southside.hud;

import dev.southside.data.OneColor;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.TextSetting;
import dev.southside.util.render.MatrixStackWrapper;
import dev.southside.util.render.TextRenderUtil;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

public abstract class HudTextElement extends TextListHudElement {
   public BooleanSetting showBrackets = new BooleanSetting("Brackets", false);
   public ColorSetting bracketsColor = new ColorSetting("Brackets Color", new OneColor(-1));
   public TextSetting titleSetting = new TextSetting("Title", "", false, false, "", 1, "");
   public ModeSetting titleLocation;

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
      boolean flag;
      if (!this.titleSetting.getValue().trim().isEmpty()) {
         flag = true;
      } else {
         flag = false;
      }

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

   public HudTextElement(String str, long l, boolean flag) {
      this(str, flag, 115937591930375L ^ l ^ 33459364331786L);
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
      long l,
      String str,
      boolean flag,
      float f,
      float f2,
      float f3,
      boolean flag2,
      boolean flag3,
      float f4,
      float f5,
      float f6,
      OneColor oneColor,
      boolean flag4,
      float f7,
      OneColor oneColor2
   ) {
      super(f, f2, f3, flag2, flag3, f4, f5, 115937591930375L ^ l ^ 35040713064648L, f6, oneColor, flag4, f7, oneColor2);
      String[] strs = new String[]{"Left", "Right"};
      Integer integer = 0;
      String str2 = "";
      String[] strs2 = strs;
      this.titleLocation = new ModeSetting("Title Location", strs2, str2, 1, integer);
      this.titleSetting.setValue(str);
   }

   public HudTextElement(String str, boolean flag, long l) {
      this(
         115937591930375L ^ l ^ 76968814839442L,
         str,
         flag,
         (float)0,
         (float)0,
         1.0F,
         true,
         false,
         2.0F,
         5.0F,
         5.0F,
         new OneColor(0, (char)((int)((115937591930375L ^ l ^ 86645480162764L) >>> 48)), 0, 0, 120, (115937591930375L ^ l ^ 86645480162764L) << 16 >>> 16),
         false,
         2.0F,
         new OneColor(0, 0, 0)
      );
   }
}
