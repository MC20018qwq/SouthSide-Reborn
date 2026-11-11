package dev.southside.mixin.gui;

import dev.southside.mixin.accessors.BookCursorPositionAccessor;
import dev.southside.input.TextInputManager;
import dev.southside.input.TextInputTarget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.util.SelectionManager;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BookEditScreen.class)
public abstract class MixinBookEditScreen extends Screen implements TextInputTarget {
    @Shadow private boolean signing;
    @Shadow private boolean dirty;
    @Shadow private String title;
    @Shadow @Final private SelectionManager currentPageSelectionManager;
    @Shadow @Final private SelectionManager bookTitleSelectionManager;
    @Shadow protected abstract void invalidatePageContent();
    @Shadow protected abstract void updateButtons();

    protected MixinBookEditScreen(Text title) {
        super(title);
    }

    @Override
    public void commitText(String text) {
        if (signing) {
            bookTitleSelectionManager.insert(text);
            dirty = true;
            updateButtons();
        } else {
            currentPageSelectionManager.insert(text);
            invalidatePageContent();
        }
    }

    @Inject(method = "drawCursor", at = @At("HEAD"))
    private void updatePageInputArea(DrawContext context, @Coerce Object position, boolean atEnd, CallbackInfo callback) {
        BookCursorPositionAccessor cursor = (BookCursorPositionAccessor) position;
        int x = cursor.getCursorX() + (width - 192) / 2 + 36;
        int y = cursor.getCursorY() + 32;
        TextInputManager.INSTANCE.setGuiArea(this, context, x, y, x + 1, y + textRenderer.fontHeight + 1);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void updateTitleInputArea(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo callback) {
        if (!signing) return;
        int cursor = Math.max(0, Math.min(title.length(), bookTitleSelectionManager.getSelectionStart()));
        int x = (width - 192) / 2 + 36 + (114 - textRenderer.getWidth(title + "_")) / 2
                + textRenderer.getWidth(title.substring(0, cursor));
        TextInputManager.INSTANCE.setGuiArea(this, context, x, 50, x + 1, 50 + textRenderer.fontHeight + 1);
    }
}
