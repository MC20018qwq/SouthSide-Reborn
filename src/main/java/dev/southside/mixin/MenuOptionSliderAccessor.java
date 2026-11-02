package dev.southside.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "net.minecraft.client.option.SimpleOption$OptionSliderWidgetImpl")
public interface MenuOptionSliderAccessor {
    @Invoker("applyPendingValue") void menuApplyPendingValue();
}
