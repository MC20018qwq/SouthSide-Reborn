package dev.southside.utils.render;

public final class FormattingColorTable {
   public static final int[] formattingColors = createColorTable();

   public static int[] createColorTable() {
      int[] ns = new int[32];

      for (int i = 0; i < 32; i++) {
         int n = (i >> 3 & 1) * 85;
         int n2 = (i >> 2 & 1) * 170 + n;
         int n3 = (i >> 1 & 1) * 170 + n;
         int n4 = (i >> 0 & 1) * 170 + n;
         if (i == 6) {
            n2 += 85;
         }

         if (i >= 16) {
            n2 /= 4;
            n3 /= 4;
            n4 /= 4;
         }

         ns[i] = (n2 & 0xFF) << 16 | (n3 & 0xFF) << 8 | n4 & 0xFF;
      }

      return ns;
   }
}
