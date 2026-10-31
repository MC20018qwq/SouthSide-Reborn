package dev.southside.event.impl;

import dev.southside.event.Event;
import lombok.Generated;

public class SendChatMessageEvent extends Event {
   public static Object unusedPlaceholder = new Object[0][9];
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
