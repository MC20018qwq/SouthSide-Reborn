package dev.southside.module.impl.movement;

import dev.southside.event.Stage;
import dev.southside.event.EventTarget;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;

public class Sprint extends Module {
   public Sprint() {
      super(Category.Movement, "Sprint", "自动疾跑");
   }

   @EventTarget
   public void onClientTickPost(TickEvent clientTickPostEvent) {
      if (!clientTickPostEvent.getState().equals(Stage.POST)) {
         Module.minecraftClient.options.sprintKey.setPressed(true);
         Module.minecraftClient.options.sprintToggled.setValue(false);
      }
   }
}
