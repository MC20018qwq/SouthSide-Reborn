package dev.southside.module.impl.movement;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;

public class Sprint extends Module {
   public Sprint() {
      super(Category.Movement, "Sprint", "自动疾跑");
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (!clientTickPostEvent.getPhase().equals(EventPhase.POST)) {
         Module.minecraftClient.options.sprintKey.setPressed(true);
         Module.minecraftClient.options.sprintToggled.setValue(false);
      }
   }
}
