package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.event.Stage;
import dev.southside.event.events.MotionEvent;
import dev.southside.event.events.MovementInputEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;

public class NoFall extends Module {
   public final Slider fallDistance = new Slider("Fall Distance", 3.0F, 1.0F, 15.0F, 1.0F);

   private boolean fallThresholdExceeded;
   private boolean jumpPending;

   public NoFall() {
      super(Category.Player, "NoFall", "NoFallNoFallNoFallNoFallNoFallNoFall");
   }

   @Override
   public void onEnable() {
      fallThresholdExceeded = false;
      jumpPending = false;
      super.onEnable();
   }

   public boolean isJumpPending() {
      return jumpPending;
   }

   @EventHandler
   public void onMotion(MotionEvent event) {
      if (mc.player != null && event.getPhase() == Stage.PRE && fallThresholdExceeded && mc.player.isOnGround()) {
         event.setY(event.getY() + 1.0);
         jumpPending = true;
      }
   }

   @EventHandler
   public void onMovementInput(MovementInputEvent event) {
      if (mc.player != null && jumpPending) {
         event.setJump(true);
         jumpPending = false;
      }
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (mc.player != null) {
         fallThresholdExceeded = mc.player.fallDistance > fallDistance.getValue().doubleValue();
         if (fallThresholdExceeded) {
            jumpPending = false;
         }
      }
   }
}
