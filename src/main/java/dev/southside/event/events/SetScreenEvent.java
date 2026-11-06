package dev.southside.event.events;

import dev.southside.event.Event;
import net.minecraft.client.gui.screen.Screen;

public class SetScreenEvent extends Event {
   public Screen screen;

   public SetScreenEvent(Screen screen) {
      this.screen = screen;
   }
}
