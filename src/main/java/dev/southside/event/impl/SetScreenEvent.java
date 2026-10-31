package dev.southside.event.impl;

import dev.southside.event.Event;
import lombok.Generated;
import net.minecraft.client.gui.screen.Screen;

public class SetScreenEvent extends Event {
   public static Object unusedPlaceholder = new Object[0][9];
   public Screen screen;

   @Generated
   public SetScreenEvent(Screen screen) {
      this.screen = screen;
   }
}
