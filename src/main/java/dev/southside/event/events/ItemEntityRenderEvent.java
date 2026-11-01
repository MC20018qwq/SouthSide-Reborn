package dev.southside.event.events;

import dev.southside.event.Event;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

public class ItemEntityRenderEvent extends Event {
   private static final ItemEntityRenderEvent INSTANCE = new ItemEntityRenderEvent();

   public ItemEntityRenderState renderState;
   public MatrixStack matrixStack;
   public VertexConsumerProvider vertexConsumerProvider;
   public int light;

   public static ItemEntityRenderEvent prepare(
      ItemEntityRenderState renderState, MatrixStack matrixStack,
      VertexConsumerProvider vertexConsumerProvider, int light
   ) {
      INSTANCE.setCancelled(false);
      INSTANCE.renderState = renderState;
      INSTANCE.matrixStack = matrixStack;
      INSTANCE.vertexConsumerProvider = vertexConsumerProvider;
      INSTANCE.light = light;
      return INSTANCE;
   }
}
