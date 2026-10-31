package dev.southside.util.discord;

import com.google.gson.JsonObject;

public class DiscordActivity {
   public String details;
   public String state;
   public DiscordActivity.RichPresenceAssets assets;
   public DiscordActivity.RichPresenceTimestamps timestamps;

   public void setSmallAsset(String str, String str2) {
      if (this.assets == null) {
         this.assets = new DiscordActivity.RichPresenceAssets();
      }

      this.assets.smallImage = str;
      this.assets.smallText = str2;
   }

   public void setState(String str) {
      this.state = str;
   }

   public void setEndTimestamp(long l) {
      if (this.timestamps == null) {
         this.timestamps = new DiscordActivity.RichPresenceTimestamps();
      }

      this.timestamps.endTime = l;
   }

   public void setDefaultAssets() {
      String str = "southside";
      String str2 = "Southside nextgen 1.20.4";
      if (this.assets == null) {
         this.assets = new DiscordActivity.RichPresenceAssets();
      }

      this.assets.largeImage = str;
      this.assets.largeText = str2;
   }

   public void setStartTimestamp(long l) {
      if (this.timestamps == null) {
         this.timestamps = new DiscordActivity.RichPresenceTimestamps();
      }

      this.timestamps.start = l;
   }

   public void setDetails(String str) {
      this.details = str;
   }

   public JsonObject toJson() {
      JsonObject jsonObject = new JsonObject();
      if (this.details != null) {
         jsonObject.addProperty("details", this.details);
      }

      if (this.state != null) {
         jsonObject.addProperty("state", this.state);
      }

      if (this.assets != null) {
         JsonObject jsonObject2 = new JsonObject();
         if (this.assets.largeImage != null) {
            jsonObject2.addProperty("large_image", this.assets.largeImage);
         }

         if (this.assets.largeText != null) {
            jsonObject2.addProperty("large_text", this.assets.largeText);
         }

         if (this.assets.smallImage != null) {
            jsonObject2.addProperty("small_image", this.assets.smallImage);
         }

         if (this.assets.smallText != null) {
            jsonObject2.addProperty("small_text", this.assets.smallText);
         }

         jsonObject.add("assets", jsonObject2);
      }

      if (this.timestamps != null) {
         JsonObject jsonObject3 = new JsonObject();
         if (this.timestamps.start != null) {
            jsonObject3.addProperty("start", this.timestamps.start);
         }

         if (this.timestamps.endTime != null) {
            jsonObject3.addProperty("end", this.timestamps.endTime);
         }

         jsonObject.add("timestamps", jsonObject3);
      }

      return jsonObject;
   }

   public static class RichPresenceAssets {
      public String largeImage;
      public String largeText;
      public String smallImage;
      public String smallText;
   }

   public static class RichPresenceTimestamps {
      public Long start;
      public Long endTime;
   }
}
