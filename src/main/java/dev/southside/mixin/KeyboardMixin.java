package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.event.events.KeyPressEvent;
import dev.southside.event.events.KeyInputEvent;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Keyboard.class})
public class KeyboardMixin {
   @Shadow
   @Final
   private MinecraftClient client;

   @Inject(
      method = {"Lnet/minecraft/client/Keyboard;onKey(JIIII)V"},
      at = {@At("HEAD")}
   )
   public void onKeyInput(long windowHandle, int keyCode, int scancode, int action, int modifiers, CallbackInfo callbackInfo) {
      if (windowHandle == this.client.getWindow().getHandle() && MinecraftClient.getInstance().currentScreen == null) {
         Southside.INSTANCE.getEventBus().post(new KeyInputEvent(keyCode, scancode, action, modifiers));
         if (action == 1 && keyCode != -1) {
            Southside.INSTANCE.getEventBus().post(new KeyPressEvent(keyCode));
         }
      }
   }
}
