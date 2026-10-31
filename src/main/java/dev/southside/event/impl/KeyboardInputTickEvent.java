package dev.southside.event.impl;

import dev.southside.event.Event;
import lombok.Generated;

public class KeyboardInputTickEvent extends Event {
   public static Object instance = new Object[0][9];
   public boolean forward;
   public boolean backward;
   public boolean left;
   public boolean right;
   public boolean sneak;
   public boolean jump;
   public boolean sprint;
   public boolean modified;

   @Generated
   public boolean isSprint() {
      return this.sprint;
   }

   @Generated
   public void setRight(boolean flag) {
      this.right = flag;
   }

   @Generated
   public boolean isForward() {
      return this.forward;
   }

   @Generated
   public void setSprint(boolean flag) {
      this.sprint = flag;
   }

   @Generated
   public void setJump(boolean flag) {
      this.jump = flag;
   }

   @Generated
   public void setLeft(boolean flag) {
      this.left = flag;
   }

   @Generated
   public boolean isLeft() {
      return this.left;
   }

   @Generated
   public boolean isBackward() {
      return this.backward;
   }

   @Generated
   public void setSneak(boolean flag) {
      this.sneak = flag;
   }

   @Generated
   public boolean isModified() {
      return this.modified;
   }

   @Generated
   public void setModified(boolean flag) {
      this.modified = flag;
   }

   @Generated
   public void setForward(boolean flag) {
      this.forward = flag;
   }

   @Generated
   public boolean isJump() {
      return this.jump;
   }

   @Generated
   public void setBackward(boolean flag) {
      this.backward = flag;
   }

   @Generated
   public boolean isRight() {
      return this.right;
   }

   @Generated
   public boolean isSneak() {
      return this.sneak;
   }

   @Generated
   public KeyboardInputTickEvent(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6, boolean flag7, boolean flag8) {
      this.forward = flag;
      this.backward = flag2;
      this.left = flag3;
      this.right = flag4;
      this.sneak = flag5;
      this.jump = flag6;
      this.sprint = flag7;
      this.modified = flag8;
   }
}
