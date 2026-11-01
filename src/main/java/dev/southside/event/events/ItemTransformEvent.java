package dev.southside.event.events;

import dev.southside.event.Event;
import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.client.util.math.MatrixStack;

public class ItemTransformEvent extends Event {
   public static ItemTransformEvent itemTransformEvent = new ItemTransformEvent();
   public Transformation transformation;
   public boolean leftHanded;
   public MatrixStack matrixStack;

   public static ItemTransformEvent getInstance(Transformation transformation, boolean leftHanded, MatrixStack matrixStack) {
      itemTransformEvent.setCancelled(false);
      itemTransformEvent.transformation = transformation;
      itemTransformEvent.leftHanded = leftHanded;
      itemTransformEvent.matrixStack = matrixStack;
      return itemTransformEvent;
   }
}
