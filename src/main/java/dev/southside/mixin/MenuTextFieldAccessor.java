package dev.southside.mixin;

import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TextFieldWidget.class)
public interface MenuTextFieldAccessor {
    @Accessor("selectionEnd") int menuSelectionEnd();
    @Accessor("editable") boolean menuEditable();
}
