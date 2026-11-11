package dev.southside.mixin.gui;

import dev.southside.mixin.accessors.EditBoxLineAccessor;
import dev.southside.input.TextInputManager;
import dev.southside.input.TextInputTarget;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.EditBox;
import net.minecraft.client.gui.widget.EditBoxWidget;
import net.minecraft.client.gui.widget.ScrollableTextFieldWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EditBoxWidget.class)
public abstract class MixinEditBoxWidget extends ScrollableTextFieldWidget implements TextInputTarget {
    @Shadow @Final private EditBox editBox;
    @Shadow @Final private TextRenderer textRenderer;

    protected MixinEditBoxWidget(int x, int y, int width, int height, Text message) {
        super(x, y, width, height, message);
    }

    @Override
    public void commitText(String text) {
        if (isFocused() && active && visible) editBox.replaceSelection(text);
    }

    @Inject(method = "setFocused", at = @At("TAIL"))
    private void changeInputFocus(boolean focused, CallbackInfo callback) {
        if (focused) TextInputManager.INSTANCE.focus(this);
        else TextInputManager.INSTANCE.stopTextInput(this);
    }

    @Inject(method = "renderContents", at = @At("TAIL"))
    private void updateInputArea(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo callback) {
        if (!isFocused() || !active || !visible) {
            TextInputManager.INSTANCE.stopTextInput(this);
            return;
        }
        int lineIndex = editBox.getCurrentLineIndex();
        EditBoxLineAccessor line = (EditBoxLineAccessor) (Object) editBox.getLine(lineIndex);
        int x = getTextX() + textRenderer.getWidth(editBox.getText().substring(line.getBeginIndex(), editBox.getCursor()));
        int y = getTextY() + lineIndex * textRenderer.fontHeight;
        TextInputManager.INSTANCE.setGuiArea(this, context, x, y, x + 1, y + textRenderer.fontHeight + 1);
    }
}
