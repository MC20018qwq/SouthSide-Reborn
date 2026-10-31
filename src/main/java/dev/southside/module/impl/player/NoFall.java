package dev.southside.module.impl.player;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.KeyboardInputTickEvent;
import dev.southside.event.impl.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;

public class NoFall extends Module {
   public final NumberSetting fallDistance = new NumberSetting("Fall Distance", 3.0F, 1.0F, 20288, 6821, 10986, 15.0F, 1.0F);
   public static boolean shouldModifyPacket = false;
   public boolean resetSprintNextTick = false;

   @Override
   public void onEnable$k() {
      shouldModifyPacket = false;
      this.resetSprintNextTick = false;
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      if (Module.minecraftClient.player != null) {
         if (motionEvent.getPhase() == EventPhase.PRE && shouldModifyPacket && Module.minecraftClient.player.isOnGround()) {
            motionEvent.setY(motionEvent.getY() + 1.0);
            this.resetSprintNextTick = true;
         }
      }
   }

   @EventTarget
   public void onKeyboardInputTick(KeyboardInputTickEvent keyboardInputTickEvent) {
      if (Module.minecraftClient.player != null) {
         if (this.resetSprintNextTick) {
            keyboardInputTickEvent.setJump(true);
            this.resetSprintNextTick = false;
         }
      }
   }

   public NoFall() {
      super(Category.Player, "NoFall", "NoFallNoFallNoFallNoFallNoFallNoFall");
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (Module.minecraftClient.player != null) {
         double fallDistance = (double)Module.minecraftClient.player.fallDistance;
         if (fallDistance > this.fallDistance.getValue().doubleValue()) {
            shouldModifyPacket = true;
            this.resetSprintNextTick = false;
         } else {
            shouldModifyPacket = false;
         }
      }
   }
}
