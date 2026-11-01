package dev.southside.event.events;

import dev.southside.event.Event;
import lombok.Generated;
import net.minecraft.client.gui.screen.Screen;

public class SetScreenEvent extends Event {
   public Screen screen;

   @Generated
   public SetScreenEvent(Screen screen) {
      this.screen = screen;
   }
}
