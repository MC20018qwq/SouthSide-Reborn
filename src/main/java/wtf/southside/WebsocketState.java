package wtf.southside;

public final class WebsocketState {
   public byte[] value340 = new byte[0];
   public byte[] value360 = new byte[0];

   public static String getField340(WebsocketState websocketState) {
      return websocketState == null ? null : fromNativeString(websocketState.value340);
   }

   public static String getField360(WebsocketState websocketState) {
      return websocketState == null ? null : fromNativeString(websocketState.value360);
   }

   static String fromNativeString(byte[] encoded) {
      return NativeStrings.decode(encoded);
   }
}
