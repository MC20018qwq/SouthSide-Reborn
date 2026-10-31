package dev.southside.data;

import dev.southside.util.ColorUtil;
import java.awt.Color;

public class ColorPalette {
   public static final ColorPalette colorPalette;
   public static final ColorPalette primary;
   public static final ColorPalette secondary;
   public static final ColorPalette outline;
   public static final ColorPalette dangerPrimary;
   public static final ColorPalette secondaryDestructive;
   public static final ColorPalette dangerTertiary;
   public final String name;
   public final int normalColor;
   public final int hoveredColor;
   public final int pressedColor;
   public final float[] floatValueArray;
   public final float[] floatValueArray2;
   public final float[] floatValueArray3;
   public static boolean autoColors;
   public static final String[] STRING_ARRAY = new String[]{
      "Transparent",
      ", normal=",
      "Tertiary Destructive",
      "Primary Destructive",
      "Tertiary",
      "Unnamed",
      "Secondary",
      "ColorPalette(name=",
      ", hovered=",
      "Secondary Destructive",
      "Unnamed",
      ", pressed=",
      "Primary"
   };

   public ColorPalette(Color color, Color color2, Color color3) {
      this(color.getRGB(), color2.getRGB(), 113454464612942L, color3.getRGB());
   }

   public ColorPalette(OneColor oneColor, OneColor oneColor2, OneColor oneColor3) {
      this(oneColor.getArgb(), oneColor2.getArgb(), 71769303524216L, oneColor3.getArgb());
   }

   public static void setAutoColors(boolean flag) {
      autoColors = flag;
   }

   public ColorPalette(Color color, Color color2, Color color3, Color color4) {
      this(color.getRGB(), color2.getRGB(), 140185136931611L, color3.getRGB());
   }

   public int getPressedColor() {
      return this.pressedColor;
   }

   public float[] getNormalColorComponents() {
      return this.floatValueArray;
   }

   public ColorPalette(String str, int n, int n2, int n3) {
      this.name = str;
      this.normalColor = n;
      this.hoveredColor = n2;
      this.pressedColor = n3;
      this.floatValueArray = new float[]{
         (float)ColorUtil.red(n) / 255.0F,
         (float)ColorUtil.green(n) / 255.0F,
         (float)ColorUtil.blue(n) / 255.0F,
         (float)ColorUtil.alpha(n) / 255.0F
      };
      this.floatValueArray2 = new float[]{
         (float)ColorUtil.red(n2) / 255.0F,
         (float)ColorUtil.green(n2) / 255.0F,
         (float)ColorUtil.blue(n2) / 255.0F,
         (float)ColorUtil.alpha(n2) / 255.0F
      };
      this.floatValueArray3 = new float[]{
         (float)ColorUtil.red(n3) / 255.0F,
         (float)ColorUtil.green(n3) / 255.0F,
         (float)ColorUtil.blue(n3) / 255.0F,
         (float)ColorUtil.alpha(n3) / 255.0F
      };
   }

   @Override
   public String toString() {
      int pressedColor = this.pressedColor;
      int hoveredColor = this.hoveredColor;
      int normalColor = this.normalColor;
      String name2 = this.name;
      return "ColorPalette(name=" + name2 + ", normal=" + normalColor + ", hovered=" + hoveredColor + ", pressed=" + pressedColor + ")";
   }

   public int getNormalColor() {
      return this.normalColor;
   }

   static {
      String[] strs = STRING_ARRAY;
      colorPalette = new ColorPalette(strs[0], 0, 0, 0);
      primary = new ColorPalette(strs[12], -15445300, -15579214, -871217230);
      secondary = new ColorPalette(strs[6], -13552840, -13157563, -868795579);
      outline = new ColorPalette(strs[4], -855638017, -1, -855638017);
      dangerPrimary = new ColorPalette(strs[3], -4974568, -2547680, -858185696);
      secondaryDestructive = new ColorPalette(strs[9], -13552840, -7268328, -862906344);
      dangerTertiary = new ColorPalette(strs[2], -436207617, -858185696, -858185696);
   }

   public float[] getHoveredColorComponents() {
      return this.floatValueArray2;
   }

   public ColorPalette(int n, int n2, long l, int n3) {
      this("Unnamed", n, n2, n3);
   }

   public ColorPalette(float[] fs, float[] fs2, float[] fs3, float[] fs4) {
      this.name = "Unnamed";
      this.floatValueArray = fs;
      this.floatValueArray2 = fs2;
      this.floatValueArray3 = fs3;
      this.normalColor = ColorUtil.fromFloats(fs[0], fs[1], fs[2], fs[3]);
      this.hoveredColor = ColorUtil.fromFloats(fs2[0], fs2[1], fs2[2], fs2[3]);
      this.pressedColor = ColorUtil.fromFloats(fs3[0], fs3[1], fs3[2], fs3[3]);
   }

   public float[] getPressedColorComponents() {
      return this.floatValueArray3;
   }

   public int getHoveredColor() {
      return this.hoveredColor;
   }
}
