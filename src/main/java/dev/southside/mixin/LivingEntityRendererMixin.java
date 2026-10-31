package dev.southside.mixin;

import dev.southside.util.MinecraftInstance;
import dev.southside.util.player.RotationUtil;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LivingEntityRenderer.class})
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>>
   extends EntityRenderer<T, S> {
   @Unique
   private boolean U = false;

   protected LivingEntityRendererMixin(Context context) {
      super(context);
   }

   @Inject(
      method = {"Lnet/minecraft/client/render/entity/LivingEntityRenderer;updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void onUpdateRenderStateTail(T t, S s, float f, CallbackInfo callbackInfo) {
      boolean flag;
      if (MinecraftInstance.client.player != null && t == MinecraftInstance.client.player) {
         flag = true;
      } else {
         flag = false;
      }

      this.U = flag;
      if (this.U) {
         RotationUtil.applyBodyYawToRenderState((PlayerEntityRenderState)s, f);
         RotationUtil.applyYawToRenderState((PlayerEntityRenderState)s, f);
         RotationUtil.applyPitchToRenderState((PlayerEntityRenderState)s, f);
      }
   }
}
