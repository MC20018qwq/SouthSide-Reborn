package dev.southside.module.impl.movement;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.EntityUpdateVelocityInvokeEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.util.player.MovementUtil;
import net.minecraft.client.option.KeyBinding;

public class Speed extends Module {
   @Override
   public int getKey() {
      return 0;
   }

   @Override
   public int getKeyIndex() {
      return 0 + this.getKey();
   }

   @EventTarget
   public void onEntityUpdateVelocityInvoke(EntityUpdateVelocityInvokeEvent entityUpdateVelocityInvokeEvent) {
      if (Module.minecraftClient.player.isOnGround()) {
         Module.minecraftClient.player.jump();
      }

      KeyBinding keyBinding;
      boolean flag;
      label21: {
         KeyBinding sneakKey = Module.minecraftClient.options.sneakKey;
         KeyBinding keyBinding2;
         if (MovementUtil.airTicks < 2) {
            keyBinding2 = Module.minecraftClient.options.sneakKey;
         } else if (MovementUtil.airTicks % 2 != 0) {
            keyBinding2 = Module.minecraftClient.options.sneakKey;
         } else {
            if (!Module.minecraftClient.player.isOnGround()) {
               flag = true;
               keyBinding = sneakKey;
               break label21;
            }

            keyBinding2 = sneakKey;
         }

         flag = false;
         keyBinding = keyBinding2;
      }

      keyBinding.setPressed(flag);
   }

   public Speed() {
      super(Category.Movement, "Speed", "fake.", false);
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }
}
