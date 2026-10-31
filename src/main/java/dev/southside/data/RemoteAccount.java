package dev.southside.data;

import com.google.gson.annotations.SerializedName;
import lombok.Generated;

public class RemoteAccount {
   @SerializedName("entityId")
   public String entityId;
   @SerializedName("channel")
   public String channel;
   @SerializedName("status")
   public String status;

   @Generated
   public RemoteAccount(String str, String str2, String str3) {
      this.entityId = str;
      this.channel = str2;
      this.status = str3;
   }
}
