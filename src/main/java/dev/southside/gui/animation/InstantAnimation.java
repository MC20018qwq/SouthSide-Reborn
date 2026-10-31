package dev.southside.gui.animation;

import java.util.concurrent.Callable;

public class InstantAnimation extends Animation {
   public final float value;
   public Callable<Boolean> callable = null;

   public InstantAnimation(float f, float f2) {
      super(f2, f, f, false);
      this.value = f;
   }

   @Override
   public float advance(float f) {
      this.elapsed += f;
      return this.value;
   }

   public InstantAnimation(float f, Callable callable) {
      super(0.0F, f, f, false);
      this.value = f;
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
   public float applyEasing(float f) {
      return f;
   }

   public InstantAnimation(long l, float f) {
      this(f, 0.0F);
   }
}
