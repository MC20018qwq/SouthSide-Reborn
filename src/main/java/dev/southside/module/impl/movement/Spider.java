package dev.southside.module.impl.movement;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import dev.southside.event.events.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import net.minecraft.util.math.MathHelper;

public class Spider extends Module {
   public final Dropdown mode = new Dropdown("Mode", "Test", "Test");
   private boolean wallClimbing;

   public Spider() {
      super(Category.Movement, "Spider", "Allows you to walk on walls");
   }

   @EventHandler
   public void onMotion(MotionEvent event) {
      setSuffix(mode.getCurrentValue());
      if (mc.player == null || mc.world == null || !mode.isMode("Test")) {
         return;
      }
      if (mc.player.horizontalCollision) {
         mc.player.setSprinting(false);
         if (!wallClimbing && mc.player.isOnGround()) {
            wallClimbing = true;
            offsetClimbStart(event);
         }
         if (mc.player.getVelocity().y <= 0.0 && wallClimbing) {
            event.setOnGround(true);
            mc.player.jump();
         }
      } else if (mc.player.isOnGround()) {
         wallClimbing = false;
      }
   }

   private void offsetClimbStart(MotionEvent event) {
      float forward = mc.player.forwardSpeed;
      float yaw = mc.player.getYaw() + (forward < 0.0F ? 180.0F : 0.0F);
      float turnScale = forward < 0.0F ? -0.5F : forward > 0.0F ? 0.5F : 1.0F;
      if (mc.player.sidewaysSpeed > 0.0F) {
         yaw -= 70.0F * turnScale;
      } else if (mc.player.sidewaysSpeed < 0.0F) {
         yaw += 70.0F * turnScale;
      }
      float radians = (float)Math.toRadians(yaw);
      event.setX(event.getX() - (-MathHelper.sin(radians) * 1.0E-4F));
      event.setZ(event.getZ() - (MathHelper.cos(radians) * 1.0E-4F));
   }
}
