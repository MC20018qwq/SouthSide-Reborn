package cc.polyfrost.oneconfig.utils;

import dev.southside.event.EventManager;
import dev.southside.event.Stage;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.ClientRenderEvent;

public class RenderTickDelay {
   private final Runnable runnable;
   private int framesRemaining;

   @EventHandler
   public void onClientRender(ClientRenderEvent clientRenderEvent) {
      if (clientRenderEvent.phase == Stage.PRE) {
         if (this.framesRemaining < 1) {
            this.runnable.run();
            EventManager.instance.unregister(this);
         }

         this.framesRemaining--;
      }
   }

   public RenderTickDelay(Runnable runnable) {
      EventManager.instance.register(this);
      this.framesRemaining = 1;
      this.runnable = runnable;
   }
}
