package dev.southside.mixin.gui;

import dev.southside.gui.menu.MenuScreens;
import dev.southside.gui.menu.MenuTheme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DrawContext.class)
public abstract class MixinMenuDrawContext {
    @Inject(method = "setScissor", at = @At("HEAD"))
    private void menuClip(ScreenRect rectangle, CallbackInfo callback) {
        if (MenuScreens.renderingPage()) MenuTheme.setClip(rectangle);
    }
}
