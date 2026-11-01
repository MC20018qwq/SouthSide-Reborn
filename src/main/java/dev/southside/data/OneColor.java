/*
 * This file is part of OneConfig.
 * OneConfig - Next Generation Config Library for Minecraft: Java Edition
 * Copyright (C) 2021~2023 Polyfrost.
 *   <https://polyfrost.cc> <https://github.com/Polyfrost/>
 *
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *   OneConfig is licensed under the terms of version 3 of the GNU Lesser
 * General Public License as published by the Free Software Foundation, AND
 * under the Additional Terms Applicable to OneConfig, as published by Polyfrost,
 * either version 1.0 of the Additional Terms, or (at your option) any later
 * version.
 *
 *   This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 *   You should have received a copy of the GNU Lesser General Public
 * License.  If not, see <https://www.gnu.org/licenses/>. You should
 * have also received a copy of the Additional Terms Applicable
 * to OneConfig, as published by Polyfrost. If not, see
 * <https://polyfrost.cc/legal/oneconfig/additional-terms>
 */

package dev.southside.data;

import java.awt.Color;
import java.io.Serializable;
import org.jetbrains.annotations.NotNull;

public final class OneColor implements Serializable, Cloneable, Comparable<OneColor> {
   public transient Integer integer;
   public short[] shortValueArray;
   public int chromaPeriodMillis;

   public void setHsba(int hueDegrees, int saturationPercent, int brightnessPercent, int alpha) {
      this.shortValueArray[0] = (short)hueDegrees;
      this.shortValueArray[1] = (short)saturationPercent;
      this.shortValueArray[2] = (short)brightnessPercent;
      this.shortValueArray[3] = (short)alpha;
      this.integer = hsbaToArgb((float)this.shortValueArray[0], (float)this.shortValueArray[1], (float)this.shortValueArray[2], this.shortValueArray[3]);
   }

   public short[] getHsbaChannels() {
      return this.shortValueArray;
   }

   public int getAlpha() {
      return this.shortValueArray[3];
   }

   public int getSaturation() {
      return this.shortValueArray[1];
   }

   public static int hsbaToArgb(float hueDegrees, float saturationPercent, float brightnessPercent, int alpha) {
      int rgb = Color.HSBtoRGB(hueDegrees / 360.0F, saturationPercent / 100.0F, brightnessPercent / 100.0F);
      return rgb & 16777215 | alpha << 24;
   }

   public void setChannelValue(int channelIndex, int value) {
      this.shortValueArray[channelIndex] = (short)value;
   }

   public void setFromHexString(String hex) {
      String normalizedHex = hex.replace("#", "");
      if (normalizedHex.length() == 8) {
         this.shortValueArray[3] = (short)Integer.parseInt(normalizedHex.substring(6, 8), 16);
      }

      if (normalizedHex.length() > 6) {
         normalizedHex = normalizedHex.substring(0, 6);
      }

      if (normalizedHex.length() == 3) {
         normalizedHex = this.concatChars(normalizedHex.charAt(0), normalizedHex.charAt(0), normalizedHex.charAt(1), normalizedHex.charAt(1), normalizedHex.charAt(2), normalizedHex.charAt(2));
      }

      if (normalizedHex.length() == 1) {
         normalizedHex = this.concatChars(normalizedHex.charAt(0), normalizedHex.charAt(0), normalizedHex.charAt(0), normalizedHex.charAt(0), normalizedHex.charAt(0), normalizedHex.charAt(0));
      }

      if (normalizedHex.length() == 2 && normalizedHex.charAt(1) == normalizedHex.charAt(0)) {
         normalizedHex = this.concatChars(normalizedHex.charAt(0), normalizedHex.charAt(0), normalizedHex.charAt(0), normalizedHex.charAt(0), normalizedHex.charAt(0), normalizedHex.charAt(0));
      }

      StringBuilder paddedHex = new StringBuilder(normalizedHex);

      while (paddedHex.length() < 6) {
         paddedHex.append("0");
      }

      normalizedHex = paddedHex.toString();
      int red = Integer.valueOf(normalizedHex.substring(0, 2), 16);
      int green = Integer.valueOf(normalizedHex.substring(2, 4), 16);
      int blue = Integer.valueOf(normalizedHex.substring(4, 6), 16);
      this.integer = (this.getAlpha() & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
      this.shortValueArray = rgbToHsba(this.integer);
   }

   public static short[] rgbToHsba(int argb) {
      short[] hsba = new short[4];
      float[] hsb = Color.RGBtoHSB(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, null);
      hsba[0] = (short)((int)(hsb[0] * 360.0F));
      hsba[1] = (short)((int)(hsb[1] * 100.0F));
      hsba[2] = (short)((int)(hsb[2] * 100.0F));
      hsba[3] = (short)(argb >> 24 & 0xFF);
      return hsba;
   }

   public int getHue() {
      return this.shortValueArray[0];
   }

   public OneColor(float hueDegrees, float saturationPercent, float brightnessPercent) {
      this(hueDegrees, saturationPercent, brightnessPercent, 1.0F);
   }

   public OneColor(int red, int green, int blue) {
      this(red, green, blue, 255);
   }

   public int getRgbWithFullAlpha() {
      return 0xFF000000 | this.getArgb();
   }

   public int getArgb() {
      if (this.chromaPeriodMillis == 0) {
         this.chromaPeriodMillis = -1;
      }

      if (this.chromaPeriodMillis == -1) {
         if (this.integer == null) {
            this.integer = hsbaToArgb((float)this.shortValueArray[0], (float)this.shortValueArray[1], (float)this.shortValueArray[2], this.shortValueArray[3]);
         }

         return this.integer;
      } else {
         int rgb = Color.HSBtoRGB(
            (float)(System.currentTimeMillis() % (long)this.chromaPeriodMillis) / (float)this.chromaPeriodMillis,
            (float)this.shortValueArray[1] / 100.0F,
            (float)this.shortValueArray[2] / 100.0F
         );
         this.shortValueArray[0] = (short)((int)((float)(System.currentTimeMillis() % (long)this.chromaPeriodMillis) / (float)this.chromaPeriodMillis * 360.0F));
         return rgb & 16777215 | this.shortValueArray[3] << 24;
      }
   }

   public OneColor(int red, int green, int blue, int alpha) {
      this.integer = null;
      this.chromaPeriodMillis = -1;
      this.integer = (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
      this.shortValueArray = rgbToHsba(this.integer);
   }

   public OneColor(@NotNull Color color) {
      this(color.getRGB());
   }

   public OneColor(int hueDegrees, int saturationPercent, int brightnessPercent, int alpha, long unusedKey, int periodMillis) {
      this.integer = null;
      this.chromaPeriodMillis = -1;
      if (periodMillis == -1) {
         this.shortValueArray = new short[]{(short)hueDegrees, (short)saturationPercent, (short)brightnessPercent, (short)alpha};
         this.integer = hsbaToArgb((float)this.shortValueArray[0], (float)this.shortValueArray[1], (float)this.shortValueArray[2], this.shortValueArray[3]);
      } else {
         this.chromaPeriodMillis = periodMillis;
         this.shortValueArray = new short[]{(short)hueDegrees, (short)saturationPercent, (short)brightnessPercent, (short)alpha};
      }
   }

   public OneColor(String hex) {
      this.integer = null;
      this.chromaPeriodMillis = -1;
      this.shortValueArray = new short[]{0, 0, 0, 0};
      if (hex.length() > 7) {
         this.shortValueArray[3] = (short)Integer.parseInt(hex.substring(6, 8), 16);
      }

      this.setFromHexString(hex);
   }

   public int getBrightness() {
      return this.shortValueArray[2];
   }

   public void copyFrom(OneColor source) {
      this.setHsba(source.shortValueArray[0], source.shortValueArray[1], source.shortValueArray[2], source.shortValueArray[3]);
   }

   public String getHexString() {
      return Integer.toHexString(0xFF000000 | this.getArgb()).toUpperCase().substring(2);
   }

   @NotNull
   public OneColor copy() {
      return new OneColor((float)this.getHue(), (float)this.getSaturation(), (float)this.getBrightness(), (float)this.getAlpha());
   }

   public void setChromaSpeed(int seconds) {
      int clampedSeconds = seconds;
      if (seconds == -1) {
         this.chromaPeriodMillis = -1;
      } else {
         if (seconds < 1) {
            clampedSeconds = 1;
         }

         if (clampedSeconds > 30) {
            clampedSeconds = 30;
         }

         this.chromaPeriodMillis = clampedSeconds * 1000;
      }
   }

   public OneColor(float hueDegrees, float saturationPercent, float brightnessPercent, float alpha) {
      this.integer = null;
      this.chromaPeriodMillis = -1;
      this.shortValueArray = new short[]{(short)((int)hueDegrees), (short)((int)saturationPercent), (short)((int)brightnessPercent), (short)((int)alpha)};
      this.integer = hsbaToArgb((float)this.shortValueArray[0], (float)this.shortValueArray[1], (float)this.shortValueArray[2], this.shortValueArray[3]);
   }

   public int compareTo(@NotNull OneColor other) {
      return this.getHue()
         - other.getHue()
         + this.getSaturation()
         - other.getSaturation()
         + this.getBrightness()
         - other.getBrightness()
         + this.getAlpha()
         - other.getAlpha();
   }

   public int getRed() {
      return this.getArgb() >> 16 & 0xFF;
   }

   public int getGreen() {
      return this.getArgb() >> 8 & 0xFF;
   }

   public OneColor(int argb) {
      this.integer = null;
      this.chromaPeriodMillis = -1;
      this.integer = argb;
      this.shortValueArray = rgbToHsba(this.integer);
   }

   public String concatChars(char... characters) {
      StringBuilder builder = new StringBuilder();

      for (char character : characters) {
         builder.append(character);
      }

      return builder.toString();
   }

   @Override
   public String toString() {
      int red = this.getRed();
      int green = this.getGreen();
      int blue = this.getBlue();
      int rgbaAlpha = this.getAlpha();
      int hue = this.getHue();
      int saturation = this.getSaturation();
      int brightness = this.getBrightness();
      String hexString = this.getHexString();
      int hsbaAlpha = this.getAlpha();
      return "OneColor{rgba=[r="
         + red
         + ", g="
         + green
         + ", b="
         + blue
         + ", a="
         + rgbaAlpha
         + "], hsba=[h="
         + hue
         + ", s="
         + saturation
         + ", b="
         + brightness
         + ", a="
         + hsbaAlpha
         + "], hex="
         + hexString
         + "}";
   }

   @NotNull
   public OneColor cloneColor() {
      return this.copy();
   }

   public int getChromaSpeedSeconds() {
      return this.chromaPeriodMillis == -1 ? -1 : this.chromaPeriodMillis / 1000;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == null) {
         return false;
      } else if (obj == this) {
         return true;
      } else if (!(obj instanceof OneColor oneColor)) {
         return false;
      } else {
         return this.getHue() == oneColor.getHue()
            && this.getSaturation() == oneColor.getSaturation()
            && this.getBrightness() == oneColor.getBrightness()
            && this.getAlpha() == oneColor.getAlpha()
            && this.getChromaSpeedSeconds() == oneColor.getChromaSpeedSeconds();
      }
   }

   @NotNull
   @Override
   public Object clone() throws CloneNotSupportedException {
      return this.copy();
   }

   public int getBlue() {
      return this.getArgb() & 0xFF;
   }

   public int getArgbForPicker(boolean fullBrightness) {
      if (this.chromaPeriodMillis == 0) {
         this.chromaPeriodMillis = -1;
      }

      if (this.chromaPeriodMillis == -1) {
         float hueDegrees = (float)this.shortValueArray[0];
         float pickerHueDegrees;
         float pickerSaturationPercent;
         float pickerBrightnessPercent;
         if (!fullBrightness) {
            float saturationPercent = 100.0F;
            float copiedHueDegrees = hueDegrees;
            pickerBrightnessPercent = 0.0F;
            pickerSaturationPercent = saturationPercent;
            pickerHueDegrees = copiedHueDegrees;
         } else {
            pickerBrightnessPercent = 100.0F;
            pickerSaturationPercent = 100.0F;
            pickerHueDegrees = hueDegrees;
         }

         return hsbaToArgb(pickerHueDegrees, pickerSaturationPercent, pickerBrightnessPercent, this.shortValueArray[3]);
      } else {
         float chromaHue = (float)(System.currentTimeMillis() % (long)this.chromaPeriodMillis) / (float)this.chromaPeriodMillis;
         float pickerHue;
         float pickerSaturation;
         float pickerBrightness;
         if (!fullBrightness) {
            float saturation = 1.0F;
            float copiedChromaHue = chromaHue;
            pickerBrightness = 0.0F;
            pickerSaturation = saturation;
            pickerHue = copiedChromaHue;
         } else {
            pickerBrightness = 1.0F;
            pickerSaturation = 1.0F;
            pickerHue = chromaHue;
         }

         int rgb = Color.HSBtoRGB(pickerHue, pickerSaturation, pickerBrightness);
         this.shortValueArray[0] = (short)((int)((float)(System.currentTimeMillis() % (long)this.chromaPeriodMillis) / (float)this.chromaPeriodMillis * 360.0F));
         return rgb & 16777215 | this.shortValueArray[3] << 24;
      }
   }

   public void setAlpha(int alpha) {
      this.shortValueArray[3] = (short)alpha;
      this.integer = hsbaToArgb((float)this.shortValueArray[0], (float)this.shortValueArray[1], (float)this.shortValueArray[2], this.shortValueArray[3]);
   }

   public Color toAwtColor() {
      return new Color(this.getArgb(), true);
   }

}
