package dev.southside.event.events;

import lombok.Generated;
import net.minecraft.client.gui.DrawContext;

public class Render2DEvent {
   public DrawContext drawContext;
   public float tickDelta;

   @Generated
   public Render2DEvent(DrawContext drawContext, float tickDelta) {
      this.drawContext = drawContext;
      this.tickDelta = tickDelta;
   }

   @Generated
   public DrawContext getDrawContext() {
      return this.drawContext;
   }

   @Generated
   public float getTickDelta() {
      return this.tickDelta;
   }
}
