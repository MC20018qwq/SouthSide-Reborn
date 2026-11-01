package cc.polyfrost.oneconfig.utils.color;


public final class ColorUtils {
   public static int blue(int argb) {
      return argb & 0xFF;
   }

   public static int packAlphaRgb(int argb, int alpha) {
      return argb & 16777215 | alpha << 24;
   }

   public static int alpha(int argb) {
      return argb >> 24 & 0xFF;
   }

   public static int packArgbMasked(int red, int green, int blue, int alpha) {
      int maskedRed = red & 0xFF;
      int maskedGreen = green & 0xFF;
      int maskedBlue = blue & 0xFF;
      int maskedAlpha = alpha & 0xFF;
      return packArgb(maskedRed, maskedGreen, maskedBlue, maskedAlpha);
   }

   public static int fromFloats(float red, float green, float blue, float alpha) {
      int redByte = (int)(red * 255.0F);
      int greenByte = (int)(green * 255.0F);
      int blueByte = (int)(blue * 255.0F);
      int alphaByte = (int)(alpha * 255.0F);
      return packArgb(redByte, greenByte, blueByte, alphaByte);
   }

   public static int green(int argb) {
      return argb >> 8 & 0xFF;
   }

   public static int red(int argb) {
      return argb >> 16 & 0xFF;
   }

   public static int fromRgb(int red, int green, int blue) {
      return packArgb(red, green, blue, 255);
   }

   public static int packArgb(int red, int green, int blue, int alpha) {
      return alpha << 24 | red << 16 | green << 8 | blue;
   }

}
