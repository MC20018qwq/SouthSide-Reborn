package dev.southside.mixin.gui;

import dev.southside.netease.NelScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(TitleScreen.class)
public abstract class MixinTitleScreen extends Screen {
    protected MixinTitleScreen(Text title) { super(title); }

    @ModifyArgs(method = "addNormalWidgets", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/widget/ButtonWidget;builder(Lnet/minecraft/text/Text;Lnet/minecraft/client/gui/widget/ButtonWidget$PressAction;)Lnet/minecraft/client/gui/widget/ButtonWidget$Builder;"))
    private void replaceRealmsWithNel(Args args) {
        Text label = args.get(0);
        if (label.getContent() instanceof TranslatableTextContent content && "menu.online".equals(content.getKey())) {
            args.set(0, Text.literal("NEL 内置进服"));
            args.set(1, (ButtonWidget.PressAction) button -> client.setScreen(new NelScreen(this)));
        }
    }
}
