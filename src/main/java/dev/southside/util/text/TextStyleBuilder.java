package dev.southside.util.text;

import com.google.gson.JsonObject;
import dev.southside.data.ClickEvent;
import dev.southside.data.HoverEventData;
import dev.southside.data.NamedColor;
import dev.southside.data.TextComponent;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.text.Style;
import net.minecraft.util.Formatting;

public class TextStyleBuilder {
   public static final TextStyleBuilder emptyStyle = new TextStyleBuilder(null, false, false, false, false, false, null, null);
   public NamedColor color;
   public Boolean bold;
   public Boolean italic;
   public Boolean underlined;
   public Boolean strikethrough;
   public Boolean obfuscated;
   public ClickEvent clickEvent;
   public HoverEventData hoverEvent;

   public static TextStyleBuilder empty() {
      return new TextStyleBuilder(null, false, false, false, false, false, null, null);
   }

   public boolean isBold() {
      boolean flag;
      if (this.bold == Boolean.TRUE) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean isEmpty() {
      boolean flag;
      if (this == emptyStyle) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public TextStyleBuilder withColorValue(long l, int n) {
      long l2 = 134429137349849L ^ l;
      long l3 = l2 ^ 101045594285000L;
      return this.withColor(NamedColor.fromRgb(n, l3));
   }

   public boolean isObfuscated() {
      boolean flag;
      if (this.obfuscated == Boolean.TRUE) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public TextStyleBuilder withBold(boolean flag) {
      this.bold = flag;
      return this;
   }

   public TextStyleBuilder withFormatting(Formatting formatting) {
      NamedColor namedColor;
      if (formatting == null) {
         namedColor = null;
      } else {
         namedColor = NamedColor.fromFormatting(formatting);
      }

      return this.withColor(namedColor);
   }

   public Style toMinecraftStyle() {
      Style style = Style.EMPTY;
      if (this.color != null) {
         style = style.withColor(this.color.toTextColor());
      }

      if (this.bold != null) {
         style = style.withBold(this.bold);
      }

      if (this.italic != null) {
         style = style.withItalic(this.italic);
      }

      if (this.underlined != null) {
         style = style.withUnderline(this.underlined);
      }

      if (this.strikethrough != null) {
         style = style.withStrikethrough(this.strikethrough);
      }

      if (this.obfuscated != null) {
         style = style.withObfuscated(this.obfuscated);
      }

      if (this.clickEvent != null) {
         style = style.withClickEvent(this.clickEvent.toMinecraftClickEvent());
      }

      if (this.hoverEvent != null) {
         style = style.withHoverEvent(this.hoverEvent.toHoverEvent());
      }

      return style;
   }

   public TextStyleBuilder withStrikethrough(boolean flag) {
      this.strikethrough = flag;
      return this;
   }

   public TextStyleBuilder(TextStyleBuilder textStyleBuilder) {
      this(
         textStyleBuilder.color,
         textStyleBuilder.isBold(),
         textStyleBuilder.isItalic(),
         textStyleBuilder.isUnderlined(),
         textStyleBuilder.isStrikethrough(),
         textStyleBuilder.isObfuscated(),
         textStyleBuilder.getClickEvent(),
         textStyleBuilder.getHoverEvent()
      );
   }

   public TextStyleBuilder applyFormatting(Formatting formatting) {
      NamedColor color = this.color;
      boolean bold = this.bold;
      boolean italic = this.italic;
      boolean strikethrough = this.strikethrough;
      boolean underlined = this.underlined;
      boolean obfuscated = this.obfuscated;
      switch (formatting) {
         case OBFUSCATED:
            obfuscated = true;
            break;
         case BOLD:
            bold = true;
            break;
         case STRIKETHROUGH:
            strikethrough = true;
            break;
         case UNDERLINE:
            underlined = true;
            break;
         case ITALIC:
            italic = true;
            break;
         case RESET:
            color = null;
            bold = false;
            italic = false;
            strikethrough = false;
            underlined = false;
            obfuscated = false;
            break;
         default:
            color = NamedColor.fromFormatting(formatting);
      }

      this.color = color;
      this.bold = bold;
      this.italic = italic;
      this.strikethrough = strikethrough;
      this.underlined = underlined;
      this.obfuscated = obfuscated;
      return this;
   }

   private TextStyleBuilder(NamedColor namedColor, Boolean booleanValue, Boolean booleanValue2, Boolean booleanValue3, Boolean booleanValue4, Boolean booleanValue5, ClickEvent clickEvent, HoverEventData hoverEventData) {
      this.color = namedColor;
      this.bold = booleanValue;
      this.italic = booleanValue2;
      this.underlined = booleanValue3;
      this.strikethrough = booleanValue4;
      this.obfuscated = booleanValue5;
      this.clickEvent = clickEvent;
      this.hoverEvent = hoverEventData;
   }

   public TextStyleBuilder withClickEvent(ClickEvent clickEvent) {
      this.clickEvent = clickEvent;
      return this;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.color, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent);
   }

   public TextStyleBuilder copyFrom(TextStyleBuilder textStyleBuilder) {
      this.color = textStyleBuilder.color;
      this.bold = textStyleBuilder.bold;
      this.italic = textStyleBuilder.italic;
      this.underlined = textStyleBuilder.underlined;
      this.strikethrough = textStyleBuilder.strikethrough;
      this.obfuscated = textStyleBuilder.obfuscated;
      this.clickEvent = textStyleBuilder.clickEvent;
      this.hoverEvent = textStyleBuilder.hoverEvent;
      return this;
   }

   public TextStyleBuilder withItalic(boolean flag) {
      this.italic = flag;
      return this;
   }

   public TextStyleBuilder withHoverEvent(HoverEventData hoverEventData) {
      this.hoverEvent = hoverEventData;
      return this;
   }

   public NamedColor getColor() {
      return this.color;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (!(obj instanceof TextStyleBuilder textStyleBuilder)) {
         return false;
      } else {
         boolean flag;
         if (this.bold == textStyleBuilder.bold
            && Objects.equals(this.getColor(), textStyleBuilder.getColor())
            && this.italic == textStyleBuilder.italic
            && this.obfuscated == textStyleBuilder.obfuscated
            && this.strikethrough == textStyleBuilder.strikethrough
            && this.underlined == textStyleBuilder.underlined
            && Objects.equals(this.clickEvent, textStyleBuilder.clickEvent)
            && Objects.equals(this.hoverEvent, textStyleBuilder.hoverEvent)) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public TextStyleBuilder withUnderline(boolean flag) {
      this.underlined = flag;
      return this;
   }

   public boolean isUnderlined() {
      boolean flag;
      if (this.underlined == Boolean.TRUE) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public TextStyleBuilder withObfuscated(boolean flag) {
      this.obfuscated = flag;
      return this;
   }

   public HoverEventData getHoverEvent() {
      return this.hoverEvent;
   }

   @Override
   public String toString() {
      StringBuilder stringBuilder = new StringBuilder("{");
      TextStyleBuilder.JsonStyleWriter jsonStyleWriter = new TextStyleBuilder.JsonStyleWriter(this, this, stringBuilder);
      jsonStyleWriter.writeProperty("color", this.color);
      jsonStyleWriter.writeFlag("bold", this.bold);
      jsonStyleWriter.writeFlag("italic", this.italic);
      jsonStyleWriter.writeFlag("underlined", this.underlined);
      jsonStyleWriter.writeFlag("strikethrough", this.strikethrough);
      jsonStyleWriter.writeFlag("obfuscated", this.obfuscated);
      jsonStyleWriter.writeProperty("clickEvent", this.clickEvent);
      jsonStyleWriter.writeProperty("hoverEvent", this.hoverEvent);
      stringBuilder.append("}");
      return stringBuilder.toString();
   }

   public boolean isItalic() {
      boolean flag;
      if (this.italic == Boolean.TRUE) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public ClickEvent getClickEvent() {
      return this.clickEvent;
   }

   public TextStyleBuilder applyFormattings(Formatting... formattings) {
      int[] formattingOrdinals = TextComponent.getFormattingOrdinals();
      NamedColor color = this.color;
      boolean bold = this.bold;
      int[] ns = formattingOrdinals;
      boolean italic = this.italic;
      boolean strikethrough = this.strikethrough;
      boolean underlined = this.underlined;
      boolean obfuscated = this.obfuscated;

      for (Formatting formatting : formattings) {
         switch (formatting) {
            case OBFUSCATED:
               obfuscated = true;
               if (ns == null) {
                  break;
               }
            case BOLD:
               bold = true;
               break;
            case STRIKETHROUGH:
               strikethrough = true;
               break;
            case UNDERLINE:
               underlined = true;
               break;
            case ITALIC:
               italic = true;
               break;
            case RESET:
               color = null;
               bold = false;
               italic = false;
               strikethrough = false;
               underlined = false;
               obfuscated = false;
               break;
            default:
               color = NamedColor.fromFormatting(formatting);
         }

         if (ns != null) {
            break;
         }
      }

      this.color = color;
      this.bold = bold;
      this.italic = italic;
      this.strikethrough = strikethrough;
      this.underlined = underlined;
      this.obfuscated = obfuscated;
      return this;
   }

   public boolean isStrikethrough() {
      boolean flag;
      if (this.strikethrough == Boolean.TRUE) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static TextStyleBuilder fromJson(JsonObject jsonObject) {
      NamedColor namedColor;
      if (jsonObject.has("1")) {
         namedColor = NamedColor.fromJson(jsonObject.get("1").getAsJsonObject());
      } else {
         namedColor = null;
      }

      Boolean booleanValue;
      if (jsonObject.has("2")) {
         boolean flag;
         if (jsonObject.get("2").getAsInt() == 1) {
            flag = true;
         } else {
            flag = false;
         }

         booleanValue = flag;
      } else {
         booleanValue = null;
      }

      Boolean booleanValue2;
      if (jsonObject.has("3")) {
         boolean flag2;
         if (jsonObject.get("3").getAsInt() == 1) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         booleanValue2 = flag2;
      } else {
         booleanValue2 = null;
      }

      Boolean booleanValue3;
      if (jsonObject.has("4")) {
         boolean flag3;
         if (jsonObject.get("4").getAsInt() == 1) {
            flag3 = true;
         } else {
            flag3 = false;
         }

         booleanValue3 = flag3;
      } else {
         booleanValue3 = null;
      }

      Boolean booleanValue4;
      if (jsonObject.has("5")) {
         boolean flag4;
         if (jsonObject.get("5").getAsInt() == 1) {
            flag4 = true;
         } else {
            flag4 = false;
         }

         booleanValue4 = flag4;
      } else {
         booleanValue4 = null;
      }

      Boolean booleanValue5;
      if (jsonObject.has("6")) {
         boolean flag5;
         if (jsonObject.get("6").getAsInt() == 1) {
            flag5 = true;
         } else {
            flag5 = false;
         }

         booleanValue5 = flag5;
      } else {
         booleanValue5 = null;
      }

      ClickEvent clickEvent;
      if (jsonObject.has("7")) {
         clickEvent = ClickEvent.fromJson(jsonObject.get("7").getAsJsonObject());
      } else {
         clickEvent = null;
      }

      HoverEventData hoverEventData;
      if (jsonObject.has("8")) {
         hoverEventData = HoverEventData.fromJson(jsonObject.get("8").getAsJsonObject());
      } else {
         hoverEventData = null;
      }

      return new TextStyleBuilder(namedColor, booleanValue, booleanValue2, booleanValue3, booleanValue4, booleanValue5, clickEvent, hoverEventData);
   }

   public TextStyleBuilder withColor(NamedColor namedColor) {
      this.color = namedColor;
      return this;
   }

   public static class JsonStyleWriter {
      public boolean hasEntries;
      public final StringBuilder stringBuilder;
      public static long[] LONG_VALUE_ARRAY;
      public static Integer[] INTEGER_ARRAY;
      public static Map<Object, Object[]> threadCiphers;

      static {
         clinit$body();
      }

      JsonStyleWriter(TextStyleBuilder textStyleBuilder, TextStyleBuilder textStyleBuilder2, StringBuilder stringBuilder) {
         this.stringBuilder = stringBuilder;
      }

      public void appendSeparator() {
         if (this.hasEntries) {
            this.stringBuilder.append((char)607482767);
         }

         this.hasEntries = true;
      }

      public void writeFlag(String str, Boolean booleanValue) {
         if (booleanValue != null) {
            this.appendSeparator();
            if (!booleanValue) {
               this.stringBuilder.append((char)decodeChar(26026, 6148005242073120718L));
            }

            this.stringBuilder.append(str);
         }
      }

      public void writeProperty(String str, Object obj) {
         if (obj != null) {
            this.appendSeparator();
            this.stringBuilder.append(str);
            this.stringBuilder.append((char)decodeChar(15299, 5468485383999627684L));
            this.stringBuilder.append(obj);
         }
      }

      public static int decodeChar(int n, long l) {
         int n2 = n ^ (int)(l & 32767L) ^ 11392;
         if (INTEGER_ARRAY[n2] == null) {
            byte[] bs = new byte[]{
               (byte)((int)(l >>> 56)),
               (byte)((int)(l >>> 48)),
               (byte)((int)(l >>> 40)),
               (byte)((int)(l >>> 32)),
               (byte)((int)(l >>> 24)),
               (byte)((int)(l >>> 16)),
               (byte)((int)(l >>> 8)),
               (byte)((int)l)
            };
            long l2 = LONG_VALUE_ARRAY[n2];
            byte[] bs2 = new byte[]{
               (byte)((int)(l2 >>> 56)),
               (byte)((int)(l2 >>> 48)),
               (byte)((int)(l2 >>> 40)),
               (byte)((int)(l2 >>> 32)),
               (byte)((int)(l2 >>> 24)),
               (byte)((int)(l2 >>> 16)),
               (byte)((int)(l2 >>> 8)),
               (byte)((int)l2)
            };
            Long longValue = Thread.currentThread().threadId();
            Object[] objs = threadCiphers.get(longValue);

            byte[] bs3;
            try {
               if (objs == null) {
                  objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
                  threadCiphers.put(longValue, objs);
               }

               DESKeySpec desKeySpec = new DESKeySpec(bs);
               SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
               Cipher cipher = (Cipher)objs[0];
               cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
               bs3 = cipher.doFinal(bs2);
            } catch (Exception exception) {
               throw new RuntimeException("dev/southside/Ab", exception);
            }

            int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
            INTEGER_ARRAY[n2] = n3;
         }

         return INTEGER_ARRAY[n2];
      }

      private static void clinit$body() {
         threadCiphers = new HashMap<>(13);
         LONG_VALUE_ARRAY = new long[]{2521467104769917998L, 3138371060999590578L, 6901419862367229031L};
         INTEGER_ARRAY = new Integer[3];
      }
   }
}
