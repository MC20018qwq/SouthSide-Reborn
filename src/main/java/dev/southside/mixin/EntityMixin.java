package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.Glow;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Entity.class})
public class EntityMixin {
   @Inject(
      method = {"Lnet/minecraft/entity/Entity;isGlowing()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onIsGlowingHead(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      Entity entity = (Entity)(Object)this;

      Glow glow;
      try {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<Glow> clazz = Glow.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         glow = (Glow)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      } catch (Exception exception) {
         return;
      }

      if (glow != null && glow.shouldGlow(entity)) {
         callbackInfoReturnable.setReturnValue(true);
         callbackInfoReturnable.cancel();
      }
   }
}
