package dev.southside.data;

import com.google.gson.annotations.SerializedName;
import lombok.Generated;

public class ServerRole {
   @SerializedName("id")
   public String id;
   @SerializedName("name")
   public String name;

   @Generated
   public ServerRole(String str, String str2) {
      this.id = str;
      this.name = str2;
   }
}
