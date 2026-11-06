package dev.southside.mixin;

import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SimpleOption.OptionSliderWidgetImpl.class)
public interface OptionSliderWidgetAccessor {
    @Invoker("applyPendingValue") void applyPendingValue();
}
