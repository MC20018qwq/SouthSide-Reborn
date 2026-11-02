package dev.southside.gui.menu;

import cc.polyfrost.oneconfig.internal.assets.Colors;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import dev.southside.input.TextInputManager;
import dev.southside.input.TextInputTarget;
import dev.southside.mixin.MenuTextFieldAccessor;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.Util;
import org.lwjgl.nanovg.NanoVG;

/** Text and caret use the same NanoVG advances for painting, selection and mouse input. */
final class MenuTextField {
    private float[] advances = {0};
    private String measuredText;
    private float offset;

    void draw(DrawContext context, TextFieldWidget field) {
        MenuTheme.queue(context, vg -> {
            var renderer = NanoVGHelper.INSTANCE;
            String text = field.getText();
            if (!text.equals(measuredText)) {
                measuredText = text;
                advances = new float[text.length() + 1];
                for (int end = 0; end < text.length();) {
                    int next = text.offsetByCodePoints(end, 1);
                    float advance = renderer.getTextWidth(vg, text.substring(0, next), 13, Fonts.WQY);
                    for (int i = end + 1; i <= next; i++) advances[i] = advance;
                    end = next;
                }
            }
            int cursor = Math.min(field.getCursor(), text.length());
            int selected = Math.min(((MenuTextFieldAccessor) field).menuSelectionEnd(), text.length());
            float innerWidth = field.getWidth() - 20;
            if (advances[cursor] - offset > innerWidth) offset = advances[cursor] - innerWidth;
            if (advances[cursor] < offset) offset = advances[cursor];
            offset = Math.max(0, Math.min(offset, Math.max(0, advances[text.length()] - innerWidth)));
            float x = field.getX(), y = field.getY(), height = field.getHeight();
            renderer.drawRoundedRect(vg, x, y, field.getWidth(), height, Colors.GRAY_800_95, 7);
            if (field.isFocused()) renderer.drawHollowRoundRect(vg, x, y, field.getWidth(), height, Colors.PRIMARY_500, 7, 1);
            NanoVG.nvgIntersectScissor(vg, x + 8, y + 2, field.getWidth() - 16, height - 4);
            float start = x + 10 - offset;
            if (field.isFocused() && cursor != selected) {
                renderer.drawRect(vg, start + Math.min(advances[cursor], advances[selected]), y + 7,
                        Math.abs(advances[cursor] - advances[selected]), height - 14, Colors.PRIMARY_600);
            }
            renderer.drawText(vg, text, start, y + height / 2, Colors.WHITE_90, 13, Fonts.WQY);
            if (field.isFocused() && ((MenuTextFieldAccessor) field).menuEditable()) {
                float caret = start + advances[cursor];
                if (Util.getMeasuringTimeMs() / 500 % 2 == 0) renderer.drawRect(vg, caret, y + 8, 1, height - 16, Colors.WHITE);
                // This canvas is in scaled GUI coordinates, unlike OneConfig's framebuffer canvas.
                TextInputManager.INSTANCE.setGuiArea((TextInputTarget) field, context, caret, y + 6, caret + 1, y + height - 6);
            }
        });
    }

    void click(TextFieldWidget field, double mouseX, boolean selecting) {
        double x = mouseX - field.getX() - 10 + offset;
        int cursor = 0;
        String text = field.getText();
        while (cursor < text.length()) {
            int next = text.offsetByCodePoints(cursor, 1);
            if (next >= advances.length || x < (advances[cursor] + advances[next]) * 0.5) break;
            cursor = next;
        }
        field.setCursor(cursor, selecting || Screen.hasShiftDown());
    }
}
