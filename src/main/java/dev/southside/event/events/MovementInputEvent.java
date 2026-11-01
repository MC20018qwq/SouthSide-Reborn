package dev.southside.event.events;

import dev.southside.event.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class MovementInputEvent extends Event {
   public boolean forward;
   public boolean backward;
   public boolean left;
   public boolean right;
   public boolean sneak;
   public boolean jump;
   public boolean sprint;
   public boolean modified;
}
