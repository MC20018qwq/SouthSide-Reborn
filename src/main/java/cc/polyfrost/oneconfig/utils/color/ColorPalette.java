package cc.polyfrost.oneconfig.utils.color;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.internal.assets.Colors;
import java.awt.Color;

public class ColorPalette {
   public static final ColorPalette TRANSPARENT = new ColorPalette("Transparent", Colors.TRANSPARENT, Colors.TRANSPARENT, Colors.TRANSPARENT);
   public static final ColorPalette PRIMARY = new ColorPalette("Primary", Colors.PRIMARY_600, Colors.PRIMARY_700, Colors.PRIMARY_700_80);
   public static final ColorPalette SECONDARY = new ColorPalette("Secondary", Colors.GRAY_500, Colors.GRAY_400, Colors.GRAY_400_80);
   public static final ColorPalette TERTIARY = new ColorPalette("Tertiary", Colors.WHITE_80, Colors.WHITE, Colors.WHITE_80);
   public static final ColorPalette PRIMARY_DESTRUCTIVE = new ColorPalette("Primary Destructive", Colors.ERROR_700, Colors.ERROR_600, Colors.ERROR_600_80);
   public static final ColorPalette SECONDARY_DESTRUCTIVE = new ColorPalette("Secondary Destructive", Colors.GRAY_500, Colors.ERROR_800, Colors.ERROR_800_80);
   public static final ColorPalette TERTIARY_DESTRUCTIVE = new ColorPalette("Tertiary Destructive", Colors.WHITE_90, Colors.ERROR_600_80, Colors.ERROR_600_80);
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
      this.normalColorComponents = toComponents(normalColor);
      this.hoveredColorComponents = toComponents(hoveredColor);
      this.pressedColorComponents = toComponents(pressedColor);
   }

   private static float[] toComponents(int argb) {
      return new float[]{
         ColorUtils.red(argb) / 255.0F,
         ColorUtils.green(argb) / 255.0F,
         ColorUtils.blue(argb) / 255.0F,
         ColorUtils.alpha(argb) / 255.0F
      };
   }

   @Override
   public String toString() {
      return "ColorPalette(name=" + this.name + ", normal=" + this.normalColor + ", hovered=" + this.hoveredColor + ", pressed=" + this.pressedColor + ")";
   }

   public int getNormalColor() {
      return this.normalColor;
   }

   public float[] getHoveredColorComponents() {
      return this.hoveredColorComponents;
   }

   public ColorPalette(int normalColor, int hoveredColor, int pressedColor) {
      this("Unnamed", normalColor, hoveredColor, pressedColor);
   }

   public ColorPalette(float[] normalComponents, float[] hoveredComponents, float[] pressedComponents) {
      this.name = "Unnamed";
      this.normalColorComponents = normalComponents;
      this.hoveredColorComponents = hoveredComponents;
      this.pressedColorComponents = pressedComponents;
      this.normalColor = ColorUtils.fromFloats(normalComponents[0], normalComponents[1], normalComponents[2], normalComponents[3]);
      this.hoveredColor = ColorUtils.fromFloats(hoveredComponents[0], hoveredComponents[1], hoveredComponents[2], hoveredComponents[3]);
      this.pressedColor = ColorUtils.fromFloats(pressedComponents[0], pressedComponents[1], pressedComponents[2], pressedComponents[3]);
   }

   public float[] getPressedColorComponents() {
      return this.pressedColorComponents;
   }

   public int getHoveredColor() {
      return this.hoveredColor;
   }
}
