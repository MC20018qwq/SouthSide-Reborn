package dev.southside.utils.text;

import java.awt.Color;

public class FormattingCode {
   public static final FormattingCode BLACK = new FormattingCode('0', new Color(0x000000), false);
   public static final FormattingCode DARK_BLUE = new FormattingCode('1', new Color(0x0000AA), false);
   public static final FormattingCode DARK_GREEN = new FormattingCode('2', new Color(0x00AA00), false);
   public static final FormattingCode DARK_AQUA = new FormattingCode('3', new Color(0x00AAAA), false);
   public static final FormattingCode DARK_RED = new FormattingCode('4', new Color(0xAA0000), false);
   public static final FormattingCode DARK_PURPLE = new FormattingCode('5', new Color(0xAA00AA), false);
   public static final FormattingCode GOLD = new FormattingCode('6', new Color(0xFFAA00), false);
   public static final FormattingCode GRAY = new FormattingCode('7', new Color(0xAAAAAA), false);
   public static final FormattingCode DARK_GRAY = new FormattingCode('8', new Color(0x555555), false);
   public static final FormattingCode BLUE = new FormattingCode('9', new Color(0x5555FF), false);
   public static final FormattingCode GREEN = new FormattingCode('a', new Color(0x55FF55), false);
   public static final FormattingCode AQUA = new FormattingCode('b', new Color(0x55FFFF), false);
   public static final FormattingCode RED = new FormattingCode('c', new Color(0xFF5555), false);
   public static final FormattingCode LIGHT_PURPLE = new FormattingCode('d', new Color(0xFF55FF), false);
   public static final FormattingCode YELLOW = new FormattingCode('e', new Color(0xFFFF55), false);
   public static final FormattingCode WHITE = new FormattingCode('f', new Color(0xFFFFFF), false);
   public static final FormattingCode MAGIC = new FormattingCode('k', null, true);
   public static final FormattingCode BOLD = new FormattingCode('l', null, true);
   public static final FormattingCode STRIKETHROUGH = new FormattingCode('m', null, true);
   public static final FormattingCode UNDERLINE = new FormattingCode('n', null, true);
   public static final FormattingCode ITALIC = new FormattingCode('o', null, true);
   public static final FormattingCode RESET = new FormattingCode('r', null, false);
   public final char formatChar;
   public final Color color;
   public final boolean isModifier;

   public FormattingCode(char formatChar, Color color, boolean isModifier) {
      this.formatChar = formatChar;
      this.color = color;
      this.isModifier = isModifier;
   }

   public String getFormattingString() {
      return "§" + this.formatChar;
   }

}
