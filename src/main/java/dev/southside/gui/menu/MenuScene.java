package dev.southside.gui.menu;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Util;
import net.minecraft.util.math.RotationAxis;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

/** Coordinates the menu's sky, miniature landscape and interactive player preview. */
public final class MenuScene {
    public static final MenuScene INSTANCE = new MenuScene();
    private static final Vector3f SUN_LIGHT = new Vector3f(0.55F, -0.85F, 0.8F).normalize();
    private static final Vector3f SKY_LIGHT = new Vector3f(-0.7F, 0.15F, -0.8F).normalize();
    private static final float MAX_UNIT_HEIGHT = 0.083F;
    private static final float MAX_UNIT_WIDTH = 0.056F;

    private final MenuSkyRenderer sky = new MenuSkyRenderer();
    private final MenuDioramaRenderer landscape = new MenuDioramaRenderer();
    private final MenuPlayerPreview player = new MenuPlayerPreview();
    private final long epoch = Util.getMeasuringTimeMs();
    private long lastFrame;

    private MenuScene() {}

    public void render(DrawContext context, float mouseX, float mouseY) {
        var window = MinecraftClient.getInstance().getWindow();
        int width = window.getScaledWidth();
        int height = window.getScaledHeight();
        if (width <= 0 || height <= 0) {
            player.releasePointer();
            return;
        }
        long now = Util.getMeasuringTimeMs();
        float time = (now - epoch) / 1000F;
        float dt = lastFrame == 0 ? 0 : Math.min(0.05F, (now - lastFrame) / 1000F);
        lastFrame = now;

        player.update(mouseX, mouseY, true, now, dt);
        context.draw();
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT);
        sky.render(context, width, height, time);
        // Fit both the oak canopy and the island's tapered underside beside the page.
        float unit = Math.min(height * MAX_UNIT_HEIGHT, width * MAX_UNIT_WIDTH);
        renderDiorama(context, width, height, time, now, unit);
        player.renderEffects(context, now);
    }

    private void renderDiorama(DrawContext context, int width, int height, float time, long now, float unit) {
        context.draw();
        float[] color = RenderSystem.getShaderColor();
        float red = color[0], green = color[1], blue = color[2], alpha = color[3];
        MatrixStack matrices = context.getMatrices();
        matrices.push();
        try {
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShaderLights(SUN_LIGHT, SKY_LIGHT);
            matrices.translate(width * 0.75F, height * 0.60F, 120);
            matrices.scale(unit, -unit, unit);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(12));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-25));
            context.draw(consumers -> {
                landscape.render(matrices, consumers);
                player.render(matrices, consumers, time, now, unit);
            });
            context.draw(consumers -> landscape.renderShadows(matrices, consumers, player.visibility()));
        } finally {
            matrices.pop();
            DiffuseLighting.disableGuiDepthLighting();
            RenderSystem.setShaderColor(red, green, blue, alpha);
            // The scene must not occlude the page, text input or tooltips drawn afterward.
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT);
        }
    }

    public boolean mouseClicked(double x, double y, int button) {
        return player.mouseClicked(x, y, button);
    }

    public boolean mouseDragged(double deltaX, double deltaY) {
        return player.mouseDragged(deltaX, deltaY);
    }

    public boolean mouseReleased(int button) {
        return player.mouseReleased(button);
    }

    public void releasePointer() {
        player.releasePointer();
    }
}
