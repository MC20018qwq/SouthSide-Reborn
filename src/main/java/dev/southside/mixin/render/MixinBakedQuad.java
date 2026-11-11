package dev.southside.mixin.render;

import dev.southside.mixininterfaces.BakedQuadAccessor;
import net.minecraft.client.render.model.BakedQuad;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({BakedQuad.class})
public abstract class MixinBakedQuad implements BakedQuadAccessor {
   @Shadow
   @Final
   protected int[] vertexData;

   @Override
   public float vertexY(int vertexIndex) {
      return Float.intBitsToFloat(this.vertexData[vertexIndex * 8 + 1]);
   }

   @Override
   public float vertexX(int vertexIndex) {
      return Float.intBitsToFloat(this.vertexData[vertexIndex * 8]);
   }

   @Override
   public float vertexZ(int vertexIndex) {
      return Float.intBitsToFloat(this.vertexData[vertexIndex * 8 + 2]);
   }
}
