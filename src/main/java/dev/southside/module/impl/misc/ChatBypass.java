package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.setting.BooleanSetting;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;

public class ChatBypass extends Module {
   public final BooleanSetting addComma = new BooleanSetting("Add Comma", true);
   public static long[] encryptedIntConstants;
   public static Integer[] decodedIntConstants;
   public static Map<Object, Object[]> cipherCache;

   public static int resolveConstant(int encodedIndex, long decryptionKey) {
      int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 10625;
      if (decodedIntConstants[constantIndex] == null) {
         byte[] keyBytes = new byte[]{
            (byte)((int)(decryptionKey >>> 56)),
            (byte)((int)(decryptionKey >>> 48)),
            (byte)((int)(decryptionKey >>> 40)),
            (byte)((int)(decryptionKey >>> 32)),
            (byte)((int)(decryptionKey >>> 24)),
            (byte)((int)(decryptionKey >>> 16)),
            (byte)((int)(decryptionKey >>> 8)),
            (byte)((int)decryptionKey)
         };
         long encryptedBlock = encryptedIntConstants[constantIndex];
         byte[] encryptedBytes = new byte[]{
            (byte)((int)(encryptedBlock >>> 56)),
            (byte)((int)(encryptedBlock >>> 48)),
            (byte)((int)(encryptedBlock >>> 40)),
            (byte)((int)(encryptedBlock >>> 32)),
            (byte)((int)(encryptedBlock >>> 24)),
            (byte)((int)(encryptedBlock >>> 16)),
            (byte)((int)(encryptedBlock >>> 8)),
            (byte)((int)encryptedBlock)
         };
         Long threadId = Thread.currentThread().threadId();
         Object[] cipherContext = cipherCache.get(threadId);

         byte[] decryptedBytes;
         try {
            if (cipherContext == null) {
               cipherContext = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(threadId, cipherContext);
            }

            DESKeySpec desKeySpec = new DESKeySpec(keyBytes);
            SecretKey secretKey = ((SecretKeyFactory)cipherContext[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)cipherContext[0];
            cipher.init(2, secretKey, (IvParameterSpec)cipherContext[2]);
            decryptedBytes = cipher.doFinal(encryptedBytes);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/MH", exception);
         }

         int decodedValue = (decryptedBytes[4] & 255) << 24 | (decryptedBytes[5] & 255) << 16 | (decryptedBytes[6] & 255) << 8 | decryptedBytes[7] & 255;
         decodedIntConstants[constantIndex] = decodedValue;
      }

      return decodedIntConstants[constantIndex];
   }

   public static boolean isAddCommaEnabled() {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<ChatBypass> clazz = ChatBypass.class;
      Class clazz2 = clazz;
      return ((ChatBypass)moduleManager.modules.stream().filter(var1 -> ModuleManager.hasExactClass(clazz2, var1)).findFirst().orElseThrow()).addComma.getValue();
   }

   static {
      clinit$body();
   }

   public static String[] splitGlyphBits(int keyHigh, int keyMiddle, int character, int keyLow) {
      long packedKey = (long)keyHigh << 32 | ((long)keyMiddle << 48 >>> 32) | ((long)keyLow << 48 >>> 48);
      long constantKey = packedKey ^ 53934538191196L;
      int[][] bitmap = renderGlyphBitmap(constantKey ^ 35189266942211L, character);
      StringBuilder[] lines = new StringBuilder[4];
      int line = 0;

      // Retain the encoded-key guards from the bytecode until its caller key is known.
      do {
         while (line < lines.length) {
            lines[line++] = new StringBuilder();
         }
      } while (keyHigh < 0);

      String[] result = new String[4];
      int row = 0;
      glyphRows:
      while (row < resolveConstant(7008, 8975482051665027497L ^ constantKey)) {
         for (int column = 0; column < resolveConstant(29707, 2106175073668370120L ^ constantKey); column += 2) {
            // One output character contains a 4-by-2 cell, in Unicode braille dot order.
            int dots = bitmap[row][column]
               + bitmap[row + 1][column] * 2
               + bitmap[row + 2][column] * 4
               + bitmap[row][column + 1] * resolveConstant(13588, 5455792813325635545L ^ constantKey)
               + bitmap[row + 1][column + 1] * resolveConstant(29707, 2106175073668370120L ^ constantKey)
               + bitmap[row + 2][column + 1] * resolveConstant(1390, 4648129036603064236L ^ constantKey)
               + bitmap[row + 3][column] * resolveConstant(16035, 2967109024759563369L ^ constantKey)
               + bitmap[row + 3][column + 1] * resolveConstant(9994, 2302618992522845642L ^ constantKey);
            lines[row / 4].append((char)(resolveConstant(10434, 3121207378724442629L ^ constantKey) + dots));
            if (keyLow <= 0) {
               continue glyphRows;
            }
         }
         row += 4;
      }

      for (line = keyMiddle >= 0 ? 0 : row; line < result.length; line++) {
         result[line] = lines[line].toString();
      }
      return result;
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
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

   public static String[] bypassFilterMultiline(long l, String str) {
      long l2 = 53934538191196L ^ l;
      long l3 = l2 ^ 40927932862991L;
      int n = (int)((l2 ^ 40927932862991L) >>> 32);
      int n2 = (int)((l2 ^ 40927932862991L) << 32 >>> 48);
      int n3 = (int)(l3 << 48 >>> 48);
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
            String[] strs2 = splitGlyphBits(n, n2, str2.charAt(j), n3);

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

   public static int[][] renderGlyphBitmap(long l, int n) {
      long l2 = 53934538191196L ^ l;
      BufferedImage bufferedImage = new BufferedImage(resolveConstant(29707, 2106191620687132311L ^ l2), resolveConstant(29707, 2106191620687132311L ^ l2), 1);
      Graphics2D graphics = bufferedImage.createGraphics();
      graphics.setColor(Color.WHITE);
      graphics.fillRect(0, 0, resolveConstant(29707, 2106191620687132311L ^ l2), resolveConstant(29707, 2106191620687132311L ^ l2));
      Font font = new Font("Courier", 0, resolveConstant(13544, 2238612293678380662L ^ l2));
      graphics.setFont(font);
      graphics.setColor(Color.BLACK);
      graphics.drawString(String.valueOf((char)n), 0, resolveConstant(25384, 8834741033614369203L ^ l2));
      int[][] ns = new int[resolveConstant(29707, 2106191620687132311L ^ l2)][resolveConstant(29707, 2106191620687132311L ^ l2)];

      for (int i = 0; i < resolveConstant(29707, 2106191620687132311L ^ l2); i++) {
         for (int j = 0; j < resolveConstant(29707, 2106191620687132311L ^ l2); j++) {
            int[] ns2 = ns[i];
            int[] ns3;
            int n2;
            byte b;
            if (bufferedImage.getRGB(j, i) != Color.WHITE.getRGB()) {
               b = 1;
               n2 = j;
               ns3 = ns2;
            } else {
               b = 0;
               n2 = j;
               ns3 = ns2;
            }

            ns3[n2] = b;
         }

         System.out.println();
      }

      graphics.dispose();
      return ns;
   }

   public ChatBypass() {
      super(Category.Misc, "ChatBypass");
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      encryptedIntConstants = new long[]{
         -7452354196171320466L,
         7487858262994607314L,
         1429221372958314201L,
         2794205412359005002L,
         -1763412401576026164L,
         8902961284345923184L,
         3256504583995983965L,
         -6045589886562939278L,
         8921484404278872460L,
         2208443034369745350L,
         -6729997004693529638L,
         546020638821879155L,
         -7945972407968226148L,
         -3342759522370199006L
      };
      decodedIntConstants = new Integer[14];
   }
}
