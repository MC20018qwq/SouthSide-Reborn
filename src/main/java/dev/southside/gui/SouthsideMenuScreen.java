package dev.southside.gui;

import dev.southside.utils.compat.IasAccountScreenFactory;
import dev.southside.netease.NelScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerWarningScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class SouthsideMenuScreen extends Screen {
    private int contentTop;

    public SouthsideMenuScreen() {
        super(Text.literal("Southside"));
    }

    @Override
    protected void init() {
        contentTop = Math.max(20, (height - 325) / 2);
        int y = contentTop + 66;
        int x = 34;
        int buttonWidth = width - x * 2;
        addDrawableChild(ButtonWidget.builder(Text.translatable("menu.singleplayer"),
                button -> client.setScreen(new SelectWorldScreen(this))).dimensions(x, y, buttonWidth, 32).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("menu.multiplayer"), button -> client.setScreen(
                client.options.skipMultiplayerWarning ? new MultiplayerScreen(this) : new MultiplayerWarningScreen(this)))
                .dimensions(x, y + 40, buttonWidth, 32).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("NEL 内置进服"),
                button -> client.setScreen(new NelScreen(this)))
                .dimensions(x, y + 80, buttonWidth, 32).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("menu.options"),
                button -> client.setScreen(new OptionsScreen(this, client.options)))
                .dimensions(x, y + 120, buttonWidth, 32).build());
        int quitY = y + 160;
        if (FabricLoader.getInstance().isModLoaded("ias")) {
            addDrawableChild(ButtonWidget.builder(Text.literal("账号管理"),
                    button -> client.setScreen(IasAccountScreenFactory.createAccountScreen(this)))
                    .dimensions(x, quitY, buttonWidth, 32).build());
            quitY += 40;
        }
        addDrawableChild(ButtonWidget.builder(Text.translatable("menu.quit"), button -> client.scheduleStop())
                .dimensions(x, quitY, buttonWidth, 32).build());
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
