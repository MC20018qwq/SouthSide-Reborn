package dev.southside.module.impl.movement;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.hud.ProgressBarRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.misc.TimerSpeed;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class Timer extends Module {
   public NumberSetting timerSpeed = new NumberSetting("Timer Speed", 1.6F, 1.0F, 20288, 6821, 10986, 5.0F, 0.1F);
   public NumberSetting ticks = new NumberSetting("Ticks", 8, 1, 20, 1);
   public BooleanSetting progressBar = new BooleanSetting("ProgressBar", true);
   public BooleanSetting autoHide = new BooleanSetting("Auto Hide", false);
   public float accumulatedBoost = 0.0F;
   public ProgressBarRenderer.NotificationHandle progressNotification;

   public void dismissNotification() {
      if (this.progressNotification != null) {
         this.progressNotification.dismiss();
         this.progressNotification = null;
      }
   }

   public Timer() {
      super(Category.Movement, "Timer", "Allows you to speed up or slow down time");
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.autoHide.getName(), this::shouldHideProgressBar);
   }

   @Override
   public void onDisable() {
      this.accumulatedBoost = 0.0F;
      TimerSpeed.setSpeed(1.0F);
      this.dismissNotification();
      super.onDisable();
   }

   public Boolean shouldHideProgressBar() {
      boolean flag;
      if (!this.progressBar.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (flag) {
         this.accumulatedBoost = 0.0F;
         TimerSpeed.setSpeed(1.0F);
      } else {
         if (clientTickPostEvent.getPhase() == EventPhase.PRE) {
            boolean flag2;
            if (!Module.minecraftClient.options.forwardKey.isPressed()
               && !Module.minecraftClient.options.backKey.isPressed()
               && !Module.minecraftClient.options.leftKey.isPressed()
               && !Module.minecraftClient.options.rightKey.isPressed()) {
               flag2 = false;
            } else {
               flag2 = true;
            }

            boolean onGround = Module.minecraftClient.player.isOnGround();
            if (GLFW.glfwGetMouseButton(Module.minecraftClient.getWindow().getHandle(), 3) == 1 && this.accumulatedBoost > 0.1F) {
               float f = this.timerSpeed.getValue().floatValue();
               if (this.accumulatedBoost >= f - 1.0F) {
                  TimerSpeed.setSpeed(f);
                  this.accumulatedBoost -= f - 1.0F;
               } else {
                  TimerSpeed.setSpeed(1.0F);
               }
            } else if (!((double)this.accumulatedBoost < this.ticks.getValue().doubleValue())) {
               TimerSpeed.setSpeed(1.0F);
            } else {
               float f2;
               if (!flag2 && onGround) {
                  f2 = 0.8F;
               } else {
                  f2 = 0.96F;
               }

               TimerSpeed.setSpeed(f2);
               this.accumulatedBoost += 1.0F - f2;
            }

            this.accumulatedBoost = (float)Math.max(0.0, Math.min((double)this.accumulatedBoost, this.ticks.getValue().doubleValue()));
         }

         this.updateProgressBar();
      }
   }

   public void updateProgressBar() {
      if (!this.progressBar.getValue()) {
         this.dismissNotification();
      } else {
         float f = (float)((double)this.accumulatedBoost / this.ticks.getValue().doubleValue());
         f = Math.max(0.0F, Math.min(1.0F, f));
         int n = Math.round(f * 100.0F);
         if (this.autoHide.getValue() && n >= 100) {
            this.dismissNotification();
         } else {
            ProgressBarRenderer progressBarRenderer = Southside.INSTANCE.getProgressBarRenderer();
            if (progressBarRenderer != null) {
               int n2 = Math.max(1, this.ticks.getValue().intValue() * 1000);
               if (this.progressNotification == null || !this.progressNotification.isActive()) {
                  this.progressNotification = progressBarRenderer.createTask(n2, "Timer");
               }

               this.progressNotification.setProgress((int)(f * (float)n2));
            }
         }
      }
   }
}
