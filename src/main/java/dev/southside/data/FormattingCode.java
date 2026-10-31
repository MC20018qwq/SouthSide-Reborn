package dev.southside.data;

import java.awt.Color;

public class FormattingCode {
   public static FormattingCode BLACK;
   public static FormattingCode DARK_BLUE;
   public static FormattingCode DARK_GREEN;
   public static FormattingCode DARK_AQUA;
   public static FormattingCode DARK_RED;
   public static FormattingCode DARK_PURPLE;
   public static FormattingCode GOLD;
   public static FormattingCode GRAY;
   public static FormattingCode DARK_GRAY;
   public static FormattingCode BLUE;
   public static FormattingCode GREEN;
   public static FormattingCode AQUA;
   public static FormattingCode RED;
   public static FormattingCode LIGHT_PURPLE;
   public static FormattingCode YELLOW;
   public static FormattingCode WHITE;
   public static FormattingCode MAGIC;
   public static FormattingCode BOLD;
   public static FormattingCode STRIKETHROUGH;
   public static FormattingCode UNDERLINE;
   public static FormattingCode ITALIC;
   public static FormattingCode RESET;
   public final char formatChar;
   public final Color color;
   public final boolean isBold;
   public static char CHAR_VALUE;

   public FormattingCode(char c, Color color, boolean flag) {
      this.formatChar = c;
      this.color = color;
      this.isBold = flag;
   }

   static {
      clinit$body();
   }

   public String getFormattingString() {
      return "§" + this.formatChar;
   }

   public FormattingCode(String str, int n, char c, Color color, boolean flag, int n2) {
      this(c, color, flag);
   }

   private static void clinit$body() {
      CHAR_VALUE = '§';
      BLACK = new FormattingCode('0', new Color(0x000000), false);
      DARK_BLUE = new FormattingCode('1', new Color(0x0000AA), false);
      DARK_GREEN = new FormattingCode('2', new Color(0x00AA00), false);
      DARK_AQUA = new FormattingCode('3', new Color(0x00AAAA), false);
      DARK_RED = new FormattingCode('4', new Color(0xAA0000), false);
      DARK_PURPLE = new FormattingCode('5', new Color(0xAA00AA), false);
      GOLD = new FormattingCode('6', new Color(0xFFAA00), false);
      GRAY = new FormattingCode('7', new Color(0xAAAAAA), false);
      DARK_GRAY = new FormattingCode('8', new Color(0x555555), false);
      BLUE = new FormattingCode('9', new Color(0x5555FF), false);
      GREEN = new FormattingCode('a', new Color(0x55FF55), false);
      AQUA = new FormattingCode('b', new Color(0x55FFFF), false);
      RED = new FormattingCode('c', new Color(0xFF5555), false);
      LIGHT_PURPLE = new FormattingCode('d', new Color(0xFF55FF), false);
      YELLOW = new FormattingCode('e', new Color(0xFFFF55), false);
      WHITE = new FormattingCode('f', new Color(0xFFFFFF), false);
      MAGIC = new FormattingCode('k', null, true);
      BOLD = new FormattingCode('l', null, true);
      STRIKETHROUGH = new FormattingCode('m', null, true);
      UNDERLINE = new FormattingCode('n', null, true);
      ITALIC = new FormattingCode('o', null, true);
      RESET = new FormattingCode('r', null, false);
   }
}
