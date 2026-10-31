package dev.southside.util;

import dev.southside.event.EventManager;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;

public class DelayedTickTask {
   public final Runnable runnable;
   public int ticksRemaining;

   public DelayedTickTask(Runnable runnable, int n) {
      if (n < 1) {
         runnable.run();
      } else {
         EventManager.instance.postArray(this);
         this.ticksRemaining = n;
      }

      this.runnable = runnable;
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() == EventPhase.PRE) {
         if (this.ticksRemaining < 1) {
            this.runnable.run();
            EventManager.instance.postDirect(this);
         }

         this.ticksRemaining--;
      }
   }
}
