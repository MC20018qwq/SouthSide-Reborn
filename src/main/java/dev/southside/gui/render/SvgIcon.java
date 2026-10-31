package dev.southside.gui.render;

public class SvgIcon {
   public final String path;
   public final int flags;

   static {
      int[] ns = new int[4];
   }

   public SvgIcon(long l, String str) {
      this(str);
   }

   public SvgIcon(String str) {
      this.path = str;
      this.flags = 7;
   }

   public static void bks(int[] ns) {
   }
}
