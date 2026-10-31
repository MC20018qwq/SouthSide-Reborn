package wtf.southside;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public record OfflineProfile(String username, UUID id, String localToken) {
   public static final OfflineProfile LOCAL = new OfflineProfile(
      "Offline", UUID.nameUUIDFromBytes("OfflinePlayer:Offline".getBytes(StandardCharsets.UTF_8)), "southside-local-offline"
   );
}
