package dev.southside.util.player;

public enum MoveFixMode {
   Off,
   Silent,
   Strict;

   static {
      values();
   }

   public static MoveFixMode fromName(String str) {
      return Enum.valueOf(MoveFixMode.class, str);
   }
}
