package dev.southside.data;

import com.google.gson.JsonObject;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

public class NamedColor {
   public final int rgb;
   public final String name;

   @Override
   public int hashCode() {
      return Objects.hash(this.rgb, this.name);
   }

   public static NamedColor fromFormatting(Formatting formatting) {
      return new NamedColor(formatting.getColorValue(), formatting.name());
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         NamedColor namedColor = (NamedColor)obj;
         return this.rgb == namedColor.rgb;
      } else {
         return false;
      }
   }

   public final String toHexString() {
      return String.format(Locale.ROOT, "#%06X", this.rgb);
   }

   public int getRgb() {
      return this.rgb;
   }

   public static NamedColor fromJson(JsonObject jsonObject) {
      String asString = jsonObject.get("1").getAsString();
      int asInt = jsonObject.get("2").getAsInt();
      return new NamedColor(asInt, asString);
   }

   private NamedColor(int rgb, String name) {
      this.rgb = rgb & 0xFFFFFF;
      this.name = name;
   }

   public static NamedColor fromRgb(int rgb) {
      return new NamedColor(rgb, null);
   }

   public String getDisplayName() {
      return this.name != null ? this.name : this.toHexString();
   }

   @Override
   public String toString() {
      return this.getDisplayName();
   }

   public NamedColor(NamedColor namedColor) {
      this(namedColor.rgb, namedColor.name);
   }

   public TextColor toTextColor() {
      return TextColor.fromRgb(this.rgb);
   }

}
