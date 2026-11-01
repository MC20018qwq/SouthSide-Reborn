package dev.southside.event.events;

import dev.southside.event.Event;
import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.client.util.math.MatrixStack;

public class ItemTransformEvent extends Event {
   public static ItemTransformEvent itemTransformEvent = new ItemTransformEvent();
   public boolean transformation;
   public Object leftHanded;
   public Object matrixStack;

   public static ItemTransformEvent getInstance(Transformation transformation, boolean flag, MatrixStack matrixStack) {
      itemTransformEvent.setCancelled(false);
      itemTransformEvent.transformation = transformation != null;
      itemTransformEvent.leftHanded = flag;
      itemTransformEvent.matrixStack = matrixStack;
      return itemTransformEvent;
   }
}
