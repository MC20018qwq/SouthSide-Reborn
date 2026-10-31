package dev.southside.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticlesMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({WorldRenderer.class})
public class WorldRendererMixin {
   @Final
   @Shadow
   private MinecraftClient client;
   @Shadow
   private ClientWorld world;

   @Overwrite
   private ParticlesMode getRandomParticleSpawnChance(boolean flag) {
      if (this.client != null && this.world != null) {
         ParticlesMode value = this.client.options.getParticles().getValue();
         if (flag && value == ParticlesMode.MINIMAL && this.world.random.nextInt(10) == 0) {
            value = ParticlesMode.DECREASED;
         }

         if (value == ParticlesMode.DECREASED && this.world.random.nextInt(3) == 0) {
            value = ParticlesMode.MINIMAL;
         }

         return value;
      } else {
         return ParticlesMode.MINIMAL;
      }
   }
}
