package dev.southside.gui.menu;

import dev.southside.world.MenuIslandWorld;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/** Secondary entry to the island, placed outside the menu's button column. */
final class MenuJoinButton {
    private MenuJoinButton() {}

    static void render(DrawContext context, Screen screen, float mouseX, float mouseY) {
        Bounds bounds = bounds(screen);
        boolean joining = MenuIslandWorld.isJoining();
        MenuTheme.secondaryButton(context, bounds.x, bounds.y, bounds.width, bounds.height,
                joining ? "正在进入…" : "加入空岛", !joining && bounds.contains(mouseX, mouseY), bounds.fontSize);
    }

    static boolean click(Screen screen, double x, double y) {
        if (!bounds(screen).contains(x, y)) return false;
        // Consume the click even while joining so it cannot break a block behind the button.
        if (!MenuIslandWorld.isJoining()) MenuIslandWorld.join(MinecraftClient.getInstance().currentScreen);
        return true;
    }

    private static Bounds bounds(Screen screen) {
        var window = MinecraftClient.getInstance().getWindow();
        var view = MenuScreens.viewport(screen);
        float scale = view.scale();
        float width = 124 * scale, height = 36 * scale;
        return new Bounds(window.getScaledWidth() - view.x() - width,
                window.getScaledHeight() - view.y() - height, width, height, 14 * scale);
    }

    private record Bounds(float x, float y, float width, float height, float fontSize) {
        boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        }
    }
}
