package dev.southside.event.events;

import dev.southside.event.Event;
import lombok.Generated;

public class SendChatMessageEvent extends Event {
   public String message;

   @Generated
   public SendChatMessageEvent(String str) {
      this.message = str;
   }

   @Generated
   public void setMessage(String str) {
      this.message = str;
   }

   @Generated
   public String getMessage() {
      return this.message;
   }
}
