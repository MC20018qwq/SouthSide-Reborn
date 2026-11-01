package dev.southside.utils.text;

import com.google.gson.JsonObject;
import java.util.Objects;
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
      return this.bold == Boolean.TRUE;
   }

   public boolean isEmpty() {
      return this == emptyStyle;
   }

   public TextStyleBuilder withColor(int rgb) {
      return this.withColor(NamedColor.fromRgb(rgb));
   }

   public boolean isObfuscated() {
      return this.obfuscated == Boolean.TRUE;
   }

   public TextStyleBuilder withBold(boolean bold) {
      this.bold = bold;
      return this;
   }

   public TextStyleBuilder withFormatting(Formatting formatting) {
      NamedColor color = formatting == null ? null : NamedColor.fromFormatting(formatting);

      return this.withColor(color);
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

   public TextStyleBuilder withStrikethrough(boolean strikethrough) {
      this.strikethrough = strikethrough;
      return this;
   }

   public TextStyleBuilder(TextStyleBuilder other) {
      this(
         other.color,
         other.isBold(),
         other.isItalic(),
         other.isUnderlined(),
         other.isStrikethrough(),
         other.isObfuscated(),
         other.getClickEvent(),
         other.getHoverEvent()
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

   private TextStyleBuilder(
      NamedColor color, Boolean bold, Boolean italic, Boolean underlined, Boolean strikethrough,
      Boolean obfuscated, ClickEvent clickEvent, HoverEventData hoverEvent
   ) {
      this.color = color;
      this.bold = bold;
      this.italic = italic;
      this.underlined = underlined;
      this.strikethrough = strikethrough;
      this.obfuscated = obfuscated;
      this.clickEvent = clickEvent;
      this.hoverEvent = hoverEvent;
   }

   public TextStyleBuilder withClickEvent(ClickEvent clickEvent) {
      this.clickEvent = clickEvent;
      return this;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.color, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent);
   }

   public TextStyleBuilder copyFrom(TextStyleBuilder other) {
      this.color = other.color;
      this.bold = other.bold;
      this.italic = other.italic;
      this.underlined = other.underlined;
      this.strikethrough = other.strikethrough;
      this.obfuscated = other.obfuscated;
      this.clickEvent = other.clickEvent;
      this.hoverEvent = other.hoverEvent;
      return this;
   }

   public TextStyleBuilder withItalic(boolean italic) {
      this.italic = italic;
      return this;
   }

   public TextStyleBuilder withHoverEvent(HoverEventData hoverEvent) {
      this.hoverEvent = hoverEvent;
      return this;
   }

   public NamedColor getColor() {
      return this.color;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (!(obj instanceof TextStyleBuilder other)) {
         return false;
      } else {
         return this.bold == other.bold
            && Objects.equals(this.getColor(), other.getColor())
            && this.italic == other.italic
            && this.obfuscated == other.obfuscated
            && this.strikethrough == other.strikethrough
            && this.underlined == other.underlined
            && Objects.equals(this.clickEvent, other.clickEvent)
            && Objects.equals(this.hoverEvent, other.hoverEvent);
      }
   }

   public TextStyleBuilder withUnderline(boolean underlined) {
      this.underlined = underlined;
      return this;
   }

   public boolean isUnderlined() {
      return this.underlined == Boolean.TRUE;
   }

   public TextStyleBuilder withObfuscated(boolean obfuscated) {
      this.obfuscated = obfuscated;
      return this;
   }

   public HoverEventData getHoverEvent() {
      return this.hoverEvent;
   }

   @Override
   public String toString() {
      StringBuilder builder = new StringBuilder("{");
      StyleStringWriter writer = new StyleStringWriter(builder);
      writer.writeProperty("color", this.color);
      writer.writeFlag("bold", this.bold);
      writer.writeFlag("italic", this.italic);
      writer.writeFlag("underlined", this.underlined);
      writer.writeFlag("strikethrough", this.strikethrough);
      writer.writeFlag("obfuscated", this.obfuscated);
      writer.writeProperty("clickEvent", this.clickEvent);
      writer.writeProperty("hoverEvent", this.hoverEvent);
      builder.append("}");
      return builder.toString();
   }

   public boolean isItalic() {
      return this.italic == Boolean.TRUE;
   }

   public ClickEvent getClickEvent() {
      return this.clickEvent;
   }

   public TextStyleBuilder applyFormattings(Formatting... formattings) {
      NamedColor color = this.color;
      Boolean bold = this.bold;
      Boolean italic = this.italic;
      Boolean strikethrough = this.strikethrough;
      Boolean underlined = this.underlined;
      Boolean obfuscated = this.obfuscated;

      for (Formatting formatting : formattings) {
         switch (formatting) {
            case OBFUSCATED -> obfuscated = true;
            case BOLD -> bold = true;
            case STRIKETHROUGH -> strikethrough = true;
            case UNDERLINE -> underlined = true;
            case ITALIC -> italic = true;
            case RESET -> {
               color = null;
               bold = false;
               italic = false;
               strikethrough = false;
               underlined = false;
               obfuscated = false;
            }
            default -> color = NamedColor.fromFormatting(formatting);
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
      return this.strikethrough == Boolean.TRUE;
   }

   public static TextStyleBuilder fromJson(JsonObject json) {
      NamedColor color = json.has("1") ? NamedColor.fromJson(json.get("1").getAsJsonObject()) : null;
      Boolean bold = readFlag(json, "2");
      Boolean italic = readFlag(json, "3");
      Boolean underlined = readFlag(json, "4");
      Boolean strikethrough = readFlag(json, "5");
      Boolean obfuscated = readFlag(json, "6");
      ClickEvent clickEvent = json.has("7") ? ClickEvent.fromJson(json.get("7").getAsJsonObject()) : null;
      HoverEventData hoverEvent = json.has("8") ? HoverEventData.fromJson(json.get("8").getAsJsonObject()) : null;
      return new TextStyleBuilder(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent);
   }

   private static Boolean readFlag(JsonObject json, String name) {
      return json.has(name) ? json.get(name).getAsInt() == 1 : null;
   }

   public TextStyleBuilder withColor(NamedColor color) {
      this.color = color;
      return this;
   }

   private static final class StyleStringWriter {
      private boolean hasEntries;
      private final StringBuilder builder;

      StyleStringWriter(StringBuilder builder) {
         this.builder = builder;
      }

      public void appendSeparator() {
         if (this.hasEntries) {
            this.builder.append(',');
         }

         this.hasEntries = true;
      }

      public void writeFlag(String name, Boolean enabled) {
         if (enabled != null) {
            this.appendSeparator();
            if (!enabled) {
               this.builder.append('!');
            }

            this.builder.append(name);
         }
      }

      public void writeProperty(String name, Object value) {
         if (value != null) {
            this.appendSeparator();
            this.builder.append(name);
            this.builder.append('=');
            this.builder.append(value);
         }
      }
   }
}
