package dev.southside.mixin.input;

import dev.southside.Southside;
import dev.southside.event.events.KeyboardInputPostEvent;
import dev.southside.event.events.MovementInputEvent;
import dev.southside.utils.types.Rotation;
import dev.southside.utils.player.PlayerUtils;
import dev.southside.utils.rotation.RotationUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({KeyboardInput.class})
public abstract class MixinKeyboardInput extends Input {
   @Shadow
   @Final
   private GameOptions settings;

   @Inject(
      method = {"Lnet/minecraft/client/input/KeyboardInput;tick()V"},
      at = {@At("TAIL")},
      allow = 1
   )
   private void onTickTail(CallbackInfo callbackInfo) {
      this.playerInput = new PlayerInput(
         this.settings.forwardKey.isPressed(),
         this.settings.backKey.isPressed(),
         this.settings.leftKey.isPressed(),
         this.settings.rightKey.isPressed(),
         this.settings.jumpKey.isPressed(),
         this.settings.sneakKey.isPressed(),
         this.settings.sprintKey.isPressed()
      );
      updateMovementFromInput();
      MovementInputEvent event = (MovementInputEvent) Southside.INSTANCE.getEventBus().postCancellableEvent(
         new MovementInputEvent(
            this.playerInput.forward(), this.playerInput.backward(),
            this.playerInput.left(), this.playerInput.right(),
            this.playerInput.sneak(), this.playerInput.jump(), this.playerInput.sprint(), false
         )
      );
      this.playerInput = new PlayerInput(
         event.isForward(), event.isBackward(), event.isLeft(), event.isRight(),
         event.isJump(), event.isSneak(), event.isSprint()
      );
      updateMovementFromInput();
      applyMoveFix(event);
      updateMovementFromInput();
      Southside.INSTANCE.getEventBus().dispatch(new KeyboardInputPostEvent());
   }

   @Shadow
   private static float getMovementMultiplier(boolean positive, boolean negative) {
      return 0.0F;
   }

   @Unique
   private void applyMoveFix(MovementInputEvent event) {
      if (event.isModified() || MinecraftClient.getInstance().player == null
         || RotationUtils.isStrictMoveFixActive() || !RotationUtils.isSilentMoveFixActive()
         || RotationUtils.getRotation() == null) {
         return;
      }

      Rotation rotation = RotationUtils.getRotationSafely();
      float inputStrength = Math.max(Math.abs(this.movementForward), Math.abs(this.movementSideways));
      double yawDifference = PlayerUtils.wrapDegrees(
         PlayerUtils.getMovementYawFromInput(this.movementForward, this.movementSideways) - rotation.yaw
      );
      double absoluteYawDifference = Math.abs(yawDifference);
      float forward = 0.0F;
      float sideways = 0.0F;
      if (absoluteYawDifference <= 67.5) {
         forward++;
      } else if (absoluteYawDifference >= 112.5) {
         forward--;
      }
      if (yawDifference >= 22.5 && yawDifference <= 157.5) {
         sideways--;
      } else if (yawDifference <= -22.5 && yawDifference >= -157.5) {
         sideways++;
      }
      forward *= inputStrength;
      sideways *= inputStrength;
      this.playerInput = new PlayerInput(
         forward == 1.0F, forward != 1.0F && forward != 0.0F,
         sideways == 1.0F, sideways != 1.0F && sideways != 0.0F,
         event.isJump(), event.isSneak(), event.isSprint()
      );
   }

   @Unique
   private void updateMovementFromInput() {
      this.movementForward = getMovementMultiplier(this.playerInput.forward(), this.playerInput.backward());
      this.movementSideways = getMovementMultiplier(this.playerInput.left(), this.playerInput.right());
   }
}
