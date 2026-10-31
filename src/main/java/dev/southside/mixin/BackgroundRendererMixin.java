package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.NoRender;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({BackgroundRenderer.class})
public class BackgroundRendererMixin {
   @Inject(
      method = {"Lnet/minecraft/client/render/BackgroundRenderer;getFogModifier(Lnet/minecraft/entity/Entity;F)Lnet/minecraft/client/render/BackgroundRenderer$StatusEffectFogModifier;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void onGetFogModifierHead(Entity entity, float f, CallbackInfoReturnable<Object> callbackInfoReturnable) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<NoRender> clazz = NoRender.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      if (((NoRender)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
         moduleManager = Southside.INSTANCE.getModuleManager();
         Class<NoRender> clazz3 = NoRender.class;
         moduleManager2 = moduleManager;
         Class clazz4 = clazz3;
         if (((NoRender)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow()).blindness.getValue()) {
            callbackInfoReturnable.setReturnValue(null);
         }
      }
   }
}
