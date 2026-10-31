package wtf.southside;

public final class WebsocketState {
   public byte[] value340 = new byte[0];
   public byte[] value360 = new byte[0];

   public static String getField340(WebsocketState websocketState) {
      String str;
      if (websocketState == null) {
         str = null;
      } else {
         str = fromNativeString(websocketState.value340);
      }

      return str;
   }

   public static String getField360(WebsocketState websocketState) {
      String str;
      if (websocketState == null) {
         str = null;
      } else {
         str = fromNativeString(websocketState.value360);
      }

      return str;
   }

   static String fromNativeString(byte[] bs) {
      return NativeStrings.decode(bs);
   }
}
