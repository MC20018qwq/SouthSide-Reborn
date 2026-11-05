package dev.southside.gui.menu;

import dev.southside.world.MenuIslandWorld;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/**
 * The "join the island" call to action in the main menu's bottom-right corner.
 *
 * <p>It is painted in raw screen coordinates, outside the 440-unit page transform, but sized from
 * the page metrics so it stays exactly half the width and the full height of a menu button.
 */
final class MenuJoinButton {
    /** {@code MenuPage} lays every home button out at {@code pageWidth - 56} by 40 page units. */
    private static final float PAGE_BUTTON_WIDTH = 384.0F;
    private static final float PAGE_BUTTON_HEIGHT = 40.0F;
    private static final float PAGE_FONT_SIZE = 15.0F;
    private static final float MARGIN = 24.0F;

    private MenuJoinButton() {}

    static void render(DrawContext context, Screen screen, float mouseX, float mouseY) {
        float scale = MenuScreens.viewport(screen).scale();
        var window = MinecraftClient.getInstance().getWindow();
        float width = PAGE_BUTTON_WIDTH * 0.5F * scale;
        float height = PAGE_BUTTON_HEIGHT * scale;
        float x = window.getScaledWidth() - MARGIN - width;
        float y = window.getScaledHeight() - MARGIN - height;
        boolean joining = MenuIslandWorld.isJoining();
        boolean hovered = !joining && contains(mouseX, mouseY, x, y, width, height);
        MenuTheme.primaryButton(context, x, y, width, height, joining ? "正在进入…" : "加入空岛",
                hovered, !joining, PAGE_FONT_SIZE * scale);
    }

    static boolean click(Screen screen, double x, double y) {
        float scale = MenuScreens.viewport(screen).scale();
        var window = MinecraftClient.getInstance().getWindow();
        float width = PAGE_BUTTON_WIDTH * 0.5F * scale;
        float height = PAGE_BUTTON_HEIGHT * scale;
        float left = window.getScaledWidth() - MARGIN - width;
        float top = window.getScaledHeight() - MARGIN - height;
        if (!contains(x, y, left, top, width, height)) return false;
        // Always consume the click so it cannot fall through and break a block in the scene.
        if (!MenuIslandWorld.isJoining()) MenuIslandWorld.join(MinecraftClient.getInstance().currentScreen);
        return true;
    }

    private static boolean contains(double x, double y, float left, float top, float width, float height) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }
}
