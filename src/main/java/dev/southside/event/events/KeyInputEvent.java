package dev.southside.event.events;

import lombok.Generated;

public class KeyInputEvent {
   public int keyCode;
   public int scancode;
   public int action;
   public int modifiers;

   @Generated
   public int getKeyCode() {
      return this.keyCode;
   }

   @Generated
   public KeyInputEvent(int keyCode, int scancode, int action, int modifiers) {
      this.keyCode = keyCode;
      this.scancode = scancode;
      this.action = action;
      this.modifiers = modifiers;
   }

   @Generated
   public int getAction() {
      return this.action;
   }

   @Generated
   public int getModifiers() {
      return this.modifiers;
   }

   @Generated
   public int getScancode() {
      return this.scancode;
   }
}
