package dev.southside.mixin.render;

import dev.southside.utils.text.NameProtectManager;
import net.minecraft.client.resource.language.TranslationStorage;
import net.minecraft.text.OrderedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({TranslationStorage.class})
public class MixinTranslationStorage {
   @Inject(
      method = {"Lnet/minecraft/client/resource/language/TranslationStorage;reorder(Lnet/minecraft/text/StringVisitable;)Lnet/minecraft/text/OrderedText;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onReorderReturn(CallbackInfoReturnable<OrderedText> callbackInfoReturnable) {
      OrderedText returnValue = callbackInfoReturnable.getReturnValue();
      if (returnValue != null) {
         callbackInfoReturnable.setReturnValue(new NameProtectManager.TextReplacer(returnValue));
      }
   }
}
