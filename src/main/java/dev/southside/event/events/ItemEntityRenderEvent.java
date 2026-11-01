package dev.southside.event.events;

import dev.southside.event.Event;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

public class ItemEntityRenderEvent extends Event {
   public static ItemEntityRenderEvent itemEntityRenderEvent = new ItemEntityRenderEvent();
   public Object renderState;
   public MatrixStack matrixStack;
   public VertexConsumerProvider vertexConsumerProvider;
   public Number number;

   public static ItemEntityRenderEvent prepare(ItemEntityRenderState itemEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int n) {
      itemEntityRenderEvent.setCancelled(false);
      itemEntityRenderEvent.renderState = itemEntityRenderState;
      itemEntityRenderEvent.matrixStack = matrixStack;
      itemEntityRenderEvent.vertexConsumerProvider = vertexConsumerProvider;
      itemEntityRenderEvent.number = n;
      return itemEntityRenderEvent;
   }
}
