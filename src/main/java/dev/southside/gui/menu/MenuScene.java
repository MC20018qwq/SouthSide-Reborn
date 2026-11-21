package dev.southside.gui.menu;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Util;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

/** Coordinates the menu's sky, miniature landscape and interactive player preview. */
public final class MenuScene {
    public static final MenuScene INSTANCE = new MenuScene();
    private static final Vector3f SUN_LIGHT = new Vector3f(0.55F, -0.85F, 0.8F).normalize();
    private static final Vector3f SKY_LIGHT = new Vector3f(-0.7F, 0.15F, -0.8F).normalize();
    private static final float MAX_UNIT_HEIGHT = 0.074F;
    private static final float MAX_UNIT_WIDTH = 0.050F;
    private static final Quaternionf SCENE_ROTATION = RotationAxis.POSITIVE_X.rotationDegrees(12)
            .mul(RotationAxis.POSITIVE_Y.rotationDegrees(-25));

    private final MenuSkyRenderer sky = new MenuSkyRenderer();
    private final MenuDioramaRenderer landscape = new MenuDioramaRenderer();
    private final MenuBlockParticles blockParticles = new MenuBlockParticles(landscape);
    private final MenuPlayerPreview player = new MenuPlayerPreview();
    private final Matrix4f inverseScene = new Matrix4f();
    private final long epoch = Util.getMeasuringTimeMs();
    private long lastFrame;
    private boolean sceneValid;
    private boolean blockPointerCaptured;

    private MenuScene() {}

    public void render(DrawContext context, float mouseX, float mouseY, boolean pointerInScene) {
        sceneValid = false;
        var window = MinecraftClient.getInstance().getWindow();
        int width = window.getScaledWidth();
        int height = window.getScaledHeight();
        if (width <= 0 || height <= 0) {
            player.releasePointer();
            blockPointerCaptured = false;
            blockParticles.clear();
            return;
        }
        long now = Util.getMeasuringTimeMs();
        float time = (now - epoch) / 1000F;
        float dt = lastFrame == 0 ? 0 : Math.min(0.05F, (now - lastFrame) / 1000F);
        lastFrame = now;

        player.update(mouseX, mouseY, true, now, dt);
        blockParticles.update(now);
        context.draw();
        sky.render(context, width, height, time);
        // Fit both the oak canopy and the island's tapered underside beside the page.
        float unit = Math.min(height * MAX_UNIT_HEIGHT, width * MAX_UNIT_WIDTH);
        renderDiorama(context, width, height, time, now, unit, mouseX, mouseY, pointerInScene);
        player.renderEffects(context, now);
    }

    private void renderDiorama(DrawContext context, int width, int height, float time, long now, float unit,
                               float mouseX, float mouseY, boolean pointerInScene) {
        context.draw();
        float[] color = RenderSystem.getShaderColor();
        float red = color[0], green = color[1], blue = color[2], alpha = color[3];
        boolean depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean depthWrite = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        int depthFunction = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
        boolean culling = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean blending = GL11.glIsEnabled(GL11.GL_BLEND);
        int sourceRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
        int destinationRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        int sourceAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
        int destinationAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        // Start from a fresh, uniform scene transform; page/UI transforms must never deform blocks.
        MatrixStack matrices = new MatrixStack();
        try {
            // Clear after the backdrop, with depth writes enabled (glClear honors the write mask).
            RenderSystem.depthMask(true);
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShaderLights(SUN_LIGHT, SKY_LIGHT);
            matrices.translate(width * 0.75F, height * 0.60F, 120);
            matrices.scale(unit, -unit, unit);
            matrices.multiply(SCENE_ROTATION);
            inverseScene.set(matrices.peek().getPositionMatrix()).invert();
            sceneValid = inverseScene.isFinite();
            context.draw(consumers -> {
                landscape.render(matrices, consumers);
                player.render(matrices, consumers, time, now, unit);
            });
            context.draw(consumers -> landscape.renderShadows(matrices, consumers, player.visibility()));
            MenuDioramaRenderer.Hit selected = pointerInScene ? pickBlock(mouseX, mouseY) : null;
            if (selected != null) {
                renderOutline(context, matrices, selected.block(), unit);
            }
            context.draw(consumers -> blockParticles.render(matrices, consumers, SCENE_ROTATION));
        } finally {
            DiffuseLighting.disableGuiDepthLighting();
            RenderSystem.setShaderColor(red, green, blue, alpha);
            // The scene must not occlude the page, text input or tooltips drawn afterward.
            RenderSystem.depthMask(true);
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT);
            RenderSystem.depthMask(depthWrite);
            RenderSystem.depthFunc(depthFunction);
            if (depthTest) RenderSystem.enableDepthTest();
            else RenderSystem.disableDepthTest();
            if (culling) RenderSystem.enableCull();
            else RenderSystem.disableCull();
            RenderSystem.blendFuncSeparate(sourceRgb, destinationRgb, sourceAlpha, destinationAlpha);
            if (blending) RenderSystem.enableBlend();
            else RenderSystem.disableBlend();
        }
    }

    private void renderOutline(DrawContext context, MatrixStack matrices,
                               MenuDioramaRenderer.SceneBlock block, float unit) {
        Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
        var projectionType = RenderSystem.getProjectionType();
        try {
            // Vanilla's lines shader shrinks eye-space positions by 255/256. In an orthographic
            // GUI that shifts the entire outline forward and sideways instead of just avoiding
            // z-fighting. Cancel that shrink, then use only a 0.002-block depth bias.
            RenderSystem.setProjectionMatrix(new Matrix4f(projection)
                    .translate(0, 0, unit * 0.002F).scale(256F / 255F), projectionType);
            context.draw(consumers -> landscape.renderOutline(matrices, consumers, block));
        } finally {
            RenderSystem.setProjectionMatrix(projection, projectionType);
        }
    }

    public boolean mouseClicked(double x, double y, int button) {
        if (button != 0 || !sceneValid) return false;
        MenuDioramaRenderer.Hit selected = pickBlock(x, y);
        if (selected != null && landscape.remove(selected.block())) {
            blockParticles.emit(selected.block(), Util.getMeasuringTimeMs());
            blockPointerCaptured = true;
            return true;
        }
        return player.mouseClicked(x, y, button);
    }

    private MenuDioramaRenderer.Hit pickBlock(double x, double y) {
        if (!sceneValid) return null;
        var hit = landscape.pick(MenuPointerRay.fromScreen(inverseScene, x, y));
        // A visible body part wins over a block behind it; empty space between limbs remains clickable.
        return hit != null && hit.fraction() < player.hitFraction(x, y) ? hit : null;
    }

    public boolean mouseDragged(double deltaX, double deltaY) {
        if (blockPointerCaptured) return true;
        return player.mouseDragged(deltaX, deltaY);
    }

    public boolean mouseReleased(int button) {
        if (button == 0 && blockPointerCaptured) {
            blockPointerCaptured = false;
            return true;
        }
        return player.mouseReleased(button);
    }

    public void releasePointer() {
        player.releasePointer();
        sceneValid = false;
        blockPointerCaptured = false;
        blockParticles.clear();
        // Each visit starts with a complete decorative island; no real world is ever modified.
        landscape.reset();
        lastFrame = 0;
    }
}
