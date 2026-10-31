package dev.southside.data;

import java.awt.Color;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.SneakyThrows;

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

   @SneakyThrows
   private static void clinit$body() {
      Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
      SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
      byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
      int n2 = 1;
      byte[] bs2 = bs;
      SecretKeyFactory secretKeyFactory = instance2;
      byte b2 = 2;

      Cipher cipher;
      for (cipher = instance; n2 < 8; cipher = cipher) {
         bs2[n2] = (byte)((int)(67465083463944L << n2 * 8 >>> 56));
         n2++;
         bs2 = bs2;
         secretKeyFactory = secretKeyFactory;
         b2 = b2;
      }

      cipher.init(b2, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
      long[] ls = new long[55];
      int n3 = 0;
      String str = "\u0004\u0013k\u0000Ë\u0088\u0084\u001døVÐ\u009b<\rÈX\u00169ñþ\u00ad\u000f\u001e/áÔbó¶0h=,ÚÍ3P\u001eE4^ÿÎ\u000eÉ(ï\u0006ï]±Í<qßªZc:ô\u0007ã\u009a8:Be\u0093ä¼'¢\b\u0001\u0085²\u0095M_\"ªÖpz\u001f*È\\\u009dô=\r~\u0097}¨CH\u0091¬e¿E^L\u0081H¸\fn\u0005ìÛ©ø\u0016¤Qø÷=\u0083÷\u0018>cÃ-çÓgÒ\u009aç±\u0001H\u008a\n+±ôV\u0096T@\u009f×'\u008ek(\u000fN-îb4\u0096×¸5ÿ×AR®\u0012°MVÀrE®:\u0085\u007f\u009auì<\u0080ÝE*¶ÖPRâ\u0018Ã&\u0087\u0015ç·[\u008b3\u0004Ý\u008ecòÃ\u0089J²ÏÓ\r\u0083:²\u0001p\u00035ä·þy\u000eÝjÓ3Úô\u0015\u009e\u0090ìÞæ¤3\nt_\u0013\u008dýD\u009a\u00106Ñà)\u000e±\u009eÓLÑ\u0019ü\u0012\\ÿó\u0081Ø¿\u0096áÎ\u008c?ª9\"ÌF\u0011çw¦vª+f¶ª«fNðÊÑÄ½\u0097§÷ ñ¨\u008cH\\e\u008f«|,ämxÛ\u0005rá\u0019\bc,\u001c\u007fÎk;Qj\u0090VÇ\u0097=5>Ø\u0019¤\u00ad\u008dîú\u009ei½Û¯\u0085d¾í\u0082\u008f{å(èLKâgâËc\u009d\u0086¤À\u0003Ú\u000bTeï>\u0093\u0087¼W¼Ò°¬¨I\u009b\u001f§wr\u0017òUÄå\u0006Å\u0011¯úÿ0HöÁV\u0018®\u0012µUi6x\u008d÷?\u0007\u0002B\u0012kèÙ¸";
      int n4 = str.length();
      byte b3 = 0;

      label28:
      while (true) {
         int n5 = b3;
         b3 += 8;
         byte[] bytes = str.substring(n5, b3).getBytes("ISO-8859-1");
         n5 = n3++;
         long l = ((long)bytes[0] & 255L) << 56
            | ((long)bytes[1] & 255L) << 48
            | ((long)bytes[2] & 255L) << 40
            | ((long)bytes[3] & 255L) << 32
            | ((long)bytes[4] & 255L) << 24
            | ((long)bytes[5] & 255L) << 16
            | ((long)bytes[6] & 255L) << 8
            | (long)bytes[7] & 255L;
         byte b4 = -1;
         long l2 = l;
         int n6 = n5;
         long[] ls2 = ls;

         while (true) {
            byte[] bs3 = instance.doFinal(
               new byte[]{
                  (byte)((int)(l2 >>> 56)),
                  (byte)((int)(l2 >>> 48)),
                  (byte)((int)(l2 >>> 40)),
                  (byte)((int)(l2 >>> 32)),
                  (byte)((int)(l2 >>> 24)),
                  (byte)((int)(l2 >>> 16)),
                  (byte)((int)(l2 >>> 8)),
                  (byte)((int)l2)
               }
            );
            long l3 = ((long)bs3[0] & 255L) << 56
               | ((long)bs3[1] & 255L) << 48
               | ((long)bs3[2] & 255L) << 40
               | ((long)bs3[3] & 255L) << 32
               | ((long)bs3[4] & 255L) << 24
               | ((long)bs3[5] & 255L) << 16
               | ((long)bs3[6] & 255L) << 8
               | (long)bs3[7] & 255L;
            switch (b4) {
               case 0:
                  long l4 = l3;
                  ls2[n6] = l4;
                  if (b3 >= n4) {
                     CHAR_VALUE = (char)((int)ls[6]);
                     BLACK = new FormattingCode("BLACK", 0, (char)((int)ls[17]), new Color(0), false, 4);
                     DARK_BLUE = new FormattingCode("DARK_BLUE", 1, (char)((int)ls[8]), new Color((int)ls[26]), false, 4);
                     DARK_GREEN = new FormattingCode("DARK_GREEN", 2, (char)((int)ls[47]), new Color((int)ls[14]), false, 4);
                     DARK_AQUA = new FormattingCode("DARK_AQUA", 3, (char)((int)ls[12]), new Color((int)ls[43]), false, 4);
                     DARK_RED = new FormattingCode("DARK_RED", 4, (char)((int)ls[53]), new Color((int)ls[34]), false, 4);
                     DARK_PURPLE = new FormattingCode("DARK_PURPLE", 5, (char)((int)ls[2]), new Color((int)ls[9]), false, 4);
                     GOLD = new FormattingCode("GOLD", (int)ls[38], (char)((int)ls[36]), new Color((int)ls[10]), false, 4);
                     GRAY = new FormattingCode("GRAY", (int)ls[54], (char)((int)ls[21]), new Color((int)ls[33]), false, 4);
                     DARK_GRAY = new FormattingCode("DARK_GRAY", (int)ls[22], (char)((int)ls[30]), new Color((int)ls[44]), false, 4);
                     BLUE = new FormattingCode("BLUE", (int)ls[1], (char)((int)ls[37]), new Color((int)ls[28]), false, 4);
                     GREEN = new FormattingCode("GREEN", (int)ls[51], (char)((int)ls[29]), new Color((int)ls[40]), false, 4);
                     AQUA = new FormattingCode("AQUA", (int)ls[25], (char)((int)ls[7]), new Color((int)ls[39]), false, 4);
                     RED = new FormattingCode("RED", (int)ls[27], (char)((int)ls[35]), new Color((int)ls[16]), false, 4);
                     LIGHT_PURPLE = new FormattingCode("LIGHT_PURPLE", (int)ls[3], (char)((int)ls[11]), new Color((int)ls[42]), false, 4);
                     YELLOW = new FormattingCode("YELLOW", (int)ls[4], (char)((int)ls[0]), new Color((int)ls[5]), false, 4);
                     WHITE = new FormattingCode("WHITE", (int)ls[19], (char)((int)ls[48]), new Color((int)ls[49]), false, 4);
                     MAGIC = new FormattingCode("MAGIC", (int)ls[23], (char)((int)ls[24]), null, true, 2);
                     BOLD = new FormattingCode("BOLD", (int)ls[50], (char)((int)ls[41]), null, true, 2);
                     STRIKETHROUGH = new FormattingCode("STRIKETHROUGH", (int)ls[46], (char)((int)ls[31]), null, true, 2);
                     UNDERLINE = new FormattingCode("UNDERLINE", (int)ls[13], (char)((int)ls[18]), null, true, 2);
                     ITALIC = new FormattingCode("ITALIC", (int)ls[15], (char)((int)ls[20]), null, true, 2);
                     RESET = new FormattingCode("RESET", (int)ls[45], (char)((int)ls[52]), null, false, (int)ls[32]);
                     return;
                  }
                  break;
               default:
                  long l5 = l3;
                  ls2[n6] = l5;
                  if (b3 < n4) {
                     continue label28;
                  }

                  str = "×SÍ¢ê\bN\rÄ/\u0018\u000fë)èr";
                  n4 = str.length();
                  b3 = 0;
            }

            int n7 = b3;
            b3 += 8;
            bytes = str.substring(n7, b3).getBytes("ISO-8859-1");
            n7 = n3++;
            long l6 = ((long)bytes[0] & 255L) << 56
               | ((long)bytes[1] & 255L) << 48
               | ((long)bytes[2] & 255L) << 40
               | ((long)bytes[3] & 255L) << 32
               | ((long)bytes[4] & 255L) << 24
               | ((long)bytes[5] & 255L) << 16
               | ((long)bytes[6] & 255L) << 8
               | (long)bytes[7] & 255L;
            b4 = 0;
            l2 = l6;
            n6 = n7;
            ls2 = ls;
         }
      }
   }
}
