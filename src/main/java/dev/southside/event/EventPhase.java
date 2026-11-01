package dev.southside.event;

public enum EventPhase {
   PRE,
   POST;

   public static EventPhase fromName(String name) {
      return Enum.valueOf(EventPhase.class, name);
   }

}
