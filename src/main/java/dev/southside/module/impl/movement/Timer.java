package dev.southside.module.impl.movement;

import dev.southside.Southside;
import dev.southside.event.Stage;
import dev.southside.event.EventTarget;
import dev.southside.event.events.TickEvent;
import dev.southside.render.ProgressBarOverlay;
import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.utils.MinecraftTickTimerUtils;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class Timer extends Module {
   public Slider timerSpeed = new Slider("Timer Speed", 1.6F, 1.0F, 5.0F, 0.1F);
   public Slider ticks = new Slider("Ticks", 8, 1, 20, 1);
   public Switch showText = new Switch("ProgressBar", true);
   public Switch autoHide = new Switch("Auto Hide", false);
   public float balance = 0.0F;
   public ProgressBarOverlay.ProgressHandle progressHandle;

   public void cancelProgressBar() {
      if (this.progressHandle != null) {
         this.progressHandle.cancel();
         this.progressHandle = null;
      }
   }

   public Timer() {
      super(Category.Movement, "Timer", "Allows you to speed up or slow down time");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      this.hideIf(this.autoHide.getLabel(), this::shouldHideAutoHideOption);
   }

   @Override
   public void onDisable() {
      this.balance = 0.0F;
      MinecraftTickTimerUtils.setMultiplier(1.0F);
      this.cancelProgressBar();
      super.onDisable();
   }

   public Boolean shouldHideAutoHideOption() {
      return !this.showText.getValue();
   }

   @EventTarget
   public void onTick(TickEvent event) {
      if (MinecraftClient.getInstance() == null
         || MinecraftClient.getInstance().player == null
         || MinecraftClient.getInstance().world == null) {
         this.balance = 0.0F;
         MinecraftTickTimerUtils.setMultiplier(1.0F);
         return;
      }

      if (event.getState() == Stage.PRE) {
         boolean isMoving = Module.minecraftClient.options.forwardKey.isPressed()
            || Module.minecraftClient.options.backKey.isPressed()
            || Module.minecraftClient.options.leftKey.isPressed()
            || Module.minecraftClient.options.rightKey.isPressed();
         boolean onGround = Module.minecraftClient.player.isOnGround();

         if (GLFW.glfwGetMouseButton(Module.minecraftClient.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_4) == GLFW.GLFW_PRESS
            && this.balance > 0.1F) {
            float timer = this.timerSpeed.getValue().floatValue();
            if (this.balance >= timer - 1.0F) {
               MinecraftTickTimerUtils.setMultiplier(timer);
               this.balance -= timer - 1.0F;
            } else {
               MinecraftTickTimerUtils.setMultiplier(1.0F);
            }
         } else if (this.balance < this.ticks.getValue().doubleValue()) {
            float chargingMultiplier = !isMoving && onGround ? 0.8F : 0.96F;
            MinecraftTickTimerUtils.setMultiplier(chargingMultiplier);
            this.balance += 1.0F - chargingMultiplier;
         } else {
            MinecraftTickTimerUtils.setMultiplier(1.0F);
         }

         this.balance = (float)Math.max(0.0, Math.min(this.balance, this.ticks.getValue().doubleValue()));
      }

      this.updateProgressBar();
   }

   public void updateProgressBar() {
      if (!this.showText.getValue()) {
         this.cancelProgressBar();
         return;
      }

      float ratio = (float)(this.balance / this.ticks.getValue().doubleValue());
      ratio = Math.max(0.0F, Math.min(1.0F, ratio));
      int percent = Math.round(ratio * 100.0F);
      if (this.autoHide.getValue() && percent >= 100) {
         this.cancelProgressBar();
         return;
      }

      ProgressBarOverlay overlay = Southside.INSTANCE.getProgressBarOverlay();
      if (overlay == null) {
         return;
      }

      int totalSteps = Math.max(1, this.ticks.getValue().intValue() * 1000);
      if (this.progressHandle == null || !this.progressHandle.isActive()) {
         this.progressHandle = overlay.show(totalSteps, "Timer");
      }
      this.progressHandle.update((int)(ratio * totalSteps));
   }
}
