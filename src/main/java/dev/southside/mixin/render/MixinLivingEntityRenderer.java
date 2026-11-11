package dev.southside.mixin.render;

import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.rotation.RotationUtils;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LivingEntityRenderer.class})
public abstract class MixinLivingEntityRenderer<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>>
   extends EntityRenderer<T, S> {
   protected MixinLivingEntityRenderer(Context context) {
      super(context);
   }

   @Inject(
      method = {"Lnet/minecraft/client/render/entity/LivingEntityRenderer;updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void onUpdateRenderStateTail(T entity, S renderState, float tickDelta, CallbackInfo callbackInfo) {
      boolean isLocalPlayer = MinecraftInstance.client.player != null && entity == MinecraftInstance.client.player;

      if (isLocalPlayer) {
         RotationUtils.applyBodyYawToRenderState((PlayerEntityRenderState)renderState, tickDelta);
         RotationUtils.applyYawToRenderState((PlayerEntityRenderState)renderState, tickDelta);
         RotationUtils.applyPitchToRenderState((PlayerEntityRenderState)renderState, tickDelta);
      }
   }
}
