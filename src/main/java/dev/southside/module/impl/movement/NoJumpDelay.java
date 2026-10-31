package dev.southside.module.impl.movement;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import net.minecraft.client.MinecraftClient;

public class NoJumpDelay extends Module {
   public NoJumpDelay() {
      super(Category.Movement, "NoJumpDelay", "Removes the delay between jumping and falling");
   }

   @EventTarget(
      priority = 8964
   )
   public void onUpdate(UpdateEvent updateEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         Module.minecraftClient.player.jumpingCooldown = 0;
      }
   }
}
