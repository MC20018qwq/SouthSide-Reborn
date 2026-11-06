package wtf.southside;

import java.util.List;
import java.util.Objects;

public class OnlineUser {
   private String username;
   private boolean pvp;
   private List<String> uuids;

   @Override
   public boolean equals(Object o) {
      if (o != null && this.getClass() == o.getClass()) {
         OnlineUser onlineUser = (OnlineUser)o;
         return Objects.equals(this.username, onlineUser.username);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(this.username);
   }

   public String getUsername() {
      return this.username;
   }

   public boolean isPvpEnabled() {
      return this.pvp;
   }

   public List<String> getUuids() {
      return this.uuids;
   }

   public OnlineUser(String username, boolean pvp, List<String> uuids) {
      this.username = username;
      this.pvp = pvp;
      this.uuids = uuids;
   }
}
