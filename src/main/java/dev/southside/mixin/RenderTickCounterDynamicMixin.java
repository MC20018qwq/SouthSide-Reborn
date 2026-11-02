package dev.southside.mixin;

import dev.southside.mixininterfaces.TickTimeAccessor;
import dev.southside.utils.MinecraftTickTimerUtils;
import net.minecraft.client.render.RenderTickCounter.Dynamic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Dynamic.class})
public class RenderTickCounterDynamicMixin implements TickTimeAccessor {
   @Mutable
   @Shadow
   @Final
   public float tickTime;
   @Shadow
   public float lastFrameDuration;

   @Inject(
      method = {"Lnet/minecraft/client/render/RenderTickCounter$Dynamic;beginRenderTick(J)I"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/render/RenderTickCounter$Dynamic;prevTimeMillis:J",
         opcode = 181
      )}
   )
   private void onBeginRenderTickField(long timeMillis, CallbackInfoReturnable<Integer> callbackInfoReturnable) {
      this.lastFrameDuration = this.lastFrameDuration * MinecraftTickTimerUtils.getMultiplier();
   }

   @Override
   public void setTickTime(float tickTime) {
      this.tickTime = tickTime;
   }
}
