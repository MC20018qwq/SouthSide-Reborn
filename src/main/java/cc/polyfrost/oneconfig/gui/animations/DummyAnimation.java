package cc.polyfrost.oneconfig.gui.animations;

import java.util.concurrent.Callable;

public class DummyAnimation extends Animation {
   protected final float value;
   protected Callable<Boolean> done;

   public DummyAnimation(float value, float duration) {
      super(duration, value, value, false);
      this.value = value;
   }

   @Override
   public float advance(float elapsedIncrement) {
      this.elapsed += elapsedIncrement;
      return this.value;
   }

   public DummyAnimation(float value, Callable<Boolean> done) {
      super(0.0F, value, value, false);
      this.value = value;
      this.done = done;
   }

   @Override
   public boolean isFinished() {
      if (this.done != null) {
         try {
            return this.done.call();
         } catch (Exception ignored) {
         }
      }

      return super.isFinished();
   }

   @Override
   public float applyEasing(float progress) {
      return progress;
   }

   public DummyAnimation(float value) {
      this(value, 0.0F);
   }
}
