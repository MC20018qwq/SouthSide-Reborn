package dev.southside.event;

public enum EventPhase {
   PRE,
   POST;

   public static EventPhase fromName(String str) {
      return Enum.valueOf(EventPhase.class, str);
   }

   static {
      values();
   }
}
