package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.event.impl.GetFovMultiplierEvent;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AbstractClientPlayerEntity.class})
public abstract class AbstractClientPlayerEntityMixin {
   @Inject(
      method = {"Lnet/minecraft/client/network/AbstractClientPlayerEntity;getFovMultiplier(ZF)F"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetFovMultiplierReturn(CallbackInfoReturnable<Float> callbackInfoReturnable) {
      Float returnValue = (Float)callbackInfoReturnable.getReturnValue();
      GetFovMultiplierEvent getFovMultiplierEvent = new GetFovMultiplierEvent(returnValue);
      Southside.INSTANCE.getEventBus().postCancellable(getFovMultiplierEvent);
      callbackInfoReturnable.setReturnValue(getFovMultiplierEvent.getFovMultiplier());
   }
}
