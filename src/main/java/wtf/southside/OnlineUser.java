package wtf.southside;

import java.util.List;
import java.util.Objects;
import lombok.Generated;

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

   @Generated
   public String getUsername() {
      return this.username;
   }

   @Generated
   public boolean isPvpEnabled() {
      return this.pvp;
   }

   @Generated
   public List<String> getUuids() {
      return this.uuids;
   }

   @Generated
   public OnlineUser(String username, boolean pvp, List<String> uuids) {
      this.username = username;
      this.pvp = pvp;
      this.uuids = uuids;
   }
}
