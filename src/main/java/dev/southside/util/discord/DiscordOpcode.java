package dev.southside.util.discord;

public enum DiscordOpcode {
   Handshake,
   Frame,
   Close,
   Ping,
   Pong;

   public static final DiscordOpcode[] valuesCache = values();
   public static final DiscordOpcode[] valuesArrayCopy = valuesArray();

   public static DiscordOpcode byId(int n) {
      return valuesCache[n];
   }

   public static DiscordOpcode[] valuesArray() {
      return new DiscordOpcode[]{Handshake, Frame, Close, Ping, Pong};
   }

   public static DiscordOpcode fromName(String str) {
      return Enum.valueOf(DiscordOpcode.class, str);
   }
}
