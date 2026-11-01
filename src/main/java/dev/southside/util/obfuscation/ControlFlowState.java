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
      initState();
      nameProtectReplacements = new HashMap<>();
      nameProtectReplacements.put("\ue0f8", "[VIP1]");
      nameProtectReplacements.put("\ue0f9", "[VIP2]");
      nameProtectReplacements.put("\ue0fa", "[VIP3]");
      nameProtectReplacements.put("\ue0fb", "[VIP4]");
      nameProtectReplacements.put("\ue0fc", "[VIP5]");
      nameProtectReplacements.put("\ue0fd", "[VIP6]");
      nameProtectReplacements.put("\ue0fe", "[VIP7]");
      nameProtectReplacements.put("\ue0ff", "[VIP8]");
   }
}
