package dev.southside.mixin;

import dev.southside.util.NameProtectManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.text.OrderedText;
import net.minecraft.util.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Language.class})
public abstract class LanguageMixin {
   @Inject(
      method = {"Lnet/minecraft/util/Language;reorder(Ljava/util/List;)Ljava/util/List;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onReorderReturn(CallbackInfoReturnable<List<OrderedText>> callbackInfoReturnable) {
      List<OrderedText> orderedTexts = (List<OrderedText>)callbackInfoReturnable.getReturnValue();
      ArrayList arrayList = new ArrayList();

      for (OrderedText orderedText : orderedTexts) {
         if (orderedText != null) {
            arrayList.add(new NameProtectManager.TextReplacer(orderedText));
         } else {
            arrayList.add(null);
         }
      }

      callbackInfoReturnable.setReturnValue(arrayList);
   }
}
