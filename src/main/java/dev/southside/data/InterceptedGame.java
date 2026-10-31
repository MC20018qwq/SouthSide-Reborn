package dev.southside.data;

import java.util.Objects;

public record InterceptedGame(String serverId, String role, String address, String guid) {

   public String getAddress() {
      return this.address;
   }

   public String getGuid() {
      return this.guid;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj != null && this.getClass() == obj.getClass()) {
         InterceptedGame interceptedGame = (InterceptedGame)obj;
         boolean flag;
         if (Objects.equals(this.role, interceptedGame.role) && Objects.equals(this.serverId, interceptedGame.serverId)) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.serverId, this.role);
   }

   public String getServerId() {
      return this.serverId;
   }

   public String getRole() {
      return this.role;
   }
}
