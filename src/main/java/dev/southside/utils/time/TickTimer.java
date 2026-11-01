package dev.southside.utils.time;

public class TickTimer {
   public float tickAccumulator;
   public float tickDelta;
   public long lastUpdateMillis;
   public float millisPerTick;

   public float getStepScale() {
      return this.millisPerTick / 50.0F;
   }

   public int update(long l) {
      this.tickDelta = (float)(l - this.lastUpdateMillis) / this.millisPerTick;
      this.lastUpdateMillis = l;
      this.tickAccumulator = this.tickAccumulator + this.tickDelta;
      int tickAccumulator = (int)this.tickAccumulator;
      this.tickAccumulator -= (float)tickAccumulator;
      return tickAccumulator;
   }

   public void setTps(float f) {
      this.millisPerTick = 50.0F / f;
   }

   public TickTimer(float f, long l) {
      this.millisPerTick = 1000.0F / f;
      this.lastUpdateMillis = l;
   }
}
