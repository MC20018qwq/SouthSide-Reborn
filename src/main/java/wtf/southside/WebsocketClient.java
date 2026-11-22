package wtf.southside;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Connection to the Southside service. The initial implementation is offline.
 */
public abstract class WebsocketClient {
   private static volatile WebsocketClient instance = new Unavailable();

   public static WebsocketClient getInstance() {
      return instance;
   }

   public static void install(WebsocketClient replacement) {
      Objects.requireNonNull(replacement, "replacement");
      if (instance != replacement) {
         instance.disconnect();
         UserUUIDList.clear();
         instance = replacement;
      }
   }

   public abstract WebsocketState getState();

   public final boolean isConnected() {
      return getState() == WebsocketState.CONNECTED;
   }

   public abstract CompletableFuture<Void> connect();

   public abstract void disconnect();

   /** Returns true only when the transport accepts the message for sending. */
   public abstract boolean sendServerMessage(String message);

   public abstract boolean sendChatMessage(String message);

   public boolean sendSkinRequest(String request) { return false; }

   public boolean hasAccess(int capability) { return false; }

   public abstract boolean updateLocalPresence(String uuid, boolean pvpEnabled);

   public abstract boolean clearLocalPresence();

   private static final class Unavailable extends WebsocketClient {
      @Override
      public WebsocketState getState() {
         return WebsocketState.UNAVAILABLE;
      }

      @Override
      public CompletableFuture<Void> connect() {
         return CompletableFuture.failedFuture(new UnsupportedOperationException("No WebSocket backend is configured."));
      }

      @Override
      public void disconnect() {
      }

      @Override
      public boolean sendServerMessage(String message) {
         return false;
      }

      @Override
      public boolean sendChatMessage(String message) {
         return false;
      }

      @Override
      public boolean updateLocalPresence(String uuid, boolean pvpEnabled) {
         return false;
      }

      @Override
      public boolean clearLocalPresence() {
         return false;
      }
   }
}
