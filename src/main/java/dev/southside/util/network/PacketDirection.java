package dev.southside.util.network;

public enum PacketDirection {
   Send,
   Receive;

   public static final PacketDirection[] values = getValues();

   public static PacketDirection[] getValues() {
      return new PacketDirection[]{Send, Receive};
   }

   public static PacketDirection valueOfName(String str) {
      return Enum.valueOf(PacketDirection.class, str);
   }
}
