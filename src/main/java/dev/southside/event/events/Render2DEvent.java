package dev.southside.event.events;

import net.minecraft.client.gui.DrawContext;

public class Render2DEvent {
   public DrawContext drawContext;
   public float tickDelta;

   public Render2DEvent(DrawContext drawContext, float tickDelta) {
      this.drawContext = drawContext;
      this.tickDelta = tickDelta;
   }

   public DrawContext getDrawContext() {
      return this.drawContext;
   }

   public float getTickDelta() {
      return this.tickDelta;
   }
}
