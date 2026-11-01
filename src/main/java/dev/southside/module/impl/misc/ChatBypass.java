package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class ChatBypass extends Module {
   public final Switch addComma = new Switch("Add Comma", true);
   public static boolean isAddCommaEnabled() {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<ChatBypass> clazz = ChatBypass.class;
      Class clazz2 = clazz;
      return ((ChatBypass)moduleManager.modules.stream().filter(var1 -> ModuleManager.hasExactClass(clazz2, var1)).findFirst().orElseThrow()).addComma.getValue();
   }

   public static String[] splitGlyphBits(char character) {
      int[][] bitmap = renderGlyphBitmap(character);
      StringBuilder[] lines = new StringBuilder[4];
      for (int line = 0; line < lines.length; line++) {
         lines[line] = new StringBuilder();
      }

      String[] result = new String[4];
      for (int row = 0; row < 16; row += 4) {
         for (int column = 0; column < 16; column += 2) {
            // One output character contains a 4-by-2 cell, in Unicode braille dot order.
            int dots = bitmap[row][column]
               + bitmap[row + 1][column] * 2
               + bitmap[row + 2][column] * 4
               + bitmap[row][column + 1] * 8
               + bitmap[row + 1][column + 1] * 16
               + bitmap[row + 2][column + 1] * 32
               + bitmap[row + 3][column] * 64
               + bitmap[row + 3][column + 1] * 128;
            lines[row / 4].append((char)(0x2800 + dots));
         }
      }

      for (int line = 0; line < result.length; line++) {
         result[line] = lines[line].toString();
      }
      return result;
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
   }

   public static String bypassFilter(String str) {
      if (!str.startsWith("/") && !str.startsWith(".")) {
         StringBuilder stringBuilder = new StringBuilder();

         for (char c : str.toCharArray()) {
            if (c == 'L') {
               stringBuilder.append('Ｌ');
            } else if (c == 'l') {
               stringBuilder.append('ｌ');
            } else {
               stringBuilder.append(c);
            }

            if (isAddCommaEnabled()) {
               stringBuilder.append(',');
            }
         }

         return stringBuilder.toString();
      } else {
         return str;
      }
   }

   public static String[] bypassFilterMultiline(String str) {
      String str2 = str.trim();
      if (str2.isEmpty()) {
         return null;
      } else {
         StringBuilder[] stringBuilders = new StringBuilder[4];

         for (int i = 0; i < 4; i++) {
            stringBuilders[i] = new StringBuilder();
         }

         String[] strs = new String[4];

         for (int j = 0; j < str2.length(); j++) {
            String[] strs2 = splitGlyphBits(str2.charAt(j));

            for (int k = 0; k < 4; k++) {
               stringBuilders[k].append(strs2[k]);
            }
         }

         for (int m = 0; m < 4; m++) {
            strs[m] = stringBuilders[m].toString();
         }

         return strs;
      }
   }

   public static int[][] renderGlyphBitmap(char character) {
      BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB);
      Graphics2D graphics = image.createGraphics();
      graphics.setColor(Color.WHITE);
      graphics.fillRect(0, 0, 16, 16);
      graphics.setFont(new Font("Courier", Font.PLAIN, 12));
      graphics.setColor(Color.BLACK);
      graphics.drawString(String.valueOf(character), 0, 12);
      int[][] bitmap = new int[16][16];
      for (int row = 0; row < 16; row++) {
         for (int column = 0; column < 16; column++) {
            bitmap[row][column] = image.getRGB(column, row) == Color.WHITE.getRGB() ? 0 : 1;
         }
      }
      graphics.dispose();
      return bitmap;
   }

   public ChatBypass() {
      super(Category.Misc, "ChatBypass");
   }

}
