package dev.southside.data;

import dev.southside.util.ColorUtil;
import java.awt.Color;

public class ColorPalette {
   public static final ColorPalette transparent;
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
   public final float[] normalColorComponents;
   public final float[] hoveredColorComponents;
   public final float[] pressedColorComponents;

   public ColorPalette(Color normalColor, Color hoveredColor, Color pressedColor) {
      this(normalColor.getRGB(), hoveredColor.getRGB(), pressedColor.getRGB());
   }

   public ColorPalette(OneColor normalColor, OneColor hoveredColor, OneColor pressedColor) {
      this(normalColor.getArgb(), hoveredColor.getArgb(), pressedColor.getArgb());
   }


   public ColorPalette(Color normalColor, Color hoveredColor, Color pressedColor, Color unusedColor) {
      this(normalColor.getRGB(), hoveredColor.getRGB(), pressedColor.getRGB());
   }

   public int getPressedColor() {
      return this.pressedColor;
   }

   public float[] getNormalColorComponents() {
      return this.normalColorComponents;
   }

   public ColorPalette(String name, int normalColor, int hoveredColor, int pressedColor) {
      this.name = name;
      this.normalColor = normalColor;
      this.hoveredColor = hoveredColor;
      this.pressedColor = pressedColor;
      this.normalColorComponents = new float[]{
         (float)ColorUtil.red(normalColor) / 255.0F,
         (float)ColorUtil.green(normalColor) / 255.0F,
         (float)ColorUtil.blue(normalColor) / 255.0F,
         (float)ColorUtil.alpha(normalColor) / 255.0F
      };
      this.hoveredColorComponents = new float[]{
         (float)ColorUtil.red(hoveredColor) / 255.0F,
         (float)ColorUtil.green(hoveredColor) / 255.0F,
         (float)ColorUtil.blue(hoveredColor) / 255.0F,
         (float)ColorUtil.alpha(hoveredColor) / 255.0F
      };
      this.pressedColorComponents = new float[]{
         (float)ColorUtil.red(pressedColor) / 255.0F,
         (float)ColorUtil.green(pressedColor) / 255.0F,
         (float)ColorUtil.blue(pressedColor) / 255.0F,
         (float)ColorUtil.alpha(pressedColor) / 255.0F
      };
   }

   @Override
   public String toString() {
      int pressedColor = this.pressedColor;
      int hoveredColor = this.hoveredColor;
      int normalColor = this.normalColor;
      String paletteName = this.name;
      return "ColorPalette(name=" + paletteName + ", normal=" + normalColor + ", hovered=" + hoveredColor + ", pressed=" + pressedColor + ")";
   }

   public int getNormalColor() {
      return this.normalColor;
   }

   static {
      transparent = new ColorPalette("Transparent", 0, 0, 0);
      primary = new ColorPalette("Primary", -15445300, -15579214, -871217230);
      secondary = new ColorPalette("Secondary", -13552840, -13157563, -868795579);
      outline = new ColorPalette("Tertiary", -855638017, -1, -855638017);
      dangerPrimary = new ColorPalette("Primary Destructive", -4974568, -2547680, -858185696);
      secondaryDestructive = new ColorPalette("Secondary Destructive", -13552840, -7268328, -862906344);
      dangerTertiary = new ColorPalette("Tertiary Destructive", -436207617, -858185696, -858185696);
   }

   public float[] getHoveredColorComponents() {
      return this.hoveredColorComponents;
   }

   public ColorPalette(int normalColor, int hoveredColor, int pressedColor) {
      this("Unnamed", normalColor, hoveredColor, pressedColor);
   }

   public ColorPalette(float[] normalComponents, float[] hoveredComponents, float[] pressedComponents, float[] unusedComponents) {
      this.name = "Unnamed";
      this.normalColorComponents = normalComponents;
      this.hoveredColorComponents = hoveredComponents;
      this.pressedColorComponents = pressedComponents;
      this.normalColor = ColorUtil.fromFloats(normalComponents[0], normalComponents[1], normalComponents[2], normalComponents[3]);
      this.hoveredColor = ColorUtil.fromFloats(hoveredComponents[0], hoveredComponents[1], hoveredComponents[2], hoveredComponents[3]);
      this.pressedColor = ColorUtil.fromFloats(pressedComponents[0], pressedComponents[1], pressedComponents[2], pressedComponents[3]);
   }

   public float[] getPressedColorComponents() {
      return this.pressedColorComponents;
   }

   public int getHoveredColor() {
      return this.hoveredColor;
   }
}
