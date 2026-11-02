package dev.southside.mixin;

import dev.southside.gui.menu.MenuScreens;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class MenuOptionsScreenMixin extends Screen {
    protected MenuOptionsScreenMixin(Text title) { super(title); }

    @Inject(method = "init", at = @At("TAIL"))
    private void addMenuSwitch(CallbackInfo callback) {
        if (client.world != null || MenuScreens.settings() == null) return;
        addDrawableChild(ButtonWidget.builder(Text.literal("南方菜单：" + (MenuScreens.enabled() ? "开" : "关")), button -> {
            var settings = MenuScreens.settings();
            if (settings == null) return;
            settings.customMainMenu.setValue(!settings.customMainMenu.getValue());
            client.setScreen(this);
            clearAndInit();
        }).dimensions(width - 94, 5, 88, 18).build());
    }
}
