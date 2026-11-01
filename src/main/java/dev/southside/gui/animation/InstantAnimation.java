package dev.southside.gui.animation;

import java.util.concurrent.Callable;

public class InstantAnimation extends Animation {
   public final float value;
   public Callable<Boolean> callable = null;

   public InstantAnimation(float value, float duration) {
      super(duration, value, value, false);
      this.value = value;
   }

   @Override
   public float advance(float elapsedIncrement) {
      this.elapsed += elapsedIncrement;
      return this.value;
   }

   public InstantAnimation(float value, Callable callable) {
      super(0.0F, value, value, false);
      this.value = value;
      this.callable = callable;
   }

   @Override
   public boolean isFinished() {
      if (this.callable != null) {
         try {
            return this.callable.call();
         } catch (Exception exception) {
         }
      }

      return super.isFinished();
   }

   @Override
   public float applyEasing(float progress) {
      return progress;
   }

   public InstantAnimation(float value) {
      this(value, 0.0F);
   }
}
