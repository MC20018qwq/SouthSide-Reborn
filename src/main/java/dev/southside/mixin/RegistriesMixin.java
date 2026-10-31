package dev.southside.mixin;

import dev.southside.util.ClientSounds;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Registries.class})
public class RegistriesMixin {
   @Inject(
      method = {"Lnet/minecraft/registry/Registries;bootstrap()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/registry/Registries;init()V"
      )}
   )
   private static void onBootstrapInvoke(CallbackInfo callbackInfo) {
      Registry.register(Registries.SOUND_EVENT, ClientSounds.identifier, ClientSounds.soundEvent);
      Registry.register(Registries.SOUND_EVENT, ClientSounds.identifier2, ClientSounds.soundEvent2);
      Registry.register(Registries.SOUND_EVENT, ClientSounds.identifier3, ClientSounds.soundEvent3);
      Registry.register(Registries.SOUND_EVENT, ClientSounds.identifier4, ClientSounds.soundEvent4);
      Registry.register(Registries.SOUND_EVENT, ClientSounds.identifier5, ClientSounds.soundEvent5);
      Registry.register(Registries.SOUND_EVENT, ClientSounds.identifier6, ClientSounds.soundEvent6);
   }
}
