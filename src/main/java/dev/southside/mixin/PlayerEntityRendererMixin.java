package dev.southside.mixin;

import dev.southside.render.DragonWingsFeatureRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntityRenderer.class})
public class PlayerEntityRendererMixin {
   @Inject(
      method = {"Lnet/minecraft/client/render/entity/PlayerEntityRenderer;<init>(Lnet/minecraft/client/render/entity/EntityRendererFactory$Context;Z)V"},
      at = {@At("RETURN")}
   )
   private void onInitReturn(Context context, boolean flag, CallbackInfo callbackInfo) {
      PlayerEntityRenderer playerEntityRenderer = (PlayerEntityRenderer)(Object)this;
      playerEntityRenderer.addFeature(new DragonWingsFeatureRenderer((FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel>)(Object)this));
   }
}
