package dev.southside.mixin.render;

import dev.southside.Southside;
import dev.southside.module.impl.render.ViewClip;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Camera.class})
public class MixinCamera {
   @Inject(
      method = {"Lnet/minecraft/client/render/Camera;clipToSpace(F)F"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onClipToSpaceHead(float desiredDistance, CallbackInfoReturnable<Float> callbackInfoReturnable) {
      ViewClip viewClip = Southside.INSTANCE.getModuleManager().getModuleByClass(ViewClip.class);
      if (viewClip.isEnabled()) {
         float distance = desiredDistance * viewClip.scale.getValue().floatValue();
         callbackInfoReturnable.setReturnValue(distance);
         callbackInfoReturnable.cancel();
      }
   }
}
