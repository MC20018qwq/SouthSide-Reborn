package dev.southside.util;

import dev.southside.event.EventManager;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientRenderEvent;

public class NextFrameTask {
   public final Runnable runnable;
   public int framesRemaining;

   @EventTarget
   public void onClientRender(ClientRenderEvent clientRenderEvent) {
      if (clientRenderEvent.fqf$0 == EventPhase.PRE) {
         if (this.framesRemaining < 1) {
            this.runnable.run();
            EventManager.instance.postDirect(this);
         }

         this.framesRemaining--;
      }
   }

   public NextFrameTask(Runnable runnable) {
      EventManager.instance.postArray(this);
      this.framesRemaining = 1;
      this.runnable = runnable;
   }
}
