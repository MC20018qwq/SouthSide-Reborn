package dev.southside.mixin.input;

import dev.southside.Southside;
import dev.southside.input.TextInputManager;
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
public class MixinKeyboard {
   @Inject(method = "onChar", at = @At("HEAD"), cancellable = true)
   private void onUnicodeInput(long window, int codePoint, int modifiers, CallbackInfo callback) {
      if (window == client.getWindow().getHandle() && TextInputManager.INSTANCE.commitCodePoint(codePoint)) {
         callback.cancel();
      }
   }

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
