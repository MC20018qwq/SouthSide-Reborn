package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.event.events.ItemEntityRenderEvent;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ItemEntityRenderer.class})
public abstract class ItemEntityRendererMixin {
   @Shadow
   @Final
   private Random random;

   @Inject(
      method = {"Lnet/minecraft/client/render/entity/ItemEntityRenderer;render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderHead(ItemEntityRenderState itemEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int n, CallbackInfo callbackInfo) {
      ItemEntityRenderEvent itemEntityRenderEvent = (ItemEntityRenderEvent)Southside.INSTANCE
         .getEventBus()
         .postCancellableEvent(ItemEntityRenderEvent.prepare(itemEntityRenderState, matrixStack, vertexConsumerProvider, n));
      if (itemEntityRenderEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
