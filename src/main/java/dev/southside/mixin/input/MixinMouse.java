package dev.southside.mixin.input;

import dev.southside.Southside;
import dev.southside.event.events.MouseButtonEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Mouse.class})
public class MixinMouse {
   @Shadow
   @Final
   private MinecraftClient client;

   @Inject(
      method = {"Lnet/minecraft/client/Mouse;onMouseButton(JIII)V"},
      at = {@At("TAIL")}
   )
   private void onMouseButtonTail(long windowHandle, int button, int action, int modifiers, CallbackInfo callbackInfo) {
      if (windowHandle == this.client.getWindow().getHandle()) {
         Southside.INSTANCE.getEventBus().dispatch(new MouseButtonEvent(button, action, modifiers));
      }
   }
}
