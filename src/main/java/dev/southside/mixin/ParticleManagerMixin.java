package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.NoRender;
import net.minecraft.client.particle.BlockDustParticle;
import net.minecraft.client.particle.ExplosionLargeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.FireworksSparkParticle.FireworkParticle;
import net.minecraft.client.particle.FireworksSparkParticle.Flash;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ParticleManager.class})
public class ParticleManagerMixin {
   @Inject(
      at = {@At("HEAD")},
      method = {"Lnet/minecraft/client/particle/ParticleManager;addParticle(Lnet/minecraft/client/particle/Particle;)V"},
      cancellable = true
   )
   public void onAddParticleHead(Particle particle, CallbackInfo callbackInfo) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<NoRender> clazz = NoRender.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      NoRender noRender = (NoRender)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      if (noRender.isEnabled()) {
         if (noRender.explosions.getValue() && particle instanceof ExplosionLargeParticle) {
            callbackInfo.cancel();
         }

         if (noRender.breakParticles.getValue() && particle instanceof BlockDustParticle) {
            callbackInfo.cancel();
         }

         if (noRender.flowerRocket.getValue() && (particle instanceof FireworkParticle || particle instanceof Flash)) {
            callbackInfo.cancel();
         }
      }
   }
}
