package dev.southside.mixin.entity;

import dev.southside.Southside;
import dev.southside.module.impl.render.Glow;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Entity.class})
public class MixinEntityGlow {
   @Inject(
      method = {"Lnet/minecraft/world/entity/Entity;isCurrentlyGlowing()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void applyGlow(CallbackInfoReturnable<Boolean> callback) {
      Entity entity = (Entity)(Object)this;
      Glow glow = this.getGlowModule();
      if (glow != null && glow.shouldGlow(entity)) {
         callback.setReturnValue(true);
      }
   }

   @Inject(
      method = {"Lnet/minecraft/world/entity/Entity;getTeamColor()I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void applyGlowColor(CallbackInfoReturnable<Integer> callback) {
      Entity entity = (Entity)(Object)this;
      Glow glow = this.getGlowModule();
      if (glow != null && glow.shouldGlow(entity)) {
         callback.setReturnValue(glow.getEntityGlowColor(entity));
      }
   }

   @Unique
   private Glow getGlowModule() {
      try {
         return Southside.INSTANCE.getModuleManager().getConfigModules().stream()
            .filter(module -> module.getClass() == Glow.class)
            .map(Glow.class::cast)
            .findFirst()
            .orElse(null);
      } catch (Exception ignored) {
         return null;
      }
   }
}
