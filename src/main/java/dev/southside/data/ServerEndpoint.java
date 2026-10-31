package dev.southside.data;

public record ServerEndpoint(String address, String guid) {

   public String getGuid() {
      return this.guid;
   }

   public String getAddress() {
      return this.address;
   }
}
