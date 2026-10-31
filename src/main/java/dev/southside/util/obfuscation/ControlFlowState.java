package dev.southside.util.obfuscation;

import java.util.HashMap;
import java.util.Map;

public class ControlFlowState {
   public static Map<String, String> nameProtectReplacements;
   public static int state;

   static {
      clinit$body();
   }

   public static int getState() {
      return state;
   }

   public static void initState() {
      state = 93;
   }

   public static int deriveFlag() {
      int state = getState();
      return state == 0 ? 16 : 0;
   }

   private static void clinit$body() {
      String[] strs = new String[8];
      int n = 0;
      String str = "jq\b\u007fyF\u0006jq\b\u007ftF\u0006jq\b\u007fxF\u0006jq\b\u007f}F\u0006jq\b\u007fzF\u0006jq\b\u007f\u007fF";
      int n2 = str.length();
      initState();
      char c = 6;
      int n3 = -1;

      label54:
      while (true) {
         String str2 = str.substring(++n3, n3 + c);
         byte b2 = -1;
         String str3 = str2;
         byte b3 = 52;

         while (true) {
            char[] charArray = str3.toCharArray();
            int length = charArray.length;
            int n4 = 0;
            byte b4 = b3;
            char[] cs = charArray;
            int n5 = length;
            byte b5 = b2;

            while (n5 > n4) {
               char c2 = cs[n4];
               byte b6;
               int n6;
               char[] cs2;
               byte b7;
               char[] cs3;
               int n7;
               char c3;
               byte b8;
               byte b9;
               switch (n4 % 7) {
                  case 0:
                     char c4 = c2;
                     b9 = 5;
                     b8 = b4;
                     c3 = c4;
                     n7 = n4;
                     cs3 = cs;
                     b7 = b4;
                     cs2 = cs;
                     n6 = n5;
                     b6 = b5;
                     break;
                  case 1:
                     char c5 = c2;
                     b9 = 19;
                     b8 = b4;
                     c3 = c5;
                     n7 = n4;
                     cs3 = cs;
                     b7 = b4;
                     cs2 = cs;
                     n6 = n5;
                     b6 = b5;
                     break;
                  case 2:
                     char c6 = c2;
                     b9 = 117;
                     b8 = b4;
                     c3 = c6;
                     n7 = n4;
                     cs3 = cs;
                     b7 = b4;
                     cs2 = cs;
                     n6 = n5;
                     b6 = b5;
                     break;
                  case 3:
                     char c7 = c2;
                     b9 = 27;
                     b8 = b4;
                     c3 = c7;
                     n7 = n4;
                     cs3 = cs;
                     b7 = b4;
                     cs2 = cs;
                     n6 = n5;
                     b6 = b5;
                     break;
                  case 4:
                     char c8 = c2;
                     b9 = 120;
                     b8 = b4;
                     c3 = c8;
                     n7 = n4;
                     cs3 = cs;
                     b7 = b4;
                     cs2 = cs;
                     n6 = n5;
                     b6 = b5;
                     break;
                  case 5:
                     char c9 = c2;
                     b9 = 47;
                     b8 = b4;
                     c3 = c9;
                     n7 = n4;
                     cs3 = cs;
                     b7 = b4;
                     cs2 = cs;
                     n6 = n5;
                     b6 = b5;
                     break;
                  default:
                     char c10 = c2;
                     b9 = 107;
                     b8 = b4;
                     c3 = c10;
                     n7 = n4;
                     cs3 = cs;
                     b7 = b4;
                     cs2 = cs;
                     n6 = n5;
                     b6 = b5;
               }

               cs3[n7] = (char)(c3 ^ b8 ^ b9);
               n4++;
               b4 = b7;
               cs = cs2;
               n5 = n6;
               b5 = b6;
            }

            String str4 = new String(cs).intern();
            switch (b5) {
               case 0:
                  String str5 = str4;
                  strs[n++] = str5;
                  n3 += c;
                  if (n3 >= n2) {
                     nameProtectReplacements = new HashMap<>();
                     nameProtectReplacements.put("\ue0f8", strs[3]);
                     nameProtectReplacements.put("\ue0f9", strs[6]);
                     nameProtectReplacements.put("\ue0fa", strs[5]);
                     nameProtectReplacements.put("\ue0fb", strs[2]);
                     nameProtectReplacements.put("\ue0fc", strs[0]);
                     nameProtectReplacements.put("\ue0fd", strs[4]);
                     nameProtectReplacements.put("\ue0fe", strs[7]);
                     nameProtectReplacements.put("\ue0ff", strs[1]);
                     return;
                  }

                  c = str.charAt(n3);
                  break;
               default:
                  String str6 = str4;
                  strs[n++] = str6;
                  n3 += c;
                  if (n3 < n2) {
                     c = str.charAt(n3);
                     continue label54;
                  }

                  str = "sh\u0011fg_\u0006sh\u0011fb_";
                  n2 = str.length();
                  c = 6;
                  n3 = -1;
            }

            str2 = str.substring(++n3, n3 + c);
            b2 = 0;
            str3 = str2;
            b3 = 45;
         }
      }
   }
}
