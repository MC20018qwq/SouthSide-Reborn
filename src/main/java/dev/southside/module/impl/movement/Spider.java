package dev.southside.module.impl.movement;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.ModeSetting;
import dev.southside.util.misc.FreecamBridge;
import net.minecraft.util.math.MathHelper;

public class Spider extends Module {
   public ModeSetting mode = new ModeSetting("Mode", "Test", "Test");
   public boolean wallClimbing = false;

   public Spider() {
      super(Category.Movement, "Spider", "Allows you to walk on walls");
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      NoSlowTest.getRotationContext();
      this.setInfoText(this.mode.getCurrentValue());
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Test";
      ModeSetting modeSetting = mode;
      String str = "Test";
      if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         if (Module.minecraftClient.player.horizontalCollision) {
            if (Module.minecraftClient.player.isSprinting()) {
               Module.minecraftClient.player.setSprinting(false);
            }

            if (!this.wallClimbing && Module.minecraftClient.player.isOnGround()) {
               this.wallClimbing = true;
               float yaw = FreecamBridge.minecraftClient.player.getYaw();
               if (FreecamBridge.minecraftClient.player.forwardSpeed < 0.0F) {
                  yaw += 180.0F;
               }

               float f = 1.0F;
               if (FreecamBridge.minecraftClient.player.forwardSpeed < 0.0F) {
                  f = -0.5F;
               } else if (FreecamBridge.minecraftClient.player.forwardSpeed > 0.0F) {
                  f = 0.5F;
               }

               if (FreecamBridge.minecraftClient.player.sidewaysSpeed > 0.0F) {
                  yaw -= 70.0F * f;
               }

               if (FreecamBridge.minecraftClient.player.sidewaysSpeed < 0.0F) {
                  yaw += 70.0F * f;
               }

               double d = Math.toRadians((double)yaw);
               motionEvent.setX(motionEvent.getX() - (double)(-MathHelper.sin((float)d) * 1.0E-4F));
               motionEvent.setZ(motionEvent.getZ() - (double)(MathHelper.cos((float)d) * 1.0E-4F));
            }

            if (Module.minecraftClient.player.getVelocity().y <= 0.0 && this.wallClimbing) {
               motionEvent.setOnGround(true);
               Module.minecraftClient.player.jump();
            }
         }

         if (Module.minecraftClient.player.isOnGround() && !Module.minecraftClient.player.horizontalCollision) {
            this.wallClimbing = false;
         }
      }
   }
}
