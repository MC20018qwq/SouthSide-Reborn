package dev.southside.gui.menu;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.BlockDustParticle;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import org.joml.Quaternionfc;

/** Vanilla terrain particles with menu-local collision and lighting instead of a ClientWorld. */
final class MenuBlockParticles {
    private static final int MAX_PARTICLES = 1024;
    private static final long TICK_MS = 50;
    private final Deque<SceneParticle> particles = new ArrayDeque<>();
    private final MenuDioramaRenderer landscape;
    private final Camera camera = new Camera();
    private LoadedEntityModels loadedModels;
    private long lastUpdate;
    private long remainder;

    MenuBlockParticles(MenuDioramaRenderer landscape) {
        this.landscape = landscape;
    }

    void emit(MenuDioramaRenderer.SceneBlock block, long now) {
        update(now);
        BlockState state = block.state();
        if (state.isAir() || !state.hasBlockBreakParticles()) return;
        BlockPos pos = block.pos();
        // Same subdivision, spawn positions and velocities as ParticleManager.addBlockBreakParticles.
        block.outline().forEachBox((minX, minY, minZ, maxX, maxY, maxZ) -> {
            double sizeX = Math.min(1, maxX - minX);
            double sizeY = Math.min(1, maxY - minY);
            double sizeZ = Math.min(1, maxZ - minZ);
            int countX = Math.max(2, MathHelper.ceil(sizeX / 0.25));
            int countY = Math.max(2, MathHelper.ceil(sizeY / 0.25));
            int countZ = Math.max(2, MathHelper.ceil(sizeZ / 0.25));
            for (int x = 0; x < countX; x++) {
                for (int y = 0; y < countY; y++) {
                    for (int z = 0; z < countZ; z++) {
                        double fx = (x + 0.5) / countX;
                        double fy = (y + 0.5) / countY;
                        double fz = (z + 0.5) / countZ;
                        while (particles.size() >= MAX_PARTICLES) particles.removeFirst();
                        particles.addLast(new SceneParticle(landscape, state, pos,
                                pos.getX() + minX + fx * sizeX,
                                pos.getY() + minY + fy * sizeY,
                                pos.getZ() + minZ + fz * sizeZ,
                                fx - 0.5, fy - 0.5, fz - 0.5));
                    }
                }
            }
        });
    }

    void update(long now) {
        var models = MinecraftClient.getInstance().getLoadedEntityModels();
        if (models != loadedModels || MinecraftClient.getInstance().getOverlay() != null) {
            // Atlas sprites become invalid after a resource reload.
            clear();
            loadedModels = models;
        }
        if (lastUpdate != 0) remainder += Math.max(0, Math.min(250, now - lastUpdate));
        lastUpdate = now;
        while (remainder >= TICK_MS) {
            for (SceneParticle particle : particles) particle.tick();
            particles.removeIf(particle -> !particle.isAlive());
            remainder -= TICK_MS;
        }
    }

    void render(MatrixStack matrices, VertexConsumerProvider consumers, Quaternionfc sceneRotation) {
        if (particles.isEmpty()) return;
        camera.getRotation().set(sceneRotation).conjugate();
        VertexConsumer vertices = new SceneVertices(matrices.peek(),
                consumers.getBuffer(MenuSceneLayers.PARTICLES));
        float tickDelta = remainder / (float) TICK_MS;
        for (SceneParticle particle : particles) particle.render(vertices, camera, tickDelta);
    }

    void clear() {
        particles.clear();
        lastUpdate = 0;
        remainder = 0;
    }

    private static final class SceneParticle extends BlockDustParticle {
        private final MenuDioramaRenderer landscape;
        private boolean resting;

        SceneParticle(MenuDioramaRenderer landscape, BlockState state, BlockPos pos,
                      double x, double y, double z, double vx, double vy, double vz) {
            // Vanilla's constructor supports worldless block colors, as block entity rendering does.
            super(null, x, y, z, vx, vy, vz, state, pos);
            this.landscape = landscape;
            collidesWithWorld = false;
        }

        @Override
        public int getBrightness(float tickDelta) {
            return LightmapTextureManager.MAX_LIGHT_COORDINATE;
        }

        @Override
        public void move(double dx, double dy, double dz) {
            if (resting) return;
            Box bounds = getBoundingBox();
            List<VoxelShape> shapes = landscape.collisionShapes();
            double originalX = dx, originalY = dy, originalZ = dz;
            // Vanilla resolves Y first, then the larger horizontal displacement.
            dy = VoxelShapes.calculateMaxOffset(Direction.Axis.Y, bounds, shapes, dy);
            if (dy != 0) bounds = bounds.offset(0, dy, 0);
            boolean zFirst = Math.abs(dx) < Math.abs(dz);
            if (zFirst) {
                dz = VoxelShapes.calculateMaxOffset(Direction.Axis.Z, bounds, shapes, dz);
                if (dz != 0) bounds = bounds.offset(0, 0, dz);
            }
            dx = VoxelShapes.calculateMaxOffset(Direction.Axis.X, bounds, shapes, dx);
            if (!zFirst) {
                if (dx != 0) bounds = bounds.offset(dx, 0, 0);
                dz = VoxelShapes.calculateMaxOffset(Direction.Axis.Z, bounds, shapes, dz);
            }
            super.move(dx, dy, dz);
            resting = Math.abs(originalY) >= 1.0E-5 && Math.abs(dy) < 1.0E-5;
            onGround = originalY != dy && originalY < 0;
            if (originalX != dx) velocityX = 0;
            if (originalZ != dz) velocityZ = 0;
        }
    }

    /** Keep vanilla billboard geometry/UVs; only transform its vertices into the GUI scene. */
    private record SceneVertices(MatrixStack.Entry entry, VertexConsumer delegate) implements VertexConsumer {
        @Override
        public VertexConsumer vertex(float x, float y, float z) {
            delegate.vertex(entry, x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            delegate.color(red, green, blue, alpha);
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            delegate.texture(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            delegate.overlay(u, v);
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            delegate.light(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            delegate.normal(entry, x, y, z);
            return this;
        }
    }
}
