package dev.southside.mixin.gui;

import dev.southside.input.TextInputManager;
import dev.southside.input.TextInputTarget;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextFieldWidget.class)
public abstract class MixinTextFieldWidget implements TextInputTarget {
    @Shadow @Final private TextRenderer textRenderer;
    @Shadow private boolean editable;
    @Shadow private int firstCharacterIndex;

    @Override
    public void commitText(String text) {
        TextFieldWidget field = (TextFieldWidget) (Object) this;
        if (field.isFocused() && field.active && field.isVisible() && editable) field.write(text);
    }

    @Inject(method = "setFocused", at = @At("TAIL"))
    private void changeInputFocus(boolean focused, CallbackInfo callback) {
        if (focused && editable) TextInputManager.INSTANCE.focus(this);
        else TextInputManager.INSTANCE.stopTextInput(this);
    }

    @Inject(method = "setEditable", at = @At("TAIL"))
    private void changeEditable(boolean editable, CallbackInfo callback) {
        if (!editable) TextInputManager.INSTANCE.stopTextInput(this);
    }

    @Inject(method = "renderWidget", at = @At("TAIL"))
    private void updateInputArea(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo callback) {
        TextFieldWidget field = (TextFieldWidget) (Object) this;
        if (!field.isFocused() || !field.active || !field.isVisible() || !editable) {
            TextInputManager.INSTANCE.stopTextInput(this);
            return;
        }
        int cursor = Math.max(firstCharacterIndex, Math.min(field.getText().length(), field.getCursor()));
        int x = field.getX() + (field.drawsBackground() ? 4 : 0)
                + Math.min(field.getInnerWidth(), textRenderer.getWidth(field.getText().substring(firstCharacterIndex, cursor)));
        int y = field.drawsBackground() ? field.getY() + (field.getHeight() - 8) / 2 : field.getY();
        TextInputManager.INSTANCE.setGuiArea(this, context, x, y, x + 1, y + textRenderer.fontHeight + 1);
    }
}
