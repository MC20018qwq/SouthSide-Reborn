package dev.southside.event.impl;

import lombok.Generated;
import net.minecraft.client.gui.DrawContext;

public class GameRendererRenderEvent {
   public static Object unusedPlaceholder = new Object[0][9];
   public DrawContext drawContext;
   public float tickDelta;

   @Generated
   public GameRendererRenderEvent(DrawContext drawContext, float f) {
      this.drawContext = drawContext;
      this.tickDelta = f;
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
