package dev.southside.util.player;

public enum MoveFixMode {
   Off,
   Silent,
   Strict;


   public static MoveFixMode fromName(String name) {
      return Enum.valueOf(MoveFixMode.class, name);
   }
}
