package dev.southside.gui.menu;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Util;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Fixed-size player preview, including its animation and pointer interactions. */
public final class MenuPlayerPreview {
    private static final int LIGHT = LightmapTextureManager.MAX_LIGHT_COORDINATE;
    private static final float SEATED_LEAN = -0.16F;
    private static final float LEAN_SIN = (float) Math.sin(SEATED_LEAN);
    private static final float LEAN_COS = (float) Math.cos(SEATED_LEAN);
    private static final float RESTING_ARM_PITCH = 0.28F;
    private static final float SEATED_LEG_PITCH = -0.70F;
    private final MenuSkin skin = new MenuSkin();
    private final MenuHeadLook look = new MenuHeadLook();
    private final MenuHeartParticles hearts = new MenuHeartParticles();
    private final Matrix4f headPose = new Matrix4f();
    private final Vector3f point = new Vector3f();
    private final List<HitPart> hitParts = new ArrayList<>();
    private LoadedEntityModels loadedModels;
    private PlayerEntityModel slimModel;
    private float unit = 1;
    private float pointerX, pointerY, follow;
    private float visibility = 1;
    private long waveStarted = -10000;
    private boolean showPlayer;
    private boolean hitBoxValid;
    private boolean pointerCaptured;
    private ClickTarget pressedTarget;
    private double pointerTravel;
    private float headLeft, headTop, headRight, headBottom;
    private float groinLeft, groinTop, groinRight, groinBottom;
    private long hurtAt = -10000;

    public void update(float mouseX, float mouseY, boolean showPlayer, long now, float dt) {
        this.showPlayer = showPlayer;
        pointerX = mouseX;
        pointerY = mouseY;
        float frameTime = Float.isFinite(dt) ? MathHelper.clamp(dt, 0, 0.05F) : 0;
        follow = 1 - (float) Math.exp(-frameTime * 9);
        visibility += ((showPlayer ? 1 : 0) - visibility) * follow;
        hitBoxValid = false;
        if (!showPlayer) releasePointer();
    }

    public void render(MatrixStack matrices, VertexConsumerProvider consumers, float time, long now, float unit) {
        this.unit = Math.max(1, unit);
        hitBoxValid = false;
        hitParts.clear();
        if (visibility <= 0.005F) return;

        LoadedEntityModels models = MinecraftClient.getInstance().getLoadedEntityModels();
        if (models != loadedModels) {
            loadedModels = models;
            slimModel = new PlayerEntityModel(models.getModelPart(EntityModelLayers.PLAYER_SLIM), true);
        }
        SkinTextures textures = skin.get();
        PlayerEntityModel model = slimModel;
        model.resetTransforms();
        model.setVisible(true);
        applySeatedPose(model);
        // Let the legs hang diagonally over the edge, with only a small idle movement.
        model.leftLeg.pitch = SEATED_LEG_PITCH + (float) Math.sin(time * 1.6F) * 0.035F;
        model.rightLeg.pitch = SEATED_LEG_PITCH + (float) Math.sin(time * 1.6F + Math.PI) * 0.035F;
        model.leftLeg.yaw = -0.31415927F;
        model.rightLeg.yaw = 0.31415927F;
        model.leftLeg.roll = -0.07853982F;
        model.rightLeg.roll = 0.07853982F;
        applyWave(model.rightArm, now - waveStarted);

        matrices.push();
        try {
            matrices.translate(0.55F, 0.82F - (1 - visibility) * 0.35F, 1.10F);
            matrices.scale(visibility, -visibility, -visibility);
            headPose.set(matrices.peek().getPositionMatrix()).translate(
                    model.head.pivotX / 16F, model.head.pivotY / 16F, model.head.pivotZ / 16F);
            look.update(headPose, pointerX, pointerY, this.unit, follow);
            model.head.yaw = look.yaw();
            model.head.pitch = look.pitch();
            updateGroinHitBox(matrices.peek().getPositionMatrix());
            updateHeadHitBox(matrices, model.head);
            updatePartHitBoxes(matrices, model);
            int overlay = now - hurtAt < 450 ? OverlayTexture.getUv(0, true) : OverlayTexture.DEFAULT_UV;
            model.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(textures.texture())),
                    LIGHT, overlay, 0xFFFFFFFF);
            hitBoxValid = true;
        } finally {
            matrices.pop();
        }
    }

    public void renderEffects(DrawContext context, long now) {
        if (showPlayer && hitBoxValid) {
            hearts.render(context, now, (headLeft + headRight) * 0.5F, headTop, unit);
        }
    }

    private static void applyWave(ModelPart arm, long elapsed) {
        if (elapsed < 0 || elapsed >= 1800) return;
        float lift = smoothStep(elapsed / 300F);
        float settle = 1 - smoothStep((elapsed - 1350) / 450F);
        float weight = lift * settle;
        // Raise one hand, wave three times, then return to the supported resting pose.
        float phase = MathHelper.clamp((elapsed - 300) / 1050F, 0, 1);
        arm.pitch = MathHelper.lerp(weight, RESTING_ARM_PITCH, -2.40F);
        arm.roll += weight * (0.28F + (float) Math.sin(phase * Math.PI * 6) * 0.24F);
    }

    private static float smoothStep(float value) {
        float t = MathHelper.clamp(value, 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static void applySeatedPose(PlayerEntityModel model) {
        // Lean around the hips, keeping the seat and legs anchored to the island edge.
        leanUpperPart(model.body);
        leanUpperPart(model.head);
        leanUpperPart(model.leftArm);
        leanUpperPart(model.rightArm);
        model.body.pitch = SEATED_LEAN;
        model.leftArm.roll = -0.08F;
        model.rightArm.roll = 0.08F;
        model.leftArm.pitch = RESTING_ARM_PITCH;
        model.rightArm.pitch = RESTING_ARM_PITCH;
    }

    private static void leanUpperPart(ModelPart part) {
        float relativeY = part.pivotY - 12;
        float z = part.pivotZ;
        part.pivotY = 12 + relativeY * LEAN_COS - z * LEAN_SIN;
        part.pivotZ = relativeY * LEAN_SIN + z * LEAN_COS;
    }

    public float visibility() {
        return visibility;
    }

    private void updateGroinHitBox(Matrix4f pose) {
        groinLeft = groinTop = Float.POSITIVE_INFINITY;
        groinRight = groinBottom = Float.NEGATIVE_INFINITY;
        for (int x = -1; x <= 1; x += 2) {
            for (int y = -1; y <= 1; y += 2) {
                for (int z = -1; z <= 1; z += 2) {
                    pose.transformPosition(point.set(x * 0.22F, y > 0 ? 0.94F : 0.63F, z * 0.15F));
                    groinLeft = Math.min(groinLeft, point.x);
                    groinRight = Math.max(groinRight, point.x);
                    groinTop = Math.min(groinTop, point.y);
                    groinBottom = Math.max(groinBottom, point.y);
                }
            }
        }
    }

    private void updateHeadHitBox(MatrixStack matrices, ModelPart head) {
        headLeft = headTop = Float.POSITIVE_INFINITY;
        headRight = headBottom = Float.NEGATIVE_INFINITY;
        matrices.push();
        try {
            // Use the rendered head transform, including pointer tracking and the hat layer.
            head.rotate(matrices);
            Matrix4f pose = matrices.peek().getPositionMatrix();
            for (int x = -1; x <= 1; x += 2) {
                for (int y = -1; y <= 1; y += 2) {
                    for (int z = -1; z <= 1; z += 2) {
                        pose.transformPosition(point.set(x * 4.5F / 16F,
                                (y > 0 ? 0.5F : -8.5F) / 16F, z * 4.5F / 16F));
                        headLeft = Math.min(headLeft, point.x);
                        headRight = Math.max(headRight, point.x);
                        headTop = Math.min(headTop, point.y);
                        headBottom = Math.max(headBottom, point.y);
                    }
                }
            }
        } finally {
            matrices.pop();
        }
    }

    private void updatePartHitBoxes(MatrixStack matrices, PlayerEntityModel model) {
        model.getRootPart().forEachCuboid(matrices, (entry, path, index, cuboid) -> {
            float minX = Float.POSITIVE_INFINITY, minY = minX, minZ = minX;
            float maxX = Float.NEGATIVE_INFINITY, maxY = maxX, maxZ = maxX;
            // Actual vertices include the skin's jacket, sleeves and hat dilation.
            for (var side : cuboid.sides) {
                for (var vertex : side.vertices()) {
                    Vector3f position = vertex.pos();
                    minX = Math.min(minX, position.x);
                    minY = Math.min(minY, position.y);
                    minZ = Math.min(minZ, position.z);
                    maxX = Math.max(maxX, position.x);
                    maxY = Math.max(maxY, position.y);
                    maxZ = Math.max(maxZ, position.z);
                }
            }
            if (!Float.isFinite(minX)) return;
            Matrix4f inverse = new Matrix4f(entry.getPositionMatrix()).invert();
            if (!inverse.isFinite()) return;
            hitParts.add(new HitPart(inverse,
                    new Box(minX / 16F, minY / 16F, minZ / 16F, maxX / 16F, maxY / 16F, maxZ / 16F),
                    path.equals("/head") || path.startsWith("/head/")));
        });
    }

    double hitFraction(double x, double y) {
        PlayerHit hit = pick(x, y);
        return hit == null ? Double.POSITIVE_INFINITY : hit.fraction;
    }

    private PlayerHit pick(double x, double y) {
        if (!canInteract()) return null;
        PlayerHit closest = null;
        for (HitPart part : hitParts) {
            MenuPointerRay ray = MenuPointerRay.fromScreen(part.inverse, x, y);
            if (ray == null) continue;
            var intersection = part.bounds.raycast(ray.start(), ray.end());
            if (intersection.isEmpty()) continue;
            double fraction = ray.fraction(intersection.get());
            if (closest != null && fraction >= closest.fraction) continue;
            ClickTarget target = part.head ? ClickTarget.HEAD : ClickTarget.BODY;
            if (!part.head && x >= groinLeft && x <= groinRight && y >= groinTop && y <= groinBottom) {
                target = ClickTarget.GROIN;
            }
            closest = new PlayerHit(fraction, target);
        }
        return closest;
    }

    public boolean mouseClicked(double x, double y, int button) {
        if (button != 0) return false;
        PlayerHit hit = pick(x, y);
        if (hit == null) return false;
        pointerCaptured = true;
        pointerTravel = 0;
        // Capture the target at press time so head tracking cannot change it during the click.
        pressedTarget = hit.target;
        return true;
    }

    public boolean mouseDragged(double deltaX, double deltaY) {
        if (!pointerCaptured) return false;
        // Movement only distinguishes a drag from a click; the preview never rotates.
        pointerTravel += Math.abs(deltaX) + Math.abs(deltaY);
        return true;
    }

    public boolean mouseReleased(int button) {
        if (!pointerCaptured || button != 0) return false;
        pointerCaptured = false;
        if (!canInteract()) return true;
        if (pointerTravel < 4) {
            long now = Util.getMeasuringTimeMs();
            switch (pressedTarget) {
                case HEAD -> hearts.emit(now);
                case GROIN -> {
                    hurtAt = now;
                    waveStarted = -10000;
                }
                case BODY -> waveStarted = now;
            }
        }
        return true;
    }

    public void releasePointer() {
        pointerCaptured = false;
        pressedTarget = null;
        hitBoxValid = false;
        hitParts.clear();
        waveStarted = -10000;
        hearts.clear();
    }

    private boolean canInteract() {
        return showPlayer && hitBoxValid && visibility >= 0.8F;
    }

    private enum ClickTarget { HEAD, BODY, GROIN }

    private record HitPart(Matrix4f inverse, Box bounds, boolean head) {}
    private record PlayerHit(double fraction, ClickTarget target) {}
}
