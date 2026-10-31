package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.event.impl.KeyboardKeyPreEvent;
import dev.southside.event.impl.KeyboardKeyPreEvent2;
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
   public void onOnKeyHead(long l, int n, int n2, int n3, int n4, CallbackInfo callbackInfo) {
      if (l == this.client.getWindow().getHandle() && MinecraftClient.getInstance().currentScreen == null) {
         Southside.INSTANCE.getEventBus().getFromArray(new KeyboardKeyPreEvent2(n, n2, n3, n4));
         if (n3 == 1 && n != -1) {
            Southside.INSTANCE.getEventBus().getFromArray(new KeyboardKeyPreEvent(n));
         }
      }
   }
}
