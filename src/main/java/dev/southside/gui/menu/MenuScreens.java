package dev.southside.gui.menu;

import dev.southside.Southside;
import dev.southside.gui.SouthsideMenuScreen;
import dev.southside.input.TextInputManager;
import dev.southside.module.impl.client.ClientSettings;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;

/** Custom rendering and input apply only to Southside's main menu. */
public final class MenuScreens {
    private static final int PAGE_WIDTH = 440;
    private static final Map<Screen, PageState> PAGES = new WeakHashMap<>();
    private static boolean renderingPage;

    private MenuScreens() {
    }

    public static ClientSettings settings() {
        if (Southside.INSTANCE == null || Southside.INSTANCE.getModuleManager() == null) return null;
        return Southside.INSTANCE.getModuleManager().getModuleByClass(ClientSettings.class);
    }

    public static boolean enabled() {
        ClientSettings settings = settings();
        return settings != null && settings.customMainMenu.getValue();
    }

    public static boolean applies(Screen screen) {
        return screen instanceof SouthsideMenuScreen
                && MinecraftClient.getInstance().world == null && enabled();
    }

    public static Screen route(Screen previous, Screen next) {
        if (MinecraftClient.getInstance().world != null) return next;
        if ((next == null || next instanceof TitleScreen) && enabled()) next = new SouthsideMenuScreen();
        else if (next instanceof SouthsideMenuScreen && !enabled()) next = new TitleScreen();
        if (previous instanceof SouthsideMenuScreen || next instanceof SouthsideMenuScreen) {
            MenuScene.INSTANCE.releasePointer();
        }
        if (applies(next)) {
            PAGES.put(next, new PageState());
            page(next).shown();
        }
        return next;
    }

    public static boolean renderingPage() {
        return renderingPage;
    }

    public static MenuPage page(Screen screen) { return ((MenuPageHost) screen).menuPage(); }

    public static int pageWidth(Screen screen, int original) {
        return applies(screen) ? PAGE_WIDTH : original;
    }

    public static int pageHeight(Screen screen, int original) {
        return applies(screen) ? calculateViewport(screen).pageHeight() : original;
    }

    public static Viewport viewport(Screen screen) {
        PageState state = PAGES.get(screen);
        return state != null && state.view != null ? state.view : calculateViewport(screen);
    }

    private static Viewport calculateViewport(Screen screen) {
        var window = MinecraftClient.getInstance().getWindow();
        float margin = Math.max(8, Math.min(24, window.getScaledHeight() * 0.055F));
        float width = Math.min(window.getScaledWidth() * 0.48F, window.getScaledHeight() * 1.22F);
        width = Math.max(120, Math.min(width, window.getScaledWidth() - margin * 2));
        float height = Math.max(80, window.getScaledHeight() - margin * 2);
        float scale = width / PAGE_WIDTH;
        return new Viewport(margin, margin, width, height, scale, Math.round(height / scale));
    }

    public static void render(Screen screen, DrawContext context, int mouseX, int mouseY,
                              float delta) {
        PageState state = PAGES.computeIfAbsent(screen, ignored -> new PageState());
        var client = MinecraftClient.getInstance();
        var window = client.getWindow();
        double pointerX = scalePointer(client.mouse.getX(), window.getWidth(), window.getScaledWidth());
        double pointerY = scalePointer(client.mouse.getY(), window.getHeight(), window.getScaledHeight());
        // Input uses the transform of the last displayed frame, including during slide animations.
        Viewport view = state.view = calculateViewport(screen);
        MenuScene.INSTANCE.render(context, (float) pointerX, (float) pointerY, !view.contains(pointerX, pointerY));
        MenuTheme.beginPage();
        context.getMatrices().push();
        context.getMatrices().translate(view.x, view.y, 0);
        context.getMatrices().scale(view.scale, view.scale, 1);
        boolean previous = renderingPage;
        renderingPage = true;
        context.enableScissor(0, 0, PAGE_WIDTH, view.pageHeight);
        try {
            page(screen).draw(context, (int) Math.floor(view.mouseX(pointerX)), (int) Math.floor(view.mouseY(pointerY)));
            MenuTheme.flush(context);
            context.draw();
        } finally {
            renderingPage = previous;
            context.disableScissor();
            context.getMatrices().pop();
        }
        if (screen instanceof SouthsideMenuScreen) {
            // The page's scissor is captured by MenuDrawContextMixin and stays behind after the page
            // has been drawn; the corner button lives outside that clip.
            MenuTheme.setClip(null);
            MenuJoinButton.render(context, screen, (float) pointerX, (float) pointerY);
            MenuTheme.flush(context);
        }
        TextInputManager.INSTANCE.renderPreedit(context);
    }

    private static double scalePointer(double position, int windowSize, int guiSize) {
        // GLFW can report a zero-sized window while Minecraft retains its previous GUI dimensions.
        if (windowSize <= 0 || !Double.isFinite(position)) return guiSize * 0.5;
        double scaled = position / windowSize * guiSize;
        return Double.isFinite(scaled) && Float.isFinite((float) scaled) ? scaled : guiSize * 0.5;
    }

    public static boolean clickScene(Screen screen, double x, double y, int button) {
        screen.blur();
        TextInputManager.INSTANCE.stopTextInput();
        // The main menu's join button lives inside the scene area, not inside the page.
        if (button == 0 && screen instanceof SouthsideMenuScreen && MenuJoinButton.click(screen, x, y)) return true;
        return MenuScene.INSTANCE.mouseClicked(x, y, button);
    }

    public record Viewport(float x, float y, float width, float height, float scale, int pageHeight) {
        public double mouseX(double screenX) { return (screenX - x) / scale; }
        public double mouseY(double screenY) { return (screenY - y) / scale; }
        public boolean contains(double screenX, double screenY) {
            return screenX >= x && screenX < x + width && screenY >= y && screenY < y + height;
        }
    }

    private static final class PageState {
        private Viewport view;
    }
}
