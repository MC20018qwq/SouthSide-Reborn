package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.FullBright;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin({LightmapTextureManager.class})
public abstract class LightmapTextureManagerMixin {
   @ModifyArgs(
      method = {"Lnet/minecraft/client/render/LightmapTextureManager;update(F)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gl/Uniform;set(F)V",
         ordinal = 6
      )
   )
   private void modifyUpdate(Args args) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<FullBright> clazz = FullBright.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      if (((FullBright)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled2()) {
         args.set(0, 114514.0F);
      }
   }
}
