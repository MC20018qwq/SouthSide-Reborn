package dev.southside.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * White nectar droplets that fall from the menu figure and then stay on the ground.
 *
 * <p>The vanilla falling-nectar particle dies the moment it lands, so the droplets are kept here
 * instead: they fall, settle on the first collision shape below them, and remain visible for a full
 * minute before fading out.
 */
public final class MenuIslandNectarDrops {
    private static final long REST_MILLIS = 60_000L;
    private static final double FALL_STEP = 0.055;
    private static final float DROP_SIZE = 0.032F;
    private static final float SPLAT_SIZE = 0.055F;
    private static final int DROP_ALPHA = 235;
    private static final int SPLAT_ALPHA = 190;
    private static final List<Drop> DROPS = new ArrayList<>();

    static {
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
        WorldRenderEvents.AFTER_ENTITIES.register(MenuIslandNectarDrops::render);
    }

    private MenuIslandNectarDrops() {}

    public static void spawn(double x, double y, double z) {
        DROPS.add(new Drop(x, y, z));
    }

    public static void clear() {
        DROPS.clear();
    }

    private static void tick() {
        if (DROPS.isEmpty()) return;
        ClientWorld world = MinecraftClient.getInstance().world;
        long now = System.currentTimeMillis();
        Iterator<Drop> iterator = DROPS.iterator();
        while (iterator.hasNext()) {
            Drop drop = iterator.next();
            if (drop.resting) {
                if (now >= drop.expiresAt) iterator.remove();
                continue;
            }
            if (world == null) {
                iterator.remove();
                continue;
            }
            drop.y -= FALL_STEP;
            BlockPos below = BlockPos.ofFloored(drop.x, drop.y - 0.001, drop.z);
            BlockState state = world.getBlockState(below);
            VoxelShape shape = state.getCollisionShape(world, below);
            if (!shape.isEmpty()) {
                drop.y = below.getY() + shape.getMax(Direction.Axis.Y) + 0.012;
                drop.resting = true;
                drop.expiresAt = now + REST_MILLIS;
                continue;
            }
            if (drop.y < world.getBottomY() - 1.0) iterator.remove();
        }
    }

    private static void render(WorldRenderContext context) {
        if (DROPS.isEmpty()) return;
        VertexConsumerProvider consumers = context.consumers();
        if (consumers == null) return;
        Camera camera = context.camera();
        Vec3d cameraPosition = camera.getPos();
        Quaternionf rotation = camera.getRotation();
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) matrices = new MatrixStack();
        VertexConsumer quads = consumers.getBuffer(RenderLayer.getDebugQuads());
        Matrix4f current = matrices.peek().getPositionMatrix();
        boolean cameraAlreadyRemoved = Math.abs(current.m30() + cameraPosition.x) < 0.5
                && Math.abs(current.m31() + cameraPosition.y) < 0.5
                && Math.abs(current.m32() + cameraPosition.z) < 0.5;
        double offsetX = cameraAlreadyRemoved ? 0.0 : cameraPosition.x;
        double offsetY = cameraAlreadyRemoved ? 0.0 : cameraPosition.y;
        double offsetZ = cameraAlreadyRemoved ? 0.0 : cameraPosition.z;
        for (Drop drop : DROPS) {
            matrices.push();
            matrices.translate(drop.x - offsetX, drop.y - offsetY, drop.z - offsetZ);
            if (drop.resting) {
                groundSplat(quads, matrices.peek(), SPLAT_SIZE, SPLAT_ALPHA);
            } else {
                matrices.multiply(rotation);
                billboard(quads, matrices.peek(), DROP_SIZE, DROP_ALPHA);
            }
            matrices.pop();
        }
    }

    private static void billboard(VertexConsumer quads, MatrixStack.Entry entry, float size, int alpha) {
        vertex(quads, entry, -size, -size, 0.0F, alpha);
        vertex(quads, entry, size, -size, 0.0F, alpha);
        vertex(quads, entry, size, size, 0.0F, alpha);
        vertex(quads, entry, -size, size, 0.0F, alpha);
    }

    private static void groundSplat(VertexConsumer quads, MatrixStack.Entry entry, float size, int alpha) {
        vertex(quads, entry, -size, 0.0F, -size, alpha);
        vertex(quads, entry, size, 0.0F, -size, alpha);
        vertex(quads, entry, size, 0.0F, size, alpha);
        vertex(quads, entry, -size, 0.0F, size, alpha);
    }

    private static void vertex(VertexConsumer quads, MatrixStack.Entry entry, float x, float y, float z, int alpha) {
        quads.vertex(entry, x, y, z).color(255, 255, 255, alpha);
    }

    private static final class Drop {
        final double x;
        double y;
        final double z;
        boolean resting;
        long expiresAt;

        Drop(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}
