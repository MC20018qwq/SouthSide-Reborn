package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.ViewClip;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Camera.class})
public class CameraMixin {
   @Inject(
      method = {"Lnet/minecraft/client/render/Camera;clipToSpace(F)F"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onClipToSpaceHead(float f, CallbackInfoReturnable<Float> callbackInfoReturnable) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<ViewClip> clazz = ViewClip.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      ViewClip viewClip = (ViewClip)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      if (viewClip != null && viewClip.isEnabled()) {
         float f2 = f * viewClip.scale.getValue().floatValue();
         callbackInfoReturnable.setReturnValue(f2);
         callbackInfoReturnable.cancel();
      }
   }
}
