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

   public static PlayerInputState fromKeyboardEvent(KeyboardInputTickEvent keyboardInputTickEvent) {
      return new PlayerInputState(keyboardInputTickEvent.isForward(), keyboardInputTickEvent.isBackward(), keyboardInputTickEvent.isLeft(), keyboardInputTickEvent.isRight(), keyboardInputTickEvent.isSneak(), keyboardInputTickEvent.isJump());
   }

   @Generated
   public boolean isJump() {
      return this.jump;
   }

   @Generated
   public void setForward(boolean flag) {
      this.forward = flag;
   }

   @Generated
   public void setBackward(boolean flag) {
      this.backward = flag;
   }

   @Generated
   public boolean isSneak() {
      return this.sneak;
   }

   @Generated
   public void setSneak(boolean flag) {
      this.sneak = flag;
   }

   @Generated
   public void setRight(boolean flag) {
      this.right = flag;
   }

   @Generated
   public boolean isBackward() {
      return this.backward;
   }

   @Generated
   public void setLeft(boolean flag) {
      this.left = flag;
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
   public PlayerInputState(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6) {
      this.forward = flag;
      this.backward = flag2;
      this.left = flag3;
      this.right = flag4;
      this.sneak = flag5;
      this.jump = flag6;
   }

   @Generated
   public void setJump(boolean flag) {
      this.jump = flag;
   }
}
