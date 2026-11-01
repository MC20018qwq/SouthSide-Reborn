package dev.southside.util.player;

import dev.southside.event.impl.KeyboardInputTickEvent;
import lombok.Generated;
import net.minecraft.client.input.Input;

public class PlayerInputState {
   public boolean forward;
   public boolean backward;
   public boolean left;
   public boolean right;
   public boolean sneak;
   public boolean jump;

   @Generated
   public boolean isLeft() {
      return this.left;
   }

   public static PlayerInputState fromKeyboardEvent(KeyboardInputTickEvent event) {
      return new PlayerInputState(event.isForward(), event.isBackward(), event.isLeft(), event.isRight(), event.isSneak(), event.isJump());
   }

   @Generated
   public boolean isJump() {
      return this.jump;
   }

   @Generated
   public void setForward(boolean forward) {
      this.forward = forward;
   }

   @Generated
   public void setBackward(boolean backward) {
      this.backward = backward;
   }

   @Generated
   public boolean isSneak() {
      return this.sneak;
   }

   @Generated
   public void setSneak(boolean sneak) {
      this.sneak = sneak;
   }

   @Generated
   public void setRight(boolean right) {
      this.right = right;
   }

   @Generated
   public boolean isBackward() {
      return this.backward;
   }

   @Generated
   public void setLeft(boolean left) {
      this.left = left;
   }

   @Generated
   public boolean isRight() {
      return this.right;
   }

   public static PlayerInputState fromInput(Input input) {
      return new PlayerInputState(
         input.playerInput.forward(),
         input.playerInput.backward(),
         input.playerInput.left(),
         input.playerInput.right(),
         input.playerInput.sneak(),
         input.playerInput.jump()
      );
   }

   @Generated
   public boolean isForward() {
      return this.forward;
   }

   @Generated
   public PlayerInputState(boolean forward, boolean backward, boolean left, boolean right, boolean sneak, boolean jump) {
      this.forward = forward;
      this.backward = backward;
      this.left = left;
      this.right = right;
      this.sneak = sneak;
      this.jump = jump;
   }

   @Generated
   public void setJump(boolean jump) {
      this.jump = jump;
   }
}
