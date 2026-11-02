package dev.southside.mixin;

import dev.southside.gui.menu.MenuSliderAccess;
import net.minecraft.client.gui.widget.SliderWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(SliderWidget.class)
public abstract class MenuSliderMixin implements MenuSliderAccess {
    @Shadow protected double value;
    @Override public double menuValue() { return value; }
}
