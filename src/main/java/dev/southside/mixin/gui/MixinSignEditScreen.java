package dev.southside.mixin.gui;

import dev.southside.input.TextInputManager;
import dev.southside.input.TextInputTarget;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
import net.minecraft.client.util.SelectionManager;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignEditScreen.class)
public abstract class MixinSignEditScreen extends Screen implements TextInputTarget {
    @Shadow @Final protected SignBlockEntity blockEntity;
    @Shadow @Final private String[] messages;
    @Shadow private int currentRow;
    @Shadow private SelectionManager selectionManager;

    protected MixinSignEditScreen(Text title) {
        super(title);
    }

    @Override
    public void commitText(String text) {
        if (selectionManager != null) selectionManager.insert(text);
    }

    @Inject(method = "renderSignText", at = @At("TAIL"))
    private void updateInputArea(DrawContext context, CallbackInfo callback) {
        if (selectionManager == null) return;
        String text = messages[currentRow];
        int cursor = Math.max(0, Math.min(text.length(), selectionManager.getSelectionStart()));
        int x = textRenderer.getWidth(text.substring(0, cursor)) - textRenderer.getWidth(text) / 2;
        int y = (currentRow - 2) * blockEntity.getTextLineHeight();
        TextInputManager.INSTANCE.setGuiArea(this, context, x, y, x + 1, y + blockEntity.getTextLineHeight());
    }
}
