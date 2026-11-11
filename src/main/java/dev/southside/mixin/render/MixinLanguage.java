package dev.southside.mixin.render;

import dev.southside.utils.text.NameProtectManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.text.OrderedText;
import net.minecraft.util.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Language.class})
public abstract class MixinLanguage {
   @Inject(
      method = {"Lnet/minecraft/util/Language;reorder(Ljava/util/List;)Ljava/util/List;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onReorderReturn(CallbackInfoReturnable<List<OrderedText>> callbackInfoReturnable) {
      List<OrderedText> orderedTexts = callbackInfoReturnable.getReturnValue();
      List<OrderedText> protectedTexts = new ArrayList<>();

      for (OrderedText orderedText : orderedTexts) {
         if (orderedText != null) {
            protectedTexts.add(new NameProtectManager.TextReplacer(orderedText));
         } else {
            protectedTexts.add(null);
         }
      }

      callbackInfoReturnable.setReturnValue(protectedTexts);
   }
}
