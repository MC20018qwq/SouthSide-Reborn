package dev.southside.auth;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Authentication boundary; the client can start without an authentication backend. */
public interface LoginService {
   boolean isAvailable();

   CompletableFuture<Session> login(String username, String password);

   Optional<Session> getSession();

   void logout();

   /** Public user identity only. Credentials and tokens belong to the implementation. */
   record Session(String username, UUID id) {
      public Session {
         Objects.requireNonNull(username, "username");
         Objects.requireNonNull(id, "id");
      }
   }

   static LoginService unavailable() {
      return Unavailable.INSTANCE;
   }

   enum Unavailable implements LoginService {
      INSTANCE;

      @Override
      public boolean isAvailable() {
         return false;
      }

      @Override
      public CompletableFuture<Session> login(String username, String password) {
         return CompletableFuture.failedFuture(new UnsupportedOperationException("No login backend is configured."));
      }

      @Override
      public Optional<Session> getSession() {
         return Optional.empty();
      }

      @Override
      public void logout() {
      }
   }
}
