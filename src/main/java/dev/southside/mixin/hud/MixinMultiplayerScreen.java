package dev.southside.mixin.hud;

import dev.southside.netease.NelScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiplayerScreen.class)
public abstract class MixinMultiplayerScreen extends Screen {
    protected MixinMultiplayerScreen(Text title) { super(title); }

    @Inject(method = "init", at = @At("TAIL"))
    private void addNelEntry(CallbackInfo callback) {
        addDrawableChild(ButtonWidget.builder(Text.literal("NEL 内置进服"),
                button -> client.setScreen(new NelScreen(this)))
                .dimensions(width - 114, 5, 106, 20).build());
    }
}
