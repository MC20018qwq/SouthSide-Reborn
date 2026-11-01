package dev.southside.util;

import dev.southside.event.EventManager;
import dev.southside.event.Stage;
import dev.southside.event.EventTarget;
import dev.southside.event.events.TickEvent;

public class DelayedTickTask {
   public final Runnable runnable;
   public int ticksRemaining;

   public DelayedTickTask(Runnable runnable, int n) {
      if (n < 1) {
         runnable.run();
      } else {
         EventManager.instance.register(this);
         this.ticksRemaining = n;
      }

      this.runnable = runnable;
   }

   @EventTarget
   public void onClientTickPost(TickEvent clientTickPostEvent) {
      if (clientTickPostEvent.getState() == Stage.PRE) {
         if (this.ticksRemaining < 1) {
            this.runnable.run();
            EventManager.instance.unregister(this);
         }

         this.ticksRemaining--;
      }
   }
}
