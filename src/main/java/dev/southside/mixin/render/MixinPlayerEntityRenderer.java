package dev.southside.mixin.render;

import dev.southside.render.DragonWingsFeatureRenderer;
import dev.southside.world.MenuIslandVisitor;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntityRenderer.class})
public class MixinPlayerEntityRenderer {
   @Inject(
      method = {"Lnet/minecraft/client/render/entity/PlayerEntityRenderer;<init>(Lnet/minecraft/client/render/entity/EntityRendererFactory$Context;Z)V"},
      at = {@At("RETURN")}
   )
   private void onInitReturn(Context context, boolean slim, CallbackInfo callbackInfo) {
      PlayerEntityRenderer playerEntityRenderer = (PlayerEntityRenderer)(Object)this;
      playerEntityRenderer.addFeature(new DragonWingsFeatureRenderer((FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel>)(Object)this));
   }

   /** The menu figure has no floating name, so the seated visitor must not draw one either. */
   @Inject(
      method = {"Lnet/minecraft/client/render/entity/PlayerEntityRenderer;renderLabelIfPresent(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;Lnet/minecraft/text/Text;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderLabel(PlayerEntityRenderState state, Text text, MatrixStack matrices,
                              VertexConsumerProvider vertexConsumers, int light, CallbackInfo callbackInfo) {
      if (MenuIslandVisitor.isSeated(state.id)) {
         callbackInfo.cancel();
      }
   }
}
