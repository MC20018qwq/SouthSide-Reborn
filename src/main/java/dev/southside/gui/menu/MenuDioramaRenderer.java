package dev.southside.gui.menu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.EmptyBlockView;

/** Breakable menu scenery, independent of client worlds and server state. */
final class MenuDioramaRenderer {
    private static final int LIGHT = LightmapTextureManager.MAX_LIGHT_COORDINATE;
    private static final int SHADOW_SEGMENTS = 32;
    private static final int TREE_ROOT_X = -2;
    private static final int TREE_ROOT_Z = -1;
    private static final long TREE_SEED = 2L;
    private static final Direction[] FACES = Direction.values();
    private static final BlockPos TREE_ROOT = new BlockPos(TREE_ROOT_X, 0, TREE_ROOT_Z);
    private static final float[] SHADOW_X = new float[SHADOW_SEGMENTS + 1];
    private static final float[] SHADOW_Z = new float[SHADOW_SEGMENTS + 1];
    private final List<SceneBlock> initialIsland = createIsland();
    private final List<SceneBlock> initialTree = createTree();
    private final List<SceneBlock> island = new ArrayList<>();
    private final List<SceneBlock> tree = new ArrayList<>();
    private final List<VoxelShape> collisions = new ArrayList<>();
    private final Map<BlockPos, SceneBlock> blocksByPos = new HashMap<>();
    private final Random modelRandom = Random.create();

    static {
        for (int i = 0; i <= SHADOW_SEGMENTS; i++) {
            double angle = i * Math.PI * 2 / SHADOW_SEGMENTS;
            SHADOW_X[i] = (float) Math.cos(angle);
            SHADOW_Z[i] = (float) Math.sin(angle);
        }
    }

    MenuDioramaRenderer() {
        reset();
    }

    void reset() {
        island.clear();
        island.addAll(initialIsland);
        tree.clear();
        tree.addAll(initialTree);
        rebuildSceneIndex();
    }

    Hit pick(MenuPointerRay ray) {
        if (ray == null) return null;
        Hit closest = pick(island, ray, null);
        return pick(tree, ray, closest);
    }

    private static Hit pick(List<SceneBlock> blocks, MenuPointerRay ray, Hit closest) {
        for (SceneBlock block : blocks) {
            var hit = block.outline.raycast(ray.start(), ray.end(), block.pos);
            if (hit == null) continue;
            double fraction = ray.fraction(hit.getPos());
            if (closest == null || fraction < closest.fraction) closest = new Hit(block, fraction);
        }
        return closest;
    }

    boolean remove(SceneBlock block) {
        if (!island.remove(block) && !tree.remove(block)) return false;
        rebuildSceneIndex();
        return true;
    }

    List<VoxelShape> collisionShapes() {
        return collisions;
    }

    private void rebuildSceneIndex() {
        collisions.clear();
        blocksByPos.clear();
        for (SceneBlock block : island) indexBlock(block);
        for (SceneBlock block : tree) indexBlock(block);
    }

    private void indexBlock(SceneBlock block) {
        blocksByPos.put(block.pos, block);
        VoxelShape shape = block.state.getCollisionShape(EmptyBlockView.INSTANCE, block.pos);
        if (!shape.isEmpty()) collisions.add(shape.offset(block.pos.getX(), block.pos.getY(), block.pos.getZ()));
    }

    void renderOutline(MatrixStack matrices, VertexConsumerProvider consumers, SceneBlock block) {
        VertexRendering.drawOutline(matrices, consumers.getBuffer(MenuSceneLayers.OUTLINE), block.outline,
                block.pos.getX(), block.pos.getY(), block.pos.getZ(), 0x66000000);
    }

    public void render(MatrixStack matrices, VertexConsumerProvider consumers) {
        for (SceneBlock block : island) drawBlock(matrices, consumers, block);
        for (SceneBlock block : tree) drawBlock(matrices, consumers, block);
    }

    public void renderShadows(MatrixStack matrices, VertexConsumerProvider consumers, float playerVisibility) {
        if (blocksByPos.containsKey(TREE_ROOT)
                && supportsShadow(TREE_ROOT_X + 0.5F, TREE_ROOT_Z + 0.5F, 1.3F, 0.65F)) {
            drawShadow(matrices, consumers, TREE_ROOT_X + 0.5F, TREE_ROOT_Z + 0.5F, 1.3F, 0.65F, 65);
        }
        if (playerVisibility > 0.005F && supportsShadow(0.55F, 0.76F, 0.48F, 0.25F)) {
            drawShadow(matrices, consumers, 0.55F, 0.76F, 0.48F, 0.25F, (int) (50 * playerVisibility));
        }
    }

    private boolean supportsShadow(float x, float z, float radiusX, float radiusZ) {
        // Do not leave a floating shadow over a hole the user has opened in the island.
        for (int bx = (int) Math.floor(x - radiusX); bx <= (int) Math.floor(x + radiusX); bx++) {
            for (int bz = (int) Math.floor(z - radiusZ); bz <= (int) Math.floor(Math.min(0.99F, z + radiusZ)); bz++) {
                BlockPos support = new BlockPos(bx, -1, bz);
                if (!blocksByPos.containsKey(support)) return false;
            }
        }
        return true;
    }

    private static List<SceneBlock> createIsland() {
        List<SceneBlock> blocks = new ArrayList<>(72);
        BlockState grass = Blocks.GRASS_BLOCK.getDefaultState();
        BlockState dirt = Blocks.DIRT.getDefaultState();
        BlockState stone = Blocks.STONE.getDefaultState();

        // An uneven grass outline, with a clear front edge for the seated player.
        addIslandRow(blocks, grass, -1, -4, -2, 0);
        addIslandRow(blocks, grass, -1, -3, -3, 1);
        addIslandRow(blocks, grass, -1, -2, -4, 2);
        addIslandRow(blocks, grass, -1, -1, -4, 3);
        addIslandRow(blocks, grass, -1, 0, -3, 2);
        addIslandRow(blocks, grass, -1, 1, -2, -1);

        // Each lower layer lies beneath the one above, forming a connected floating island.
        addIslandRow(blocks, dirt, -2, -3, -2, 0);
        addIslandRow(blocks, dirt, -2, -2, -3, 1);
        addIslandRow(blocks, dirt, -2, -1, -3, 2);
        addIslandRow(blocks, dirt, -2, 0, -2, 1);
        addIslandRow(blocks, stone, -3, -2, -2, 0);
        addIslandRow(blocks, stone, -3, -1, -2, 1);
        addIslandRow(blocks, stone, -3, 0, -1, 0);
        addIslandRow(blocks, stone, -4, -2, -1, -1);
        addIslandRow(blocks, stone, -4, -1, -1, 0);

        blocks.add(new SceneBlock(Blocks.POPPY.getDefaultState(), -1, 0, 0));
        blocks.add(new SceneBlock(Blocks.DANDELION.getDefaultState(), 2, 0, -1));
        blocks.add(new SceneBlock(Blocks.AZURE_BLUET.getDefaultState(), -3, 0, -2));
        blocks.add(new SceneBlock(Blocks.SHORT_GRASS.getDefaultState(), 1, 0, -2));
        blocks.add(new SceneBlock(Blocks.SHORT_GRASS.getDefaultState(), 0, 0, -3));
        blocks.add(new SceneBlock(Blocks.SHORT_GRASS.getDefaultState(), -3, 0, -1));
        return List.copyOf(blocks);
    }

    private static void addIslandRow(List<SceneBlock> blocks, BlockState state, int y, int z, int minX, int maxX) {
        for (int x = minX; x <= maxX; x++) blocks.add(new SceneBlock(state, x, y, z));
    }

    private static List<SceneBlock> createTree() {
        // Minecraft 1.21.4's ordinary oak: StraightTrunkPlacer(4, 2, 0) and
        // BlobFoliagePlacer(radius=2, offset=0, height=3), sampled once without a world.
        Random random = Random.create(TREE_SEED);
        // Keep the bound-one draw: vanilla consumes it before sampling foliage corners.
        int trunkHeight = 4 + random.nextInt(3) + random.nextInt(1);
        BlockState log = Blocks.OAK_LOG.getDefaultState();
        BlockState leaves = Blocks.OAK_LEAVES.getDefaultState();
        List<SceneBlock> blocks = new ArrayList<>(64);
        for (int y = 0; y < trunkHeight; y++) {
            blocks.add(new SceneBlock(log, TREE_ROOT_X, y, TREE_ROOT_Z));
        }

        for (int layer = 0; layer >= -3; layer--) {
            // Java's truncating division gives vanilla's top-down radii: 1, 1, 2, 2.
            int radius = Math.max(1 - layer / 2, 0);
            int y = trunkHeight + layer;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    boolean corner = Math.abs(x) == radius && Math.abs(z) == radius;
                    if (corner && (random.nextInt(2) == 0 || layer == 0)) continue;
                    // Vanilla foliage cannot replace the logs already occupying the center.
                    if (x == 0 && z == 0 && y < trunkHeight) continue;
                    blocks.add(new SceneBlock(leaves, TREE_ROOT_X + x, y, TREE_ROOT_Z + z));
                }
            }
        }
        return List.copyOf(blocks);
    }

    private void drawBlock(MatrixStack matrices, VertexConsumerProvider consumers, SceneBlock block) {
        matrices.push();
        try {
            matrices.translate(block.pos.getX(), block.pos.getY(), block.pos.getZ());
            var model = MinecraftClient.getInstance().getBlockRenderManager().getModel(block.state);
            VertexConsumer vertices = consumers.getBuffer(MenuSceneLayers.BLOCKS);
            long seed = block.state.getRenderingSeed(block.pos);
            for (Direction face : FACES) {
                SceneBlock neighbor = blocksByPos.get(block.pos.offset(face));
                BlockState neighborState = neighbor == null ? Blocks.AIR.getDefaultState() : neighbor.state;
                // Vanilla occlusion rules remove shared internal faces, including newly exposed holes.
                if (!Block.shouldDrawSide(block.state, neighborState, face)) continue;
                modelRandom.setSeed(seed);
                drawQuads(matrices, vertices, block.state, model.getQuads(block.state, face, modelRandom));
            }
            modelRandom.setSeed(seed);
            drawQuads(matrices, vertices, block.state, model.getQuads(block.state, null, modelRandom));
        } finally {
            matrices.pop();
        }
    }

    private static void drawQuads(MatrixStack matrices, VertexConsumer vertices, BlockState state,
                                  List<BakedQuad> quads) {
        var colors = MinecraftClient.getInstance().getBlockColors();
        for (BakedQuad quad : quads) {
            int tint = quad.hasTint() ? colors.getColor(state, null, null, quad.getTintIndex()) : 0xFFFFFF;
            // Consume the original baked vertices and UVs without editing or rebuilding the model.
            vertices.quad(matrices.peek(), quad, ((tint >> 16) & 255) / 255F,
                    ((tint >> 8) & 255) / 255F, (tint & 255) / 255F, 1, LIGHT, OverlayTexture.DEFAULT_UV);
        }
    }

    private static void drawShadow(MatrixStack matrices, VertexConsumerProvider consumers, float x, float z,
                                   float radiusX, float radiusZ, int alpha) {
        VertexConsumer vertices = consumers.getBuffer(MenuSceneLayers.SHADOW);
        for (int i = 0; i < SHADOW_SEGMENTS; i++) {
            vertices.vertex(matrices.peek(), x, 0.006F, z).color(alpha << 24);
            vertices.vertex(matrices.peek(), x + SHADOW_X[i] * radiusX, 0.006F,
                    Math.min(0.99F, z + SHADOW_Z[i] * radiusZ)).color(0);
            vertices.vertex(matrices.peek(), x + SHADOW_X[i + 1] * radiusX, 0.006F,
                    Math.min(0.99F, z + SHADOW_Z[i + 1] * radiusZ)).color(0);
            vertices.vertex(matrices.peek(), x, 0.006F, z).color(alpha << 24);
        }
    }

    record Hit(SceneBlock block, double fraction) {}

    record SceneBlock(BlockState state, BlockPos pos, VoxelShape outline) {
        SceneBlock(BlockState state, int x, int y, int z) {
            this(state, new BlockPos(x, y, z), outline(state, new BlockPos(x, y, z)));
        }

        private static VoxelShape outline(BlockState state, BlockPos pos) {
            VoxelShape shape = state.getOutlineShape(EmptyBlockView.INSTANCE, pos);
            // Flowers include a positional jitter in their shape; the standalone baked model does not.
            if (state.getBlock() instanceof FlowerBlock) {
                Vec3d offset = state.getModelOffset(pos);
                shape = shape.offset(-offset.x, -offset.y, -offset.z);
            }
            return shape;
        }
    }
}
