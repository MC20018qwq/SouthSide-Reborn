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
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;

   public static int resolveConstant(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 10625;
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
         Object[] objs = cipherCache.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/MH", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public static boolean isAddCommaEnabled() {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<ChatBypass> clazz = ChatBypass.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      return ((ChatBypass)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow()).addComma.getValue();
   }

   static {
      clinit$body();
   }

   public static String[] splitGlyphBits(int param0, int param1, int param2, int param3) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IllegalStateException: Could not find destination nodes for stat id {Do}:53 from source 50_tail
      //   at org.jetbrains.java.decompiler.modules.decompiler.flow.FlattenStatementsHelper.setEdges(FlattenStatementsHelper.java:563)
      //   at org.jetbrains.java.decompiler.modules.decompiler.flow.FlattenStatementsHelper.buildDirectGraph(FlattenStatementsHelper.java:50)
      //   at org.jetbrains.java.decompiler.modules.decompiler.sforms.SFormsConstructor.splitVariables(SFormsConstructor.java:72)
      //   at org.jetbrains.java.decompiler.modules.decompiler.StackVarsProcessor.simplifyStackVars(StackVarsProcessor.java:52)
      //   at org.jetbrains.java.decompiler.modules.decompiler.StackVarsProcessor.simplifyStackVars(StackVarsProcessor.java:40)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:292)
      //
      // Bytecode:
      // 000: iload 0
      // 001: i2l
      // 002: bipush 32
      // 004: lshl
      // 005: iload 1
      // 006: i2l
      // 007: bipush 48
      // 009: lshl
      // 00a: bipush 32
      // 00c: lushr
      // 00d: lor
      // 00e: iload 3
      // 00f: i2l
      // 010: bipush 48
      // 012: lshl
      // 013: bipush 48
      // 015: lushr
      // 016: lor
      // 017: ldc2_w 53934538191196
      // 01a: lxor
      // 01b: lstore 8
      // 01d: lload 8
      // 01f: ldc2_w 35189266942211
      // 022: lxor
      // 023: lstore 10
      // 025: bipush 0
      // 026: lload 10
      // 028: iload 2
      // 029: invokestatic dev/southside/module/impl/misc/ChatBypass.renderGlyphBitmap (JI)[[I
      // 02c: astore 13
      // 02e: bipush 4
      // 02f: anewarray 199
      // 032: astore 14
      // 034: bipush 0
      // 035: istore 15
      // 037: istore 12
      // 039: iload 15
      // 03b: bipush 4
      // 03c: if_icmpge 057
      // 03f: aload 14
      // 041: iload 15
      // 043: new java/lang/StringBuilder
      // 046: dup
      // 047: invokespecial java/lang/StringBuilder.<init> ()V
      // 04a: aastore
      // 04b: iinc 15 1
      // 04e: iload 12
      // 050: istore 19
      // 052: iload 19
      // 054: ifeq 039
      // 057: bipush 4
      // 058: iload 0
      // 059: ifge 061
      // 05c: istore 19
      // 05e: goto 052
      // 061: anewarray 203
      // 064: astore 15
      // 066: bipush 0
      // 067: istore 16
      // 069: iload 16
      // 06b: sipush 7008
      // 06e: ldc2_w 8975482051665027497
      // 071: lload 8
      // 073: lxor
      // 074: invokestatic dev/southside/module/impl/misc/ChatBypass.resolveConstant (IJ)I
      // 077: if_icmpge 168
      // 07a: bipush 0
      // 07b: istore 17
      // 07d: iload 17
      // 07f: sipush 29707
      // 082: ldc2_w 2106175073668370120
      // 085: lload 8
      // 087: lxor
      // 088: invokestatic dev/southside/module/impl/misc/ChatBypass.resolveConstant (IJ)I
      // 08b: if_icmpge 15c
      // 08e: aload 13
      // 090: iload 16
      // 092: aaload
      // 093: iload 17
      // 095: iaload
      // 096: aload 13
      // 098: iload 16
      // 09a: bipush 1
      // 09b: iadd
      // 09c: aaload
      // 09d: iload 17
      // 09f: iaload
      // 0a0: bipush 2
      // 0a1: imul
      // 0a2: iadd
      // 0a3: aload 13
      // 0a5: iload 16
      // 0a7: bipush 2
      // 0a8: iadd
      // 0a9: aaload
      // 0aa: iload 17
      // 0ac: iaload
      // 0ad: bipush 4
      // 0ae: imul
      // 0af: iadd
      // 0b0: aload 13
      // 0b2: iload 16
      // 0b4: aaload
      // 0b5: iload 17
      // 0b7: bipush 1
      // 0b8: iadd
      // 0b9: iaload
      // 0ba: sipush 13588
      // 0bd: ldc2_w 5455792813325635545
      // 0c0: lload 8
      // 0c2: lxor
      // 0c3: invokestatic dev/southside/module/impl/misc/ChatBypass.resolveConstant (IJ)I
      // 0c6: imul
      // 0c7: iadd
      // 0c8: aload 13
      // 0ca: iload 16
      // 0cc: bipush 1
      // 0cd: iadd
      // 0ce: aaload
      // 0cf: iload 17
      // 0d1: bipush 1
      // 0d2: iadd
      // 0d3: iaload
      // 0d4: sipush 29707
      // 0d7: ldc2_w 2106175073668370120
      // 0da: lload 8
      // 0dc: lxor
      // 0dd: invokestatic dev/southside/module/impl/misc/ChatBypass.resolveConstant (IJ)I
      // 0e0: imul
      // 0e1: iadd
      // 0e2: aload 13
      // 0e4: iload 16
      // 0e6: bipush 2
      // 0e7: iadd
      // 0e8: aaload
      // 0e9: iload 17
      // 0eb: bipush 1
      // 0ec: iadd
      // 0ed: iaload
      // 0ee: sipush 1390
      // 0f1: ldc2_w 4648129036603064236
      // 0f4: lload 8
      // 0f6: lxor
      // 0f7: invokestatic dev/southside/module/impl/misc/ChatBypass.resolveConstant (IJ)I
      // 0fa: imul
      // 0fb: iadd
      // 0fc: aload 13
      // 0fe: iload 16
      // 100: bipush 3
      // 101: iadd
      // 102: aaload
      // 103: iload 17
      // 105: iaload
      // 106: sipush 16035
      // 109: ldc2_w 2967109024759563369
      // 10c: lload 8
      // 10e: lxor
      // 10f: invokestatic dev/southside/module/impl/misc/ChatBypass.resolveConstant (IJ)I
      // 112: imul
      // 113: iadd
      // 114: aload 13
      // 116: iload 16
      // 118: bipush 3
      // 119: iadd
      // 11a: aaload
      // 11b: iload 17
      // 11d: bipush 1
      // 11e: iadd
      // 11f: iaload
      // 120: sipush 9994
      // 123: ldc2_w 2302618992522845642
      // 126: lload 8
      // 128: lxor
      // 129: invokestatic dev/southside/module/impl/misc/ChatBypass.resolveConstant (IJ)I
      // 12c: imul
      // 12d: iadd
      // 12e: istore 18
      // 130: aload 14
      // 132: iload 16
      // 134: bipush 4
      // 135: idiv
      // 136: aaload
      // 137: sipush 10434
      // 13a: ldc2_w 3121207378724442629
      // 13d: lload 8
      // 13f: lxor
      // 140: invokestatic dev/southside/module/impl/misc/ChatBypass.resolveConstant (IJ)I
      // 143: iload 18
      // 145: iadd
      // 146: i2c
      // 147: invokevirtual java/lang/StringBuilder.append (C)Ljava/lang/StringBuilder;
      // 14a: pop
      // 14b: iinc 17 2
      // 14e: bipush 0
      // 14f: iload 3
      // 150: ifgt 158
      // 153: istore 20
      // 155: goto 162
      // 158: pop
      // 159: goto 07d
      // 15c: iinc 16 4
      // 15f: bipush 0
      // 160: istore 20
      // 162: iload 20
      // 164: pop
      // 165: goto 069
      // 168: iload 1
      // 169: iflt 16f
      // 16c: bipush 0
      // 16d: istore 16
      // 16f: iload 16
      // 171: bipush 4
      // 172: if_icmpge 19d
      // 175: aload 15
      // 177: bipush 0
      // 178: iload 0
      // 179: ifge 183
      // 17c: istore 22
      // 17e: astore 21
      // 180: goto 18a
      // 183: pop
      // 184: iload 16
      // 186: istore 22
      // 188: astore 21
      // 18a: aload 21
      // 18c: iload 22
      // 18e: aload 14
      // 190: iload 16
      // 192: aaload
      // 193: invokevirtual java/lang/StringBuilder.toString ()Ljava/lang/String;
      // 196: aastore
      // 197: iinc 16 1
      // 19a: goto 16f
      // 19d: aload 15
      // 19f: areturn
      return null;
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
               int[] ns4 = ns2;
               b = 1;
               n2 = j;
               ns3 = ns4;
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
      LONG_VALUE_ARRAY = new long[]{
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
      INTEGER_ARRAY = new Integer[14];
   }
}
