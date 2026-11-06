package dev.southside.input;

import cc.polyfrost.oneconfig.internal.config.Preferences;
import cc.polyfrost.oneconfig.gui.OneConfigGui;
import com.sun.jna.Platform;
import dev.southside.Southside;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.Window;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.joml.Vector3f;
import org.lwjgl.nanovg.NanoVG;

/**
 * Backport of 26.4 Snapshot 6's owner-based text input and caret area lifecycle.
 * GLFW still owns the window; WindowsTextInput supplies the native IME operations.
 */
public final class TextInputManager {
    public static final TextInputManager INSTANCE = new TextInputManager();
    private static final Identifier PREEDIT_BACKGROUND = Identifier.of("southside", "widget/preedit");

    private WindowsTextInput backend;
    private boolean initializationFailed;
    private boolean enabled;
    private boolean committingText;
    private TextInputTarget owner;
    private Screen screen;
    private PreeditText preedit;
    private long preeditStartedAt;
    private long frame;
    private long ownerFrame;
    private boolean password;
    private float caretLeft;
    private float caretTop;
    private float caretRight;
    private float caretBottom;
    private int areaLeft = Integer.MIN_VALUE;
    private int areaTop;
    private int areaRight;
    private int areaBottom;

    private TextInputManager() {
    }

    public void beginFrame() {
        frame++;
        MinecraftClient client = MinecraftClient.getInstance();
        boolean requested = Platform.isWindows() && Preferences.INSTANCE != null
                && Preferences.INSTANCE.imeSupport.getValue();
        if (requested && backend == null && !initializationFailed) {
            try {
                backend = new WindowsTextInput(client.getWindow().getHandle(), this);
            } catch (RuntimeException | LinkageError exception) {
                initializationFailed = true;
                Southside.LOGGER.warn("Could not initialize Windows text input; using GLFW input", exception);
            }
        }
        boolean available = requested && backend != null && backend.isAvailable();
        if (enabled != available) {
            if (!available) suspendTextInput();
            enabled = available;
            if (backend != null) {
                if (enabled) backend.manage();
                else backend.restore();
            }
        }
        if (screen != client.currentScreen) stopTextInput();
        else if (!client.isWindowFocused()) suspendTextInput();
    }

    public void endFrame() {
        if (owner != null && ownerFrame != frame) stopTextInput();
    }

    public void screenChanged() {
        if (screen != MinecraftClient.getInstance().currentScreen) stopTextInput();
    }

    public void focus(TextInputTarget target) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!enabled || client.currentScreen == null || !client.isWindowFocused()) return;
        if (owner != target || screen != client.currentScreen) {
            stopTextInput();
            owner = target;
            screen = client.currentScreen;
            password = false;
            areaLeft = Integer.MIN_VALUE;
            backend.start();
        }
        ownerFrame = frame;
    }

    public void stopTextInput(TextInputTarget target) {
        if (owner == target) stopTextInput();
    }

    public void stopTextInput() {
        TextInputTarget previous = owner;
        suspendTextInput();
        if (previous != null) previous.releaseTextInputFocus();
    }

    public void suspendTextInput() {
        owner = null;
        screen = null;
        preedit = null;
        areaLeft = Integer.MIN_VALUE;
        if (backend != null) backend.stop();
    }

    public void close() {
        stopTextInput();
        enabled = false;
        if (backend != null) backend.close();
    }

    void commit(String text) {
        MinecraftClient client = MinecraftClient.getInstance();
        TextInputTarget target = owner;
        if (enabled && target != null && screen == client.currentScreen && client.isWindowFocused()
                && !text.isEmpty()) {
            // Native events are polled on the window/render thread. Do not queue a result
            // that could arrive after focus has moved to another control or screen.
            committingText = true;
            try {
                // Match 26.4's code-point dispatch, including each editor's length limits.
                text.codePoints().takeWhile(codePoint -> owner == target && screen == client.currentScreen)
                        .forEach(codePoint -> {
                            if (screen instanceof OneConfigGui gui) {
                                // Preserve the option handlers that persist edits and refresh search.
                                gui.onCharTyped(codePoint, 0);
                            } else if (screen != null) {
                                // 走 Screen.charTyped，和 GLFW 字符事件一样派发；
                                // 直接 field.write() 会绕过创造物品栏等界面自己的 charTyped，搜索不会刷新
                                boolean handled = false;
                                for (char c : Character.toChars(codePoint)) handled |= screen.charTyped(c, 0);
                                // 界面没接住（焦点不在控件链上）时退回直接写入
                                if (!handled) target.commitText(Character.toString(codePoint));
                            } else {
                                target.commitText(Character.toString(codePoint));
                            }
                        });
            } finally {
                committingText = false;
            }
        }
    }

    public boolean isCommittingText() {
        return committingText;
    }

    void preedit(PreeditText text) {
        preedit = owner == null ? null : text;
        preeditStartedAt = Util.getMeasuringTimeMs();
    }

    public boolean commitCodePoint(int codePoint) {
        if (!enabled || owner == null || codePoint <= Character.MAX_VALUE
                || !Character.isValidCodePoint(codePoint)
                || screen != MinecraftClient.getInstance().currentScreen) return false;
        commit(Character.toString(codePoint));
        return true;
    }

    public void setGuiArea(TextInputTarget target, DrawContext context,
                           float left, float top, float right, float bottom) {
        focus(target);
        if (owner != target) return;
        Vector3f from = context.getMatrices().peek().getPositionMatrix()
                .transformPosition(new Vector3f(left, top, 0));
        Vector3f to = context.getMatrices().peek().getPositionMatrix()
                .transformPosition(new Vector3f(right, bottom, 0));
        Window window = MinecraftClient.getInstance().getWindow();
        float scale = (float) window.getScaleFactor();
        setFramebufferArea(from.x * scale, from.y * scale, to.x * scale, to.y * scale, false);
    }

    public void setNanoVgArea(TextInputTarget target, long vg,
                              float left, float top, float right, float bottom, boolean password) {
        focus(target);
        if (owner != target) return;
        float[] transform = new float[6];
        NanoVG.nvgCurrentTransform(vg, transform);
        float x1 = transform[0] * left + transform[2] * top + transform[4];
        float y1 = transform[1] * left + transform[3] * top + transform[5];
        float x2 = transform[0] * right + transform[2] * bottom + transform[4];
        float y2 = transform[1] * right + transform[3] * bottom + transform[5];
        setFramebufferArea(x1, y1, x2, y2, password);
    }

    private void setFramebufferArea(float left, float top, float right, float bottom, boolean password) {
        Window window = MinecraftClient.getInstance().getWindow();
        float scale = (float) window.getScaleFactor();
        caretLeft = Math.min(left, right) / scale;
        caretTop = Math.min(top, bottom) / scale;
        caretRight = Math.max(left, right) / scale;
        caretBottom = Math.max(top, bottom) / scale;
        this.password = password;
        if (preedit == null) updateNativeArea(caretLeft, caretTop, caretRight, caretBottom);
    }

    private void updateNativeArea(float left, float top, float right, float bottom) {
        Window window = MinecraftClient.getInstance().getWindow();
        // GUI -> framebuffer -> native client coordinates (also covers DPI scaling).
        float scaleX = (float) (window.getScaleFactor() * window.getWidth()
                / Math.max(1, window.getFramebufferWidth()));
        float scaleY = (float) (window.getScaleFactor() * window.getHeight()
                / Math.max(1, window.getFramebufferHeight()));
        int x = Math.round(left * scaleX);
        int y = Math.round(top * scaleY);
        int x2 = Math.max(x + 1, Math.round(right * scaleX));
        int y2 = Math.max(y + 1, Math.round(bottom * scaleY));
        if (x == areaLeft && y == areaTop && x2 == areaRight && y2 == areaBottom) return;
        areaLeft = x;
        areaTop = y;
        areaRight = x2;
        areaBottom = y2;
        backend.setArea(x, y, x2, y2);
    }

    public void renderPreedit(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        PreeditText composition = preedit;
        if (!enabled || composition == null || owner == null || ownerFrame != frame
                || screen != client.currentScreen) return;
        TextRenderer font = client.textRenderer;
        String text = password ? "*".repeat(composition.text().length()) : composition.text();
        int availableWidth = Math.max(1, client.getWindow().getScaledWidth() - 10);
        int textWidth = font.getWidth(text);
        int boxWidth = Math.min(availableWidth, Math.max(1, textWidth));
        int height = font.fontHeight;
        int x = Math.max(5, Math.min(Math.round(caretLeft), client.getWindow().getScaledWidth() - boxWidth - 5));
        int y = Math.round(caretBottom) + 4;
        if (y + height + 5 > client.getWindow().getScaledHeight()) {
            y = Math.round(caretTop) - 4 - height;
        }
        y = Math.max(5, y);
        int caret = font.getWidth(text.substring(0, composition.caret()));
        int offset = Math.max(0, caret - boxWidth + 1);
        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 500);
        context.drawGuiTexture(RenderLayer::getGuiTextured, PREEDIT_BACKGROUND,
                x - 5, y - 5, boxWidth + 10, height + 10);
        context.enableScissor(x, y - 1, x + boxWidth + 1, y + height + 2);
        if (composition.selectionEnd() > composition.selectionStart()) {
            int start = font.getWidth(text.substring(0, composition.selectionStart())) - offset;
            int end = font.getWidth(text.substring(0, composition.selectionEnd())) - offset;
            context.fill(x + start, y + height, x + end, y + height + 1, 0xFF000000);
        }
        context.drawText(font, text, x - offset, y, 0xFF000000, false);
        if ((Util.getMeasuringTimeMs() - preeditStartedAt) / 300 % 2 == 0) {
            context.fill(x + caret - offset, y - 1, x + caret - offset + 1, y + height, 0xFF000000);
        }
        context.disableScissor();
        context.getMatrices().pop();
        updateNativeArea(x - 5, y - 5, x + boxWidth + 5, y + height + 5);
    }
}
